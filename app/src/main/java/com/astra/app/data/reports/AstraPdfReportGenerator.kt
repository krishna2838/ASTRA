package com.astra.app.data.reports

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.remote.UserSessionManager
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class GeneratedPdfReport(
    val file: File,
    val contentUri: Uri,
    val fileName: String,
    val savedToDownloads: Boolean
)

/**
 * Native A4 vector PDF renderer (`595 x 842` points) with ASTRA's custom masthead, KPI cards,
 * vector bar/line/stacked charts, striped data tables, scientific methodology box, and multi-page
 * automatic footer numbering.
 */
object AstraPdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 34f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)
    private const val FOOTER_HEIGHT = 38f
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - FOOTER_HEIGHT - 16f

    // Editorial athletic-science palette
    private val COLOR_OBSIDIAN = Color.parseColor("#0D1117")
    private val COLOR_ELECTRIC = Color.parseColor("#2563EB")
    private val COLOR_ELECTRIC_BRIGHT = Color.parseColor("#3E8EF7")
    private val COLOR_TEAL = Color.parseColor("#0EA5E9")
    private val COLOR_VIOLET = Color.parseColor("#7C3AED")
    private val COLOR_EMERALD = Color.parseColor("#10B981")
    private val COLOR_AMBER = Color.parseColor("#F59E0B")
    private val COLOR_CORAL = Color.parseColor("#EF4444")
    private val COLOR_INK = Color.parseColor("#0F172A")
    private val COLOR_SECONDARY = Color.parseColor("#475569")
    private val COLOR_MUTED = Color.parseColor("#64748B")
    private val COLOR_TINT = Color.parseColor("#F8FAFC")
    private val COLOR_BORDER = Color.parseColor("#E2E8F0")

    fun generate(
        context: Context,
        snapshot: ReportAnalyticsSnapshot,
        userId: String = UserSessionManager.getActiveUserId(context)
    ): GeneratedPdfReport {
        val doc = PdfDocument()
        val composer = PagedPdfComposer(doc, snapshot)

        composer.drawMasthead()

        when (snapshot.reportType) {
            AstraReportType.COMPLETE_PERFORMANCE -> {
                composer.drawKpiRow(
                    listOf(
                        KpiMetric(
                            label = "AVG CALORIES",
                            value = if (snapshot.daysWithFoodLogs > 0) "${fmtInt(snapshot.avgDailyCalories)} kcal" else "No data",
                            sub = snapshot.calorieAdherencePct?.let { "$it% on target" } ?: "Target ${fmtInt(snapshot.targets?.calorieTarget ?: 2000)}",
                            accent = COLOR_ELECTRIC
                        ),
                        KpiMetric(
                            label = "TRAINING",
                            value = "${snapshot.totalSessions} sessions",
                            sub = if (snapshot.totalSessions > 0) "${fmtWeight(snapshot.totalVolumeKg, snapshot.weightUnit)} vol" else "No workouts",
                            accent = COLOR_VIOLET
                        ),
                        KpiMetric(
                            label = "AVG SLEEP",
                            value = snapshot.avgSleepHours?.let { "${fmt1(it)} hrs" } ?: "No data",
                            sub = "Target ${fmt1(snapshot.sleepTargetHours)} hrs",
                            accent = COLOR_TEAL
                        ),
                        KpiMetric(
                            label = "READINESS",
                            value = snapshot.avgReadinessScore?.let { "$it%" } ?: "--",
                            sub = snapshot.habitCompletionPct?.let { "$it% habits" } ?: "Recovery index",
                            accent = statusAccent(snapshot.avgReadinessScore)
                        )
                    )
                )
                composer.drawNutritionSection()
                composer.drawGymSection(compact = true)
                composer.drawBodyAndRecoverySection()
            }

            AstraReportType.NUTRITION_METABOLIC -> {
                composer.drawKpiRow(
                    listOf(
                        KpiMetric(
                            label = "BMR / TDEE",
                            value = snapshot.roadmap?.let { "${fmtInt(it.bmr)} / ${fmtInt(it.tdee)}" } ?: "--",
                            sub = "Mifflin-St Jeor",
                            accent = COLOR_ELECTRIC
                        ),
                        KpiMetric(
                            label = "AVG INTAKE",
                            value = if (snapshot.daysWithFoodLogs > 0) "${fmtInt(snapshot.avgDailyCalories)} kcal" else "No data",
                            sub = snapshot.calorieAdherencePct?.let { "$it% adherence" } ?: "${snapshot.totalMealsLogged} meals",
                            accent = COLOR_TEAL
                        ),
                        KpiMetric(
                            label = "AVG PROTEIN",
                            value = if (snapshot.daysWithFoodLogs > 0) "${snapshot.avgDailyProteinG.roundToInt()} g/d" else "No data",
                            sub = snapshot.proteinPerKg?.let { "${fmt2(it)} g/kg" } ?: "Daily average",
                            accent = COLOR_VIOLET
                        ),
                        KpiMetric(
                            label = "HYDRATION",
                            value = if (snapshot.avgWaterMl > 0) "${fmtInt(snapshot.avgWaterMl)} ml" else "No data",
                            sub = snapshot.hydrationAdherencePct?.let { "$it% goal met" } ?: "Daily average",
                            accent = statusAccent(snapshot.hydrationAdherencePct)
                        )
                    )
                )
                composer.drawNutritionSection()
                composer.drawRoadmapSection()
            }

            AstraReportType.GYM_STRENGTH -> {
                composer.drawKpiRow(
                    listOf(
                        KpiMetric(
                            label = "SESSIONS",
                            value = snapshot.totalSessions.toString(),
                            sub = "${fmt1(snapshot.sessionsPerWeek)} / week",
                            accent = COLOR_ELECTRIC
                        ),
                        KpiMetric(
                            label = "TOTAL VOLUME",
                            value = fmtWeight(snapshot.totalVolumeKg, snapshot.weightUnit),
                            sub = "${snapshot.totalSets} working sets",
                            accent = COLOR_VIOLET
                        ),
                        KpiMetric(
                            label = "AVG DURATION",
                            value = if (snapshot.totalSessions > 0) "${snapshot.avgSessionDurationMin} min" else "--",
                            sub = "Per session",
                            accent = COLOR_TEAL
                        ),
                        KpiMetric(
                            label = "PRs LOGGED",
                            value = snapshot.personalRecords.size.toString(),
                            sub = snapshot.topExercises.firstOrNull()?.let { "Best ${fmtWeight(it.estimatedOneRmKg, snapshot.weightUnit)}" } ?: "Epley 1RM",
                            accent = COLOR_EMERALD
                        )
                    )
                )
                composer.drawGymSection(compact = false)
            }

            AstraReportType.BODY_RECOVERY -> {
                val unit = snapshot.weightUnit
                val weightDeltaStr = snapshot.weightChangeKg?.let { d ->
                    val converted = UnitConverters.displayWeight(d, unit)
                    val sign = if (converted > 0.05) "+" else ""
                    "$sign${fmt1(converted)} ${unit.label}"
                } ?: "--"
                composer.drawKpiRow(
                    listOf(
                        KpiMetric(
                            label = "CURRENT WEIGHT",
                            value = snapshot.profile?.let { fmtWeight(it.currentWeightKg, unit) } ?: "--",
                            sub = "Trend $weightDeltaStr",
                            accent = COLOR_ELECTRIC
                        ),
                        KpiMetric(
                            label = "AVG SLEEP",
                            value = snapshot.avgSleepHours?.let { "${fmt1(it)} hrs" } ?: "No data",
                            sub = "${snapshot.sleepLogsCount} nights logged",
                            accent = COLOR_TEAL
                        ),
                        KpiMetric(
                            label = "READINESS",
                            value = snapshot.avgReadinessScore?.let { "$it%" } ?: "--",
                            sub = "Period average",
                            accent = statusAccent(snapshot.avgReadinessScore)
                        ),
                        KpiMetric(
                            label = "HABITS",
                            value = snapshot.habitCompletionPct?.let { "$it%" } ?: "--",
                            sub = "${snapshot.habitRows.size} active habits",
                            accent = statusAccent(snapshot.habitCompletionPct)
                        )
                    )
                )
                composer.drawBodyAndRecoverySection()
            }
        }

        composer.drawMethodologyBox()
        composer.finishAllPagesWithFooters()

        val safeUserId = UserSessionManager.sanitizeUserId(userId)
        val dateStamp = snapshot.generatedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val fileName = "ASTRA_${snapshot.reportType.fileSlug}_$dateStamp.pdf"
        val userReportsDir = File(context.filesDir, "users/$safeUserId/reports").apply { mkdirs() }
        val localFile = File(userReportsDir, fileName)
        FileOutputStream(localFile).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        val savedToDownloads = copyPdfToDownloads(context, localFile, fileName)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", localFile)
        return GeneratedPdfReport(
            file = localFile,
            contentUri = uri,
            fileName = fileName,
            savedToDownloads = savedToDownloads
        )
    }

    private fun copyPdfToDownloads(context: Context, source: File, fileName: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ASTRA")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val destUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(destUri)?.use { out ->
                source.inputStream().use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(destUri, values, null, null)
            true
        }.getOrDefault(false)
    }

    private data class KpiMetric(
        val label: String,
        val value: String,
        val sub: String,
        val accent: Int
    )

    private class PagedPdfComposer(
        private val doc: PdfDocument,
        private val snapshot: ReportAnalyticsSnapshot
    ) {
        private val pages = mutableListOf<PdfDocument.Page>()
        private lateinit var currentPage: PdfDocument.Page
        private lateinit var canvas: Canvas
        private var cursorY = 0f

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            startNewPage(firstPage = true)
        }

        private fun drawFooter(pageNumber: Int) {
            val footerTop = PAGE_HEIGHT - FOOTER_HEIGHT
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 0.8f
            strokePaint.pathEffect = null
            canvas.drawLine(MARGIN_X, footerTop, PAGE_WIDTH - MARGIN_X, footerTop, strokePaint)

            val labelY = footerTop + 18f
            textPaint.color = COLOR_MUTED
            textPaint.textSize = 8f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("ASTRA · Personal Performance & Metabolic Report", MARGIN_X, labelY, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("${snapshot.userName} · Page $pageNumber", PAGE_WIDTH - MARGIN_X, labelY, textPaint)
        }

        private fun startNewPage(firstPage: Boolean = false) {
            if (!firstPage) {
                drawFooter(pages.size)
                doc.finishPage(currentPage)
            }
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pages.size + 1).create()
            currentPage = doc.startPage(pageInfo)
            pages.add(currentPage)
            canvas = currentPage.canvas
            fillPaint.color = Color.WHITE
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), fillPaint)

            if (firstPage) {
                cursorY = 0f
            } else {
                // Clean continuation top strip
                fillPaint.color = COLOR_OBSIDIAN
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 32f, fillPaint)
                textPaint.color = Color.WHITE
                textPaint.textSize = 9.5f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("ASTRA · ${snapshot.reportType.title} (${snapshot.rangeLabel})", MARGIN_X, 20f, textPaint)
                cursorY = 48f
            }
        }

        private fun ensureSpace(heightNeeded: Float) {
            if (cursorY + heightNeeded > BOTTOM_LIMIT) {
                startNewPage(firstPage = false)
            }
        }

        fun drawMasthead() {
            // Obsidian brand header band
            fillPaint.color = COLOR_OBSIDIAN
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 112f, fillPaint)

            // Official ASTRA geometric chevron-A + 4-point star emblem in vector Path (scaled cleanly into 24x24pt box)
            val markLeft = MARGIN_X
            val markTop = 24f
            val markSize = 24f
            val sx = markSize / 240f
            val chevron = Path().apply {
                moveTo(markLeft + 120.0f * sx, markTop + 31.4f * sx)
                lineTo(markLeft + 202.3f * sx, markTop + 161.3f * sx)
                lineTo(markLeft + 150.0f * sx, markTop + 142.6f * sx)
                lineTo(markLeft + 120.0f * sx, markTop + 92.6f * sx)
                lineTo(markLeft + 90.0f * sx, markTop + 142.6f * sx)
                lineTo(markLeft + 37.7f * sx, markTop + 161.3f * sx)
                close()
            }
            val star = Path().apply {
                moveTo(markLeft + 120.0f * sx, markTop + 120.4f * sx)
                lineTo(markLeft + 132.0f * sx, markTop + 151.4f * sx)
                lineTo(markLeft + 166.5f * sx, markTop + 164.4f * sx)
                lineTo(markLeft + 132.0f * sx, markTop + 177.4f * sx)
                lineTo(markLeft + 120.0f * sx, markTop + 208.6f * sx)
                lineTo(markLeft + 108.0f * sx, markTop + 177.4f * sx)
                lineTo(markLeft + 73.5f * sx, markTop + 164.4f * sx)
                lineTo(markLeft + 108.0f * sx, markTop + 151.4f * sx)
                close()
            }
            fillPaint.color = Color.WHITE
            canvas.drawPath(chevron, fillPaint)
            canvas.drawPath(star, fillPaint)

            // Masthead brand typography
            textPaint.color = Color.WHITE
            textPaint.textSize = 15f
            textPaint.letterSpacing = 0.16f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("ASTRA", MARGIN_X + 32f, 41f, textPaint)
            textPaint.letterSpacing = 0f

            // Report Title
            textPaint.textSize = 19f
            canvas.drawText(snapshot.reportType.title, MARGIN_X, 74f, textPaint)

            // Subtitle
            textPaint.color = Color.parseColor("#94A3B8")
            textPaint.textSize = 10f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(snapshot.reportType.subtitle, MARGIN_X, 92f, textPaint)

            // Date Range Pill (Top Right)
            val pillW = 148f
            val pillRect = RectF(PAGE_WIDTH - MARGIN_X - pillW, 24f, PAGE_WIDTH - MARGIN_X, 46f)
            fillPaint.color = Color.parseColor("#1E293B")
            canvas.drawRoundRect(pillRect, 11f, 11f, fillPaint)
            strokePaint.color = COLOR_ELECTRIC_BRIGHT
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(pillRect, 11f, 11f, strokePaint)
            textPaint.color = Color.WHITE
            textPaint.textSize = 9.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("${snapshot.timeframe.label} · ${snapshot.rangeLabel}", pillRect.centerX(), 38.5f, textPaint)

            // User Identity Strip
            fillPaint.color = COLOR_TINT
            canvas.drawRect(0f, 112f, PAGE_WIDTH.toFloat(), 150f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            canvas.drawLine(0f, 150f, PAGE_WIDTH.toFloat(), 150f, strokePaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = COLOR_INK
            textPaint.textSize = 10.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val identityLine = buildString {
                append(snapshot.userName)
                if (snapshot.userEmail.isNotBlank()) append(" (${snapshot.userEmail})")
            }
            canvas.drawText(identityLine, MARGIN_X, 128f, textPaint)

            val statsLine = snapshot.profile?.let { p ->
                val hStr = "${p.heightCm.roundToInt()} cm"
                val wStr = fmtWeight(p.currentWeightKg, snapshot.weightUnit)
                "Age ${p.age} · $hStr · $wStr · Goal: ${p.goal.label}"
            } ?: "On-device Athlete Profile"
            textPaint.color = COLOR_SECONDARY
            textPaint.textSize = 9.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(statsLine, MARGIN_X, 142f, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = COLOR_MUTED
            val genTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.US))
            canvas.drawText("Generated $genTime", PAGE_WIDTH - MARGIN_X, 135f, textPaint)

            cursorY = 166f
        }

        fun drawKpiRow(metrics: List<KpiMetric>) {
            ensureSpace(74f)
            val gap = 10f
            val cardW = (CONTENT_WIDTH - gap * (metrics.size - 1)) / metrics.size
            val cardH = 62f

            metrics.forEachIndexed { idx, m ->
                val left = MARGIN_X + idx * (cardW + gap)
                val rect = RectF(left, cursorY, left + cardW, cursorY + cardH)
                fillPaint.color = Color.WHITE
                canvas.drawRoundRect(rect, 10f, 10f, fillPaint)
                strokePaint.color = COLOR_BORDER
                strokePaint.strokeWidth = 1f
                canvas.drawRoundRect(rect, 10f, 10f, strokePaint)

                // Top accent pill bar inside card
                fillPaint.color = m.accent
                canvas.drawRoundRect(RectF(left + 10f, cursorY + 8f, left + 34f, cursorY + 11f), 2f, 2f, fillPaint)

                textPaint.textAlign = Paint.Align.LEFT
                textPaint.color = COLOR_MUTED
                textPaint.textSize = 8f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(m.label, left + 10f, cursorY + 23f, textPaint)

                textPaint.color = COLOR_INK
                textPaint.textSize = 13.5f
                canvas.drawText(truncateText(m.value, 16), left + 10f, cursorY + 41f, textPaint)

                textPaint.color = COLOR_SECONDARY
                textPaint.textSize = 8.5f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(truncateText(m.sub, 20), left + 10f, cursorY + 54f, textPaint)
            }
            cursorY += cardH + 16f
        }

        fun drawSectionHeader(title: String, subtitle: String? = null) {
            ensureSpace(34f)
            fillPaint.color = COLOR_ELECTRIC
            canvas.drawRect(MARGIN_X, cursorY + 2f, MARGIN_X + 3.5f, cursorY + 16f, fillPaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = COLOR_INK
            textPaint.textSize = 13f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(title, MARGIN_X + 10f, cursorY + 14f, textPaint)

            if (!subtitle.isNullOrBlank()) {
                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.color = COLOR_MUTED
                textPaint.textSize = 9f
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(subtitle, PAGE_WIDTH - MARGIN_X, cursorY + 13.5f, textPaint)
            }
            cursorY += 24f
        }

        fun drawEmptyCallout(message: String) {
            ensureSpace(38f)
            val rect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 30f)
            fillPaint.color = COLOR_TINT
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(rect, 8f, 8f, strokePaint)

            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = COLOR_MUTED
            textPaint.textSize = 9.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(message, rect.centerX(), cursorY + 18.5f, textPaint)
            cursorY += 40f
        }

        fun drawBarChartWithTarget(
            title: String,
            bars: List<Pair<String, Float>>,
            targetValue: Float?,
            targetLabel: String,
            barColor: Int
        ) {
            ensureSpace(148f)
            val boxH = 136f
            val boxRect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + boxH)
            fillPaint.color = COLOR_TINT
            canvas.drawRoundRect(boxRect, 10f, 10f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(boxRect, 10f, 10f, strokePaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = COLOR_INK
            textPaint.textSize = 10f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(title, MARGIN_X + 12f, cursorY + 18f, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = COLOR_MUTED
            textPaint.textSize = 8.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(targetLabel, PAGE_WIDTH - MARGIN_X - 12f, cursorY + 18f, textPaint)

            val chartTop = cursorY + 30f
            val chartBottom = cursorY + boxH - 22f
            val chartH = chartBottom - chartTop
            val chartLeft = MARGIN_X + 14f
            val chartRight = PAGE_WIDTH - MARGIN_X - 14f
            val chartW = chartRight - chartLeft

            val maxVal = max(bars.maxOfOrNull { it.second } ?: 0f, targetValue ?: 0f).coerceAtLeast(1f)

            // Baseline
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            strokePaint.pathEffect = null
            canvas.drawLine(chartLeft, chartBottom, chartRight, chartBottom, strokePaint)

            // Dashed target reference line
            if (targetValue != null && targetValue > 0f) {
                val targetY = chartBottom - ((targetValue / maxVal) * chartH).coerceIn(0f, chartH)
                strokePaint.color = COLOR_AMBER
                strokePaint.strokeWidth = 1.2f
                strokePaint.pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
                canvas.drawLine(chartLeft, targetY, chartRight, targetY, strokePaint)
                strokePaint.pathEffect = null
            }

            if (bars.isNotEmpty()) {
                val slotW = chartW / bars.size
                val barW = minOf(22f, slotW * 0.56f)
                bars.forEachIndexed { idx, (lbl, value) ->
                    val cx = chartLeft + slotW * idx + slotW / 2f
                    val h = ((value / maxVal) * chartH).coerceIn(0f, chartH)
                    fillPaint.color = if (value > 0f) barColor else COLOR_BORDER
                    val bTop = if (value > 0f) minOf(chartBottom - 3f, chartBottom - h) else chartBottom - 2f
                    canvas.drawRoundRect(
                        RectF(cx - barW / 2f, bTop, cx + barW / 2f, chartBottom),
                        3f,
                        3f,
                        fillPaint
                    )
                    textPaint.textAlign = Paint.Align.CENTER
                    textPaint.color = COLOR_MUTED
                    textPaint.textSize = 7.5f
                    if (bars.size <= 10 || idx % 2 == 0 || idx == bars.lastIndex) {
                        canvas.drawText(lbl, cx, chartBottom + 13f, textPaint)
                    }
                }
            }
            cursorY += boxH + 12f
        }

        fun drawMacroSplitBar() {
            val total = snapshot.macroProteinPct + snapshot.macroCarbsPct + snapshot.macroFatPct
            if (total <= 0) return
            ensureSpace(58f)
            val rect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + 48f)
            fillPaint.color = COLOR_TINT
            canvas.drawRoundRect(rect, 10f, 10f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(rect, 10f, 10f, strokePaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = COLOR_INK
            textPaint.textSize = 9.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Average Macro Energy Split", MARGIN_X + 12f, cursorY + 16f, textPaint)

            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.color = COLOR_SECONDARY
            textPaint.textSize = 8.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(
                "P ${snapshot.macroProteinPct}% · C ${snapshot.macroCarbsPct}% · F ${snapshot.macroFatPct}%",
                PAGE_WIDTH - MARGIN_X - 12f,
                cursorY + 16f,
                textPaint
            )

            val barLeft = MARGIN_X + 12f
            val barRight = PAGE_WIDTH - MARGIN_X - 12f
            val barW = barRight - barLeft
            val barTop = cursorY + 25f
            val barBot = cursorY + 36f
            val pW = barW * (snapshot.macroProteinPct / 100f)
            val cW = barW * (snapshot.macroCarbsPct / 100f)

            fillPaint.color = COLOR_ELECTRIC
            canvas.drawRect(barLeft, barTop, barLeft + pW, barBot, fillPaint)
            fillPaint.color = COLOR_TEAL
            canvas.drawRect(barLeft + pW, barTop, barLeft + pW + cW, barBot, fillPaint)
            fillPaint.color = COLOR_VIOLET
            canvas.drawRect(barLeft + pW + cW, barTop, barRight, barBot, fillPaint)

            cursorY += 58f
        }

        fun drawWeightLineChart() {
            if (snapshot.weightPoints.size < 2) return
            ensureSpace(140f)
            val boxH = 128f
            val rect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + boxH)
            fillPaint.color = COLOR_TINT
            canvas.drawRoundRect(rect, 10f, 10f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(rect, 10f, 10f, strokePaint)

            val unit = snapshot.weightUnit
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = COLOR_INK
            textPaint.textSize = 10f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Body Weight Trend (${unit.label})", MARGIN_X + 12f, cursorY + 18f, textPaint)

            val chartTop = cursorY + 30f
            val chartBottom = cursorY + boxH - 22f
            val chartLeft = MARGIN_X + 18f
            val chartRight = PAGE_WIDTH - MARGIN_X - 18f
            val chartH = chartBottom - chartTop
            val chartW = chartRight - chartLeft

            val targetDisplay = snapshot.profile?.targetWeightKg?.let { UnitConverters.displayWeight(it, unit).toFloat() }
            val pts = snapshot.weightPoints.map { it.label to UnitConverters.displayWeight(it.weightKg, unit).toFloat() }
            val minW = minOf(pts.minOf { it.second }, targetDisplay ?: Float.MAX_VALUE) - 1f
            val maxW = maxOf(pts.maxOf { it.second }, targetDisplay ?: Float.MIN_VALUE) + 1f
            val span = (maxW - minW).coerceAtLeast(1f)

            if (targetDisplay != null) {
                val ty = chartBottom - ((targetDisplay - minW) / span) * chartH
                strokePaint.color = COLOR_EMERALD
                strokePaint.strokeWidth = 1.1f
                strokePaint.pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
                canvas.drawLine(chartLeft, ty, chartRight, ty, strokePaint)
                strokePaint.pathEffect = null
            }

            val linePath = Path()
            pts.forEachIndexed { idx, (_, w) ->
                val x = chartLeft + (idx.toFloat() / max(1, pts.lastIndex)) * chartW
                val y = chartBottom - ((w - minW) / span) * chartH
                if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
            }
            strokePaint.color = COLOR_ELECTRIC
            strokePaint.strokeWidth = 2f
            canvas.drawPath(linePath, strokePaint)

            pts.forEachIndexed { idx, (lbl, w) ->
                val x = chartLeft + (idx.toFloat() / max(1, pts.lastIndex)) * chartW
                val y = chartBottom - ((w - minW) / span) * chartH
                fillPaint.color = COLOR_ELECTRIC
                canvas.drawCircle(x, y, 3f, fillPaint)
                if (idx == 0 || idx == pts.lastIndex || pts.size <= 7) {
                    textPaint.textAlign = Paint.Align.CENTER
                    textPaint.color = COLOR_MUTED
                    textPaint.textSize = 7.5f
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    canvas.drawText(lbl, x, chartBottom + 13f, textPaint)
                }
            }
            cursorY += boxH + 12f
        }

        fun drawTable(
            headers: List<String>,
            columnWeights: List<Float>,
            rightAlignFromCol: Int,
            rows: List<List<String>>
        ) {
            if (rows.isEmpty()) return
            val rowH = 21f
            val totalWeight = columnWeights.sum().coerceAtLeast(1f)
            val colWidths = columnWeights.map { (it / totalWeight) * (CONTENT_WIDTH - 16f) }

            fun drawHeaderRow() {
                ensureSpace(rowH + rowH)
                fillPaint.color = COLOR_OBSIDIAN
                canvas.drawRoundRect(RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + rowH), 6f, 6f, fillPaint)
                var x = MARGIN_X + 8f
                headers.forEachIndexed { colIdx, h ->
                    textPaint.color = Color.WHITE
                    textPaint.textSize = 8.5f
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    val w = colWidths[colIdx]
                    if (colIdx >= rightAlignFromCol) {
                        textPaint.textAlign = Paint.Align.RIGHT
                        canvas.drawText(h, x + w - 4f, cursorY + 13.5f, textPaint)
                    } else {
                        textPaint.textAlign = Paint.Align.LEFT
                        canvas.drawText(h, x + 4f, cursorY + 13.5f, textPaint)
                    }
                    x += w
                }
                cursorY += rowH
            }

            drawHeaderRow()
            rows.forEachIndexed { rIdx, row ->
                if (cursorY + rowH > BOTTOM_LIMIT) {
                    startNewPage(firstPage = false)
                    drawHeaderRow()
                }
                if (rIdx % 2 == 1) {
                    fillPaint.color = COLOR_TINT
                    canvas.drawRect(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + rowH, fillPaint)
                }
                strokePaint.color = COLOR_BORDER
                strokePaint.strokeWidth = 0.6f
                canvas.drawLine(MARGIN_X, cursorY + rowH, PAGE_WIDTH - MARGIN_X, cursorY + rowH, strokePaint)

                var x = MARGIN_X + 8f
                row.forEachIndexed { colIdx, cell ->
                    textPaint.color = if (colIdx == 0) COLOR_INK else COLOR_SECONDARY
                    textPaint.textSize = 8.8f
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, if (colIdx == 0) Typeface.BOLD else Typeface.NORMAL)
                    val w = colWidths[colIdx]
                    val maxChars = (w / 4.8f).toInt().coerceAtLeast(6)
                    val safeCell = truncateText(cell, maxChars)
                    if (colIdx >= rightAlignFromCol) {
                        textPaint.textAlign = Paint.Align.RIGHT
                        canvas.drawText(safeCell, x + w - 4f, cursorY + 13.5f, textPaint)
                    } else {
                        textPaint.textAlign = Paint.Align.LEFT
                        canvas.drawText(safeCell, x + 4f, cursorY + 13.5f, textPaint)
                    }
                    x += w
                }
                cursorY += rowH
            }
            cursorY += 12f
        }

        fun drawNutritionSection() {
            drawSectionHeader("Nutrition & Hydration", "${snapshot.totalMealsLogged} meals logged")
            if (snapshot.daysWithFoodLogs == 0 && snapshot.avgWaterMl == 0) {
                drawEmptyCallout("No meals or water logged in this period.")
                return
            }
            val calGoal = snapshot.targets?.calorieTarget?.toFloat() ?: 2000f
            drawBarChartWithTarget(
                title = "Daily Calorie Intake vs. Target",
                bars = snapshot.dailyCalorieBars.map { it.label to it.calories.toFloat() },
                targetValue = calGoal,
                targetLabel = "Target: ${fmtInt(calGoal.roundToInt())} kcal",
                barColor = COLOR_ELECTRIC
            )
            drawMacroSplitBar()
            if (snapshot.topFoods.isNotEmpty()) {
                drawTable(
                    headers = listOf("Top Logged Foods", "Logs", "Avg kcal", "Avg Protein"),
                    columnWeights = listOf(3.2f, 0.8f, 1.1f, 1.1f),
                    rightAlignFromCol = 1,
                    rows = snapshot.topFoods.map { row ->
                        listOf(
                            row.foodName,
                            "${row.count}x",
                            "${row.avgCalories} kcal",
                            "${row.avgProteinG.roundToInt()} g"
                        )
                    }
                )
            }
        }

        fun drawRoadmapSection() {
            val plan = snapshot.roadmap ?: return
            drawSectionHeader("Goal Roadmap Milestones", "${plan.track.label} · ${plan.steps.size} steps")
            drawTable(
                headers = listOf("Milestone", "Window", "Target Wt", "Daily Target"),
                columnWeights = listOf(2.4f, 1.2f, 1.2f, 1.8f),
                rightAlignFromCol = 2,
                rows = plan.steps.map { s ->
                    val badge = when {
                        s.isCompleted -> "✓ "
                        s.isCurrent -> "▶ "
                        else -> ""
                    }
                    listOf(
                        "$badge${s.title}",
                        s.weekRangeLabel,
                        fmtWeight(s.targetWeightKg, snapshot.weightUnit),
                        "${s.dailyCalories} kcal · ${s.proteinG}g P"
                    )
                }
            )
        }

        fun drawGymSection(compact: Boolean) {
            drawSectionHeader("Gym & Strength Performance", "${snapshot.totalSessions} sessions")
            if (snapshot.totalSessions == 0) {
                drawEmptyCallout("No completed workout sessions logged in this period.")
                return
            }
            if (snapshot.weeklyVolumeBars.isNotEmpty()) {
                val unit = snapshot.weightUnit
                drawBarChartWithTarget(
                    title = "Weekly Training Volume (${unit.label})",
                    bars = snapshot.weeklyVolumeBars.map {
                        it.label to UnitConverters.displayWeight(it.volumeKg, unit).toFloat()
                    },
                    targetValue = null,
                    targetLabel = "${snapshot.totalSets} total sets",
                    barColor = COLOR_VIOLET
                )
            }
            if (snapshot.topExercises.isNotEmpty()) {
                drawTable(
                    headers = listOf("Top Exercises", "Best Set", "Est. 1RM", "Sets"),
                    columnWeights = listOf(2.8f, 1.3f, 1.3f, 0.7f),
                    rightAlignFromCol = 1,
                    rows = snapshot.topExercises.take(if (compact) 5 else 8).map { ex ->
                        listOf(
                            ex.exerciseName,
                            ex.bestSetLabel,
                            fmtWeight(ex.estimatedOneRmKg, snapshot.weightUnit),
                            ex.totalSets.toString()
                        )
                    }
                )
            }
            if (!compact && snapshot.personalRecords.isNotEmpty()) {
                drawTable(
                    headers = listOf("Personal Records", "Highlight", "1RM"),
                    columnWeights = listOf(2.6f, 2.0f, 1.2f),
                    rightAlignFromCol = 2,
                    rows = snapshot.personalRecords.map { pr ->
                        listOf(pr.exerciseName, pr.detail, fmtWeight(pr.estimatedOneRmKg, snapshot.weightUnit))
                    }
                )
            }
            if (!compact && snapshot.sessionLog.isNotEmpty()) {
                val dateFmt = DateTimeFormatter.ofPattern("d MMM", Locale.US)
                drawTable(
                    headers = listOf("Workout Session", "Date", "Duration", "Volume"),
                    columnWeights = listOf(2.6f, 1.0f, 1.0f, 1.2f),
                    rightAlignFromCol = 2,
                    rows = snapshot.sessionLog.map { sess ->
                        listOf(
                            sess.title,
                            LocalDate.ofEpochDay(sess.epochDay).format(dateFmt),
                            "${sess.durationMinutes} min",
                            fmtWeight(sess.volumeKg, snapshot.weightUnit)
                        )
                    }
                )
            }
        }

        fun drawBodyAndRecoverySection() {
            drawSectionHeader("Body, Sleep & Recovery", "${snapshot.sleepLogsCount} sleep logs")
            if (snapshot.weightPoints.size >= 2) {
                drawWeightLineChart()
            }
            if (snapshot.sleepBars.isNotEmpty()) {
                drawBarChartWithTarget(
                    title = "Nightly Sleep Duration (Hours)",
                    bars = snapshot.sleepBars.map { it.label to it.hours.toFloat() },
                    targetValue = snapshot.sleepTargetHours.toFloat(),
                    targetLabel = "Target: ${fmt1(snapshot.sleepTargetHours)} hrs",
                    barColor = COLOR_TEAL
                )
            } else if (snapshot.weightPoints.isEmpty() && snapshot.habitRows.isEmpty()) {
                drawEmptyCallout("No body weight, sleep, or habit entries logged in this period.")
                return
            }
            if (snapshot.habitRows.isNotEmpty()) {
                drawTable(
                    headers = listOf("Daily Habit", "Completed Days", "Consistency"),
                    columnWeights = listOf(3.2f, 1.4f, 1.2f),
                    rightAlignFromCol = 1,
                    rows = snapshot.habitRows.map { h ->
                        listOf(h.title, "${h.completedDays} / ${h.totalWindowDays}", "${h.ratePct}%")
                    }
                )
            }
        }

        fun drawMethodologyBox() {
            ensureSpace(58f)
            val formulaLine = when (snapshot.reportType) {
                AstraReportType.COMPLETE_PERFORMANCE ->
                    "BMR via Mifflin-St Jeor (1990) · Estimated 1RM via Epley Equation · Readiness blends sleep, training strain, water & habits."
                AstraReportType.NUTRITION_METABOLIC ->
                    "BMR via Mifflin-St Jeor (1990) · TDEE scaled by activity level · Hydration benchmark 37.5 ml/kg + activity adjustment."
                AstraReportType.GYM_STRENGTH ->
                    "Estimated 1RM via Epley Formula: Weight × (1 + Reps / 30) · Volume calculated across completed working sets."
                AstraReportType.BODY_RECOVERY ->
                    "Sleep inferred from nighttime inactivity + manual entries · Readiness tracks sleep (35%), recovery (25%), hydration (20%), habits (20%)."
            }
            val boxH = 44f
            val rect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + boxH)
            fillPaint.color = COLOR_TINT
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(rect, 8f, 8f, strokePaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = COLOR_INK
            textPaint.textSize = 8.5f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("SCIENTIFIC METHODOLOGY & DATA INTEGRITY", MARGIN_X + 10f, cursorY + 15f, textPaint)

            textPaint.color = COLOR_SECONDARY
            textPaint.textSize = 8f
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(truncateText(formulaLine, 108), MARGIN_X + 10f, cursorY + 28f, textPaint)
            canvas.drawText("Generated directly from your isolated on-device ASTRA database.", MARGIN_X + 10f, cursorY + 38f, textPaint)
            cursorY += boxH + 8f
        }

        fun finishAllPagesWithFooters() {
            drawFooter(pages.size)
            doc.finishPage(currentPage)
        }

        private fun truncateText(text: String, maxChars: Int): String =
            if (text.length <= maxChars) text else text.take((maxChars - 1).coerceAtLeast(1)) + "…"
    }

    private fun statusAccent(pct: Int?): Int = when {
        pct == null -> COLOR_MUTED
        pct >= 75 -> COLOR_EMERALD
        pct >= 50 -> COLOR_AMBER
        else -> COLOR_CORAL
    }

    private fun fmtInt(v: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(v)
    private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
    private fun fmt2(v: Double): String = String.format(Locale.US, "%.2f", v)

    private fun fmtWeight(kg: Double, unit: WeightUnit): String {
        val v = UnitConverters.displayWeight(kg, unit)
        val rounded = if (abs(v) >= 100.0) fmtInt(v.roundToInt()) else fmt1(v)
        return "$rounded ${unit.label}"
    }
}
