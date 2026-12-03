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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    existingProfile: UserProfileEntity? = null,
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
    modifier: Modifier = Modifier
) {
    var name by remember(existingProfile) { mutableStateOf(existingProfile?.name ?: "") }
    var ageText by remember(existingProfile) { mutableStateOf((existingProfile?.age ?: 24).toString()) }
    var heightText by remember(existingProfile) { mutableStateOf((existingProfile?.heightCm ?: 172.0).toString()) }
    var weightText by remember(existingProfile) { mutableStateOf((existingProfile?.currentWeightKg ?: 72.0).toString()) }
    var targetWeightText by remember(existingProfile) { mutableStateOf((existingProfile?.targetWeightKg ?: 68.0).toString()) }
    var bodyFatText by remember(existingProfile) { mutableStateOf(existingProfile?.bodyFatPercent?.toString() ?: "") }
    var gender by remember(existingProfile) { mutableStateOf(existingProfile?.gender ?: Gender.MALE) }
    var activityLevel by remember(existingProfile) { mutableStateOf(existingProfile?.activityLevel ?: ActivityLevel.MODERATE) }
    var goal by remember(existingProfile) { mutableStateOf(existingProfile?.goal ?: FitnessGoal.MAINTAIN) }

    val parsedAge = ageText.toIntOrNull()?.coerceIn(13, 100) ?: 24
    val parsedHeight = heightText.toDoubleOrNull()?.coerceIn(100.0, 250.0) ?: 172.0
    val parsedWeight = weightText.toDoubleOrNull()?.coerceIn(25.0, 300.0) ?: 72.0
    val parsedTargetWeight = targetWeightText.toDoubleOrNull()?.coerceIn(25.0, 300.0) ?: parsedWeight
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
        Text(
            text = if (existingProfile == null) "Welcome to ASTRA" else "Edit Body Profile",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "Your local-first personal operating system. Set your baseline stats so calorie, protein, and hydration targets adapt to you.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Name") },
            placeholder = { Text("e.g., Krishna") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gender", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Gender.entries.forEach { option ->
                FilterChip(
                    selected = gender == option,
                    onClick = { gender = option },
                    label = { Text(option.label) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it },
                label = { Text("Age") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("Current Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = targetWeightText,
                onValueChange = { targetWeightText = it },
                label = { Text("Target Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = bodyFatText,
            onValueChange = { bodyFatText = it },
            label = { Text("Body Fat % (Optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Activity Level", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ActivityLevel.entries.forEach { level ->
                FilterChip(
                    selected = activityLevel == level,
                    onClick = { activityLevel = level },
                    label = { Text(level.shortLabel) }
                )
            }
        }
        Text(
            text = activityLevel.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text("Primary Goal", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FitnessGoal.entries.forEach { g ->
                FilterChip(
                    selected = goal == g,
                    onClick = { goal = g },
                    label = { Text(g.label) }
                )
            }
        }

        // Live personalized preview card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Your Personalized Daily Targets",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PreviewStat("Calories", "${preview.calorieTarget} kcal")
                    PreviewStat("Protein", "${preview.proteinTargetG} g")
                    PreviewStat("Water", "${preview.waterTargetMl} ml")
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

        Button(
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
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = if (existingProfile == null) "Launch ASTRA Dashboard" else "Save Updated Profile",
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PreviewStat(label: String, value: String) {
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
