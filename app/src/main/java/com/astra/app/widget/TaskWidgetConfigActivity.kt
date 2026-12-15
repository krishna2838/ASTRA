package com.astra.app.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskWidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        enableEdgeToEdge()

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        val providerClassName = info?.provider?.className
        val family = when (providerClassName) {
            TaskListWidgetProvider::class.java.name -> PlannerWidgetFamily.TASK_LIST
            ScheduleWidgetProvider::class.java.name -> PlannerWidgetFamily.SCHEDULE_PLANNING
            MonthlyOverviewWidgetProvider::class.java.name -> PlannerWidgetFamily.MONTHLY_OVERVIEW
            else -> PlannerWidgetFamily.QUICK_TASK
        }
        val variants = PlannerWidgetVariant.forFamily(family)
        val existingConfig = WidgetPrefs.loadConfig(this, appWidgetId, variants.first())
        val themeModeName = UserSessionManager.scopedPrefs(this, "astra_prefs")
            .getString("theme_mode", ThemeMode.LIGHT.name)
        val themeMode = runCatching { ThemeMode.valueOf(themeModeName ?: ThemeMode.LIGHT.name) }
            .getOrDefault(ThemeMode.LIGHT)

        setContent {
            AstraTheme(themeMode = themeMode) {
                WidgetConfigScreen(
                    family = family,
                    variants = variants,
                    initialConfig = existingConfig,
                    onCancel = {
                        setResult(RESULT_CANCELED)
                        finish()
                    },
                    onSave = { selectedVariant, categoryId, theme ->
                        val config = PlannerWidgetConfig(
                            variant = selectedVariant,
                            categoryId = categoryId,
                            themeMode = theme
                        )
                        WidgetPrefs.saveConfig(this@TaskWidgetConfigActivity, appWidgetId, config)
                        val resultValue = Intent().apply {
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        }
                        setResult(RESULT_OK, resultValue)
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WidgetConfigScreen(
    family: PlannerWidgetFamily,
    variants: List<PlannerWidgetVariant>,
    initialConfig: PlannerWidgetConfig,
    onCancel: () -> Unit,
    onSave: suspend (PlannerWidgetVariant, Long?, String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedVariant by remember { mutableStateOf(initialConfig.variant) }
    var selectedCategoryId by remember { mutableStateOf(initialConfig.categoryId) }
    var selectedTheme by remember { mutableStateOf(initialConfig.themeMode) }
    var categories by remember { mutableStateOf<List<TaskCategoryEntity>>(emptyList()) }

    LaunchedEffect(Unit) {
        categories = withContext(Dispatchers.IO) {
            AstraDatabase.getInstance(context).productivityDao().getAllTaskCategoriesOnce()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Configure ${family.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Layout Variant",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            variants.forEach { variant ->
                val selected = selectedVariant == variant
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedVariant = variant
                            if (variant == PlannerWidgetVariant.MONTHLY_DARK) selectedTheme = "DARK"
                            if (variant == PlannerWidgetVariant.MONTHLY_LIGHT) selectedTheme = "LIGHT"
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = variant.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = variant.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Task Category Filter",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                    label = { Text("All Tasks") }
                )
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { selectedCategoryId = category.id },
                        label = { Text(category.name) }
                    )
                }
            }

            Text(
                text = "Widget Theme",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (key, label) ->
                    FilterChip(
                        selected = selectedTheme == key,
                        onClick = { selectedTheme = key },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        scope.launch {
                            onSave(selectedVariant, selectedCategoryId, selectedTheme)
                            withContext(Dispatchers.IO) {
                                PlannerWidgetUpdater.refreshAll(context.applicationContext)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add Widget")
                }
            }
        }
    }
}
