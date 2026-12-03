package com.astra.app.data.model

import com.astra.app.data.local.entity.TaskWithDetails
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ParsedTaskDraftSuggestion(
    val title: String,
    val inferredEpochDay: Long?,
    val inferredMinuteOfDay: Int?,
    val summaryLabel: String
)

data class TaskDraftInput(
    val editingTaskId: Long? = null,
    val title: String,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val categoryId: Long? = null,
    val dueEpochDay: Long? = null,
    val dueMinuteOfDay: Int? = null,
    val isFlagged: Boolean = false,
    val reminderOffsetMinutes: Int? = null,
    val notes: String = "",
    val parentTaskId: Long? = null,
    val subtasks: List<String> = emptyList()
)

object TaskNaturalParser {

    private val isoDateRegex = Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""")
    private val dayMonthRegex = Regex(
        """\b(\d{1,2})\s+(jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*(?:\s+(\d{4}))?\b""",
        RegexOption.IGNORE_CASE
    )
    private val monthDayRegex = Regex(
        """\b(jan|feb|mar|apr|may|jun|jul|aug|sep|sept|oct|nov|dec)[a-z]*\s+(\d{1,2})(?:st|nd|rd|th)?(?:,?\s+(\d{4}))?\b""",
        RegexOption.IGNORE_CASE
    )
    private val timeAmPmRegex = Regex(
        """\b(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm)\b""",
        RegexOption.IGNORE_CASE
    )
    private val time24Regex = Regex("""\b(?:at\s+)?([01]?\d|2[0-3]):([0-5]\d)\b""")
    private val atBareHourRegex = Regex("""\bat\s+(\d{1,2})\b""", RegexOption.IGNORE_CASE)

    fun parse(raw: String, referenceDate: LocalDate = LocalDate.now()): ParsedTaskDraftSuggestion {
        val text = raw.trim()
        if (text.isBlank()) {
            return ParsedTaskDraftSuggestion("", null, null, "")
        }
        val lower = text.lowercase(Locale.US)

        var inferredDate: LocalDate? = null

        isoDateRegex.find(text)?.let { m ->
            val y = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            val d = m.groupValues[3].toIntOrNull()
            if (y != null && mo != null && d != null) {
                runCatching { LocalDate.of(y, mo, d) }.getOrNull()?.let { inferredDate = it }
            }
        }

        if (inferredDate == null) {
            dayMonthRegex.find(text)?.let { m ->
                val d = m.groupValues[1].toIntOrNull()
                val mo = parseMonth(m.groupValues[2])
                val y = m.groupValues[3].toIntOrNull() ?: referenceDate.year
                if (d != null && mo != null) {
                    runCatching { LocalDate.of(y, mo, d) }.getOrNull()?.let { inferredDate = it }
                }
            }
        }

        if (inferredDate == null) {
            monthDayRegex.find(text)?.let { m ->
                val mo = parseMonth(m.groupValues[1])
                val d = m.groupValues[2].toIntOrNull()
                val y = m.groupValues[3].toIntOrNull() ?: referenceDate.year
                if (d != null && mo != null) {
                    runCatching { LocalDate.of(y, mo, d) }.getOrNull()?.let { inferredDate = it }
                }
            }
        }

        if (inferredDate == null) {
            inferredDate = when {
                lower.contains("tomorrow") || lower.contains("tmrw") -> referenceDate.plusDays(1)
                lower.contains("today") || lower.contains("tonight") -> referenceDate
                else -> parseWeekdayOffset(lower, referenceDate)
            }
        }

        var inferredMinute: Int? = null
        timeAmPmRegex.find(text)?.let { m ->
            val hourRaw = m.groupValues[1].toIntOrNull()
            val min = m.groupValues[2].toIntOrNull() ?: 0
            val suffix = m.groupValues[3].lowercase(Locale.US)
            if (hourRaw != null && hourRaw in 1..12 && min in 0..59) {
                val h24 = when {
                    suffix == "am" && hourRaw == 12 -> 0
                    suffix == "pm" && hourRaw < 12 -> hourRaw + 12
                    else -> hourRaw
                }
                inferredMinute = h24 * 60 + min
            }
        }

        if (inferredMinute == null) {
            time24Regex.find(text)?.let { m ->
                val h = m.groupValues[1].toIntOrNull()
                val min = m.groupValues[2].toIntOrNull()
                if (h != null && min != null && h in 0..23 && min in 0..59) {
                    inferredMinute = h * 60 + min
                }
            }
        }

        if (inferredMinute == null) {
            atBareHourRegex.find(text)?.let { m ->
                val h = m.groupValues[1].toIntOrNull()
                if (h != null && h in 1..23) {
                    val isEveningHint = lower.contains("tonight") || lower.contains("evening") || lower.contains("night")
                    val h24 = if (isEveningHint && h in 1..11) h + 12 else h
                    inferredMinute = h24 * 60
                }
            }
        }

        val epochDay = inferredDate?.toEpochDay()
        val summary = buildString {
            if (inferredDate != null) {
                append(inferredDate!!.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")))
            }
            if (inferredMinute != null) {
                if (isNotEmpty()) append(" · ")
                append(PlannerDateTime.formatTime(inferredMinute!!))
            }
        }

        return ParsedTaskDraftSuggestion(
            title = text,
            inferredEpochDay = epochDay,
            inferredMinuteOfDay = inferredMinute,
            summaryLabel = summary
        )
    }

    private fun parseMonth(token: String): Int? = when (token.lowercase(Locale.US).take(3)) {
        "jan" -> 1
        "feb" -> 2
        "mar" -> 3
        "apr" -> 4
        "may" -> 5
        "jun" -> 6
        "jul" -> 7
        "aug" -> 8
        "sep" -> 9
        "oct" -> 10
        "nov" -> 11
        "dec" -> 12
        else -> null
    }

    private fun parseWeekdayOffset(lower: String, ref: LocalDate): LocalDate? {
        val targetDow = when {
            lower.contains("monday") -> DayOfWeek.MONDAY
            lower.contains("tuesday") -> DayOfWeek.TUESDAY
            lower.contains("wednesday") -> DayOfWeek.WEDNESDAY
            lower.contains("thursday") -> DayOfWeek.THURSDAY
            lower.contains("friday") -> DayOfWeek.FRIDAY
            lower.contains("saturday") -> DayOfWeek.SATURDAY
            lower.contains("sunday") -> DayOfWeek.SUNDAY
            else -> return null
        }
        var delta = (targetDow.value - ref.dayOfWeek.value + 7) % 7
        if (delta == 0 && lower.contains("next")) delta = 7
        return ref.plusDays(delta.toLong())
    }
}

object PlannerDateTime {

    private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
    private val dateTimeShortFormatter = DateTimeFormatter.ofPattern("dd-MM")

    fun formatTime(minuteOfDay: Int): String {
        val safe = minuteOfDay.coerceIn(0, 1439)
        return LocalTime.of(safe / 60, safe % 60).format(timeFormatter).lowercase(Locale.US)
    }

    fun formatTaskSchedule(epochDay: Long?, minuteOfDay: Int?): String {
        val datePart = epochDay?.let {
            LocalDate.ofEpochDay(it).format(dateTimeShortFormatter)
        }.orEmpty()
        val timePart = minuteOfDay?.let { formatTime(it) }.orEmpty()
        return listOf(datePart, timePart).filter { it.isNotEmpty() }.joinToString(" ")
    }

    fun computeReminderAtMillis(
        dueEpochDay: Long?,
        dueMinuteOfDay: Int?,
        offsetMinutes: Int?,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long? {
        if (dueEpochDay == null || offsetMinutes == null) return null
        val localDate = LocalDate.ofEpochDay(dueEpochDay)
        val localTime = if (dueMinuteOfDay != null) {
            val safe = dueMinuteOfDay.coerceIn(0, 1439)
            LocalTime.of(safe / 60, safe % 60)
        } else {
            LocalTime.of(9, 0)
        }
        return localDate.atTime(localTime)
            .atZone(zoneId)
            .minusMinutes(offsetMinutes.toLong())
            .toInstant()
            .toEpochMilli()
    }

    fun monthGridDates(yearMonth: YearMonth): List<LocalDate> {
        val firstOfMonth = yearMonth.atDay(1)
        // Sunday-first offset: Sun=0, Mon=1, ..., Sat=6
        val leadingEmpty = firstOfMonth.dayOfWeek.value % 7
        val totalCells = ((leadingEmpty + yearMonth.lengthOfMonth() + 6) / 7) * 7
        val startDate = firstOfMonth.minusDays(leadingEmpty.toLong())
        return (0 until totalCells).map { offset -> startDate.plusDays(offset.toLong()) }
    }

    fun clampDayForMonth(selectedDate: LocalDate, targetMonth: YearMonth): LocalDate =
        targetMonth.atDay(selectedDate.dayOfMonth.coerceAtMost(targetMonth.lengthOfMonth()))

    fun filterAndSort(
        tasks: List<TaskWithDetails>,
        selectedCategoryId: Long?,
        searchQuery: String,
        sortOption: TaskSortOption
    ): List<TaskWithDetails> {
        val q = searchQuery.trim().lowercase(Locale.US)
        val filtered = tasks.filter { item ->
            val catOk = selectedCategoryId == null || item.task.categoryId == selectedCategoryId
            val queryOk = q.isEmpty() ||
                item.task.title.lowercase(Locale.US).contains(q) ||
                item.task.notes.lowercase(Locale.US).contains(q) ||
                (item.category?.name?.lowercase(Locale.US)?.contains(q) == true) ||
                item.subtasks.any { it.title.lowercase(Locale.US).contains(q) }
            catOk && queryOk
        }

        val comparator: Comparator<TaskWithDetails> = when (sortOption) {
            TaskSortOption.DUE_DATE -> compareBy<TaskWithDetails> { it.task.isCompleted }
                .thenByDescending { it.task.isFlagged }
                .thenBy { it.task.dueEpochDay ?: Long.MAX_VALUE }
                .thenBy { it.task.dueMinuteOfDay ?: Int.MAX_VALUE }
                .thenBy { it.task.priority.sortOrder }
                .thenByDescending { it.task.createdAt }
            TaskSortOption.PRIORITY -> compareBy<TaskWithDetails> { it.task.isCompleted }
                .thenBy { it.task.priority.sortOrder }
                .thenByDescending { it.task.isFlagged }
                .thenBy { it.task.dueEpochDay ?: Long.MAX_VALUE }
                .thenByDescending { it.task.createdAt }
            TaskSortOption.FLAGGED -> compareBy<TaskWithDetails> { it.task.isCompleted }
                .thenByDescending { it.task.isFlagged }
                .thenBy { it.task.dueEpochDay ?: Long.MAX_VALUE }
                .thenBy { it.task.priority.sortOrder }
            TaskSortOption.CREATED -> compareBy<TaskWithDetails> { it.task.isCompleted }
                .thenByDescending { it.task.createdAt }
            TaskSortOption.TITLE -> compareBy<TaskWithDetails> { it.task.isCompleted }
                .thenBy { it.task.title.lowercase(Locale.US) }
        }
        return filtered.sortedWith(comparator)
    }

    fun buildPrintableTaskHtml(
        items: List<TaskWithDetails>,
        filterLabel: String,
        sortOption: TaskSortOption,
        showSubtasks: Boolean,
        generatedDate: LocalDate = LocalDate.now()
    ): String {
        fun esc(s: String): String = s
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        val rowsHtml = if (items.isEmpty()) {
            "<p>No tasks match the current filter.</p>"
        } else {
            items.joinToString("\n") { entry ->
                val t = entry.task
                val status = if (t.isCompleted) "[✓]" else "[ ]"
                val flag = if (t.isFlagged) " ⚑" else ""
                val cat = entry.category?.name?.let { " • ${esc(it)}" }.orEmpty()
                val sched = formatTaskSchedule(t.dueEpochDay, t.dueMinuteOfDay)
                    .takeIf { it.isNotBlank() }
                    ?.let { " • $it" }
                    .orEmpty()
                val subsHtml = if (showSubtasks && entry.subtasks.isNotEmpty()) {
                    "<ul style='margin:4px 0 0 22px;padding:0;'>" +
                        entry.subtasks.sortedBy { it.position }.joinToString("") { sub ->
                            val sMark = if (sub.isCompleted) "✓" else "○"
                            "<li>$sMark ${esc(sub.title)}</li>"
                        } +
                        "</ul>"
                } else ""
                "<li style='margin-bottom:10px;'><b>$status ${esc(t.title)}$flag</b>" +
                    "<div style='color:#4D5B70;font-size:12px;'>Priority: ${esc(t.priority.label)}$cat$sched</div>" +
                    subsHtml +
                    "</li>"
            }.let { "<ul style='list-style:none;padding:0;'>$it</ul>" }
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <style>
                body { font-family: sans-serif; color: #162030; padding: 20px; }
                h1 { font-size: 20px; margin-bottom: 4px; }
                .meta { color: #566376; font-size: 13px; margin-bottom: 16px; }
              </style>
            </head>
            <body>
              <h1>ASTRA Tasks</h1>
              <div class="meta">Filter: ${esc(filterLabel)} · Sort: ${esc(sortOption.label)} · Items: ${items.size} · $generatedDate</div>
              $rowsHtml
            </body>
            </html>
        """.trimIndent()
    }
}
