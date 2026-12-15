package com.astra.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material3.Icon
import com.astra.app.ui.components.BentoCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.ui.theme.LocalBottomDockClearance

private data class ChangelogRelease(
    val version: String,
    val title: String,
    val highlights: List<String>
)

private val astraReleases = listOf(
    ChangelogRelease(
        version = "v0.5.0 • Phases 5–10",
        title = "Real Food & Exercise DBs, Music Bar, Visual Polish",
        highlights = listOf(
            "Open Food Facts barcode scanner (CameraX + ML Kit) & USDA FoodData Central online search with local Room caching",
            "Expanded IFCT-aligned Indian food staples (jowar bhakri, bajra, ragi, besan chilla, khichdi, soya bhurji, chaas, makhana)",
            "898-exercise offline library with equipment filters, start/peak form demos via Coil, and offline gym demo caching",
            "Universal Now Playing music mini-player bar (Spotify, YouTube Music, or any active player) pinned above bottom navigation",
            "Hydration upgrades: +100ml quick button on Today & Widget, plus daily water log entries with delete/undo",
            "Nutrition visuals: product photos, custom recipe camera/gallery photos, and semantic food category icons",
            "Scrollable Progress Hub tabs (fixing squeezed buttons) and empty/loading states across screens"
        )
    ),
    ChangelogRelease(
        version = "v0.4.0 • Phase 4",
        title = "Gemini AI Coach & Smart Logging",
        highlights = listOf(
            "AI Coach chat with smart macro-budget picks and offline fallback",
            "Natural-language & voice meal parsing (\"2 rotis and dal for lunch\")",
            "Photo-based meal calorie & macro estimation",
            "AI Weekly Deep-Dive insights"
        )
    ),
    ChangelogRelease(
        version = "v0.3.0 • Phase 3",
        title = "Productivity, XP & Home Widget",
        highlights = listOf(
            "Tasks with priorities/due dates, Goals with sub-tasks, Pomodoro focus timer, Weekly planner, Brain dump",
            "Consistency XP, Levels & 8 milestone badges",
            "Resizable Home-Screen Widget for 1-tap hydration logging"
        )
    ),
    ChangelogRelease(
        version = "v0.2.0 • Phase 2",
        title = "Mindfulness, Sleep & Forgiving Habits",
        highlights = listOf(
            "Mood/stress check-ins, animated guided breathing, calm timer, journaling & gratitude",
            "Sleep log, 7-day sleep debt tracker & evening wind-down reminders",
            "Forgiving habit streaks with resilience score and Weekly Report + CSV export"
        )
    ),
    ChangelogRelease(
        version = "v0.1.0 • Phase 1",
        title = "Core Personal OS MVP",
        highlights = listOf(
            "Personalized BMR/TDEE/BMI/Water engine and smoothed weight trend chart",
            "Indian-priority food diary, custom recipes, workout logger with PRs & rest timer"
        )
    )
)

@Composable
fun ChangelogScreen(modifier: Modifier = Modifier) {
    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NewReleases, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("What's New in ASTRA", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Shipped phases & release history",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(astraReleases) { release ->
            BentoCard(
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = release.version,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(release.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    release.highlights.forEach { bullet ->
                        Text(
                            text = "• $bullet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
