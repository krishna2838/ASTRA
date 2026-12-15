package com.astra.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.StarterWorkoutSplit
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.theme.tabular
import kotlin.math.roundToInt

private val SetupBg = Color(0xFF0A0A0B)
private val SetupCard = Color(0xFF141416)
private val SetupWell = Color(0xFF0E0E10)
private val SetupBorder = Color(0xFF232327)
private val SetupPrimaryText = Color(0xFFF5F5F7)
private val SetupMutedText = Color(0xFF8E8E98)
private val SetupAccent = Color(0xFF3E8EF7)
private val SetupIce = Color(0xFF7AC9FF)

data class ProfileSetupSubmission(
    val name: String,
    val gender: Gender,
    val age: Int,
    val heightCm: Double,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val activityLevel: ActivityLevel,
    val goal: FitnessGoal,
    val weightUnit: WeightUnit,
    val heightUnit: HeightUnit,
    val calorieTargetOverride: Int?,
    val proteinTargetOverride: Int?,
    val carbsTargetOverride: Int?,
    val fatTargetOverride: Int?,
    val waterTargetOverrideMl: Int?,
    val weeklyWorkoutDaysTarget: Int,
    val starterSplit: StarterWorkoutSplit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupScreen(
    initialName: String,
    onCompleteSetup: (ProfileSetupSubmission) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf(initialName.trim()) }
    var gender by rememberSaveable { mutableStateOf(Gender.MALE) }
    var age by rememberSaveable { mutableIntStateOf(24) }

    var heightUnit by rememberSaveable { mutableStateOf(HeightUnit.CM) }
    var heightCmText by rememberSaveable { mutableStateOf("174") }
    var heightFeetText by rememberSaveable { mutableStateOf("5") }
    var heightInchesText by rememberSaveable { mutableStateOf("9") }

    var weightUnit by rememberSaveable { mutableStateOf(WeightUnit.KG) }
    var weightText by rememberSaveable { mutableStateOf("72") }
    var targetWeightText by rememberSaveable { mutableStateOf("70") }

    var activityLevel by rememberSaveable { mutableStateOf(ActivityLevel.MODERATE) }
    var goal by rememberSaveable { mutableStateOf(FitnessGoal.MAINTAIN) }

    var adjustTargets by rememberSaveable { mutableStateOf(false) }
    var customCaloriesText by rememberSaveable { mutableStateOf("") }
    var customProteinText by rememberSaveable { mutableStateOf("") }
    var customCarbsText by rememberSaveable { mutableStateOf("") }
    var customFatText by rememberSaveable { mutableStateOf("") }
    var customWaterText by rememberSaveable { mutableStateOf("") }

    var weeklyDays by rememberSaveable { mutableIntStateOf(4) }
    var starterSplit by rememberSaveable { mutableStateOf(StarterWorkoutSplit.PPL) }

    val resolvedHeightCm = remember(heightUnit, heightCmText, heightFeetText, heightInchesText) {
        when (heightUnit) {
            HeightUnit.CM -> heightCmText.toDoubleOrNull()?.coerceIn(110.0, 240.0) ?: 174.0
            HeightUnit.FT -> UnitConverters.feetInchesToCm(
                feet = heightFeetText.toIntOrNull()?.coerceIn(3, 8) ?: 5,
                inches = heightInchesText.toIntOrNull()?.coerceIn(0, 11) ?: 9
            )
        }
    }

    val resolvedWeightKg = remember(weightUnit, weightText) {
        val raw = weightText.toDoubleOrNull() ?: if (weightUnit == WeightUnit.KG) 72.0 else 158.0
        UnitConverters.toStorageKg(raw, weightUnit).coerceIn(30.0, 280.0)
    }

    val resolvedTargetWeightKg = remember(weightUnit, targetWeightText, resolvedWeightKg) {
        val raw = targetWeightText.toDoubleOrNull()
            ?: UnitConverters.displayWeight(resolvedWeightKg, weightUnit)
        UnitConverters.toStorageKg(raw, weightUnit).coerceIn(30.0, 280.0)
    }

    val calculated = remember(resolvedWeightKg, resolvedHeightCm, age, gender, activityLevel, goal) {
        HealthCalculations.computePersonalizedTargets(
            weightKg = resolvedWeightKg,
            heightCm = resolvedHeightCm,
            age = age,
            gender = gender,
            activityLevel = activityLevel,
            goal = goal
        )
    }

    val effectiveCal = if (adjustTargets) {
        customCaloriesText.toIntOrNull()?.coerceIn(900, 10_000) ?: calculated.calorieTarget
    } else calculated.calorieTarget
    val effectivePro = if (adjustTargets) {
        customProteinText.toIntOrNull()?.coerceIn(30, 500) ?: calculated.proteinTargetG
    } else calculated.proteinTargetG
    val effectiveCarb = if (adjustTargets) {
        customCarbsText.toIntOrNull()?.coerceIn(20, 1000) ?: calculated.carbsTargetG
    } else calculated.carbsTargetG
    val effectiveFat = if (adjustTargets) {
        customFatText.toIntOrNull()?.coerceIn(15, 400) ?: calculated.fatTargetG
    } else calculated.fatTargetG
    val effectiveWater = if (adjustTargets) {
        customWaterText.toIntOrNull()?.coerceIn(500, 10_000) ?: calculated.waterTargetMl
    } else calculated.waterTargetMl

    val progressAnim by animateFloatAsState(
        targetValue = (step + 1) / 3f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f),
        label = "setupProgress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SetupBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Step bar + progress track
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        Surface(
                            shape = CircleShape,
                            color = SetupCard,
                            border = BorderStroke(1.dp, SetupBorder),
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { step -= 1 }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Previous step",
                                    tint = SetupPrimaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Step ${step + 1} of 3",
                        color = SetupMutedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.labelLarge.tabular()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F1F24))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressAnim)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(SetupAccent)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Animated Step Content
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 320f)) { it * dir / 2 } + fadeIn())
                    .togetherWith(slideOutHorizontally(spring(dampingRatio = 0.85f, stiffness = 320f)) { -it * dir / 2 } + fadeOut())
            },
            label = "profileSetupStep",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { activeStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (activeStep) {
                    0 -> {
                        Text(
                            text = "Your baseline",
                            color = SetupPrimaryText,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )

                        SetupFieldLabel("Name")
                        ElectricTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = { Text("Your display name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        SetupFieldLabel("Sex")
                        SetupSegmentedRow(
                            options = Gender.entries.map { it.label },
                            selectedIndex = Gender.entries.indexOf(gender),
                            onSelect = { idx -> gender = Gender.entries[idx] }
                        )

                        // Age Stepper
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SetupCard,
                            border = BorderStroke(1.dp, SetupBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Age",
                                    color = SetupPrimaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SetupStepButton("-") { age = (age - 1).coerceIn(13, 100) }
                                    Text(
                                        text = "$age",
                                        color = SetupPrimaryText,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium.tabular()
                                    )
                                    SetupStepButton("+") { age = (age + 1).coerceIn(13, 100) }
                                }
                            }
                        }

                        // Height with cm / ft toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SetupFieldLabel("Height")
                            SetupUnitToggle(
                                options = HeightUnit.entries.map { it.label },
                                selectedIndex = HeightUnit.entries.indexOf(heightUnit),
                                onSelect = { idx ->
                                    val next = HeightUnit.entries[idx]
                                    if (next != heightUnit) {
                                        if (next == HeightUnit.FT) {
                                            val (ft, inch) = UnitConverters.cmToFeetInches(resolvedHeightCm)
                                            heightFeetText = ft.toString()
                                            heightInchesText = inch.toString()
                                        } else {
                                            heightCmText = resolvedHeightCm.roundToInt().toString()
                                        }
                                        heightUnit = next
                                    }
                                }
                            )
                        }
                        if (heightUnit == HeightUnit.CM) {
                            ElectricTextField(
                                value = heightCmText,
                                onValueChange = { heightCmText = it },
                                placeholder = { Text("174") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ElectricTextField(
                                    value = heightFeetText,
                                    onValueChange = { heightFeetText = it },
                                    label = { Text("Feet") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                ElectricTextField(
                                    value = heightInchesText,
                                    onValueChange = { heightInchesText = it },
                                    label = { Text("Inches") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Weight with kg / lbs toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SetupFieldLabel("Current Weight")
                            SetupUnitToggle(
                                options = WeightUnit.entries.map { it.label },
                                selectedIndex = WeightUnit.entries.indexOf(weightUnit),
                                onSelect = { idx ->
                                    val next = WeightUnit.entries[idx]
                                    if (next != weightUnit) {
                                        weightText = UnitConverters.formatWeightNumber(resolvedWeightKg, next, decimals = 1)
                                        targetWeightText = UnitConverters.formatWeightNumber(resolvedTargetWeightKg, next, decimals = 1)
                                        weightUnit = next
                                    }
                                }
                            )
                        }
                        ElectricTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            placeholder = { Text(if (weightUnit == WeightUnit.KG) "72.0" else "158.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        SetupFieldLabel("Activity Level")
                        val activityOptions = listOf(
                            ActivityLevel.SEDENTARY to "Sedentary",
                            ActivityLevel.LIGHT to "Light",
                            ActivityLevel.MODERATE to "Moderate",
                            ActivityLevel.ACTIVE to "Very Active"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activityOptions.forEach { (level, title) ->
                                SetupChoicePill(
                                    label = title,
                                    selected = activityLevel == level,
                                    onClick = { activityLevel = level }
                                )
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = "Goal & daily targets",
                            color = SetupPrimaryText,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )

                        SetupFieldLabel("Goal")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FitnessGoal.entries.forEach { option ->
                                SetupChoicePill(
                                    label = option.label,
                                    selected = goal == option,
                                    onClick = { goal = option }
                                )
                            }
                        }

                        SetupFieldLabel("Target Weight (${weightUnit.label})")
                        ElectricTextField(
                            value = targetWeightText,
                            onValueChange = { targetWeightText = it },
                            placeholder = {
                                Text(UnitConverters.formatWeightNumber(resolvedWeightKg, weightUnit))
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Hero Daily Targets Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SetupCard,
                            border = BorderStroke(1.dp, SetupAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daily Targets",
                                        color = SetupPrimaryText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Mifflin-St Jeor",
                                        color = SetupIce,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TargetMetricCell("Calories", "$effectiveCal kcal", SetupAccent, Modifier.weight(1f))
                                    TargetMetricCell("Water", "$effectiveWater ml", SetupIce, Modifier.weight(1f))
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TargetMetricCell("Protein", "${effectivePro}g", SetupPrimaryText, Modifier.weight(1f))
                                    TargetMetricCell("Carbs", "${effectiveCarb}g", SetupPrimaryText, Modifier.weight(1f))
                                    TargetMetricCell("Fat", "${effectiveFat}g", SetupPrimaryText, Modifier.weight(1f))
                                }
                            }
                        }

                        // Adjust Targets Toggle
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SetupCard,
                            border = BorderStroke(1.dp, SetupBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Adjust Targets",
                                        color = SetupPrimaryText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Switch(
                                        checked = adjustTargets,
                                        onCheckedChange = { checked ->
                                            if (checked && customCaloriesText.isBlank()) {
                                                customCaloriesText = calculated.calorieTarget.toString()
                                                customProteinText = calculated.proteinTargetG.toString()
                                                customCarbsText = calculated.carbsTargetG.toString()
                                                customFatText = calculated.fatTargetG.toString()
                                                customWaterText = calculated.waterTargetMl.toString()
                                            }
                                            adjustTargets = checked
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = SetupAccent
                                        )
                                    )
                                }

                                AnimatedVisibility(visible = adjustTargets) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            ElectricTextField(
                                                value = customCaloriesText,
                                                onValueChange = { customCaloriesText = it },
                                                label = { Text("Calories") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ElectricTextField(
                                                value = customWaterText,
                                                onValueChange = { customWaterText = it },
                                                label = { Text("Water (ml)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ElectricTextField(
                                                value = customProteinText,
                                                onValueChange = { customProteinText = it },
                                                label = { Text("Protein (g)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ElectricTextField(
                                                value = customCarbsText,
                                                onValueChange = { customCarbsText = it },
                                                label = { Text("Carbs (g)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ElectricTextField(
                                                value = customFatText,
                                                onValueChange = { customFatText = it },
                                                label = { Text("Fat (g)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Training schedule",
                            color = SetupPrimaryText,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )

                        SetupFieldLabel("Weekly Workout Target")
                        val dayChoices = listOf(3, 4, 5, 6)
                        SetupSegmentedRow(
                            options = dayChoices.map { "$it days" },
                            selectedIndex = dayChoices.indexOf(weeklyDays).coerceAtLeast(0),
                            onSelect = { idx -> weeklyDays = dayChoices[idx] }
                        )

                        SetupFieldLabel("Starter Split")
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StarterWorkoutSplit.entries.forEach { option ->
                                val selected = starterSplit == option
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) SetupAccent.copy(alpha = 0.14f) else SetupCard,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (selected) SetupAccent else SetupBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { starterSplit = option }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = option.title,
                                                color = SetupPrimaryText,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = option.subtitle,
                                                color = SetupMutedText,
                                                fontSize = 12.sp
                                            )
                                        }
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(SetupAccent),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (step < 2) {
                    step += 1
                } else {
                    onCompleteSetup(
                        ProfileSetupSubmission(
                            name = name.trim().ifEmpty { "ASTRA Athlete" },
                            gender = gender,
                            age = age,
                            heightCm = resolvedHeightCm,
                            currentWeightKg = resolvedWeightKg,
                            targetWeightKg = resolvedTargetWeightKg,
                            activityLevel = activityLevel,
                            goal = goal,
                            weightUnit = weightUnit,
                            heightUnit = heightUnit,
                            calorieTargetOverride = if (adjustTargets) effectiveCal else null,
                            proteinTargetOverride = if (adjustTargets) effectivePro else null,
                            carbsTargetOverride = if (adjustTargets) effectiveCarb else null,
                            fatTargetOverride = if (adjustTargets) effectiveFat else null,
                            waterTargetOverrideMl = if (adjustTargets) effectiveWater else null,
                            weeklyWorkoutDaysTarget = weeklyDays,
                            starterSplit = starterSplit
                        )
                    )
                }
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = SetupBg
            ),
            contentPadding = PaddingValues(vertical = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = if (step < 2) "Continue" else "Enter ASTRA",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = SetupBg
            )
        }
    }
}

@Composable
private fun SetupFieldLabel(text: String) {
    Text(
        text = text,
        color = SetupMutedText,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun SetupStepButton(label: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = SetupWell,
        border = BorderStroke(1.dp, SetupBorder),
        modifier = Modifier
            .size(34.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = SetupPrimaryText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SetupSegmentedRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SetupWell,
        border = BorderStroke(1.dp, SetupBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color(0xFF242429) else Color.Transparent)
                        .clickable { onSelect(idx) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) SetupPrimaryText else SetupMutedText,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupUnitToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = SetupWell,
        border = BorderStroke(1.dp, SetupBorder)
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) SetupAccent else Color.Transparent)
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else SetupMutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) SetupAccent.copy(alpha = 0.16f) else SetupCard,
        border = BorderStroke(1.dp, if (selected) SetupAccent else SetupBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) SetupIce else SetupPrimaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun TargetMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = SetupMutedText, fontSize = 12.sp)
        Text(
            text = value,
            color = valueColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium.tabular()
        )
    }
}
