package com.astra.app.data.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.astra.app.data.wellness.SleepInferenceManager
import com.astra.app.media.MediaPlaybackController

data class AstraPermissionStatus(
    val notifications: Boolean,
    val camera: Boolean,
    val microphone: Boolean,
    val usageAccess: Boolean,
    val notificationListener: Boolean
) {
    val totalCount: Int get() = 5
    val grantedCount: Int
        get() = listOf(notifications, camera, microphone, usageAccess, notificationListener).count { it }
    val allGranted: Boolean
        get() = notifications && camera && microphone && usageAccess && notificationListener
}

object PermissionHelper {

    fun isNotificationGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isCameraGranted(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

    fun isMicrophoneGranted(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    fun isUsageAccessGranted(context: Context): Boolean =
        SleepInferenceManager.hasUsageAccess(context)

    fun isMusicSyncGranted(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName) ||
            MediaPlaybackController.isNotificationAccessEnabled(context)

    fun getStatus(context: Context): AstraPermissionStatus {
        return AstraPermissionStatus(
            notifications = isNotificationGranted(context),
            camera = isCameraGranted(context),
            microphone = isMicrophoneGranted(context),
            usageAccess = isUsageAccessGranted(context),
            notificationListener = isMusicSyncGranted(context)
        )
    }

    fun areAllRequiredPermissionsGranted(context: Context): Boolean =
        getStatus(context).allGranted

    fun missingRuntimePermissions(context: Context): Array<String> {
        val missing = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isNotificationGranted(context)) {
            missing += Manifest.permission.POST_NOTIFICATIONS
        }
        if (!isCameraGranted(context)) {
            missing += Manifest.permission.CAMERA
        }
        if (!isMicrophoneGranted(context)) {
            missing += Manifest.permission.RECORD_AUDIO
        }
        return missing.toTypedArray()
    }

    fun openUsageAccessSettings(context: Context) {
        SleepInferenceManager.openUsageAccessSettings(context)
    }

    fun openMusicListenerSettings(context: Context) {
        MediaPlaybackController.openNotificationAccessSettings(context)
    }

    fun openAppDetailsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
