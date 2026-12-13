package com.astra.app.media

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore

enum class MusicProvider(
    val packageName: String,
    val displayName: String,
    val storeUri: String,
    val storeWebUrl: String,
    val webUrl: String
) {
    SPOTIFY(
        packageName = "com.spotify.music",
        displayName = "Spotify",
        storeUri = "market://details?id=com.spotify.music",
        storeWebUrl = "https://play.google.com/store/apps/details?id=com.spotify.music",
        webUrl = "https://open.spotify.com"
    ),
    YOUTUBE_MUSIC(
        packageName = "com.google.android.apps.youtube.music",
        displayName = "YouTube Music",
        storeUri = "market://details?id=com.google.android.apps.youtube.music",
        storeWebUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music",
        webUrl = "https://music.youtube.com"
    );

    companion object {
        fun fromPackageName(packageName: String?): MusicProvider? =
            entries.firstOrNull { it.packageName == packageName }
    }

    fun deepLinkSearchUri(query: String): String {
        val encoded = java.net.URLEncoder.encode(query.trim(), "UTF-8").replace("+", "%20")
        return when (this) {
            SPOTIFY -> "spotify:search:$encoded"
            YOUTUBE_MUSIC -> "https://music.youtube.com/search?q=$encoded"
        }
    }

    fun webSearchUrl(query: String): String {
        val encoded = java.net.URLEncoder.encode(query.trim(), "UTF-8").replace("+", "%20")
        return when (this) {
            SPOTIFY -> "https://open.spotify.com/search/$encoded"
            YOUTUBE_MUSIC -> "https://music.youtube.com/search?q=$encoded"
        }
    }
}

sealed interface MusicLaunchOutcome {
    val provider: MusicProvider

    data class LaunchedApp(override val provider: MusicProvider) : MusicLaunchOutcome
    data class LaunchedSearch(
        override val provider: MusicProvider,
        val query: String,
        val usedFallbackUri: Boolean = false
    ) : MusicLaunchOutcome
    data class NotInstalled(override val provider: MusicProvider) : MusicLaunchOutcome
    data class OpenedStore(override val provider: MusicProvider) : MusicLaunchOutcome
    data class OpenedWeb(override val provider: MusicProvider) : MusicLaunchOutcome
    data class NoHandler(
        override val provider: MusicProvider,
        val targetLabel: String,
        val reason: String
    ) : MusicLaunchOutcome
}

interface ExternalRouteDispatcher {
    fun hasLaunchablePackage(packageName: String): Boolean
    fun launchPackage(packageName: String): Boolean
    fun playMediaFromSearch(packageName: String, query: String): Boolean = false
    fun openUri(uriString: String): Boolean
}

class AndroidExternalRouteDispatcher(
    private val context: Context
) : ExternalRouteDispatcher {

    override fun hasLaunchablePackage(packageName: String): Boolean =
        runCatching {
            context.packageManager.getLaunchIntentForPackage(packageName) != null
        }.getOrDefault(false)

    override fun launchPackage(packageName: String): Boolean {
        val launchIntent = runCatching {
            context.packageManager.getLaunchIntentForPackage(packageName)
        }.getOrNull() ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(launchIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    override fun playMediaFromSearch(packageName: String, query: String): Boolean {
        val intent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
            setPackage(packageName)
            putExtra(MediaStore.EXTRA_MEDIA_FOCUS, MediaStore.Audio.Media.ENTRY_CONTENT_TYPE)
            putExtra(SearchManager.QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canResolve = runCatching {
            intent.resolveActivity(context.packageManager) != null
        }.getOrDefault(false)
        if (!canResolve) return false
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    override fun openUri(uriString: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}

/**
 * Handles scoped lookup and launching for Spotify and YouTube Music, with Play Store
 * and web routes when uninstalled and non-crashing recovery if no external handler exists.
 */
class ProviderLauncher(
    private val dispatcher: ExternalRouteDispatcher
) {
    constructor(context: Context) : this(AndroidExternalRouteDispatcher(context.applicationContext))

    fun isInstalled(provider: MusicProvider): Boolean =
        dispatcher.hasLaunchablePackage(provider.packageName)

    fun launchProvider(provider: MusicProvider): MusicLaunchOutcome {
        if (!dispatcher.hasLaunchablePackage(provider.packageName)) {
            return MusicLaunchOutcome.NotInstalled(provider)
        }
        return if (dispatcher.launchPackage(provider.packageName)) {
            MusicLaunchOutcome.LaunchedApp(provider)
        } else {
            MusicLaunchOutcome.NotInstalled(provider)
        }
    }

    fun openStore(provider: MusicProvider): MusicLaunchOutcome {
        if (dispatcher.openUri(provider.storeUri) || dispatcher.openUri(provider.storeWebUrl)) {
            return MusicLaunchOutcome.OpenedStore(provider)
        }
        return MusicLaunchOutcome.NoHandler(
            provider = provider,
            targetLabel = "Play Store",
            reason = "No Play Store or browser app available to install ${provider.displayName}."
        )
    }

    fun openWeb(provider: MusicProvider): MusicLaunchOutcome {
        if (dispatcher.openUri(provider.webUrl)) {
            return MusicLaunchOutcome.OpenedWeb(provider)
        }
        return MusicLaunchOutcome.NoHandler(
            provider = provider,
            targetLabel = "Web player",
            reason = "No browser app available to open ${provider.webUrl}."
        )
    }

    fun playSearchInBackground(provider: MusicProvider, query: String): MusicLaunchOutcome {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) {
            return MusicLaunchOutcome.NoHandler(
                provider = provider,
                targetLabel = "${provider.displayName} search",
                reason = "Enter a track or artist name to play."
            )
        }
        if (!dispatcher.hasLaunchablePackage(provider.packageName)) {
            return MusicLaunchOutcome.NotInstalled(provider)
        }
        if (dispatcher.playMediaFromSearch(provider.packageName, cleanQuery)) {
            return MusicLaunchOutcome.LaunchedSearch(provider, cleanQuery, usedFallbackUri = false)
        }
        return MusicLaunchOutcome.NoHandler(
            provider = provider,
            targetLabel = "${provider.displayName} search",
            reason = "Background play unavailable; open ${provider.displayName} manually if playback doesn't start."
        )
    }

    fun searchAndPlay(provider: MusicProvider, query: String): MusicLaunchOutcome {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return launchProvider(provider)
        if (!dispatcher.hasLaunchablePackage(provider.packageName)) {
            return MusicLaunchOutcome.NotInstalled(provider)
        }
        if (dispatcher.playMediaFromSearch(provider.packageName, cleanQuery)) {
            return MusicLaunchOutcome.LaunchedSearch(provider, cleanQuery, usedFallbackUri = false)
        }
        if (dispatcher.openUri(provider.deepLinkSearchUri(cleanQuery))) {
            return MusicLaunchOutcome.LaunchedSearch(provider, cleanQuery, usedFallbackUri = true)
        }
        return MusicLaunchOutcome.NoHandler(
            provider = provider,
            targetLabel = "${provider.displayName} search",
            reason = "Unable to start search playback in ${provider.displayName}."
        )
    }

    fun openSearchWebFallback(provider: MusicProvider, query: String): MusicLaunchOutcome {
        val cleanQuery = query.trim()
        val target = if (cleanQuery.isBlank()) provider.webUrl else provider.webSearchUrl(cleanQuery)
        if (dispatcher.openUri(target)) {
            return MusicLaunchOutcome.OpenedWeb(provider)
        }
        return MusicLaunchOutcome.NoHandler(
            provider = provider,
            targetLabel = "Web search",
            reason = "No browser app available to open $target."
        )
    }
}
