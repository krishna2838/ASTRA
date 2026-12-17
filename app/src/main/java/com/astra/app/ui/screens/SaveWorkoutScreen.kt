package com.astra.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.model.WorkoutCelebrationFormatter
import com.astra.app.data.remote.AuthState
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCalendarGrid
import com.astra.app.ui.electric.AstraActionTag
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricWheelTimePicker
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import org.json.JSONArray
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val KEY_SAVED_GYMS_JSON = "saved_gyms_json"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SaveWorkoutScreen(
    session: WorkoutSessionEntity,
    sessionSets: List<WorkoutSetEntity>,
    authState: AuthState,
    activeUserId: String,
    authBusy: Boolean = false,
    authError: String? = null,
    onSignInWithGoogle: () -> Unit = {},
    weightUnit: WeightUnit = WeightUnit.KG,
    initialNotes: String = session.notes,
    onBackToWorkout: () -> Unit,
    onSaveWorkout: (
        title: String,
        notes: String,
        completedAtMillis: Long,
        dateEpochDay: Long,
        gymName: String?,
        photoUri: Uri?
    ) -> Unit,
    onDiscardWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initialDateTime = remember(session.startedAt) { LocalDateTime.now() }
    var title by rememberSaveable(session.startedAt) { mutableStateOf(session.title) }
    var notes by rememberSaveable(session.startedAt) { mutableStateOf(initialNotes) }
    var selectedGym by rememberSaveable(session.startedAt) { mutableStateOf(session.gymName) }
    var selectedDate by rememberSaveable(session.startedAt) { mutableStateOf(initialDateTime.toLocalDate()) }
    var selectedHour by rememberSaveable(session.startedAt) { mutableIntStateOf(initialDateTime.hour) }
    var selectedMinute by rememberSaveable(session.startedAt) { mutableIntStateOf(initialDateTime.minute) }
    var selectedPhotoUriString by rememberSaveable(session.startedAt) { mutableStateOf<String?>(null) }

    var showPhotoSourceSheet by remember { mutableStateOf(false) }
    var showDateSheet by remember { mutableStateOf(false) }
    var showGymSheet by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var isSavingWorkout by remember(session.startedAt) { mutableStateOf(false) }
    var pendingCameraUriString by rememberSaveable(session.startedAt) { mutableStateOf<String?>(null) }

    val selectedPhotoUri = remember(selectedPhotoUriString) {
        selectedPhotoUriString?.let { runCatching { Uri.parse(it) }.getOrNull() }
    }

    val savedGyms = remember(activeUserId, showGymSheet) {
        loadSavedGyms(context, activeUserId)
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUriString = uri.toString()
        }
    }

    var cameraErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uriStr = pendingCameraUriString
        if (success && !uriStr.isNullOrBlank()) {
            selectedPhotoUriString = uriStr
            cameraErrorMessage = null
        } else {
            pendingCameraUriString = null
        }
    }

    fun launchCameraSafely() {
        runCatching {
            val captureUri = createCameraCaptureUri(context)
            pendingCameraUriString = captureUri.toString()
            cameraErrorMessage = null
            cameraLauncher.launch(captureUri)
        }.onFailure { err ->
            pendingCameraUriString = null
            cameraErrorMessage = err.message ?: "No compatible camera app available on this device."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCameraSafely()
        } else {
            cameraErrorMessage = "Camera permission is required to capture a workout photo."
        }
    }

    val completedDateTime = LocalDateTime.of(selectedDate, LocalTime.of(selectedHour, selectedMinute))
    val completedMillis = completedDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val durationMinutes = ((completedMillis - session.startedAt) / 60_000L)
        .toInt()
        .coerceAtLeast(1)
    val totalVolumeKg = remember(sessionSets) {
        sessionSets.sumOf { it.weightKg * it.reps }
    }
    val totalSetsCount = sessionSets.size

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a", Locale.US)
    }
    val isSignedIn = authState is AuthState.Authenticated
    val accent = AstraTheme.colors.accentPrimary

    LaunchedEffect(isSignedIn) {
        if (!isSignedIn) {
            selectedPhotoUriString = null
            pendingCameraUriString = null
            showPhotoSourceSheet = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar: Back arrow | Centered "Save Workout" | Primary Pill "Save"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ElectricIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to workout",
                onClick = onBackToWorkout,
                sizeDp = 38.dp
            )
            Text(
                text = "Save Workout",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(
                enabled = !isSavingWorkout,
                onClick = {
                    if (isSavingWorkout) return@Button
                    isSavingWorkout = true
                    val resolvedTitle = title.trim().ifEmpty { session.title.ifBlank { "Workout Session" } }
                    val resolvedMillis = completedMillis.coerceAtLeast(session.startedAt + 60_000L)
                    onSaveWorkout(
                        resolvedTitle,
                        notes,
                        resolvedMillis,
                        selectedDate.toEpochDay(),
                        selectedGym,
                        if (isSignedIn) selectedPhotoUri else null
                    )
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = if (isSavingWorkout) "Saving..." else "Save",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Editable Title & Notes
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (title.isEmpty()) {
                                Text(
                                    text = "Workout title",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                            BasicTextField(
                                value = title,
                                onValueChange = { title = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleLarge.merge(
                                    TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                ),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (title.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(AstraTheme.colors.recessedTrack)
                                    .clickable { title = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear title",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        if (notes.isEmpty()) {
                            Text(
                                text = "How did your workout go?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                        BasicTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            minLines = 3,
                            maxLines = 6,
                            textStyle = MaterialTheme.typography.bodyMedium.merge(
                                TextStyle(color = MaterialTheme.colorScheme.onSurface)
                            ),
                            cursorBrush = SolidColor(accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 3-Column Summary Strip (Duration | Volume | Sets)
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SaveSummaryMetricColumn(
                        label = "Duration",
                        value = WorkoutCelebrationFormatter.formatDurationLabel(durationMinutes),
                        valueColor = accent,
                        modifier = Modifier.weight(1f)
                    )
                    SaveSummaryMetricColumn(
                        label = "Volume",
                        value = WorkoutCelebrationFormatter.formatVolumeKg(totalVolumeKg, weightUnit = weightUnit),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    SaveSummaryMetricColumn(
                        label = "Sets",
                        value = totalSetsCount.toString(),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Workout Photo Section: Gated for Guest, Interactive Dropzone / Preview when Signed In
            if (!isSignedIn) {
                BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Workout Photos",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sign in with Google to attach & back up workout photos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onSignInWithGoogle,
                                enabled = !authBusy,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                if (authBusy) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Sign in",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (!authError.isNullOrBlank()) {
                            Text(
                                text = authError,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            } else if (selectedPhotoUri == null) {
                val borderDashColor = AstraTheme.colors.cardBorder.copy(alpha = 0.9f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { showPhotoSourceSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = borderDashColor,
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                            )
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Add a photo",
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "Add a photo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!cameraErrorMessage.isNullOrBlank()) {
                            Text(
                                text = cameraErrorMessage.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Selected workout photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .clickable { selectedPhotoUriString = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove photo",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Structured Detail Rows (Date, Gym, Account)
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 0.dp) {
                DetailNavRow(
                    icon = Icons.Default.CalendarToday,
                    label = "Date",
                    value = completedDateTime.format(dateFormatter),
                    onClick = { showDateSheet = true }
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                DetailNavRow(
                    icon = Icons.Default.FitnessCenter,
                    label = "Gym",
                    value = selectedGym?.takeIf { it.isNotBlank() } ?: "Select",
                    onClick = { showGymSheet = true }
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                DetailNavRow(
                    icon = if (isSignedIn) Icons.Default.CloudDone else Icons.Default.Smartphone,
                    label = "Account",
                    value = when (authState) {
                        is AuthState.Authenticated -> authState.email.ifBlank { authState.name }
                        else -> "Sign in with Google"
                    },
                    showChevron = !isSignedIn,
                    onClick = if (isSignedIn) null else onSignInWithGoogle
                )
            }

            // Discard Workout centered action
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                TextButton(onClick = { showDiscardConfirm = true }) {
                    Text(
                        text = "Discard Workout",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Photo chooser sheet (Camera / Gallery)
    if (showPhotoSourceSheet) {
        ElectricBottomSheet(onDismissRequest = { showPhotoSourceSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Workout Photo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                ElectricButton(
                    text = "Take Photo",
                    icon = Icons.Default.CameraAlt,
                    primaryAccent = true,
                    onClick = {
                        showPhotoSourceSheet = false
                        val hasCameraPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCameraPerm) {
                            launchCameraSafely()
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricButton(
                    text = "Choose from Gallery",
                    icon = Icons.Default.PhotoLibrary,
                    onClick = {
                        showPhotoSourceSheet = false
                        galleryPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Date & Time sheet
    if (showDateSheet) {
        var visibleMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }
        ElectricBottomSheet(onDismissRequest = { showDateSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Workout Date & Time",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        val now = LocalDateTime.now()
                        selectedDate = now.toLocalDate()
                        visibleMonth = YearMonth.from(now)
                        selectedHour = now.hour
                        selectedMinute = now.minute
                    }) {
                        Text("Now")
                    }
                }
                ElectricCalendarGrid(
                    month = visibleMonth,
                    selectedDate = selectedDate,
                    highlightedDays = setOf(LocalDate.now()),
                    onSelectDate = { selectedDate = it }
                )
                ElectricWheelTimePicker(
                    hour = selectedHour,
                    minute = selectedMinute,
                    onTimeChanged = { h, m ->
                        selectedHour = h
                        selectedMinute = m
                    }
                )
                ElectricButton(
                    text = "Done",
                    primaryAccent = true,
                    onClick = { showDateSheet = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Gym Picker Sheet
    if (showGymSheet) {
        var gymDraft by remember(selectedGym) { mutableStateOf(selectedGym.orEmpty()) }
        ElectricBottomSheet(onDismissRequest = { showGymSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Select Gym",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                ElectricTextField(
                    value = gymDraft,
                    onValueChange = { gymDraft = it },
                    placeholder = { Text("Enter gym name (e.g. Gold's Gym)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (savedGyms.isNotEmpty()) {
                    Text(
                        text = "Saved Gyms",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        savedGyms.forEach { gym ->
                            AstraActionTag(
                                label = gym,
                                isActive = gymDraft.equals(gym, ignoreCase = true),
                                onClick = {
                                    gymDraft = gym
                                    selectedGym = gym
                                    showGymSheet = false
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!selectedGym.isNullOrBlank()) {
                        ElectricButton(
                            text = "Clear",
                            onClick = {
                                selectedGym = null
                                showGymSheet = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ElectricButton(
                        text = "Save Gym",
                        primaryAccent = true,
                        onClick = {
                            val trimmed = gymDraft.trim().takeIf { it.isNotEmpty() }
                            if (trimmed != null) {
                                persistSavedGym(context, activeUserId, trimmed)
                            }
                            selectedGym = trimmed
                            showGymSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDiscardConfirm) {
        ElectricDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("Discard Workout?") },
            text = {
                Text("This permanently deletes this active workout session and any logged sets.")
            },
            confirmButton = {
                ElectricButton(
                    text = "Discard",
                    primaryAccent = true,
                    onClick = {
                        showDiscardConfirm = false
                        onDiscardWorkout()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SaveSummaryMetricColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.tabular(),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailNavRow(
    icon: ImageVector,
    label: String,
    value: String,
    showChevron: Boolean = true,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun createCameraCaptureUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
    val photoFile = File.createTempFile("workout_", ".jpg", dir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}

private fun loadSavedGyms(context: Context, userId: String): List<String> {
    val raw = UserSessionManager.scopedPrefs(context, "astra_prefs", userId)
        .getString(KEY_SAVED_GYMS_JSON, "[]") ?: "[]"
    return runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i, "").trim()
                if (item.isNotBlank()) add(item)
            }
        }
    }.getOrDefault(emptyList())
}

private fun persistSavedGym(context: Context, userId: String, gym: String) {
    val existing = loadSavedGyms(context, userId)
        .filterNot { it.equals(gym, ignoreCase = true) }
    val updated = (listOf(gym) + existing).take(10)
    val arr = JSONArray().apply { updated.forEach { put(it) } }
    UserSessionManager.scopedPrefs(context, "astra_prefs", userId)
        .edit()
        .putString(KEY_SAVED_GYMS_JSON, arr.toString())
        .apply()
}
