package com.astra.app.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

enum class WeightUnit(val label: String) {
    KG("kg"),
    LBS("lbs")
}

enum class HeightUnit(val label: String) {
    CM("cm"),
    FT("ft")
}

enum class StarterWorkoutSplit(val title: String, val subtitle: String) {
    PPL("Push / Pull / Legs", "3 routines · Chest/Shoulders, Back/Biceps, Legs"),
    UPPER_LOWER("Upper / Lower", "2 routines · Balanced 4-day split"),
    FULL_BODY("Full Body", "2 routines · 3x/week compound focus"),
    EMPTY("Start Empty", "Create custom routines later")
}

object UnitConverters {
    private const val KG_TO_LBS = 2.20462262

    fun kgToLbs(kg: Double): Double = kg * KG_TO_LBS

    fun lbsToKg(lbs: Double): Double = lbs / KG_TO_LBS

    fun displayWeight(kg: Double, unit: WeightUnit): Double =
        when (unit) {
            WeightUnit.KG -> kg
            WeightUnit.LBS -> kgToLbs(kg)
        }

    fun toStorageKg(displayValue: Double, unit: WeightUnit): Double =
        when (unit) {
            WeightUnit.KG -> displayValue
            WeightUnit.LBS -> lbsToKg(displayValue)
        }

    fun cmToFeetInches(cm: Double): Pair<Int, Int> {
        val totalInches = (cm / 2.54).roundToInt().coerceAtLeast(36)
        return (totalInches / 12) to (totalInches % 12)
    }

    fun feetInchesToCm(feet: Int, inches: Int): Double =
        ((feet.coerceIn(3, 8) * 12) + inches.coerceIn(0, 11)) * 2.54

    fun formatWeight(kg: Double, unit: WeightUnit, decimals: Int = 1): String {
        val value = displayWeight(kg, unit)
        val fmt = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = decimals
        }
        return "${fmt.format(value)} ${unit.label}"
    }

    fun formatWeightNumber(kg: Double, unit: WeightUnit, decimals: Int = 1): String {
        val value = displayWeight(kg, unit)
        val fmt = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = decimals
            isGroupingUsed = false
        }
        return fmt.format(value)
    }

    fun formatVolume(volumeKg: Double, unit: WeightUnit, roundWhole: Boolean = false): String {
        val converted = displayWeight(volumeKg.coerceAtLeast(0.0), unit)
        val fmt = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = if (roundWhole) 0 else 1
        }
        val normalized = if (roundWhole) converted.roundToInt().toDouble() else converted
        return "${fmt.format(normalized)} ${unit.label}"
    }

    fun formatHeight(cm: Double, unit: HeightUnit): String {
        return when (unit) {
            HeightUnit.CM -> "${cm.roundToInt()} cm"
            HeightUnit.FT -> {
                val (ft, inch) = cmToFeetInches(cm)
                "${ft}'${inch}\""
            }
        }
    }
}
