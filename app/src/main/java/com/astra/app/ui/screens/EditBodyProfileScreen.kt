package com.astra.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun EditBodyProfileScreen(
    existingProfile: UserProfileEntity? = null,
    weightUnit: WeightUnit = WeightUnit.KG,
    heightUnit: HeightUnit = HeightUnit.CM,
    onWeightUnitChange: (WeightUnit) -> Unit = {},
    onHeightUnitChange: (HeightUnit) -> Unit = {},
    onSave: (
        name: String,
        age: Int,
        gender: Gender,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        bodyFatPercent: Double?,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var activeWeightUnit by remember(weightUnit) { mutableStateOf(weightUnit) }
    var activeHeightUnit by remember(heightUnit) { mutableStateOf(heightUnit) }

    var name by remember(existingProfile) { mutableStateOf(existingProfile?.name ?: "") }
    var ageText by remember(existingProfile) { mutableStateOf((existingProfile?.age ?: 24).toString()) }

    val initialCm = existingProfile?.heightCm ?: 172.0
    val (initFt, initIn) = remember(initialCm) { UnitConverters.cmToFeetInches(initialCm) }
    var heightText by remember(existingProfile) { mutableStateOf(initialCm.roundToInt().toString()) }
    var heightFtText by remember(existingProfile) { mutableStateOf(initFt.toString()) }
    var heightInText by remember(existingProfile) { mutableStateOf(initIn.toString()) }

    var weightText by remember(existingProfile, weightUnit) {
        mutableStateOf(UnitConverters.formatWeightNumber(existingProfile?.currentWeightKg ?: 72.0, weightUnit))
    }
    var targetWeightText by remember(existingProfile, weightUnit) {
        mutableStateOf(UnitConverters.formatWeightNumber(existingProfile?.targetWeightKg ?: 68.0, weightUnit))
    }
    var bodyFatText by remember(existingProfile) {
        mutableStateOf(existingProfile?.bodyFatPercent?.let {
            if (it % 1.0 == 0.0) it.toInt().toString() else String.format(Locale.US, "%.1f", it)
        } ?: "")
    }
    var gender by remember(existingProfile) { mutableStateOf(existingProfile?.gender ?: Gender.MALE) }
    var activityLevel by remember(existingProfile) { mutableStateOf(existingProfile?.activityLevel ?: ActivityLevel.MODERATE) }
    var goal by remember(existingProfile) { mutableStateOf(existingProfile?.goal ?: FitnessGoal.MAINTAIN) }

    val parsedAge = ageText.toIntOrNull()?.coerceIn(13, 100) ?: 24
    val parsedHeightCm = if (activeHeightUnit == HeightUnit.FT) {
        val ft = heightFtText.toIntOrNull() ?: initFt
        val inch = heightInText.toIntOrNull() ?: initIn
        UnitConverters.feetInchesToCm(ft, inch).coerceIn(100.0, 250.0)
    } else {
        heightText.toDoubleOrNull()?.coerceIn(100.0, 250.0) ?: 172.0
    }
    val parsedWeightKg = (weightText.toDoubleOrNull()?.let { UnitConverters.toStorageKg(it, activeWeightUnit) } ?: 72.0)
        .coerceIn(25.0, 300.0)
    val parsedTargetWeightKg = (targetWeightText.toDoubleOrNull()?.let { UnitConverters.toStorageKg(it, activeWeightUnit) } ?: parsedWeightKg)
        .coerceIn(25.0, 300.0)
    val parsedBodyFat = bodyFatText.toDoubleOrNull()?.coerceIn(3.0, 60.0)

    val preview = remember(parsedWeightKg, parsedHeightCm, parsedAge, gender, activityLevel, goal) {
        HealthCalculations.computePersonalizedTargets(
            weightKg = parsedWeightKg,
            heightCm = parsedHeightCm,
            age = parsedAge,
            gender = gender,
            activityLevel = activityLevel,
            goal = goal
        )
    }

    fun switchWeightUnit(next: WeightUnit) {
        if (next == activeWeightUnit) return
        val curKg = weightText.toDoubleOrNull()?.let { UnitConverters.toStorageKg(it, activeWeightUnit) } ?: parsedWeightKg
        val tgtKg = targetWeightText.toDoubleOrNull()?.let { UnitConverters.toStorageKg(it, activeWeightUnit) } ?: parsedTargetWeightKg
        activeWeightUnit = next
        weightText = UnitConverters.formatWeightNumber(curKg, next)
        targetWeightText = UnitConverters.formatWeightNumber(tgtKg, next)
        onWeightUnitChange(next)
    }

    fun switchHeightUnit(next: HeightUnit) {
        if (next == activeHeightUnit) return
        val curCm = parsedHeightCm
        activeHeightUnit = next
        if (next == HeightUnit.FT) {
            val (ft, inch) = UnitConverters.cmToFeetInches(curCm)
            heightFtText = ft.toString()
            heightInText = inch.toString()
        } else {
            heightText = curCm.roundToInt().toString()
        }
        onHeightUnitChange(next)
    }

    fun submitSave() {
        onSave(
            name,
            parsedAge,
            gender,
            parsedHeightCm,
            parsedWeightKg,
            parsedTargetWeightKg,
            parsedBodyFat,
            activityLevel,
            goal
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Pinned Minimal Top Bar with always-accessible Save pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (onBack != null) {
                    ElectricIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                }
                Text(
                    text = "Body Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = ::submitSave,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Identity
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Name",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            BasicTextField(
                                value = name,
                                onValueChange = { name = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    if (name.isEmpty()) {
                                        Text(
                                            text = "Your name",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AstraTheme.colors.textTertiary
                                        )
                                    }
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    AstraSegmentedPicker(
                        options = Gender.entries,
                        selectedOption = gender,
                        optionLabel = { it.label },
                        onSelect = { gender = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Card 2: Body Measurements (2x2 Metric Tiles + Optional Body Fat)
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Measurements",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            InlineUnitToggle(
                                options = HeightUnit.entries,
                                selected = activeHeightUnit,
                                labelFor = { it.label },
                                onSelect = ::switchHeightUnit
                            )
                            InlineUnitToggle(
                                options = WeightUnit.entries,
                                selected = activeWeightUnit,
                                labelFor = { it.label },
                                onSelect = ::switchWeightUnit
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricNumberTile(
                            label = "AGE",
                            value = ageText,
                            onValueChange = { raw -> ageText = raw.filter { it.isDigit() }.take(3) },
                            unitSuffix = "yrs",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        if (activeHeightUnit == HeightUnit.FT) {
                            FeetInchesMetricTile(
                                label = "HEIGHT",
                                ftValue = heightFtText,
                                onFtChange = { raw -> heightFtText = raw.filter { it.isDigit() }.take(1) },
                                inValue = heightInText,
                                onInChange = { raw -> heightInText = raw.filter { it.isDigit() }.take(2) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            MetricNumberTile(
                                label = "HEIGHT",
                                value = heightText,
                                onValueChange = { raw -> heightText = sanitizeDecimalInput(raw, maxLen = 5) },
                                unitSuffix = "cm",
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricNumberTile(
                            label = "CURRENT",
                            value = weightText,
                            onValueChange = { raw -> weightText = sanitizeDecimalInput(raw, maxLen = 5) },
                            unitSuffix = activeWeightUnit.label,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        MetricNumberTile(
                            label = "TARGET",
                            value = targetWeightText,
                            onValueChange = { raw -> targetWeightText = sanitizeDecimalInput(raw, maxLen = 5) },
                            unitSuffix = activeWeightUnit.label,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Body Fat %",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BasicTextField(
                                value = bodyFatText,
                                onValueChange = { raw -> bodyFatText = sanitizeDecimalInput(raw, maxLen = 4) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = MaterialTheme.typography.titleSmall.tabular().copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    Box(contentAlignment = Alignment.CenterEnd) {
                                        if (bodyFatText.isEmpty()) {
                                            Text(
                                                text = "Optional",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = AstraTheme.colors.textTertiary
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier.width(84.dp)
                            )
                            if (bodyFatText.isNotEmpty()) {
                                Text(
                                    text = "%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Card 3: Goal & Activity (2x2 Goal Grid + Stacked Activity Rows)
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Primary Goal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val goalRows = FitnessGoal.entries.chunked(2)
                        goalRows.forEach { rowGoals ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowGoals.forEach { item ->
                                    GoalGridCard(
                                        goal = item,
                                        selected = goal == item,
                                        onClick = { goal = item },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    Text(
                        text = "Activity Level",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityLevel.entries.forEach { level ->
                            ActivitySelectRow(
                                level = level,
                                selected = activityLevel == level,
                                onClick = { activityLevel = level }
                            )
                        }
                    }
                }
            }

            // High-Contrast Live Targets Hero Card
            BentoHeroCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = 18.dp
            ) {
                val fg = AstraTheme.colors.contrastHeroContent
                val muted = AstraTheme.colors.contrastHeroMuted
                val proteinCal = preview.proteinTargetG * 4f
                val carbsCal = preview.carbsTargetG * 4f
                val fatCal = preview.fatTargetG * 9f
                val totalMacroCal = (proteinCal + carbsCal + fatCal).coerceAtLeast(1f)
                val pFrac = (proteinCal / totalMacroCal).coerceIn(0.05f, 0.9f)
                val cFrac = (carbsCal / totalMacroCal).coerceIn(0.05f, 0.9f)
                val fFrac = (fatCal / totalMacroCal).coerceIn(0.05f, 0.9f)
                val waterLiters = String.format(Locale.US, "%.1fL", preview.waterTargetMl / 1000.0)

                CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides fg
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "DAILY TARGETS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = muted,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "${preview.calorieTarget}",
                                        style = MaterialTheme.typography.displaySmall.tabular(),
                                        fontWeight = FontWeight.Bold,
                                        color = fg
                                    )
                                    Text(
                                        text = "kcal",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = muted,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = fg.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, fg.copy(alpha = 0.18f))
                            ) {
                                Text(
                                    text = "BMI ${preview.bmi}",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = fg,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // 3-segment proportional macro bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(pFrac)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Color(0xFF3E8EF7))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(cFrac)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Color(0xFFF59E0B))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(fFrac)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Color(0xFFA06CF2))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HeroFooterStat("Protein", "${preview.proteinTargetG}g", Color(0xFF6FB2FF), fg, muted)
                            HeroFooterStat("Carbs", "${preview.carbsTargetG}g", Color(0xFFFBBF24), fg, muted)
                            HeroFooterStat("Fat", "${preview.fatTargetG}g", Color(0xFFC084FC), fg, muted)
                            HeroFooterStat("Water", waterLiters, Color(0xFF38BDF8), fg, muted)
                        }

                        Text(
                            text = "BMR ${preview.bmr} · TDEE ${preview.tdee}",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> InlineUnitToggle(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(AstraTheme.colors.recessedTrack)
            .border(1.dp, AstraTheme.colors.recessedBorder, CircleShape)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelFor(option),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MetricNumberTile(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unitSuffix: String,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AstraTheme.colors.recessedTrack,
        border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    textStyle = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = unitSuffix,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun FeetInchesMetricTile(
    label: String,
    ftValue: String,
    onFtChange: (String) -> Unit,
    inValue: String,
    onInChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AstraTheme.colors.recessedTrack,
        border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BasicTextField(
                    value = ftValue,
                    onValueChange = onFtChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.width(22.dp)
                )
                Text(
                    text = "ft",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Spacer(Modifier.width(4.dp))
                BasicTextField(
                    value = inValue,
                    onValueChange = onInChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.width(30.dp)
                )
                Text(
                    text = "in",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun GoalGridCard(
    goal: FitnessGoal,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (goal) {
        FitnessGoal.CUT -> Icons.AutoMirrored.Rounded.TrendingDown
        FitnessGoal.BULK -> Icons.Rounded.FitnessCenter
        FitnessGoal.RECOMP -> Icons.Rounded.Sync
        FitnessGoal.MAINTAIN -> Icons.Rounded.Balance
    }
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else AstraTheme.colors.recessedTrack,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else AstraTheme.colors.recessedBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = goal.label,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = goal.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActivitySelectRow(
    level: ActivityLevel,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cadence = when (level) {
        ActivityLevel.SEDENTARY -> "0–1d/wk"
        ActivityLevel.LIGHT -> "1–3d/wk"
        ActivityLevel.MODERATE -> "3–5d/wk"
        ActivityLevel.ACTIVE -> "6–7d/wk"
        ActivityLevel.VERY_ACTIVE -> "2x / Athlete"
    }
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.12f) else AstraTheme.colors.recessedTrack,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else AstraTheme.colors.recessedBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent else AstraTheme.colors.cardBorder.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = level.shortLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = cadence,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HeroFooterStat(
    label: String,
    value: String,
    dotColor: Color,
    fg: Color,
    muted: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = muted
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

private fun sanitizeDecimalInput(raw: String, maxLen: Int): String {
    var dotSeen = false
    val sb = StringBuilder()
    for (ch in raw) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !dotSeen) {
            dotSeen = true
            sb.append(ch)
        }
        if (sb.length >= maxLen) break
    }
    return sb.toString()
}
