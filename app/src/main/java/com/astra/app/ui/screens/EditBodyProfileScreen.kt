package com.astra.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditBodyProfileScreen(
    existingProfile: UserProfileEntity? = null,
    weightUnit: WeightUnit = WeightUnit.KG,
    heightUnit: HeightUnit = HeightUnit.CM,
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
    var name by remember(existingProfile) { mutableStateOf(existingProfile?.name ?: "") }
    var ageText by remember(existingProfile) { mutableStateOf((existingProfile?.age ?: 24).toString()) }
    val initialCm = existingProfile?.heightCm ?: 172.0
    val (initFt, initIn) = remember(initialCm) { UnitConverters.cmToFeetInches(initialCm) }
    var heightText by remember(existingProfile, heightUnit) {
        mutableStateOf(
            if (heightUnit == HeightUnit.CM) initialCm.toInt().toString()
            else "$initFt.$initIn"
        )
    }
    var heightFtText by remember(existingProfile) { mutableStateOf(initFt.toString()) }
    var heightInText by remember(existingProfile) { mutableStateOf(initIn.toString()) }
    var weightText by remember(existingProfile, weightUnit) {
        mutableStateOf(UnitConverters.formatWeightNumber(existingProfile?.currentWeightKg ?: 72.0, weightUnit))
    }
    var targetWeightText by remember(existingProfile, weightUnit) {
        mutableStateOf(UnitConverters.formatWeightNumber(existingProfile?.targetWeightKg ?: 68.0, weightUnit))
    }
    var bodyFatText by remember(existingProfile) { mutableStateOf(existingProfile?.bodyFatPercent?.toString() ?: "") }
    var gender by remember(existingProfile) { mutableStateOf(existingProfile?.gender ?: Gender.MALE) }
    var activityLevel by remember(existingProfile) { mutableStateOf(existingProfile?.activityLevel ?: ActivityLevel.MODERATE) }
    var goal by remember(existingProfile) { mutableStateOf(existingProfile?.goal ?: FitnessGoal.MAINTAIN) }

    val parsedAge = ageText.toIntOrNull()?.coerceIn(13, 100) ?: 24
    val parsedHeight = if (heightUnit == HeightUnit.FT) {
        val ft = heightFtText.toIntOrNull() ?: initFt
        val inch = heightInText.toIntOrNull() ?: initIn
        UnitConverters.feetInchesToCm(ft, inch).coerceIn(100.0, 250.0)
    } else {
        heightText.toDoubleOrNull()?.coerceIn(100.0, 250.0) ?: 172.0
    }
    val parsedWeight = (weightText.toDoubleOrNull()?.let { UnitConverters.toStorageKg(it, weightUnit) } ?: 72.0)
        .coerceIn(25.0, 300.0)
    val parsedTargetWeight = (targetWeightText.toDoubleOrNull()?.let { UnitConverters.toStorageKg(it, weightUnit) } ?: parsedWeight)
        .coerceIn(25.0, 300.0)
    val parsedBodyFat = bodyFatText.toDoubleOrNull()

    val preview = remember(parsedWeight, parsedHeight, parsedAge, gender, activityLevel, goal) {
        HealthCalculations.computePersonalizedTargets(
            weightKg = parsedWeight,
            heightCm = parsedHeight,
            age = parsedAge,
            gender = gender,
            activityLevel = activityLevel,
            goal = goal
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElectricTopBar(
            title = if (existingProfile == null) "Body Profile" else "Edit Body Profile",
            subtitle = "Calorie, protein, and hydration targets adapt automatically",
            navigationIcon = if (onBack != null) {
                {
                    ElectricIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                }
            } else null
        )

        ElectricTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Name") },
            placeholder = { Text("e.g., Krishna") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gender", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Gender.entries.forEach { option ->
                ElectricChip(
                    label = option.label,
                    selected = gender == option,
                    onClick = { gender = option }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ElectricTextField(
                value = ageText,
                onValueChange = { ageText = it },
                label = { Text("Age") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            if (heightUnit == HeightUnit.FT) {
                ElectricTextField(
                    value = heightFtText,
                    onValueChange = { heightFtText = it },
                    label = { Text("Height (ft)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
                ElectricTextField(
                    value = heightInText,
                    onValueChange = { heightInText = it },
                    label = { Text("in") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.65f)
                )
            } else {
                ElectricTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ElectricTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("Current (${weightUnit.label})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            ElectricTextField(
                value = targetWeightText,
                onValueChange = { targetWeightText = it },
                label = { Text("Target (${weightUnit.label})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        ElectricTextField(
            value = bodyFatText,
            onValueChange = { bodyFatText = it },
            label = { Text("Body Fat % (Optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Activity Level", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActivityLevel.entries.forEach { level ->
                ElectricChip(
                    label = level.shortLabel,
                    selected = activityLevel == level,
                    onClick = { activityLevel = level }
                )
            }
        }
        Text(
            text = activityLevel.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text("Primary Goal", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FitnessGoal.entries.forEach { g ->
                ElectricChip(
                    label = g.label,
                    selected = goal == g,
                    onClick = { goal = g }
                )
            }
        }

        BentoCard(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            cornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Your Personalized Daily Targets",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfilePreviewStat("Calories", "${preview.calorieTarget} kcal")
                    ProfilePreviewStat("Protein", "${preview.proteinTargetG} g")
                    ProfilePreviewStat("Water", "${preview.waterTargetMl} ml")
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "BMR ${preview.bmr} kcal • TDEE ${preview.tdee} kcal • BMI ${preview.bmi} (${preview.bmiCategory})",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        PrimaryActionButton(
            text = if (existingProfile == null) "Launch ASTRA Dashboard" else "Save Updated Profile",
            onClick = {
                onSave(
                    name,
                    parsedAge,
                    gender,
                    parsedHeight,
                    parsedWeight,
                    parsedTargetWeight,
                    parsedBodyFat,
                    activityLevel,
                    goal
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ProfilePreviewStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
