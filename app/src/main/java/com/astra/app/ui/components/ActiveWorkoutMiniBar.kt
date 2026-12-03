package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.ui.theme.AstraNavBarBackground
import com.astra.app.ui.theme.AstraOnSurfaceVariant
import com.astra.app.ui.theme.AstraOutline
import com.astra.app.ui.theme.AstraPrimary
import com.astra.app.ui.theme.AstraPrimaryContainerDark
import kotlinx.coroutines.delay

/**
 * Slim active-workout bar pinned above the bottom navigation bar across every tab
 * whenever a workout session is in progress and minimized (mirrors NowPlayingMiniBar).
 */
@Composable
fun ActiveWorkoutMiniBar(
    session: WorkoutSessionEntity,
    currentExerciseName: String,
    setsCount: Int,
    onExpand: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember(session.id) { mutableLongStateOf(System.currentTimeMillis()) }
    var showDiscardConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(session.id) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val elapsedSec = ((nowMillis - session.startedAt) / 1000L).coerceAtLeast(0L)
    val mins = elapsedSec / 60L
    val secs = elapsedSec % 60L
    val elapsedText = "${mins}m ${secs.toString().padStart(2, '0')}s"

    Surface(
        tonalElevation = 0.dp,
        color = AstraNavBarBackground,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onExpand)
    ) {
        Column {
            HorizontalDivider(color = AstraOutline, thickness = 0.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = AstraPrimaryContainerDark,
                    border = BorderStroke(1.dp, AstraPrimary.copy(alpha = 0.45f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = AstraPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentExerciseName.ifBlank { session.title },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$elapsedText · $setsCount sets · Tap to resume",
                        style = MaterialTheme.typography.labelMedium,
                        color = AstraPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onExpand,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expand workout",
                        tint = AstraPrimary
                    )
                }
                IconButton(
                    onClick = { showDiscardConfirm = true },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Discard workout",
                        tint = AstraOnSurfaceVariant
                    )
                }
            }
        }
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("Discard active workout?") },
            text = {
                Text("This will remove \"${session.title}\" and any sets logged in this session.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirm = false
                        onDiscard()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text("Keep Going")
                }
            }
        )
    }
}
