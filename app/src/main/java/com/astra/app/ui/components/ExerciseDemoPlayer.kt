package com.astra.app.ui.components

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.delay
import java.io.File

@OptIn(UnstableApi::class)
object ExerciseDemoVideoCache {
    private const val MAX_CACHE_BYTES = 150L * 1024L * 1024L // 150 MB

    @Volatile
    private var cache: SimpleCache? = null

    fun getSimpleCache(context: Context): SimpleCache {
        return cache ?: synchronized(this) {
            cache ?: run {
                val appCtx = context.applicationContext
                val dir = File(appCtx.cacheDir, "exercise_demo_video_cache").apply { mkdirs() }
                SimpleCache(
                    dir,
                    LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES),
                    StandaloneDatabaseProvider(appCtx)
                ).also { cache = it }
            }
        }
    }

    fun createCacheMediaSourceFactory(context: Context): MediaSource.Factory {
        val upstream = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(6_000)
            .setReadTimeoutMs(10_000)
            .setAllowCrossProtocolRedirects(true)
        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(getSimpleCache(context))
            .setUpstreamDataSourceFactory(upstream)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        return DefaultMediaSourceFactory(context.applicationContext)
            .setDataSourceFactory(cacheDataSourceFactory)
    }
}

internal fun isVideoMediaUrl(url: String): Boolean {
    if (url.isBlank()) return false
    val clean = url.substringBefore('?').substringBefore('#').lowercase()
    return clean.endsWith(".mp4") ||
        clean.endsWith(".webm") ||
        clean.endsWith(".m3u8") ||
        clean.endsWith(".mov") ||
        clean.endsWith(".mkv") ||
        clean.endsWith(".3gp")
}

/**
 * Hardware-accelerated 60fps exercise demo player powered by Media3 ExoPlayer with a 150 MB
 * SimpleCache for looping video streams, thumbnail + ElectricSpinner buffering overlay,
 * and zero-flicker layered keyframe crossfade fallback for static form-image pairs.
 */
@OptIn(UnstableApi::class)
@Composable
fun ExerciseDemoPlayer(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gifImageLoader = remember(context) { AstraMediaHelper.getGifImageLoader(context) }

    val localPrimary = remember(exercise.id, exercise.localGifPath) {
        exercise.localGifPath.takeIf { it.isNotBlank() && File(it).exists() }
    }
    val localSecondary = remember(localPrimary) {
        localPrimary?.let { AstraMediaHelper.resolveSecondaryLocalFrame(it) }
    }

    val videoSource = remember(exercise.id, localPrimary, exercise.videoUrl, exercise.gifUrl) {
        when {
            localPrimary != null && isVideoMediaUrl(localPrimary) -> Uri.fromFile(File(localPrimary)).toString()
            isVideoMediaUrl(exercise.videoUrl) -> exercise.videoUrl
            isVideoMediaUrl(exercise.gifUrl) -> exercise.gifUrl
            else -> null
        }
    }

    val primaryImageModel: Any? = remember(exercise.id, localPrimary, exercise.gifUrl) {
        when {
            localPrimary != null && !isVideoMediaUrl(localPrimary) -> File(localPrimary)
            exercise.gifUrl.isNotBlank() && !isVideoMediaUrl(exercise.gifUrl) -> exercise.gifUrl
            else -> null
        }
    }

    val secondaryImageModel: Any? = remember(exercise.id, localSecondary, exercise.videoUrl, exercise.gifUrl) {
        when {
            localSecondary != null -> localSecondary
            exercise.videoUrl.isNotBlank() &&
                !isVideoMediaUrl(exercise.videoUrl) &&
                exercise.videoUrl != exercise.gifUrl -> exercise.videoUrl
            else -> null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AstraTheme.colors.recessedTrack),
        contentAlignment = Alignment.Center
    ) {
        if (videoSource != null) {
            var isFirstFrameReady by remember(videoSource) { mutableStateOf(false) }
            var isBuffering by remember(videoSource) { mutableStateOf(true) }
            var hasVideoError by remember(videoSource) { mutableStateOf(false) }

            val exoPlayer = remember(videoSource) {
                ExoPlayer.Builder(context.applicationContext)
                    .setMediaSourceFactory(ExerciseDemoVideoCache.createCacheMediaSourceFactory(context))
                    .build()
                    .apply {
                        repeatMode = Player.REPEAT_MODE_ALL
                        volume = 0f
                        playWhenReady = true
                        setMediaItem(MediaItem.fromUri(videoSource))
                        prepare()
                    }
            }

            DisposableEffect(exoPlayer) {
                val listener = object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        isFirstFrameReady = true
                        isBuffering = false
                        hasVideoError = false
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        isBuffering = playbackState == Player.STATE_BUFFERING
                        if (playbackState == Player.STATE_READY) {
                            isFirstFrameReady = true
                            hasVideoError = false
                        }
                    }

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        isBuffering = false
                        hasVideoError = true
                    }
                }
                exoPlayer.addListener(listener)
                onDispose {
                    exoPlayer.removeListener(listener)
                    exoPlayer.release()
                }
            }

            if (!hasVideoError) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            player = exoPlayer
                        }
                    },
                    update = { view ->
                        if (view.player !== exoPlayer) {
                            view.player = exoPlayer
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if ((!isFirstFrameReady || hasVideoError) && primaryImageModel != null) {
                AsyncImage(
                    model = primaryImageModel,
                    imageLoader = gifImageLoader,
                    contentDescription = "${exercise.name} thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (hasVideoError) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
            }

            if (!hasVideoError && (isBuffering || !isFirstFrameReady)) {
                ElectricSpinner(spinnerSize = 26.dp)
            }
        } else if (primaryImageModel != null) {
            var primaryLoading by remember(primaryImageModel) { mutableStateOf(true) }
            var primaryError by remember(primaryImageModel) { mutableStateOf(false) }
            var showSecondFrame by remember(exercise.id) { mutableStateOf(false) }
            val hasTwoFrames = secondaryImageModel != null && !primaryError

            LaunchedEffect(exercise.id, hasTwoFrames) {
                if (!hasTwoFrames) return@LaunchedEffect
                while (true) {
                    delay(1_050L)
                    showSecondFrame = !showSecondFrame
                }
            }

            val secondFrameAlpha by animateFloatAsState(
                targetValue = if (hasTwoFrames && showSecondFrame) 1f else 0f,
                animationSpec = tween(durationMillis = 480),
                label = "exerciseDemoKeyframeCrossfade"
            )

            if (primaryError) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
            } else {
                // Layered AsyncImages keep both bitmaps warm in memory for zero-flicker 60fps crossfade
                AsyncImage(
                    model = primaryImageModel,
                    imageLoader = gifImageLoader,
                    contentDescription = "${exercise.name} demo",
                    contentScale = ContentScale.Crop,
                    onLoading = {
                        primaryLoading = true
                        primaryError = false
                    },
                    onSuccess = {
                        primaryLoading = false
                        primaryError = false
                    },
                    onError = {
                        primaryLoading = false
                        primaryError = true
                    },
                    modifier = Modifier.fillMaxSize()
                )
                if (secondaryImageModel != null) {
                    AsyncImage(
                        model = secondaryImageModel,
                        imageLoader = gifImageLoader,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(secondFrameAlpha)
                    )
                }
                if (primaryLoading) {
                    ElectricSpinner(spinnerSize = 26.dp)
                }
            }
        } else {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        }
    }
}
