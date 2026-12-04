package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.WorkoutHistoryCalculator
import com.astra.app.ui.theme.AstraTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private fun fmtWeightVal(kg: Double): String {
    if (kg <= 0.0) return "BW"
    val r = (kg * 10.0).roundToInt() / 10.0
    return if (abs(r - r.roundToInt()) < 0.05) "${r.roundToInt()} kg" else String.format(Locale.US, "%.1f kg", r)
}

/**
 * Renders the completed workout history cards and horizontal all-time exercise PR strip inside a LazyColumn.
 */
fun LazyListScope.workoutHistoryFeedItems(
    sessions: List<WorkoutSessionEntity>,
    allSets: List<WorkoutSetEntity>,
    exercises: List<ExerciseEntity>,
    onDeleteSession: (WorkoutSessionEntity) -> Unit,
    onSelectExerciseRecord: (ExerciseRecordSummary) -> Unit
) {
    val completed = sessions.filter { it.completedAt != null }
    val exerciseSummaries = WorkoutHistoryCalculator.buildAllExerciseSummaries(allSets, completed)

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
                            text = "1RM ${fmtWeightVal(summary.estimated1RmKg)}",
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
                onOpenExerciseRecord = onSelectExerciseRecord
            )
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    session: WorkoutSessionEntity,
    sessionSets: List<WorkoutSetEntity>,
    allSets: List<WorkoutSetEntity>,
    completedSessions: List<WorkoutSessionEntity>,
    catalog: List<ExerciseEntity>,
    onDeleteSession: () -> Unit,
    onOpenExerciseRecord: (ExerciseRecordSummary) -> Unit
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
                    text = "${numberFmt.format(volKg)} kg",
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
 * Modal sheet showing All-Time Personal Records and chronological progression for an exercise.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseRecordsSheet(
    summary: ExerciseRecordSummary,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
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

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecordMetricCard(
                        label = "Heaviest",
                        value = fmtWeightVal(summary.heaviestWeightKg),
                        modifier = Modifier.weight(1f)
                    )
                    RecordMetricCard(
                        label = "Best Set",
                        value = summary.bestSetLabel,
                        modifier = Modifier.weight(1f)
                    )
                    RecordMetricCard(
                        label = "Est. 1RM",
                        value = fmtWeightVal(summary.estimated1RmKg),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SectionHeader(title = "Chronological Log (${summary.sessions.size} sessions)")
            }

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
                                text = "Set ${s.setNumber} · ${fmtWeightVal(s.weightKg)} × ${s.reps}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (epley > 0.0) {
                                    Text(
                                        text = "1RM ${fmtWeightVal(epley)}",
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
