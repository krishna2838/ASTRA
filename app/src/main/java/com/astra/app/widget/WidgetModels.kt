package com.astra.app.widget

enum class AstraWidgetKind(
    val title: String,
    val sizeLabel: String,
    val description: String
) {
    QUICK_ACTIONS(
        title = "Quick Actions",
        sizeLabel = "4×1",
        description = "1-tap +250 ml water, Scan barcode, + Task overlay, and Workout launcher"
    ),
    WATER(
        title = "Hydration",
        sizeLabel = "2×2",
        description = "Today's water intake bar with direct +250 ml and +500 ml logging"
    ),
    TODAY_TASKS(
        title = "Today's Tasks",
        sizeLabel = "4×2",
        description = "Live pending tasks with home-screen checkboxes and + quick capture"
    ),
    DAILY_SNAPSHOT(
        title = "Daily Snapshot",
        sizeLabel = "4×2",
        description = "2×2 bento summary of Calories Left, Protein Left, Water, and Readiness"
    );

    companion object {
        fun fromName(name: String?, fallback: AstraWidgetKind = QUICK_ACTIONS): AstraWidgetKind =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}
