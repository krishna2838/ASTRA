package com.astra.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.screens.ElectricExperienceCard
import com.astra.app.ui.theme.AstraThemeRegistry
import com.astra.app.ui.theme.LocalBottomDockClearance

@Composable
fun AppearanceSettingsScreen(
    state: AstraUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCustomThemeChange: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val bottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElectricTopBar(
                title = "Appearance",
                navigationIcon = {
                    ElectricIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        onClick = onBack
                    )
                }
            )
        }

        item {
            val hasCustom = AstraThemeRegistry.findById(state.customThemeId) != null
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Theme", style = MaterialTheme.typography.titleMedium)
                    AstraSegmentedPicker(
                        options = listOf(ThemeMode.SYSTEM, ThemeMode.DARK, ThemeMode.LIGHT),
                        selectedOption = if (hasCustom) null else profile.themeMode,
                        optionLabel = { it.label },
                        onSelect = { mode ->
                            onCustomThemeChange(null)
                            onThemeModeChange(mode)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            ElectricExperienceCard()
        }
    }
}
