package com.astra.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Log
import com.astra.app.data.repository.AstraRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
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

    private const val TAG = "WorkoutPhoto"
    private const val MAX_WIDTH_PX = 1080
    private const val JPEG_QUALITY = 80

    private val retryMutex = Mutex()
    private val downloadMutex = Mutex()
    private val _lastPhotoUploadError = MutableStateFlow<String?>(null)
    val lastPhotoUploadError: StateFlow<String?> = _lastPhotoUploadError.asStateFlow()

    internal fun isGuestOrInvalidUser(userId: String): Boolean {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        return sanitized.isBlank() || sanitized == UserSessionManager.GUEST_USER_ID
    }

    internal fun isUploadAuthorized(activeSupaUid: String?, userId: String): Boolean {
        if (isGuestOrInvalidUser(userId)) return false
        return !activeSupaUid.isNullOrBlank()
    }

    /**
     * Reads, rotates, downscales, and compresses [sourceUri] into permanent per-user app storage
     * (`filesDir/users/{userId}/workout_photos/session_{sessionId}_{ts}.jpg`) BEFORE UI navigation
     * revokes temporary picker/FileProvider grants.
     */
    suspend fun saveLocalWorkoutPhoto(
        context: Context,
        userId: String,
        sessionId: Long,
        sourceUri: Uri
    ): File? = withContext(Dispatchers.IO) {
        if (isGuestOrInvalidUser(userId) || SupabaseManager.clientOrNull()?.auth?.currentUserOrNull() == null) {
            val msg = "Sign in with Google to attach and upload workout photos."
            Log.w(TAG, "Blocked saveLocalWorkoutPhoto for guest/unauthenticated user=$userId")
            _lastPhotoUploadError.value = msg
            return@withContext null
        }
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val appContext = context.applicationContext

        val bitmap = try {
            decodeScaledUprightBitmap(appContext, sourceUri, MAX_WIDTH_PX)
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            val detail = "${e.javaClass.simpleName}: ${e.message ?: "Could not decode selected workout photo."}"
            Log.e(TAG, "Decode failed for $sourceUri", e)
            _lastPhotoUploadError.value = detail
            return@withContext null
        }

        val timestamp = System.currentTimeMillis()
        val photoDir = UserSessionManager.userWorkoutPhotoDir(appContext, sanitizedUserId)
        val outputFile = File(photoDir, "session_${sessionId}_${timestamp}.jpg")
        try {
            outputFile.outputStream().buffered().use { out ->
                val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                if (!ok) {
                    throw IllegalStateException("Bitmap.compress returned false for $sourceUri")
                }
            }
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            val detail = "${e.javaClass.simpleName}: ${e.message ?: "Could not compress workout photo."}"
            Log.e(TAG, "Compress failed for $sourceUri -> ${outputFile.absolutePath}", e)
            _lastPhotoUploadError.value = detail
            runCatching { outputFile.delete() }
            return@withContext null
        } finally {
            bitmap.recycle()
        }

        if (!outputFile.exists() || outputFile.length() <= 0L) {
            val msg = "Local workout photo file is missing or empty after compression: ${outputFile.absolutePath}"
            Log.e(TAG, msg)
            _lastPhotoUploadError.value = msg
            return@withContext null
        }
        deleteTempCameraCaptureIfNeeded(appContext, sourceUri)
        Log.i(TAG, "Saved local workout photo: ${outputFile.absolutePath} (${outputFile.length()} bytes)")
        outputFile
    }

    suspend fun saveAndUploadWorkoutPhoto(
        context: Context,
        repository: AstraRepository,
        userId: String,
        sessionId: Long,
        sourceUri: Uri
    ): Result<WorkoutPhotoUploadResult> = withContext(Dispatchers.IO) {
        val activeSupaUid = SupabaseManager.clientOrNull()?.auth?.currentUserOrNull()?.id
        if (!isUploadAuthorized(activeSupaUid, userId)) {
            val msg = "Google Sign-In is required to save and back up workout photos."
            Log.w(TAG, "Blocked saveAndUploadWorkoutPhoto for guest/unauthenticated user=$userId")
            _lastPhotoUploadError.value = msg
            return@withContext Result.failure(IllegalStateException(msg))
        }
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val localFile = saveLocalWorkoutPhoto(context, sanitizedUserId, sessionId, sourceUri)
            ?: return@withContext Result.failure(
                IllegalStateException(_lastPhotoUploadError.value ?: "Could not save local workout photo.")
            )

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
            localFile = localFile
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
        if (!file.exists() || file.length() <= 0L) {
            val msg = "Local photo file no longer exists."
            _lastPhotoUploadError.value = msg
            return@withContext Result.failure(IllegalStateException(msg))
        }
        uploadLocalPhotoToSupabase(
            repository = repository,
            userId = sanitizedUserId,
            sessionId = sessionId,
            localFile = file
        )
    }

    suspend fun retryPendingUploads(
        repository: AstraRepository,
        activeUserId: String
    ): Int = withContext(Dispatchers.IO) {
        if (isGuestOrInvalidUser(activeUserId)) {
            return@withContext 0
        }
        val client = SupabaseManager.clientOrNull() ?: return@withContext 0
        runCatching { client.auth.awaitInitialization() }
        if (client.auth.currentUserOrNull() == null) {
            return@withContext 0
        }
        retryMutex.withLock {
            val sanitizedUserId = UserSessionManager.sanitizeUserId(activeUserId)
            val pendingSessions = repository.getPendingPhotoSessions()
            if (pendingSessions.isEmpty()) return@withLock 0
            var uploadedCount = 0
            for (session in pendingSessions) {
                val localPath = session.photoLocalPath?.takeIf { it.isNotBlank() } ?: continue
                val file = File(localPath)
                if (!file.exists() || file.length() <= 0L) continue
                val res = uploadLocalPhotoToSupabase(
                    repository = repository,
                    userId = sanitizedUserId,
                    sessionId = session.id,
                    localFile = file
                )
                if (res.getOrNull()?.syncStatus == PhotoSyncStatus.UPLOADED) {
                    uploadedCount++
                }
            }
            uploadedCount
        }
    }

    suspend fun downloadMissingRemotePhotos(
        context: Context,
        userId: String,
        repository: AstraRepository
    ): Int = withContext(Dispatchers.IO) {
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        if (isGuestOrInvalidUser(sanitizedUserId)) {
            return@withContext 0
        }
        val client = SupabaseManager.clientOrNull() ?: return@withContext 0
        runCatching { client.auth.awaitInitialization() }
        val authUid = client.auth.currentUserOrNull()?.id
        if (authUid == null || UserSessionManager.sanitizeUserId(authUid) != sanitizedUserId) {
            return@withContext 0
        }

        val appContext = context.applicationContext
        downloadMutex.withLock {
            val missing = repository.getSessionsMissingLocalPhoto()
            if (missing.isEmpty()) return@withLock 0

            val photoDir = UserSessionManager.userWorkoutPhotoDir(appContext, sanitizedUserId)
            val bucket = client.storage.from(SupabaseManager.WORKOUT_PHOTOS_BUCKET)
            var downloadedCount = 0

            for (session in missing) {
                val rawRemote = session.photoRemoteUrl?.trim()?.takeIf { it.isNotBlank() } ?: continue
                val objectPath = extractStorageObjectPath(rawRemote) ?: continue
                try {
                    val bytes = bucket.downloadAuthenticated(objectPath)
                    if (bytes.isEmpty()) {
                        Log.w(TAG, "Downloaded empty photo payload for session=${session.id} path=$objectPath")
                        continue
                    }
                    val destFile = File(photoDir, "synced_${session.id}.jpg")
                    destFile.writeBytes(bytes)
                    repository.updateSessionPhotoMetadata(
                        sessionId = session.id,
                        ownerUserId = sanitizedUserId,
                        photoLocalPath = destFile.absolutePath,
                        photoRemoteUrl = rawRemote,
                        photoSyncStatus = PhotoSyncStatus.UPLOADED,
                        notifyCloudSync = false
                    )
                    downloadedCount++
                    Log.i(TAG, "Downloaded synced workout photo session=${session.id} -> ${destFile.absolutePath}")
                } catch (err: Throwable) {
                    if (err is CancellationException) throw err
                    Log.e(TAG, "Failed downloading workout photo session=${session.id} path=$objectPath", err)
                }
            }
            downloadedCount
        }
    }

    internal fun extractStorageObjectPath(rawRemote: String): String? {
        val cleaned = rawRemote.trim()
        if (cleaned.isEmpty()) return null
        if (!cleaned.startsWith("http", ignoreCase = true)) {
            return cleaned.removePrefix("/").takeIf { it.isNotBlank() }
        }
        val marker = "/${SupabaseManager.WORKOUT_PHOTOS_BUCKET}/"
        val idx = cleaned.indexOf(marker)
        if (idx >= 0) {
            return cleaned.substring(idx + marker.length)
                .substringBefore("?")
                .removePrefix("/")
                .takeIf { it.isNotBlank() }
        }
        return null
    }

    suspend fun uploadLocalPhotoToSupabase(
        repository: AstraRepository,
        userId: String,
        sessionId: Long,
        localFile: File
    ): Result<WorkoutPhotoUploadResult> = withContext(Dispatchers.IO) {
        if (isGuestOrInvalidUser(userId)) {
            val msg = "Skipped upload: guest sessions cannot upload photos"
            Log.w(TAG, msg)
            _lastPhotoUploadError.value = msg
            return@withContext Result.failure(IllegalStateException(msg))
        }
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        if (!localFile.exists() || localFile.length() <= 0L) {
            val msg = "Local photo file missing or empty: ${localFile.absolutePath}"
            Log.e(TAG, msg)
            _lastPhotoUploadError.value = msg
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val client = SupabaseManager.clientOrNull()
        if (client == null) {
            val msg = "Skipped upload: Supabase is not configured"
            Log.w(TAG, msg)
            _lastPhotoUploadError.value = msg
            return@withContext Result.success(
                WorkoutPhotoUploadResult(
                    localPath = localFile.absolutePath,
                    remoteUrl = null,
                    syncStatus = PhotoSyncStatus.PENDING,
                    errorMessage = msg
                )
            )
        }

        runCatching { client.auth.awaitInitialization() }
        val session = client.auth.currentSessionOrNull()
        val authUid = session?.user?.id
        if (session == null || authUid.isNullOrBlank()) {
            val msg = "Skipped upload: no active Supabase session"
            Log.w(TAG, msg)
            _lastPhotoUploadError.value = msg
            repository.updateSessionPhotoMetadata(
                sessionId = sessionId,
                ownerUserId = sanitizedUserId,
                photoLocalPath = localFile.absolutePath,
                photoRemoteUrl = null,
                photoSyncStatus = PhotoSyncStatus.PENDING
            )
            return@withContext Result.success(
                WorkoutPhotoUploadResult(
                    localPath = localFile.absolutePath,
                    remoteUrl = null,
                    syncStatus = PhotoSyncStatus.PENDING,
                    errorMessage = msg
                )
            )
        }

        val remotePath = "$authUid/workout_${sessionId}_${System.currentTimeMillis()}.jpg"
        try {
            val bytes = localFile.readBytes()
            val bucket = client.storage.from(SupabaseManager.WORKOUT_PHOTOS_BUCKET)
            bucket.upload(path = remotePath, data = bytes) {
                upsert = true
                contentType = ContentType.Image.JPEG
            }
            repository.updateSessionPhotoMetadata(
                sessionId = sessionId,
                ownerUserId = authUid,
                photoLocalPath = localFile.absolutePath,
                photoRemoteUrl = remotePath,
                photoSyncStatus = PhotoSyncStatus.UPLOADED
            )
            _lastPhotoUploadError.value = null
            Log.i(TAG, "Uploaded successfully: $remotePath")
            Result.success(
                WorkoutPhotoUploadResult(
                    localPath = localFile.absolutePath,
                    remoteUrl = remotePath,
                    syncStatus = PhotoSyncStatus.UPLOADED
                )
            )
        } catch (err: Throwable) {
            if (err is CancellationException) throw err
            val errMsg = "${err.javaClass.simpleName}: ${err.message ?: "Photo upload failed"}"
            Log.e(TAG, "Upload failed for $remotePath: ${err.message}", err)
            _lastPhotoUploadError.value = errMsg
            repository.updateSessionPhotoMetadata(
                sessionId = sessionId,
                ownerUserId = sanitizedUserId,
                photoLocalPath = localFile.absolutePath,
                photoRemoteUrl = null,
                photoSyncStatus = PhotoSyncStatus.FAILED
            )
            Result.success(
                WorkoutPhotoUploadResult(
                    localPath = localFile.absolutePath,
                    remoteUrl = null,
                    syncStatus = PhotoSyncStatus.FAILED,
                    errorMessage = errMsg
                )
            )
        }
    }

    fun decodeScaledUprightBitmap(
        context: Context,
        sourceUri: Uri,
        maxDimensionPx: Int = MAX_WIDTH_PX
    ): Bitmap {
        var tempDecodeFile: File? = null
        try {
            val sourceFile: File = if (sourceUri.scheme == null || sourceUri.scheme.equals("file", ignoreCase = true)) {
                val path = sourceUri.path ?: throw IllegalStateException("File URI has null path: $sourceUri")
                val direct = File(path)
                if (!direct.exists() || direct.length() <= 0L) {
                    throw IllegalStateException("Source file missing or empty: $path (len=${direct.length()})")
                }
                direct
            } else {
                val tmp = File.createTempFile("decode_", ".img", context.cacheDir)
                tempDecodeFile = tmp
                val stream = context.contentResolver.openInputStream(sourceUri)
                    ?: throw IllegalStateException("openInputStream returned null for $sourceUri")
                stream.use { input ->
                    tmp.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                tmp
            }

            Log.d(TAG, "Decoding uri=${sourceUri.scheme}, bytes=${sourceFile.length()}")
            if (sourceFile.length() <= 0L) {
                throw IllegalStateException("Copied 0 bytes from $sourceUri")
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val decoded = runCatching {
                    val source = ImageDecoder.createSource(sourceFile)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val (targetW, targetH) = computeScaledDimensions(
                            info.size.width,
                            info.size.height,
                            maxDimensionPx
                        )
                        if (targetW > 0 && targetH > 0 && (targetW != info.size.width || targetH != info.size.height)) {
                            decoder.setTargetSize(targetW, targetH)
                        }
                    }
                }.onFailure { err ->
                    Log.w(TAG, "ImageDecoder failed for $sourceUri (bytes=${sourceFile.length()}), falling back to BitmapFactory", err)
                }.getOrNull()
                if (decoded != null) return decoded
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
            val rawWidth = bounds.outWidth
            val rawHeight = bounds.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) {
                throw IllegalStateException(
                    "BitmapFactory bounds invalid (${rawWidth}x${rawHeight}) for $sourceUri, bytes=${sourceFile.length()}"
                )
            }

            val sampleSize = calculatePowerOfTwoSampleSize(rawWidth, rawHeight, maxDimensionPx)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val sampledBitmap = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOptions)
                ?: throw IllegalStateException(
                    "BitmapFactory.decodeFile returned null for $sourceUri, bytes=${sourceFile.length()}"
                )

            val orientedBitmap = applyExifOrientationFromFile(sourceFile.absolutePath, sampledBitmap)
            if (orientedBitmap !== sampledBitmap) {
                sampledBitmap.recycle()
            }

            val (targetW, targetH) = computeScaledDimensions(
                orientedBitmap.width,
                orientedBitmap.height,
                maxDimensionPx
            )
            return if (targetW > 0 && targetH > 0 && (targetW != orientedBitmap.width || targetH != orientedBitmap.height)) {
                val scaled = Bitmap.createScaledBitmap(orientedBitmap, targetW, targetH, true)
                if (scaled !== orientedBitmap) {
                    orientedBitmap.recycle()
                }
                scaled
            } else {
                orientedBitmap
            }
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            val len = tempDecodeFile?.length() ?: runCatching { sourceUri.path?.let { File(it).length() } }.getOrNull() ?: -1L
            Log.e(TAG, "Decode failed for $sourceUri (bytes=$len)", e)
            throw e
        } finally {
            tempDecodeFile?.let { tmp -> runCatching { tmp.delete() } }
        }
    }

    internal fun computeScaledDimensions(width: Int, height: Int, maxDimensionPx: Int): Pair<Int, Int> {
        if (width <= 0 || height <= 0 || maxDimensionPx <= 0) return width to height
        val longest = maxOf(width, height)
        if (longest <= maxDimensionPx) return width to height
        val ratio = maxDimensionPx.toDouble() / longest.toDouble()
        val targetW = (width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (height * ratio).roundToInt().coerceAtLeast(1)
        return targetW to targetH
    }

    internal fun calculatePowerOfTwoSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width > maxDim || height > maxDim) {
            val halfWidth = width / 2
            val halfHeight = height / 2
            while ((halfWidth / inSampleSize) >= maxDim && (halfHeight / inSampleSize) >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun applyExifOrientationFromFile(filePath: String, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            ExifInterface(filePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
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
