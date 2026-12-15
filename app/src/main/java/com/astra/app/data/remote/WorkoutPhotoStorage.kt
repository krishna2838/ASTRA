package com.astra.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.astra.app.data.repository.AstraRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.roundToInt

object PhotoSyncStatus {
    const val NONE = "NONE"
    const val PENDING = "PENDING"
    const val UPLOADED = "UPLOADED"
    const val FAILED = "FAILED"
}

data class WorkoutPhotoUploadResult(
    val localPath: String,
    val remoteUrl: String?,
    val syncStatus: String,
    val errorMessage: String? = null
)

/**
 * Offline-first per-user workout photo persistence & Supabase Storage upload service.
 * Compresses images locally (max 1080px width, 80% JPEG) into `users/${userId}/workout_photos/`
 * immediately, updates Room with PENDING, and uploads to bucket `workout-photos` when signed in.
 */
object WorkoutPhotoStorage {

    private const val MAX_WIDTH_PX = 1080
    private const val JPEG_QUALITY = 80

    suspend fun saveAndUploadWorkoutPhoto(
        context: Context,
        repository: AstraRepository,
        userId: String,
        sessionId: Long,
        sourceUri: Uri
    ): Result<WorkoutPhotoUploadResult> = withContext(Dispatchers.IO) {
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val appContext = context.applicationContext

        val compressed = compressUriToJpeg(appContext, sourceUri)
            ?: return@withContext Result.failure(IllegalStateException("Could not decode selected workout photo."))

        val timestamp = System.currentTimeMillis()
        val photoDir = UserSessionManager.userWorkoutPhotoDir(appContext, sanitizedUserId)
        val localFile = File(photoDir, "${sessionId}_${timestamp}.jpg")
        localFile.writeBytes(compressed)
        deleteTempCameraCaptureIfNeeded(appContext, sourceUri)

        repository.updateSessionPhotoMetadata(
            sessionId = sessionId,
            ownerUserId = sanitizedUserId,
            photoLocalPath = localFile.absolutePath,
            photoRemoteUrl = null,
            photoSyncStatus = PhotoSyncStatus.PENDING
        )

        uploadLocalPhotoToSupabase(
            repository = repository,
            userId = sanitizedUserId,
            sessionId = sessionId,
            localFile = localFile,
            jpegBytes = compressed,
            objectTimestamp = timestamp
        )
    }

    suspend fun retryPendingUpload(
        repository: AstraRepository,
        userId: String,
        sessionId: Long
    ): Result<WorkoutPhotoUploadResult> = withContext(Dispatchers.IO) {
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val session = repository.getWorkoutSessionById(sessionId)
            ?: return@withContext Result.failure(IllegalStateException("Workout session not found."))
        val localPath = session.photoLocalPath?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("No local photo saved for this workout."))
        val file = File(localPath)
        if (!file.exists()) {
            return@withContext Result.failure(IllegalStateException("Local photo file no longer exists."))
        }
        val bytes = file.readBytes()
        uploadLocalPhotoToSupabase(
            repository = repository,
            userId = sanitizedUserId,
            sessionId = sessionId,
            localFile = file,
            jpegBytes = bytes,
            objectTimestamp = System.currentTimeMillis()
        )
    }

    private suspend fun uploadLocalPhotoToSupabase(
        repository: AstraRepository,
        userId: String,
        sessionId: Long,
        localFile: File,
        jpegBytes: ByteArray,
        objectTimestamp: Long
    ): Result<WorkoutPhotoUploadResult> {
        val client = SupabaseManager.clientOrNull()
        val activeSupaUser = client?.auth?.currentUserOrNull()
        if (client == null || activeSupaUser == null || activeSupaUser.id != userId) {
            return Result.success(
                WorkoutPhotoUploadResult(
                    localPath = localFile.absolutePath,
                    remoteUrl = null,
                    syncStatus = PhotoSyncStatus.PENDING
                )
            )
        }

        val objectPath = "$userId/${sessionId}_${objectTimestamp}.jpg"
        return runCatching {
            val bucket = client.storage.from(SupabaseManager.WORKOUT_PHOTOS_BUCKET)
            bucket.upload(path = objectPath, data = jpegBytes) {
                upsert = true
            }
            val remoteUrl = bucket.publicUrl(objectPath)
            repository.updateSessionPhotoMetadata(
                sessionId = sessionId,
                ownerUserId = userId,
                photoLocalPath = localFile.absolutePath,
                photoRemoteUrl = remoteUrl,
                photoSyncStatus = PhotoSyncStatus.UPLOADED
            )
            WorkoutPhotoUploadResult(
                localPath = localFile.absolutePath,
                remoteUrl = remoteUrl,
                syncStatus = PhotoSyncStatus.UPLOADED
            )
        }.recoverCatching { err ->
            repository.updateSessionPhotoMetadata(
                sessionId = sessionId,
                ownerUserId = userId,
                photoLocalPath = localFile.absolutePath,
                photoRemoteUrl = null,
                photoSyncStatus = PhotoSyncStatus.FAILED
            )
            WorkoutPhotoUploadResult(
                localPath = localFile.absolutePath,
                remoteUrl = null,
                syncStatus = PhotoSyncStatus.FAILED,
                errorMessage = err.message ?: "Photo upload failed"
            )
        }
    }

    private fun compressUriToJpeg(context: Context, uri: Uri): ByteArray? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return@runCatching null

            val rawWidth = bounds.outWidth
            val rawHeight = bounds.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) return@runCatching null

            val sampleSize = calculatePowerOfTwoSampleSize(rawWidth, rawHeight, MAX_WIDTH_PX * 2)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val sampledBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@runCatching null

            val orientedBitmap = applyExifOrientation(context, uri, sampledBitmap)
            val finalBitmap = if (orientedBitmap.width > MAX_WIDTH_PX) {
                val targetHeight = ((MAX_WIDTH_PX.toDouble() / orientedBitmap.width.toDouble()) * orientedBitmap.height)
                    .roundToInt()
                    .coerceAtLeast(1)
                Bitmap.createScaledBitmap(orientedBitmap, MAX_WIDTH_PX, targetHeight, true)
            } else {
                orientedBitmap
            }

            val out = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            if (finalBitmap !== orientedBitmap) {
                finalBitmap.recycle()
            }
            if (orientedBitmap !== sampledBitmap) {
                orientedBitmap.recycle()
            }
            sampledBitmap.recycle()
            out.toByteArray()
        }.getOrNull()
    }

    private fun calculatePowerOfTwoSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width > maxDim || height > maxDim) {
            val halfWidth = width / 2
            val halfHeight = height / 2
            while ((halfWidth / inSampleSize) >= maxDim || (halfHeight / inSampleSize) >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bitmap
        }

        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private fun deleteTempCameraCaptureIfNeeded(context: Context, uri: Uri) {
        runCatching {
            val name = uri.lastPathSegment ?: return
            if (uri.toString().contains("camera_captures") || uri.path?.contains("camera_captures") == true) {
                val captureDir = File(context.cacheDir, "camera_captures")
                val target = File(captureDir, File(name).name)
                if (target.exists() && target.canonicalPath.startsWith(captureDir.canonicalPath)) {
                    target.delete()
                }
            }
        }
    }
}
