package com.astra.app.media

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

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
}

sealed interface MusicLaunchOutcome {
    val provider: MusicProvider

    data class LaunchedApp(override val provider: MusicProvider) : MusicLaunchOutcome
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
}
