package com.astra.app.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

enum class VolumeIllustrationTier {
    GRAND_PIANO,
    GRIZZLY_BEAR,
    PICKUP_TRUCK,
    AFRICAN_ELEPHANT,
    CITY_BUS
}

data class VolumeWeightComparison(
    val articlePhrase: String,
    val tier: VolumeIllustrationTier
)

data class WorkoutCelebrationSummary(
    val sessionId: Long,
    val title: String,
    val notes: String,
    val durationMinutes: Int,
    val totalVolumeKg: Double,
    val totalSets: Int,
    val completedWorkoutsCount: Int,
    val gymName: String?,
    val photoLocalPath: String?,
    val photoUriString: String?,
    val topExerciseLabel: String?,
    val prCount: Int,
    val prHighlights: List<String>,
    val handle: String,
    val completedAtMillis: Long
)

object WorkoutCelebrationFormatter {

    fun volumeComparisonForKg(totalVolumeKg: Double): VolumeWeightComparison {
        val kg = totalVolumeKg.coerceAtLeast(0.0)
        return when {
            kg < 500.0 -> VolumeWeightComparison("a grand piano", VolumeIllustrationTier.GRAND_PIANO)
            kg < 1500.0 -> VolumeWeightComparison("a grizzly bear", VolumeIllustrationTier.GRIZZLY_BEAR)
            kg < 3500.0 -> VolumeWeightComparison("a pickup truck", VolumeIllustrationTier.PICKUP_TRUCK)
            kg <= 6000.0 -> VolumeWeightComparison("an African elephant", VolumeIllustrationTier.AFRICAN_ELEPHANT)
            else -> VolumeWeightComparison("a city bus", VolumeIllustrationTier.CITY_BUS)
        }
    }

    fun ordinal(n: Int): String {
        val safe = n.coerceAtLeast(1)
        val mod100 = safe % 100
        val suffix = if (mod100 in 11..13) {
            "th"
        } else {
            when (safe % 10) {
                1 -> "st"
                2 -> "nd"
                3 -> "rd"
                else -> "th"
            }
        }
        return "$safe$suffix"
    }

    fun formatVolumeKg(
        volumeKg: Double,
        roundWhole: Boolean = false,
        weightUnit: WeightUnit = WeightUnit.KG
    ): String {
        return UnitConverters.formatVolume(volumeKg, weightUnit, roundWhole = roundWhole)
    }

    fun formatDurationLabel(minutes: Int): String {
        val safe = minutes.coerceAtLeast(1)
        val hrs = safe / 60
        val mins = safe % 60
        return when {
            hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
            hrs > 0 -> "${hrs}h"
            else -> "${safe}min"
        }
    }

    fun deriveUserHandle(name: String, email: String?): String {
        val emailPrefix = email?.substringBefore("@")
            ?.trim()
            ?.lowercase(Locale.US)
            ?.replace(Regex("[^a-z0-9._]"), "")
            ?.takeIf { it.isNotBlank() }
        if (emailPrefix != null) return "@$emailPrefix"

        val nameSlug = name.trim()
            .lowercase(Locale.US)
            .replace(Regex("\\s+"), "")
            .replace(Regex("[^a-z0-9._]"), "")
            .takeIf { it.isNotBlank() }
            ?: "astra"
        return "@$nameSlug"
    }

    fun buildShareSummaryText(
        summary: WorkoutCelebrationSummary,
        weightUnit: WeightUnit = WeightUnit.KG
    ): String {
        val cmp = volumeComparisonForKg(summary.totalVolumeKg)
        return buildString {
            appendLine("${summary.title} — ASTRA Workout")
            appendLine(
                "${formatDurationLabel(summary.durationMinutes)} • " +
                    "${formatVolumeKg(summary.totalVolumeKg, weightUnit = weightUnit)} • ${summary.totalSets} sets"
            )
            appendLine("That's like lifting ${cmp.articlePhrase}!")
            if (!summary.gymName.isNullOrBlank()) {
                appendLine("Gym: ${summary.gymName}")
            }
            if (summary.prCount > 0) {
                appendLine("PRs unlocked: ${summary.prCount}")
            }
            append(summary.handle)
        }
    }
}
