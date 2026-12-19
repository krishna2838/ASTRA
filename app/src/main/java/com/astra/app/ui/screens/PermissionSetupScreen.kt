package com.astra.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astra.app.data.permissions.PermissionHelper
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.NotificationAccessDisclosureDialog
import com.astra.app.ui.components.UsageAccessDisclosureDialog
import com.astra.app.ui.theme.tabular

private val PermBg = Color(0xFF0A0A0B)
private val PermCard = Color(0xFF141416)
private val PermWell = Color(0xFF0E0E10)
private val PermBorder = Color(0xFF232327)
private val PermPrimary = Color(0xFFF5F5F7)
private val PermMuted = Color(0xFF8E8E98)
private val PermAccent = Color(0xFF3E8EF7)
private val PermIce = Color(0xFF7AC9FF)
private val PermSuccess = Color(0xFF22C55E)

@Composable
fun PermissionSetupScreen(
    onUsageAccessGranted: () -> Unit,
    onMusicAccessGranted: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var status by remember { mutableStateOf(PermissionHelper.getStatus(context)) }
    var hasAutoPromptedRuntime by rememberSaveable { mutableStateOf(false) }
    var runtimePromptCompletedOnce by rememberSaveable { mutableStateOf(false) }
    var triggeredSleepSync by rememberSaveable { mutableStateOf(false) }
    var showUsageDisclosure by remember { mutableStateOf(false) }
    var showNotificationDisclosure by remember { mutableStateOf(false) }

    fun refreshStatus() {
        val updated = PermissionHelper.getStatus(context)
        status = updated
        if (updated.usageAccess && !triggeredSleepSync) {
            triggeredSleepSync = true
            onUsageAccessGranted()
        }
        if (updated.notificationListener) {
            onMusicAccessGranted()
        }
    }

    val multiPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        runtimePromptCompletedOnce = true
        refreshStatus()
    }

    fun requestSingleRuntimePermission(permission: String) {
        val activity = context.findActivity()
        val permanentlyDenied = runtimePromptCompletedOnce &&
            activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        if (permanentlyDenied) {
            PermissionHelper.openAppDetailsSettings(context)
        } else {
            multiPermissionLauncher.launch(arrayOf(permission))
        }
    }

    LaunchedEffect(Unit) {
        refreshStatus()
        if (!hasAutoPromptedRuntime) {
            hasAutoPromptedRuntime = true
            val missingRuntime = PermissionHelper.missingRuntimePermissions(context)
            if (missingRuntime.isNotEmpty()) {
                multiPermissionLauncher.launch(missingRuntime)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun completeFlow() {
        UserSessionManager.setInitialPermissionsPrompted(context, true)
        onComplete()
    }

    fun handlePrimaryAction() {
        if (status.allGranted) {
            completeFlow()
            return
        }
        val missingRuntime = PermissionHelper.missingRuntimePermissions(context)
        if (missingRuntime.isNotEmpty()) {
            val activity = context.findActivity()
            val allPermanentlyDenied = runtimePromptCompletedOnce &&
                activity != null &&
                missingRuntime.none { perm ->
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, perm)
                }
            if (allPermanentlyDenied) {
                PermissionHelper.openAppDetailsSettings(context)
            } else {
                multiPermissionLauncher.launch(missingRuntime)
            }
            return
        }
        if (!status.usageAccess) {
            showUsageDisclosure = true
            return
        }
        if (!status.notificationListener) {
            showNotificationDisclosure = true
            return
        }
        completeFlow()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PermBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AstraLogoMark(size = 28.dp, tint = PermIce)
                Surface(
                    shape = CircleShape,
                    color = PermCard,
                    border = BorderStroke(1.dp, PermBorder)
                ) {
                    Text(
                        text = "${status.grantedCount} / ${status.totalCount} active",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = if (status.allGranted) PermSuccess else PermIce,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Unlock Full ASTRA",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PermPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Enable permissions once so reminders, camera scans, voice input, auto sleep, and music controls work effortlessly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PermMuted,
                    lineHeight = 20.sp
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = PermCard,
                border = BorderStroke(1.dp, PermBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PermissionRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Notifications",
                        subtitle = "Hydration, meal & workout reminders",
                        granted = status.notifications,
                        onAllowClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                requestSingleRuntimePermission(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                    PermissionDivider()
                    PermissionRow(
                        icon = Icons.Rounded.CameraAlt,
                        title = "Camera",
                        subtitle = "Workout selfies & barcode scanner",
                        granted = status.camera,
                        onAllowClick = {
                            requestSingleRuntimePermission(Manifest.permission.CAMERA)
                        }
                    )
                    PermissionDivider()
                    PermissionRow(
                        icon = Icons.Rounded.Mic,
                        title = "Microphone",
                        subtitle = "Voice notes & logging with ASTRA AI",
                        granted = status.microphone,
                        onAllowClick = {
                            requestSingleRuntimePermission(Manifest.permission.RECORD_AUDIO)
                        }
                    )
                    PermissionDivider()
                    PermissionRow(
                        icon = Icons.Rounded.Bedtime,
                        title = "Auto Sleep Access",
                        subtitle = "Overnight screen-off sleep tracking",
                        granted = status.usageAccess,
                        requiresSettings = true,
                        onAllowClick = {
                            showUsageDisclosure = true
                        }
                    )
                    PermissionDivider()
                    PermissionRow(
                        icon = Icons.Rounded.MusicNote,
                        title = "Music Sync",
                        subtitle = "Control Spotify or YT Music mid-workout",
                        granted = status.notificationListener,
                        requiresSettings = true,
                        onAllowClick = {
                            showNotificationDisclosure = true
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { handlePrimaryAction() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (status.allGranted) PermAccent else Color(0xFF1E3A68),
                    contentColor = Color.White
                ),
                border = BorderStroke(
                    1.dp,
                    if (status.allGranted) PermIce.copy(alpha = 0.7f) else PermAccent.copy(alpha = 0.85f)
                ),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                Text(
                    text = if (status.allGranted) "Continue to ASTRA" else "Grant Remaining",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            if (!status.allGranted) {
                TextButton(
                    onClick = { completeFlow() },
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = "Skip for now",
                        style = MaterialTheme.typography.labelLarge,
                        color = PermMuted,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showUsageDisclosure) {
        UsageAccessDisclosureDialog(
            onConfirmContinue = {
                showUsageDisclosure = false
                PermissionHelper.openUsageAccessSettings(context)
            },
            onDismiss = { showUsageDisclosure = false }
        )
    }

    if (showNotificationDisclosure) {
        NotificationAccessDisclosureDialog(
            onConfirmContinue = {
                showNotificationDisclosure = false
                PermissionHelper.openMusicListenerSettings(context)
            },
            onDismiss = { showNotificationDisclosure = false }
        )
    }
}

@Composable
private fun PermissionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = PermBorder.copy(alpha = 0.7f)
    )
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    requiresSettings: Boolean = false,
    onAllowClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !granted, onClick = onAllowClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (granted) PermSuccess.copy(alpha = 0.14f) else PermWell
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (granted) PermSuccess else PermIce,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PermPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = PermMuted,
                maxLines = 2
            )
        }

        if (granted) {
            Surface(
                shape = CircleShape,
                color = PermSuccess.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PermSuccess.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Granted",
                        tint = PermSuccess,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "On",
                        style = MaterialTheme.typography.labelSmall,
                        color = PermSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            Surface(
                shape = CircleShape,
                color = PermAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, PermAccent.copy(alpha = 0.55f)),
                modifier = Modifier.clickable(onClick = onAllowClick)
            ) {
                Text(
                    text = if (requiresSettings) "Settings" else "Allow",
                    style = MaterialTheme.typography.labelMedium,
                    color = PermIce,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
