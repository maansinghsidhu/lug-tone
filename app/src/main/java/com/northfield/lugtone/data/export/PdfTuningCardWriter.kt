package com.northfield.lugtone.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.KitIntervalRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Renders a branded studio/backline PDF tuning card for the active kit.
 */
object PdfTuningCardWriter {

    suspend fun writeKitPdf(
        context: Context,
        kit: DrumKit,
        intervals: List<KitIntervalRow>,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = kit.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
            val outFile = File(exportDir, "LugTone_${safeName}.pdf")

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val bgPaint = Paint().apply { color = Color.parseColor("#F5F3EE") }
            canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

            val headerPaint = Paint().apply { color = Color.parseColor("#131417") }
            canvas.drawRect(0f, 0f, 595f, 96f, headerPaint)

            val accentPaint = Paint().apply { color = Color.parseColor("#D4511E") }
            canvas.drawRect(0f, 96f, 595f, 102f, accentPaint)

            val titlePaint = Paint().apply {
                color = Color.parseColor("#EFECE6")
                textSize = 22f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#B8BCC6")
                textSize = 11f
                isAntiAlias = true
            }
            canvas.drawText("LUGTONE · STUDIO TUNING CARD", 36f, 44f, titlePaint)
            canvas.drawText("${kit.name}  |  ${kit.venue}  |  ${kit.genre}", 36f, 70f, subPaint)

            val colPaint = Paint().apply {
                color = Color.parseColor("#16171B")
                textSize = 12f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
            val rowPaint = Paint().apply {
                color = Color.parseColor("#16171B")
                textSize = 11f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }
            val dividerPaint = Paint().apply {
                color = Color.parseColor("#D6D0C4")
                strokeWidth = 1f
            }

            var y = 140f
            canvas.drawText("SHELL          LUGS   BATTER     RESO       RATIO    NOTE", 36f, y, colPaint)
            y += 10f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 22f

            val intervalById = intervals.associateBy { it.shellId }
            kit.shells.sortedBy { it.sortOrder }.forEach { shell ->
                val row = intervalById[shell.id]
                val line = String.format(
                    Locale.US,
                    "%-14s %-6d %-10s %-10s %-8s %s",
                    shell.name.take(14),
                    shell.lugCount,
                    String.format(Locale.US, "%.1f Hz", shell.batterTargetHz),
                    String.format(Locale.US, "%.1f Hz", shell.resoTargetHz),
                    String.format(Locale.US, "%.2fx", row?.ratioAssessment?.ratio ?: 1.0),
                    row?.nearestNote ?: "--",
                )
                canvas.drawText(line, 36f, y, rowPaint)
                y += 14f
                val lugSummary = "  Batter lugs: " + shell.batterLugsHz.mapIndexed { idx, hz ->
                    "#${idx + 1}:${hz?.let { String.format(Locale.US, "%.1f", it) } ?: "--"}"
                }.joinToString(" ")
                canvas.drawText(lugSummary.take(78), 36f, y, subPaint.apply { color = Color.parseColor("#4A4D56") })
                y += 24f
            }

            canvas.drawText(
                "Generated offline by LugTone (Northfield Software LTD)",
                36f,
                806f,
                subPaint,
            )

            doc.finishPage(page)
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
            doc.close()
            outFile
        }
    }
}
