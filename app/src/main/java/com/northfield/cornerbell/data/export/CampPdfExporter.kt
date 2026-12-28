package com.northfield.cornerbell.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.cornerbell.domain.model.CampSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CampPdfExporter(private val context: Context) {
    suspend fun exportReadinessReport(
        sessions: List<CampSession>,
        athleteTitle: String = "CornerBell Fight Camp",
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "cornerbell-readiness-${System.currentTimeMillis()}.pdf")
            val pdf = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas

                val headerPaint = Paint().apply {
                    color = Color.rgb(20, 20, 24)
                    style = Paint.Style.FILL
                }
                canvas.drawRect(0f, 0f, 595f, 110f, headerPaint)

                val accentPaint = Paint().apply {
                    color = Color.rgb(220, 38, 38)
                    style = Paint.Style.FILL
                }
                canvas.drawRect(0f, 104f, 595f, 110f, accentPaint)

                val titlePaint = Paint().apply {
                    color = Color.WHITE
                    textSize = 24f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                canvas.drawText("CORNERBELL // FIGHT CAMP READINESS", 36f, 48f, titlePaint)

                val subPaint = Paint().apply {
                    color = Color.rgb(250, 204, 21)
                    textSize = 12f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                }
                val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                canvas.drawText("$athleteTitle  |  Generated ${dateFmt.format(Date())}", 36f, 78f, subPaint)

                val totalRounds = sessions.sumOf { it.roundsCompleted }
                val totalMinutes = sessions.sumOf { it.totalWorkSeconds } / 60
                val avgRpe = if (sessions.isEmpty()) {
                    0.0
                } else {
                    sessions.map { it.rpe }.average()
                }
                val totalCombos = sessions.sumOf { it.combosCalled }

                val bodyBold = Paint().apply {
                    color = Color.rgb(20, 20, 24)
                    textSize = 13f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                val bodyText = Paint().apply {
                    color = Color.rgb(55, 55, 62)
                    textSize = 11f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                }

                var y = 148f
                canvas.drawText("CAMP SUMMARY", 36f, y, bodyBold)
                y += 24f
                canvas.drawText("Sessions Logged: ${sessions.size}   |   Total Rounds: $totalRounds", 36f, y, bodyText)
                y += 18f
                val avgRpeFmt = String.format(Locale.US, "%.1f", avgRpe)
                canvas.drawText(
                    "Work Volume: $totalMinutes min   |   Avg RPE: $avgRpeFmt/10   |   Combos: $totalCombos",
                    36f,
                    y,
                    bodyText,
                )

                y += 34f
                canvas.drawText("RECENT DRILL & SPARRING LOGS", 36f, y, bodyBold)
                y += 22f

                val shortDate = SimpleDateFormat("MM-dd", Locale.US)
                for (session in sessions.take(22)) {
                    val line = "${shortDate.format(Date(session.timestampEpochMs))}  " +
                        "${session.presetName.take(22).padEnd(22)}  " +
                        "${session.roundsCompleted}R  " +
                        "RPE ${session.rpe}/10  " +
                        "${session.tempoBpm}BPM"
                    canvas.drawText(line, 36f, y, bodyText)
                    y += 18f
                    if (y > 800f) break
                }

                pdf.finishPage(page)
                FileOutputStream(file).use { out ->
                    pdf.writeTo(out)
                }
            } finally {
                runCatching { pdf.close() }
            }
            if (!file.exists() || file.length() < 32L) {
                file.writeBytes(buildFallbackPdfBytes(athleteTitle, sessions))
            }
            file
        }.recoverCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fallbackFile = File(exportDir, "cornerbell-readiness-${System.currentTimeMillis()}.pdf")
            fallbackFile.writeBytes(buildFallbackPdfBytes(athleteTitle, sessions))
            fallbackFile
        }
    }

    private fun buildFallbackPdfBytes(
        athleteTitle: String,
        sessions: List<CampSession>,
    ): ByteArray {
        val totalRounds = sessions.sumOf { it.roundsCompleted }
        val totalMinutes = sessions.sumOf { it.totalWorkSeconds } / 60
        val avgRpe = if (sessions.isEmpty()) 0.0 else sessions.map { it.rpe }.average()
        val safeTitle = athleteTitle.replace("(", "[").replace(")", "]")
        val summary = "CornerBell Readiness - $safeTitle - Sessions: ${sessions.size}, " +
            "Rounds: $totalRounds, Minutes: $totalMinutes, AvgRPE: ${String.format(Locale.US, "%.1f", avgRpe)}"
        val streamContent = "BT /F1 12 Tf 40 780 Td ($summary) Tj ET"
        val pdfBody = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
            append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R ")
            append("/Resources << /Font << /F1 5 0 R >> >> >> endobj\n")
            append("4 0 obj << /Length ${streamContent.length} >> stream\n")
            append("$streamContent\nendstream endobj\n")
            append("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
            append("trailer << /Root 1 0 R >>\n%%EOF\n")
        }
        return pdfBody.toByteArray(Charsets.US_ASCII)
    }
}
