package com.astra.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.electric.ElectricMeterBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import kotlin.math.roundToInt

@Composable
fun GamificationScreen(
    state: AstraUiState,
    modifier: Modifier = Modifier
) {
    val g = state.gamification ?: return
    val levelProgress = if (g.xpPerLevel > 0) g.xpIntoLevel.toFloat() / g.xpPerLevel.toFloat() else 0f

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BentoCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Level ${g.level} • ${g.rankTitle}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${g.totalXp} Total XP • ${g.unlockedCount}/${g.badges.size} Badges",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = AstraTheme.colors.prAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    ElectricMeterBar(
                        label = "Level Progress",
                        valueText = "${(levelProgress.coerceIn(0f, 1f) * 100f).roundToInt()}%",
                        progress = levelProgress.coerceIn(0f, 1f)
                    )
                    Text(
                        text = "${g.xpIntoLevel} / ${g.xpPerLevel} XP to Level ${g.level + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        item {
            Text(
                text = "Earned through daily consistency across workouts, nutrition, habits, sleep, mood, and focus blocks.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Text("Milestone Badges", style = MaterialTheme.typography.titleLarge)
        }

        items(g.badges, key = { it.id }) { badge ->
            BentoCard(
                cornerRadius = 18.dp,
                contentPadding = 14.dp,
                containerColor = if (badge.unlocked) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (badge.unlocked) AstraTheme.colors.prAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (badge.unlocked) "Unlocked • ${badge.progressLabel}" else "Progress: ${badge.progressLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (badge.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
