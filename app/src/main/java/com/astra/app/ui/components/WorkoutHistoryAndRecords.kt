package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.model.WorkoutHistoryCalculator
import com.astra.app.data.remote.PhotoSyncStatus
import com.astra.app.data.remote.SupabaseManager
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricSpinner
import io.github.jan.supabase.storage.storage
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.delay
import java.io.File
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private fun fmtWeightVal(kg: Double, unit: WeightUnit = WeightUnit.KG): String {
    if (kg <= 0.0) return "BW"
    return UnitConverters.formatWeight(kg, unit)
}

/**
 * Renders the completed workout history cards and horizontal all-time exercise PR strip inside a LazyColumn.
 */
fun LazyListScope.workoutHistoryFeedItems(
    sessions: List<WorkoutSessionEntity>,
    allSets: List<WorkoutSetEntity>,
    exercises: List<ExerciseEntity>,
    onDeleteSession: (WorkoutSessionEntity) -> Unit,
    onSelectExerciseRecord: (ExerciseRecordSummary) -> Unit,
    onRetryPhotoUpload: ((Long) -> Unit)? = null,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val completed = sessions.filter { it.completedAt != null }
    val exerciseSummaries = WorkoutHistoryCalculator.buildAllExerciseSummaries(allSets, completed)

    if (completed.isNotEmpty()) {
        val todayEpoch = LocalDate.now().toEpochDay()
        val weekStart = todayEpoch - 6
        val weekSessionIds = completed.filter { it.dateEpochDay in weekStart..todayEpoch }.map { it.id }.toSet()
        val weekVolumeKg = allSets.filter { it.sessionId in weekSessionIds }.sumOf { it.weightKg * it.reps }.roundToInt()
        val weekWorkouts = weekSessionIds.size
        val totalPrs = allSets.count { it.isPersonalRecord }
        val fmt = NumberFormat.getIntegerInstance(Locale.US)
        item(key = "weekly_training_volume_hero") {
            BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Weekly Training Volume",
                            style = MaterialTheme.typography.labelMedium,
                            color = AstraTheme.colors.contrastHeroMuted
                        )
                        Text(
                            text = UnitConverters.formatVolume(weekVolumeKg.toDouble(), weightUnit, roundWhole = true),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstraTheme.colors.contrastHeroContent
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "$weekWorkouts workout${if (weekWorkouts == 1) "" else "s"} · 7d",
                            style = MaterialTheme.typography.labelMedium,
                            color = AstraTheme.colors.electricIceBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (totalPrs > 0) {
                            Text(
                                text = "🏆 $totalPrs all-time PR${if (totalPrs == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AstraTheme.colors.prAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (exerciseSummaries.isNotEmpty()) {
        item(key = "pr_records_header") {
            SectionHeader(title = "Exercise Records (${exerciseSummaries.size})")
        }
        item(key = "pr_records_strip") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(exerciseSummaries.take(15), key = { it.exerciseKey }) { summary ->
                    BentoCard(
                        onClick = { onSelectExerciseRecord(summary) },
                        cornerRadius = 16.dp,
                        contentPadding = 12.dp,
                        modifier = Modifier.width(172.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = summary.muscleGroup.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            if (summary.totalPrs > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = "Personal Records",
                                        tint = AstraTheme.colors.prAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = "${summary.totalPrs}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraTheme.colors.prAccent
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = summary.exerciseName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Best: ${summary.bestSetLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = "1RM ${fmtWeightVal(summary.estimated1RmKg, weightUnit)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AstraTheme.colors.textTertiary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    item(key = "history_feed_header") {
        Spacer(Modifier.height(4.dp))
        SectionHeader(title = "Workout History (${completed.size})")
    }

    if (completed.isEmpty()) {
        item(key = "history_empty_card") {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                contentPadding = 18.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("No completed workouts yet", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Start a routine from the Routines tab and check off sets to track volume and live Personal Records.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        items(completed.take(30), key = { "history_session_${it.id}" }) { session ->
            WorkoutHistoryCard(
                session = session,
                sessionSets = allSets.filter { it.sessionId == session.id },
                allSets = allSets,
                completedSessions = completed,
                catalog = exercises,
                onDeleteSession = { onDeleteSession(session) },
                onOpenExerciseRecord = onSelectExerciseRecord,
                onRetryPhotoUpload = onRetryPhotoUpload,
                weightUnit = weightUnit
            )
        }
    }
}

@Composable
fun WorkoutHistoryCard(
    session: WorkoutSessionEntity,
    sessionSets: List<WorkoutSetEntity>,
    allSets: List<WorkoutSetEntity>,
    completedSessions: List<WorkoutSessionEntity>,
    catalog: List<ExerciseEntity>,
    onDeleteSession: (() -> Unit)?,
    onOpenExerciseRecord: (ExerciseRecordSummary) -> Unit,
    onRetryPhotoUpload: ((Long) -> Unit)? = null,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val expandedMap = remember { mutableStateMapOf<Long, Boolean>() }
    val isExpanded = expandedMap[session.id] == true
    val numberFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val prCount = sessionSets.count { it.isPersonalRecord }
    val volKg = sessionSets.sumOf { it.weightKg * it.reps }.roundToInt()
    val durationMin = max(
        1L,
        ((session.completedAt ?: session.startedAt) - session.startedAt) / 60_000L
    )
    val dateLabel = remember(session.dateEpochDay) {
        LocalDate.ofEpochDay(session.dateEpochDay)
            .format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.US))
    }

    val groupedExercises = remember(sessionSets) {
        sessionSets.groupBy {
            if (it.exerciseId > 0L) "id:${it.exerciseId}" else "name:${it.exerciseName.lowercase(Locale.US)}"
        }.values.toList()
    }
    val visibleExercises = if (isExpanded) groupedExercises else groupedExercises.take(3)
    val hiddenCount = (groupedExercises.size - visibleExercises.size).coerceAtLeast(0)

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onDeleteSession != null) {
                IconButton(
                    onClick = onDeleteSession,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete session",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Time",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${durationMin}m",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Column {
                Text(
                    text = "Volume",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = UnitConverters.formatVolume(volKg.toDouble(), weightUnit, roundWhole = true),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Records",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (prCount > 0) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Records",
                            tint = AstraTheme.colors.prAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        text = "$prCount",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (prCount > 0) AstraTheme.colors.prAccent else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        val isGuestSession = UserSessionManager.sanitizeUserId(session.ownerUserId) == UserSessionManager.GUEST_USER_ID
        val localPhotoFile = remember(session.photoLocalPath) {
            session.photoLocalPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
        }
        val remotePhotoModel = remember(session.photoRemoteUrl) {
            val raw = session.photoRemoteUrl?.takeIf { it.isNotBlank() } ?: return@remember null
            if (raw.startsWith("http", ignoreCase = true)) {
                raw
            } else {
                runCatching {
                    SupabaseManager.clientOrNull()
                        ?.storage
                        ?.from(SupabaseManager.WORKOUT_PHOTOS_BUCKET)
                        ?.publicUrl(raw)
                }.getOrNull()
            }
        }
        val hasWorkoutPhoto = !isGuestSession && (localPhotoFile != null || remotePhotoModel != null)
        if (hasWorkoutPhoto) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AstraTheme.colors.recessedTrack)
            ) {
                if (localPhotoFile == null) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(152.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ElectricSpinner(spinnerSize = 24.dp, label = "Loading workout photo")
                    }
                }
                AsyncImage(
                    model = localPhotoFile ?: remotePhotoModel,
                    contentDescription = "Workout photo for ${session.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(152.dp)
                )

                val isFailed = session.photoSyncStatus == PhotoSyncStatus.FAILED
                if (isFailed && onRetryPhotoUpload != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.92f),
                        contentColor = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clickable { onRetryPhotoUpload(session.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Retry",
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        if (groupedExercises.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = AstraTheme.colors.divider.copy(alpha = 0.7f))
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleExercises.forEach { exSets ->
                    val rep = exSets.first()
                    val matchedCatalog = catalog.firstOrNull {
                        (rep.exerciseId > 0L && it.id == rep.exerciseId) ||
                            it.name.equals(rep.exerciseName, ignoreCase = true)
                    }
                    val exPrCount = exSets.count { it.isPersonalRecord }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .clickable {
                                WorkoutHistoryCalculator.buildExerciseRecords(
                                    exerciseId = rep.exerciseId,
                                    exerciseName = rep.exerciseName,
                                    allSets = allSets,
                                    sessions = completedSessions
                                )?.let(onOpenExerciseRecord)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExerciseThumbnail(exercise = matchedCatalog, sizeDp = 40)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${exSets.size} sets · ${rep.exerciseName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = rep.muscleGroup.label +
                                    (matchedCatalog?.equipment?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        if (exPrCount > 0) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "PR",
                                tint = AstraTheme.colors.prAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Open records",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (hiddenCount > 0 || isExpanded && groupedExercises.size > 3) {
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = { expandedMap[session.id] = !isExpanded },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = if (isExpanded) "Show less" else "See $hiddenCount more exercises",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * Modal sheet showing All-Time Personal Records, 1RM / Volume Trend chart, chronological
 * session history, and optional exercise form cues & demo download.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseRecordsSheet(
    summary: ExerciseRecordSummary,
    onDismiss: () -> Unit,
    exercise: ExerciseEntity? = null,
    onDownloadOffline: (() -> Unit)? = null,
    onAddToWorkout: (() -> Unit)? = null,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var trendMode by rememberSaveable { mutableStateOf("Est. 1RM") }
    var sheetSection by rememberSaveable(summary.exerciseKey, exercise?.id) { mutableStateOf("History") }
    val showFormTab = exercise != null

    ElectricBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = summary.exerciseName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillChip(text = summary.muscleGroup.label)
                        PillChip(text = "${summary.totalSets} sets logged")
                        if (summary.totalPrs > 0) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = AstraTheme.colors.prAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, AstraTheme.colors.prAccent.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = AstraTheme.colors.prAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${summary.totalPrs} PRs",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraTheme.colors.prAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showFormTab) {
                item {
                    ElectricSegmentedControl(
                        options = listOf("History", "Form & Demo"),
                        selectedOption = sheetSection,
                        optionLabel = { it },
                        onSelect = { sheetSection = it }
                    )
                }
            }

            if (sheetSection == "Form & Demo" && exercise != null) {
                item {
                    ExerciseFormAndDemoCard(
                        exercise = exercise,
                        onDownloadOffline = onDownloadOffline
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RecordMetricCard(
                            label = "Heaviest",
                            value = if (summary.totalSets > 0) fmtWeightVal(summary.heaviestWeightKg, weightUnit) else "—",
                            modifier = Modifier.weight(1f)
                        )
                        RecordMetricCard(
                            label = "Best Set",
                            value = summary.bestSetLabel,
                            modifier = Modifier.weight(1f)
                        )
                        RecordMetricCard(
                            label = "Est. 1RM",
                            value = if (summary.totalSets > 0) fmtWeightVal(summary.estimated1RmKg, weightUnit) else "—",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 1RM / Volume Trend Card
                item {
                    ExerciseTrendChartCard(
                        summary = summary,
                        trendMode = trendMode,
                        onSelectTrendMode = { trendMode = it },
                        weightUnit = weightUnit
                    )
                }

                item {
                    SectionHeader(title = "Chronological Log (${summary.sessions.size} sessions)")
                }

                if (summary.sessions.isEmpty()) {
                    item {
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            contentPadding = 16.dp
                        ) {
                            Text(
                                text = "No completed history yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Finish a workout with ${summary.exerciseName} to track set logs, PR trophies, and 1RM / Volume progression.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(summary.sessions, key = { "rec_sess_${it.sessionId}" }) { sess ->
                        val dateText = LocalDate.ofEpochDay(sess.dateEpochDay)
                            .format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.US))
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            contentPadding = 14.dp
                        ) {
                            Text(
                                text = sess.sessionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            sess.sets.forEachIndexed { idx, s ->
                                if (idx > 0) Spacer(Modifier.height(4.dp))
                                val epley = if (s.weightKg > 0.0) {
                                    HealthCalculations.estimateOneRepMax(s.weightKg, s.reps)
                                } else {
                                    0.0
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Set ${s.setNumber} · ${fmtWeightVal(s.weightKg, weightUnit)} × ${s.reps}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (epley > 0.0) {
                                            Text(
                                                text = "1RM ${fmtWeightVal(epley, weightUnit)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (s.isPersonalRecord) {
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = AstraTheme.colors.prAccent.copy(alpha = 0.16f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.EmojiEvents,
                                                        contentDescription = "PR",
                                                        tint = AstraTheme.colors.prAccent,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    if (s.prDetail.isNotBlank()) {
                                                        Spacer(Modifier.width(3.dp))
                                                        Text(
                                                            text = s.prDetail,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = AstraTheme.colors.prAccent
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (onAddToWorkout != null) {
                item {
                    Button(
                        onClick = onAddToWorkout,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add to Workout")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseTrendChartCard(
    summary: ExerciseRecordSummary,
    trendMode: String,
    onSelectTrendMode: (String) -> Unit,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val chronological = remember(summary.sessions) { summary.sessions.reversed() }
    val points = remember(chronological, trendMode) {
        chronological.map { sess ->
            val value = if (trendMode == "Est. 1RM") {
                sess.sets.maxOfOrNull { s ->
                    if (s.weightKg <= 0.0) s.reps.toDouble()
                    else HealthCalculations.estimateOneRepMax(s.weightKg, s.reps)
                } ?: 0.0
            } else {
                sess.sets.sumOf { s -> s.weightKg * s.reps }
            }
            val dateLabel = LocalDate.ofEpochDay(sess.dateEpochDay)
                .format(DateTimeFormatter.ofPattern("d MMM", Locale.US))
            dateLabel to value
        }
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val prColor = AstraTheme.colors.prAccent
    val gridColor = AstraTheme.colors.divider.copy(alpha = 0.55f)

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        contentPadding = 14.dp
    ) {
        Text(
            text = "1RM / Volume Trend",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        ElectricSegmentedControl(
            options = listOf("Est. 1RM", "Volume"),
            selectedOption = trendMode,
            optionLabel = { it },
            onSelect = onSelectTrendMode
        )
        Spacer(Modifier.height(10.dp))

        if (points.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Complete at least 1 session to plot $trendMode progression.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val minV = points.minOf { it.second }
            val maxV = points.maxOf { it.second }
            val span = (maxV - minV).coerceAtLeast(1.0)
            val latest = points.last()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Latest (${latest.first})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = UnitConverters.formatWeight(latest.second, weightUnit, decimals = 0),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = lineColor
                )
            }
            Spacer(Modifier.height(6.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val w = size.width
                val h = size.height
                val padX = 12.dp.toPx()
                val padY = 12.dp.toPx()
                val plotW = (w - padX * 2f).coerceAtLeast(1f)
                val plotH = (h - padY * 2f).coerceAtLeast(1f)

                drawLine(gridColor, Offset(padX, padY), Offset(w - padX, padY), strokeWidth = 1f)
                drawLine(gridColor, Offset(padX, h - padY), Offset(w - padX, h - padY), strokeWidth = 1f)

                val coords = points.mapIndexed { idx, (_, valKg) ->
                    val x = if (points.size == 1) padX + plotW / 2f
                    else padX + (plotW * (idx.toFloat() / (points.size - 1).toFloat()))
                    val norm = ((valKg - minV) / span).toFloat().coerceIn(0f, 1f)
                    val y = padY + plotH * (1f - norm)
                    Offset(x, y)
                }

                if (coords.size > 1) {
                    val path = Path().apply {
                        coords.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                coords.forEachIndexed { idx, pt ->
                    val hasPr = chronological[idx].sets.any { it.isPersonalRecord }
                    drawCircle(
                        color = if (hasPr) prColor else lineColor,
                        radius = if (hasPr) 5.dp.toPx() else 4.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseFormAndDemoCard(
    exercise: ExerciseEntity,
    onDownloadOffline: (() -> Unit)?
) {
    val localPrimary = exercise.localGifPath.takeIf { it.isNotBlank() && File(it).exists() }
    val hasMedia = localPrimary != null || exercise.gifUrl.isNotBlank() || exercise.videoUrl.isNotBlank()

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        contentPadding = 14.dp
    ) {
        Text(
            text = "${exercise.muscleGroup.label} · ${exercise.equipment}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        if (hasMedia) {
            ExerciseDemoPlayer(
                exercise = exercise,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
            Spacer(Modifier.height(10.dp))
        }
        if (exercise.gifUrl.isNotBlank() && onDownloadOffline != null) {
            OutlinedButton(
                onClick = onDownloadOffline,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (localPrimary != null) "Cached for Offline Gym Use ✓" else "Download Demo Offline")
            }
            Spacer(Modifier.height(8.dp))
        }
        val instr = exercise.instructions.ifBlank { exercise.formCue }
        Text(instr, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RecordMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    BentoCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        cornerRadius = 14.dp,
        contentPadding = 12.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AstraTheme.colors.prAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
