package com.astra.app.ui.components

import android.content.Context
import android.os.Build
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

object AstraMediaHelper {

    @Volatile
    private var gifImageLoader: ImageLoader? = null

    fun getGifImageLoader(context: Context): ImageLoader {
        return gifImageLoader ?: synchronized(this) {
            gifImageLoader ?: ImageLoader.Builder(context.applicationContext)
                .components {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        add(ImageDecoderDecoder.Factory())
                    } else {
                        add(GifDecoder.Factory())
                    }
                }
                .build()
                .also { gifImageLoader = it }
        }
    }

    private val downloadClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    /**
     * Caches primary (and optional secondary frame) exercise demo media locally
     * for offline gym use. Stores primary file path in ExerciseEntity.localGifPath
     * (and writes `<path>_2` if a secondary frame exists).
     */
    fun downloadExerciseMedia(
        context: Context,
        exerciseId: Long,
        primaryUrl: String,
        secondaryUrl: String = ""
    ): String? {
        if (primaryUrl.isBlank()) return null
        return runCatching {
            val dir = File(context.filesDir, "exercise_media").apply { mkdirs() }
            val ext = if (primaryUrl.endsWith(".gif", ignoreCase = true)) "gif" else "jpg"
            val primaryOut = File(dir, "ex_${exerciseId}_0.$ext")

            val req = Request.Builder().url(primaryUrl).build()
            downloadClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val bytes = resp.body?.bytes() ?: return@runCatching null
                primaryOut.writeBytes(bytes)
            }

            if (secondaryUrl.isNotBlank()) {
                val secExt = if (secondaryUrl.endsWith(".gif", ignoreCase = true)) "gif" else "jpg"
                val secOut = File(dir, "ex_${exerciseId}_1.$secExt")
                runCatching {
                    downloadClient.newCall(Request.Builder().url(secondaryUrl).build()).execute().use { r2 ->
                        if (r2.isSuccessful) {
                            r2.body?.bytes()?.let { secOut.writeBytes(it) }
                        }
                    }
                }
            }
            primaryOut.absolutePath
        }.getOrNull()
    }

    fun resolveSecondaryLocalFrame(primaryLocalPath: String): File? {
        if (primaryLocalPath.isBlank()) return null
        val candidate = primaryLocalPath.replace("_0.", "_1.")
        if (candidate == primaryLocalPath) return null
        val file = File(candidate)
        return if (file.exists()) file else null
    }

    fun saveRecipePhotoBytes(context: Context, jpegBytes: ByteArray): String? {
        if (jpegBytes.isEmpty()) return null
        return runCatching {
            val dir = File(context.filesDir, "recipe_photos").apply { mkdirs() }
            val out = File(dir, "recipe_${System.currentTimeMillis()}.jpg")
            out.writeBytes(jpegBytes)
            out.absolutePath
        }.getOrNull()
    }

    fun saveWeightPhotoBytes(context: Context, jpegBytes: ByteArray): String? {
        if (jpegBytes.isEmpty()) return null
        return runCatching {
            val dir = File(context.filesDir, "weight_photos").apply { mkdirs() }
            val out = File(dir, "weight_${System.currentTimeMillis()}.jpg")
            out.writeBytes(jpegBytes)
            out.absolutePath
        }.getOrNull()
    }

    fun clearCachedMedia(context: Context) {
        File(context.filesDir, "exercise_media").deleteRecursively()
        File(context.filesDir, "recipe_photos").deleteRecursively()
        File(context.filesDir, "weight_photos").deleteRecursively()
    }
}
