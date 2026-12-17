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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.astra.app.data.model.GoalRoadmapCalculator
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.StarterWorkoutSplit
import com.astra.app.data.model.UnitConverters
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.data.model.WeightUnit
import com.astra.app.ui.theme.tabular
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val SetupBg = Color(0xFF0A0A0B)
private val SetupCard = Color(0xFF151518)
private val SetupWell = Color(0xFF0E0E10)
private val SetupBorder = Color(0xFF26262C)
private val SetupPrimaryText = Color(0xFFFFFFFF)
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

    val roadmapPreview = remember(
        name, age, gender, resolvedHeightCm, resolvedWeightKg, resolvedTargetWeightKg, activityLevel, goal
    ) {
        GoalRoadmapCalculator.buildRoadmap(
            profile = UserProfileEntity(
                name = name.ifBlank { "Athlete" },
                age = age,
                gender = gender,
                heightCm = resolvedHeightCm,
                currentWeightKg = resolvedWeightKg,
                targetWeightKg = resolvedTargetWeightKg,
                activityLevel = activityLevel,
                goal = goal
            ),
            currentWeightKg = resolvedWeightKg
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

    fun toggleWeightUnit(next: WeightUnit) {
        if (next == weightUnit) return
        val curKg = resolvedWeightKg
        val tgtKg = resolvedTargetWeightKg
        weightUnit = next
        weightText = UnitConverters.formatWeightNumber(curKg, next)
        targetWeightText = UnitConverters.formatWeightNumber(tgtKg, next)
    }

    fun toggleHeightUnit(next: HeightUnit) {
        if (next == heightUnit) return
        val curCm = resolvedHeightCm
        heightUnit = next
        if (next == HeightUnit.FT) {
            val (ft, inch) = UnitConverters.cmToFeetInches(curCm)
            heightFeetText = ft.toString()
            heightInchesText = inch.toString()
        } else {
            heightCmText = curCm.roundToInt().toString()
        }
    }

    fun stepWeight(isTarget: Boolean, deltaDisplay: Double) {
        val currentDisplay = if (isTarget) {
            targetWeightText.toDoubleOrNull() ?: UnitConverters.displayWeight(resolvedTargetWeightKg, weightUnit)
        } else {
            weightText.toDoubleOrNull() ?: UnitConverters.displayWeight(resolvedWeightKg, weightUnit)
        }
        val minVal = if (weightUnit == WeightUnit.KG) 30.0 else 66.0
        val maxVal = if (weightUnit == WeightUnit.KG) 280.0 else 615.0
        val next = (currentDisplay + deltaDisplay).coerceIn(minVal, maxVal)
        val formatted = if (next % 1.0 == 0.0) next.roundToInt().toString() else String.format(Locale.US, "%.1f", next)
        if (isTarget) targetWeightText = formatted else weightText = formatted
    }

    fun stepHeight(deltaCm: Int) {
        val nextCm = (resolvedHeightCm.roundToInt() + deltaCm).coerceIn(110, 240)
        if (heightUnit == HeightUnit.CM) {
            heightCmText = nextCm.toString()
        } else {
            val (ft, inch) = UnitConverters.cmToFeetInches(nextCm.toDouble())
            heightFeetText = ft.toString()
            heightInchesText = inch.toString()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SetupBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Fixed Top Progress Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    Surface(
                        shape = CircleShape,
                        color = SetupCard,
                        border = BorderStroke(1.dp, SetupBorder),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { step -= 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous step",
                                tint = SetupPrimaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    AstraLogoMark(size = 20.dp, tint = SetupPrimaryText)
                }

                // 3 sleek animated progress segments
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(3) { index ->
                        val active = index <= step
                        val fillFraction by animateFloatAsState(
                            targetValue = if (active) 1f else 0f,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 340f),
                            label = "segFill_$index"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(SetupBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (index == step) SetupIce else SetupAccent)
                            )
                        }
                    }
                }

                Text(
                    text = "${step + 1} / 3",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    fontWeight = FontWeight.SemiBold,
                    color = SetupMutedText
                )
            }

            Text(
                text = when (step) {
                    0 -> "Your Body Profile"
                    1 -> "Your Goal & Plan"
                    else -> "Your Training Setup"
                },
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 28.sp,
                    letterSpacing = (-0.6).sp
                ),
                fontWeight = FontWeight.Bold,
                color = SetupPrimaryText
            )
        }

        // Scrollable Step Content
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                val forward = targetState >= initialState
                (slideInHorizontally { full -> if (forward) full / 3 else -full / 3 } + fadeIn())
                    .togetherWith(
                        slideOutHorizontally { full -> if (forward) -full / 4 else full / 4 } + fadeOut()
                    )
            },
            label = "profileSetupStep"
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (currentStep) {
                    0 -> {
                        // Name + Sex Card
                        SetupCardSurface {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Name",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SetupPrimaryText
                                    )
                                    BasicTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.titleMedium.copy(
                                            color = SetupPrimaryText,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.End
                                        ),
                                        cursorBrush = SolidColor(SetupIce),
                                        decorationBox = { inner ->
                                            Box(contentAlignment = Alignment.CenterEnd) {
                                                if (name.isEmpty()) {
                                                    Text(
                                                        text = "Your name",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = SetupMutedText
                                                    )
                                                }
                                                inner()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 16.dp)
                                    )
                                }

                                HorizontalDivider(color = SetupBorder)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SetupWell)
                                        .border(1.dp, SetupBorder, RoundedCornerShape(12.dp))
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Gender.entries.forEach { option ->
                                        val selected = gender == option
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(if (selected) Color(0xFF242429) else Color.Transparent)
                                                .clickable { gender = option }
                                                .padding(vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) SetupPrimaryText else SetupMutedText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2x2 Visual Metric Grid with Steppers & Direct Numeric Tap
                        SetupCardSurface {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Body Metrics",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SetupMutedText
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        DarkUnitToggle(
                                            options = HeightUnit.entries,
                                            selected = heightUnit,
                                            labelFor = { it.label },
                                            onSelect = ::toggleHeightUnit
                                        )
                                        DarkUnitToggle(
                                            options = WeightUnit.entries,
                                            selected = weightUnit,
                                            labelFor = { it.label },
                                            onSelect = ::toggleWeightUnit
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SetupStepperTile(
                                        label = "AGE",
                                        value = age.toString(),
                                        onValueChange = { raw ->
                                            raw.filter { it.isDigit() }.take(3).toIntOrNull()?.let {
                                                age = it.coerceIn(13, 100)
                                            }
                                        },
                                        unitSuffix = "yrs",
                                        onMinus = { age = (age - 1).coerceIn(13, 100) },
                                        onPlus = { age = (age + 1).coerceIn(13, 100) },
                                        keyboardType = KeyboardType.Number,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (heightUnit == HeightUnit.FT) {
                                        SetupFeetInchesTile(
                                            label = "HEIGHT",
                                            ftValue = heightFeetText,
                                            onFtChange = { raw -> heightFeetText = raw.filter { it.isDigit() }.take(1) },
                                            inValue = heightInchesText,
                                            onInChange = { raw -> heightInchesText = raw.filter { it.isDigit() }.take(2) },
                                            onMinus = { stepHeight(-2) },
                                            onPlus = { stepHeight(2) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        SetupStepperTile(
                                            label = "HEIGHT",
                                            value = heightCmText,
                                            onValueChange = { raw -> heightCmText = raw.filter { it.isDigit() || it == '.' }.take(5) },
                                            unitSuffix = "cm",
                                            onMinus = { stepHeight(-1) },
                                            onPlus = { stepHeight(1) },
                                            keyboardType = KeyboardType.Decimal,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SetupStepperTile(
                                        label = "CURRENT",
                                        value = weightText,
                                        onValueChange = { raw -> weightText = raw.filter { it.isDigit() || it == '.' }.take(5) },
                                        unitSuffix = weightUnit.label,
                                        onMinus = { stepWeight(isTarget = false, deltaDisplay = -1.0) },
                                        onPlus = { stepWeight(isTarget = false, deltaDisplay = 1.0) },
                                        keyboardType = KeyboardType.Decimal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SetupStepperTile(
                                        label = "TARGET",
                                        value = targetWeightText,
                                        onValueChange = { raw -> targetWeightText = raw.filter { it.isDigit() || it == '.' }.take(5) },
                                        unitSuffix = weightUnit.label,
                                        onMinus = { stepWeight(isTarget = true, deltaDisplay = -1.0) },
                                        onPlus = { stepWeight(isTarget = true, deltaDisplay = 1.0) },
                                        keyboardType = KeyboardType.Decimal,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // 2x2 Activity Level Cards
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Activity Level",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SetupMutedText
                            )
                            val primaryFour = listOf(
                                ActivityLevel.SEDENTARY,
                                ActivityLevel.LIGHT,
                                ActivityLevel.MODERATE,
                                ActivityLevel.ACTIVE
                            )
                            primaryFour.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { level ->
                                        SetupActivityCard(
                                            level = level,
                                            selected = activityLevel == level,
                                            onClick = { activityLevel = level },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // 2x2 Interactive Goal Cards
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            FitnessGoal.entries.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { item ->
                                        SetupGoalCard(
                                            goal = item,
                                            weightUnit = weightUnit,
                                            selected = goal == item,
                                            onClick = { goal = item },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Live Scientific Plan Preview Hero Card
                        SetupCardSurface(
                            containerColor = Color(0xFF13151B),
                            borderColor = SetupAccent.copy(alpha = 0.4f)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "DAILY TARGETS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SetupMutedText,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.8.sp
                                        )
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "$effectiveCal",
                                                style = TextStyle(
                                                    fontSize = 32.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum",
                                                    color = SetupPrimaryText
                                                )
                                            )
                                            Text(
                                                text = "kcal",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SetupMutedText,
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            adjustTargets = !adjustTargets
                                            if (adjustTargets && customCaloriesText.isEmpty()) {
                                                customCaloriesText = calculated.calorieTarget.toString()
                                                customProteinText = calculated.proteinTargetG.toString()
                                                customCarbsText = calculated.carbsTargetG.toString()
                                                customFatText = calculated.fatTargetG.toString()
                                                customWaterText = calculated.waterTargetMl.toString()
                                            }
                                        },
                                        shape = CircleShape,
                                        color = if (adjustTargets) SetupAccent.copy(alpha = 0.2f) else SetupWell,
                                        border = BorderStroke(1.dp, if (adjustTargets) SetupAccent else SetupBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Customize targets",
                                                tint = SetupIce,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Customize",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SetupIce
                                            )
                                        }
                                    }
                                }

                                val pCal = (effectivePro * 4f).coerceAtLeast(1f)
                                val cCal = (effectiveCarb * 4f).coerceAtLeast(1f)
                                val fCal = (effectiveFat * 9f).coerceAtLeast(1f)
                                val sumCal = (pCal + cCal + fCal).coerceAtLeast(1f)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        Modifier
                                            .weight((pCal / sumCal).coerceIn(0.05f, 0.9f))
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(SetupAccent)
                                    )
                                    Box(
                                        Modifier
                                            .weight((cCal / sumCal).coerceIn(0.05f, 0.9f))
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(Color(0xFFF59E0B))
                                    )
                                    Box(
                                        Modifier
                                            .weight((fCal / sumCal).coerceIn(0.05f, 0.9f))
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(Color(0xFFA06CF2))
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    SetupHeroStat("Protein", "${effectivePro}g", SetupIce)
                                    SetupHeroStat("Carbs", "${effectiveCarb}g", Color(0xFFFBBF24))
                                    SetupHeroStat("Fat", "${effectiveFat}g", Color(0xFFC084FC))
                                    SetupHeroStat("Water", String.format(Locale.US, "%.1fL", effectiveWater / 1000.0), Color(0xFF38BDF8))
                                }

                                val curDisplay = UnitConverters.formatWeightNumber(resolvedWeightKg, weightUnit)
                                val tgtDisplay = UnitConverters.formatWeightNumber(resolvedTargetWeightKg, weightUnit)
                                val deltaKg = abs(resolvedTargetWeightKg - resolvedWeightKg)
                                val projectionLine = if (deltaKg < 0.3 || goal == FitnessGoal.MAINTAIN || goal == FitnessGoal.RECOMP) {
                                    "$curDisplay ${weightUnit.label} · Steady recomposition & performance"
                                } else {
                                    "$curDisplay → $tgtDisplay ${weightUnit.label} · ~${roadmapPreview.estimatedWeeks} weeks"
                                }
                                HorizontalDivider(color = SetupBorder)
                                Text(
                                    text = projectionLine,
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = SetupIce,
                                    fontWeight = FontWeight.Medium
                                )

                                AnimatedVisibility(visible = adjustTargets) {
                                    Column(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            DarkCompactOverrideField("Calories", customCaloriesText, { customCaloriesText = it }, Modifier.weight(1f))
                                            DarkCompactOverrideField("Water (ml)", customWaterText, { customWaterText = it }, Modifier.weight(1f))
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            DarkCompactOverrideField("Protein g", customProteinText, { customProteinText = it }, Modifier.weight(1f))
                                            DarkCompactOverrideField("Carbs g", customCarbsText, { customCarbsText = it }, Modifier.weight(1f))
                                            DarkCompactOverrideField("Fat g", customFatText, { customFatText = it }, Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Weekly Frequency Selector (3, 4, 5, 6 days/week)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Weekly Workouts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SetupMutedText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(3, 4, 5, 6).forEach { count ->
                                    val selected = weeklyDays == count
                                    Surface(
                                        onClick = { weeklyDays = count },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(64.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) SetupAccent.copy(alpha = 0.16f) else SetupCard,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) SetupAccent else SetupBorder
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "$count",
                                                style = MaterialTheme.typography.titleLarge.tabular(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) SetupPrimaryText else SetupMutedText
                                            )
                                            Text(
                                                text = "days/wk",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) SetupIce else SetupMutedText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Starter Split Stack of 4 Rich Cards
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Starter Split",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SetupMutedText
                            )
                            StarterWorkoutSplit.entries.forEach { split ->
                                SetupSplitCard(
                                    split = split,
                                    selected = starterSplit == split,
                                    onClick = { starterSplit = split }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fixed Bottom Action Dock
        Surface(
            color = SetupBg,
            border = BorderStroke(1.dp, SetupBorder.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = {
                        if (step < 2) {
                            step += 1
                        } else {
                            onCompleteSetup(
                                ProfileSetupSubmission(
                                    name = name.trim().ifEmpty { "Athlete" },
                                    gender = gender,
                                    age = age,
                                    heightCm = resolvedHeightCm,
                                    currentWeightKg = resolvedWeightKg,
                                    targetWeightKg = resolvedTargetWeightKg,
                                    activityLevel = activityLevel,
                                    goal = goal,
                                    weightUnit = weightUnit,
                                    heightUnit = heightUnit,
                                    calorieTargetOverride = if (adjustTargets) customCaloriesText.toIntOrNull() else null,
                                    proteinTargetOverride = if (adjustTargets) customProteinText.toIntOrNull() else null,
                                    carbsTargetOverride = if (adjustTargets) customCarbsText.toIntOrNull() else null,
                                    fatTargetOverride = if (adjustTargets) customFatText.toIntOrNull() else null,
                                    waterTargetOverrideMl = if (adjustTargets) customWaterText.toIntOrNull() else null,
                                    weeklyWorkoutDaysTarget = weeklyDays,
                                    starterSplit = starterSplit
                                )
                            )
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0A0A0B)
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (step < 2) "Continue" else "Enter ASTRA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupCardSurface(
    containerColor: Color = SetupCard,
    borderColor: Color = SetupBorder,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun <T> DarkUnitToggle(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(SetupWell)
            .border(1.dp, SetupBorder, CircleShape)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFF242429) else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelFor(option),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) SetupPrimaryText else SetupMutedText
                )
            }
        }
    }
}

@Composable
private fun SetupStepperTile(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unitSuffix: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SetupWell,
        border = BorderStroke(1.dp, SetupBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SetupMutedText,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = SetupPrimaryText
                    ),
                    cursorBrush = SolidColor(SetupIce),
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = unitSuffix,
                    style = MaterialTheme.typography.labelMedium,
                    color = SetupMutedText,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StepperMicroButton(
                    icon = Icons.Rounded.Remove,
                    contentDescription = "Decrease $label",
                    onClick = onMinus,
                    modifier = Modifier.weight(1f)
                )
                StepperMicroButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Increase $label",
                    onClick = onPlus,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SetupFeetInchesTile(
    label: String,
    ftValue: String,
    onFtChange: (String) -> Unit,
    inValue: String,
    onInChange: (String) -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SetupWell,
        border = BorderStroke(1.dp, SetupBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SetupMutedText,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                BasicTextField(
                    value = ftValue,
                    onValueChange = onFtChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = SetupPrimaryText
                    ),
                    cursorBrush = SolidColor(SetupIce),
                    modifier = Modifier.width(22.dp)
                )
                Text("ft", style = MaterialTheme.typography.labelMedium, color = SetupMutedText, modifier = Modifier.padding(bottom = 3.dp))
                Spacer(Modifier.width(4.dp))
                BasicTextField(
                    value = inValue,
                    onValueChange = onInChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        color = SetupPrimaryText
                    ),
                    cursorBrush = SolidColor(SetupIce),
                    modifier = Modifier.width(32.dp)
                )
                Text("in", style = MaterialTheme.typography.labelMedium, color = SetupMutedText, modifier = Modifier.padding(bottom = 3.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StepperMicroButton(Icons.Rounded.Remove, "Decrease height", onMinus, Modifier.weight(1f))
                StepperMicroButton(Icons.Rounded.Add, "Increase height", onPlus, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StepperMicroButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(30.dp),
        shape = RoundedCornerShape(8.dp),
        color = SetupCard,
        border = BorderStroke(1.dp, SetupBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = SetupPrimaryText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SetupActivityCard(
    level: ActivityLevel,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, cadence) = when (level) {
        ActivityLevel.SEDENTARY -> Icons.Rounded.Weekend to "0–1d"
        ActivityLevel.LIGHT -> Icons.AutoMirrored.Rounded.DirectionsWalk to "1–3d"
        ActivityLevel.MODERATE -> Icons.AutoMirrored.Rounded.DirectionsRun to "3–5d"
        ActivityLevel.ACTIVE, ActivityLevel.VERY_ACTIVE -> Icons.Rounded.Bolt to "6–7d"
    }
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) SetupAccent.copy(alpha = 0.16f) else SetupCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SetupAccent else SetupBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = level.shortLabel,
                    tint = if (selected) SetupIce else SetupMutedText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (level == ActivityLevel.ACTIVE) "Very Active" else level.shortLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = SetupPrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = cadence,
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = if (selected) SetupIce else SetupMutedText,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SetupGoalCard(
    goal: FitnessGoal,
    weightUnit: WeightUnit,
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
    val paceBadge = when (goal) {
        FitnessGoal.CUT -> if (weightUnit == WeightUnit.LBS) "-1.0 lb/wk" else "-0.5 kg/wk"
        FitnessGoal.BULK -> if (weightUnit == WeightUnit.LBS) "+0.6 lb/wk" else "+0.3 kg/wk"
        FitnessGoal.RECOMP -> "Recomp"
        FitnessGoal.MAINTAIN -> "Maintain"
    }
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SetupAccent.copy(alpha = 0.16f) else SetupCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SetupAccent else SetupBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = goal.label,
                    tint = if (selected) SetupIce else SetupMutedText,
                    modifier = Modifier.size(20.dp)
                )
                Surface(
                    shape = CircleShape,
                    color = if (selected) SetupAccent.copy(alpha = 0.22f) else SetupWell,
                    border = BorderStroke(1.dp, if (selected) SetupAccent.copy(alpha = 0.5f) else SetupBorder)
                ) {
                    Text(
                        text = paceBadge,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) SetupIce else SetupMutedText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = goal.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SetupPrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SetupHeroStat(
    label: String,
    value: String,
    dotColor: Color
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
                color = SetupMutedText
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = SetupPrimaryText
        )
    }
}

@Composable
private fun DarkCompactOverrideField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SetupWell,
        border = BorderStroke(1.dp, SetupBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SetupMutedText
            )
            BasicTextField(
                value = value,
                onValueChange = { raw -> onValueChange(raw.filter { it.isDigit() }.take(5)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleSmall.tabular().copy(
                    color = SetupPrimaryText,
                    fontWeight = FontWeight.Bold
                ),
                cursorBrush = SolidColor(SetupIce),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SetupSplitCard(
    split: StarterWorkoutSplit,
    selected: Boolean,
    onClick: () -> Unit
) {
    val (icon, title, tags) = when (split) {
        StarterWorkoutSplit.PPL -> Triple(Icons.Rounded.Layers, "Push / Pull / Legs", listOf("Push", "Pull", "Legs"))
        StarterWorkoutSplit.UPPER_LOWER -> Triple(Icons.Rounded.GridView, "Upper / Lower", listOf("Upper", "Lower"))
        StarterWorkoutSplit.FULL_BODY -> Triple(Icons.Rounded.FitnessCenter, "Full Body", listOf("3× Full Body"))
        StarterWorkoutSplit.EMPTY -> Triple(Icons.AutoMirrored.Rounded.NoteAdd, "Start Blank", listOf("Build custom routines later"))
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SetupAccent.copy(alpha = 0.14f) else SetupCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SetupAccent else SetupBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) SetupAccent.copy(alpha = 0.2f) else SetupWell),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) SetupIce else SetupMutedText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SetupPrimaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = SetupWell,
                            border = BorderStroke(1.dp, SetupBorder)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) SetupIce else SetupMutedText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) SetupAccent else SetupWell)
                    .border(1.dp, if (selected) SetupAccent else SetupBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
