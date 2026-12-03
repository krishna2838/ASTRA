package com.astra.app.widget

enum class PlannerWidgetFamily(val title: String) {
    QUICK_TASK("Quick Task View"),
    TASK_LIST("Task List"),
    SCHEDULE_PLANNING("Schedule Planning"),
    MONTHLY_OVERVIEW("Monthly Overview")
}

enum class PlannerWidgetVariant(
    val family: PlannerWidgetFamily,
    val label: String,
    val subtitle: String,
    val defaultThemeMode: String = "LIGHT"
) {
    LITE(PlannerWidgetFamily.QUICK_TASK, "Lite", "Compact pending list & quick add"),
    TODAY_TASK(PlannerWidgetFamily.QUICK_TASK, "Today Task", "Date badge beside today's tasks"),
    TODAY_NEXT(PlannerWidgetFamily.QUICK_TASK, "Today Next", "Focus on your next task with prev/next"),

    STANDARD(PlannerWidgetFamily.TASK_LIST, "Standard", "Interactive checklist with due times"),
    WEEK(PlannerWidgetFamily.TASK_LIST, "Week", "7-day strip paired with day agenda"),

    MONTH_LIST(PlannerWidgetFamily.SCHEDULE_PLANNING, "Month List", "Mini month summary beside agenda"),
    WEEK_GRID(PlannerWidgetFamily.SCHEDULE_PLANNING, "Week Grid", "Weekly columns showing task distribution"),

    MONTHLY_DARK(PlannerWidgetFamily.MONTHLY_OVERVIEW, "Monthly Dark", "Full-month dark overview card", "DARK"),
    MONTHLY_LIGHT(PlannerWidgetFamily.MONTHLY_OVERVIEW, "Monthly Light", "Full-month light overview card", "LIGHT");

    companion object {
        fun forFamily(family: PlannerWidgetFamily): List<PlannerWidgetVariant> =
            entries.filter { it.family == family }

        fun fromName(name: String?, fallback: PlannerWidgetVariant): PlannerWidgetVariant =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}
