package com.astra.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.ai.AstraAiCitation
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.model.ExerciseFuzzyMatcher
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricStatCard
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricWeeklyBarChart
import com.astra.app.ui.electric.electricKeycap
import com.astra.app.ui.electric.electricWell
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

data class VisualWorkoutExercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int
)

sealed interface AiVisualBlock {
    data class MacroCard(
        val title: String,
        val caloriesCurrent: Int,
        val caloriesTarget: Int,
        val proteinG: Int,
        val proteinTargetG: Int,
        val carbsG: Int,
        val carbsTargetG: Int,
        val fatsG: Int,
        val fatsTargetG: Int
    ) : AiVisualBlock

    data class WorkoutPlanCard(
        val routineName: String,
        val scheduleDays: List<Int>,
        val exercises: List<VisualWorkoutExercise>
    ) : AiVisualBlock {
        fun toCreateRoutineActionJson(): String {
            return JSONObject().apply {
                put("action_type", "create_routine")
                put("name", routineName)
                put("days", JSONArray(scheduleDays))
                put(
                    "exercises",
                    JSONArray().apply {
                        exercises.forEach { ex ->
                            put(
                                JSONObject().apply {
                                    put("name", ex.name)
                                    put("sets", ex.sets)
                                    val repsNum = Regex("(\\d+)").find(ex.reps)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 10
                                    put("reps", repsNum)
                                    put("rest_sec", ex.restSeconds)
                                }
                            )
                        }
                    }
                )
            }.toString()
        }
    }

    data class TrendChartCard(
        val title: String,
        val subtitle: String,
        val metricValue: String,
        val points: List<Pair<String, Float>>
    ) : AiVisualBlock

    data class ExerciseDemoCard(
        val exerciseName: String,
        val cue: String
    ) : AiVisualBlock
}

object AiVisualBlockParser {

    fun parse(rawJson: String): AiVisualBlock? = runCatching {
        val obj = JSONObject(rawJson)
        when (obj.optString("type", "").trim().lowercase()) {
            "macro_card" -> AiVisualBlock.MacroCard(
                title = obj.optString("title", "Macro Overview").ifBlank { "Macro Overview" },
                caloriesCurrent = obj.optInt("calories_current", 0).coerceAtLeast(0),
                caloriesTarget = obj.optInt("calories_target", 2000).coerceAtLeast(1),
                proteinG = obj.optInt("protein_g", 0).coerceAtLeast(0),
                proteinTargetG = obj.optInt("protein_target_g", 140).coerceAtLeast(1),
                carbsG = obj.optInt("carbs_g", 0).coerceAtLeast(0),
                carbsTargetG = obj.optInt("carbs_target_g", 220).coerceAtLeast(1),
                fatsG = obj.optInt("fats_g", obj.optInt("fat_g", 0)).coerceAtLeast(0),
                fatsTargetG = obj.optInt("fats_target_g", obj.optInt("fat_target_g", 65)).coerceAtLeast(1)
            )

            "workout_plan_card" -> {
                val routineName = obj.optString("routine_name", obj.optString("name", "AI Workout Plan")).ifBlank { "AI Workout Plan" }
                val daysArr = obj.optJSONArray("schedule_days") ?: obj.optJSONArray("days") ?: JSONArray()
                val days = (0 until daysArr.length()).mapNotNull { daysArr.optInt(it, -1).takeIf { d -> d in 0..6 } }
                val exArr = obj.optJSONArray("exercises") ?: JSONArray()
                val exercises = (0 until exArr.length()).mapNotNull { idx ->
                    val item = exArr.optJSONObject(idx) ?: return@mapNotNull null
                    val exName = item.optString("name", "").trim()
                    if (exName.isEmpty()) return@mapNotNull null
                    VisualWorkoutExercise(
                        name = exName,
                        sets = item.optInt("sets", 3).coerceIn(1, 10),
                        reps = item.opt("reps")?.toString()?.ifBlank { "8-12" } ?: "8-12",
                        restSeconds = item.optInt("rest_sec", 90).coerceIn(15, 300)
                    )
                }
                if (exercises.isEmpty()) null
                else AiVisualBlock.WorkoutPlanCard(routineName, days, exercises)
            }

            "trend_chart_card" -> {
                val title = obj.optString("title", "7-Day Trend").ifBlank { "7-Day Trend" }
                val subtitle = obj.optString("subtitle", "")
                val metricValue = obj.optString("metric_value", "")
                val ptsArr = obj.optJSONArray("points") ?: JSONArray()
                val points = (0 until ptsArr.length()).mapNotNull { idx ->
                    val pt = ptsArr.optJSONObject(idx) ?: return@mapNotNull null
                    val label = pt.optString("label", "${idx + 1}").take(3)
                    val value = pt.optDouble("value", 0.0).toFloat()
                    label to value
                }
                AiVisualBlock.TrendChartCard(title, subtitle, metricValue, points)
            }

            "exercise_demo_card" -> {
                val name = obj.optString("exercise_name", obj.optString("name", "")).trim()
                if (name.isEmpty()) return null
                val cue = obj.optString("cue", "").trim()
                AiVisualBlock.ExerciseDemoCard(name, cue)
            }

            else -> null
        }
    }.getOrNull()
}

@Composable
fun AiVisualBlocksSection(
    uiBlocksJson: List<String>,
    exercisesCatalog: List<ExerciseEntity>,
    onSaveWorkoutPlan: (String) -> Unit,
    onOpenExerciseDemo: (ExerciseEntity?, String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiBlocksJson.isEmpty()) return
    val blocks = remember(uiBlocksJson) {
        uiBlocksJson.mapNotNull { AiVisualBlockParser.parse(it) }
    }
    if (blocks.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        blocks.forEachIndexed { idx, block ->
            when (block) {
                is AiVisualBlock.MacroCard -> {
                    BentoCard(cornerRadius = 16.dp, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = block.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = AstraTheme.colors.accentPrimary
                            )
                            ElectricMeterBar(
                                label = "Calories",
                                valueText = "${block.caloriesCurrent} / ${block.caloriesTarget} kcal",
                                progress = block.caloriesCurrent.toFloat() / block.caloriesTarget.toFloat(),
                                barColor = AstraTheme.colors.accentPrimary
                            )
                            ElectricMeterBar(
                                label = "Protein",
                                valueText = "${block.proteinG} / ${block.proteinTargetG} g",
                                progress = block.proteinG.toFloat() / block.proteinTargetG.toFloat(),
                                barColor = AstraTheme.colors.protein
                            )
                            ElectricMeterBar(
                                label = "Carbs",
                                valueText = "${block.carbsG} / ${block.carbsTargetG} g",
                                progress = block.carbsG.toFloat() / block.carbsTargetG.toFloat(),
                                barColor = AstraTheme.colors.carbs
                            )
                            ElectricMeterBar(
                                label = "Fats",
                                valueText = "${block.fatsG} / ${block.fatsTargetG} g",
                                progress = block.fatsG.toFloat() / block.fatsTargetG.toFloat(),
                                barColor = AstraTheme.colors.fat
                            )
                        }
                    }
                }

                is AiVisualBlock.WorkoutPlanCard -> {
                    var saved by rememberSaveable(block.routineName, idx) { mutableStateOf(false) }
                    BentoCard(cornerRadius = 16.dp, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = block.routineName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (saved) {
                                    ElectricStatusBadge(label = "✓ Saved", active = true)
                                }
                            }
                            block.exercises.forEach { ex ->
                                val resolved = remember(ex.name, exercisesCatalog) {
                                    ExerciseFuzzyMatcher.resolve(ex.name, exercisesCatalog)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .electricWell(cornerRadius = 10.dp)
                                        .clickable { onOpenExerciseDemo(resolved, ex.name) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ex.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${ex.sets}×${ex.reps} · ${ex.restSeconds}s rest",
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (resolved != null) {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircleOutline,
                                            contentDescription = "Preview exercise form",
                                            tint = AstraTheme.colors.accentPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            if (!saved) {
                                ElectricButton(
                                    text = "Save to My Routines",
                                    icon = Icons.Default.Add,
                                    primaryAccent = true,
                                    onClick = {
                                        onSaveWorkoutPlan(block.toCreateRoutineActionJson())
                                        saved = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                is AiVisualBlock.TrendChartCard -> {
                    val maxVal = max(block.points.maxOfOrNull { it.second } ?: 1f, 1f)
                    if (block.points.size >= 4) {
                        BentoCard(cornerRadius = 16.dp, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = block.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (block.metricValue.isNotBlank()) {
                                        Text(
                                            text = block.metricValue,
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                            color = AstraTheme.colors.accentPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                ElectricWeeklyBarChart(
                                    days = block.points.takeLast(7).map { (lbl, v) -> lbl to (v / maxVal).coerceIn(0f, 1f) },
                                    barMaxHeight = 62.dp,
                                    verticalPadding = 10.dp
                                )
                                if (block.subtitle.isNotBlank()) {
                                    Text(
                                        text = block.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        ElectricStatCard(
                            title = block.title,
                            value = block.metricValue.ifBlank { "--" },
                            deltaText = block.subtitle,
                            sparklinePoints = block.points.map { it.second }
                        )
                    }
                }

                is AiVisualBlock.ExerciseDemoCard -> {
                    val matched = remember(block.exerciseName, exercisesCatalog) {
                        ExerciseFuzzyMatcher.resolve(block.exerciseName, exercisesCatalog)
                    }
                    BentoCard(
                        cornerRadius = 16.dp,
                        contentPadding = 12.dp,
                        onClick = { onOpenExerciseDemo(matched, block.exerciseName) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = AstraTheme.colors.accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = matched?.name ?: block.exerciseName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = block.cue.ifBlank { matched?.formCue ?: "Tap to watch 60fps form demo" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ElectricStatusBadge(label = "Demo", active = true)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCitationsStrip(
    citations: List<AstraAiCitation>,
    modifier: Modifier = Modifier
) {
    if (citations.isEmpty()) return
    val context = LocalContext.current

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Sources",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            citations.forEach { cit ->
                Row(
                    modifier = Modifier
                        .electricKeycap(cornerRadius = 999.dp)
                        .clickable {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cit.url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = AstraTheme.colors.accentSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = cit.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = cit.domain,
                        style = MaterialTheme.typography.labelSmall,
                        color = AstraTheme.colors.accentPrimary,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${cit.domain}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
