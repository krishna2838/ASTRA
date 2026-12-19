package com.astra.app.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.reports.AstraReportTimeframe
import com.astra.app.data.reports.AstraReportType
import com.astra.app.data.reports.GeneratedPdfReport
import com.astra.app.data.reports.ReportRecordCounts
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportCenterSheet(
    initialReportType: AstraReportType = AstraReportType.COMPLETE_PERFORMANCE,
    initialTimeframe: AstraReportTimeframe = AstraReportTimeframe.SEVEN_DAYS,
    recordRefreshKey: Any = Unit,
    onComputeCounts: (AstraReportTimeframe) -> ReportRecordCounts,
    onGeneratePdf: suspend (AstraReportType, AstraReportTimeframe) -> Result<GeneratedPdfReport>,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedTypeName by rememberSaveable(initialReportType) { mutableStateOf(initialReportType.name) }
    var selectedTfName by rememberSaveable(initialTimeframe) { mutableStateOf(initialTimeframe.name) }
    val selectedType = AstraReportType.entries.firstOrNull { it.name == selectedTypeName }
        ?: AstraReportType.COMPLETE_PERFORMANCE
    val selectedTimeframe = AstraReportTimeframe.entries.firstOrNull { it.name == selectedTfName }
        ?: AstraReportTimeframe.SEVEN_DAYS

    var isGenerating by remember { mutableStateOf(false) }
    var generatedReport by remember { mutableStateOf<GeneratedPdfReport?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val counts = remember(selectedTimeframe, recordRefreshKey) {
        onComputeCounts(selectedTimeframe)
    }

    ElectricBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        title = "ASTRA PDF Report Center"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Generate vector athletic-science PDF reports directly from your isolated on-device logs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Report Type Cards
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AstraReportType.entries.forEach { type ->
                    val selected = type == selectedType
                    val icon = reportTypeIcon(type)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            AstraTheme.colors.accentPrimary.copy(alpha = 0.12f)
                        } else {
                            AstraTheme.colors.recessedTrack
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) AstraTheme.colors.accentPrimary else AstraTheme.colors.recessedBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isGenerating) {
                                selectedTypeName = type.name
                                generatedReport = null
                                errorMessage = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) AstraTheme.colors.accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = type.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) AstraTheme.colors.accentPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = type.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = AstraTheme.colors.accentPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Timeframe Selector
            AstraSegmentedPicker(
                options = AstraReportTimeframe.entries,
                selectedOption = selectedTimeframe,
                optionLabel = { it.label },
                enabled = !isGenerating,
                onSelect = { tf ->
                    selectedTfName = tf.name
                    generatedReport = null
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Live Record Preview Summary
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AstraTheme.colors.recessedTrack,
                border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                val summaryLine = "${counts.mealsCount} meals · ${counts.workoutsCount} workouts · ${counts.sleepLogsCount} sleep · ${counts.weightLogsCount} weights"
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Included Records",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = summaryLine,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isGenerating) {
                ElectricSpinner(label = "Rendering vector PDF report...")
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Primary Generate CTA
            ElectricButton(
                text = if (isGenerating) "Generating PDF..." else if (generatedReport != null) "Regenerate PDF Report" else "Generate PDF Report",
                icon = Icons.Default.PictureAsPdf,
                primaryAccent = true,
                animatedGlow = !isGenerating,
                enabled = !isGenerating,
                onClick = {
                    scope.launch {
                        isGenerating = true
                        errorMessage = null
                        val result = onGeneratePdf(selectedType, selectedTimeframe)
                        isGenerating = false
                        result.onSuccess { report ->
                            generatedReport = report
                        }.onFailure { err ->
                            errorMessage = err.message ?: "Failed to generate PDF report"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Open & Share PDF actions once generated
            generatedReport?.let { pdf ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AstraTheme.colors.success.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AstraTheme.colors.success.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (pdf.savedToDownloads) {
                                "Saved to Downloads/ASTRA · ${pdf.fileName}"
                            } else {
                                "Ready · ${pdf.fileName}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ElectricButton(
                                text = "Open PDF",
                                icon = Icons.AutoMirrored.Filled.OpenInNew,
                                primaryAccent = true,
                                onClick = {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(pdf.contentUri, "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(viewIntent, "Open ASTRA PDF"))
                                    }.onFailure {
                                        errorMessage = "No PDF viewer app found on this device."
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ElectricButton(
                                text = "Share PDF",
                                icon = Icons.Default.Share,
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, pdf.contentUri)
                                        putExtra(Intent.EXTRA_SUBJECT, "ASTRA ${selectedType.title} Report")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(shareIntent, "Share PDF Report"))
                                    }.onFailure {
                                        errorMessage = "Unable to share PDF on this device."
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    }
}

private fun reportTypeIcon(type: AstraReportType): ImageVector = when (type) {
    AstraReportType.COMPLETE_PERFORMANCE -> Icons.Default.Assessment
    AstraReportType.NUTRITION_METABOLIC -> Icons.Default.Restaurant
    AstraReportType.GYM_STRENGTH -> Icons.Default.FitnessCenter
    AstraReportType.BODY_RECOVERY -> Icons.Default.SelfImprovement
}
