package com.almizan.lawfirm.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.data.local.entity.DocumentEntity
import com.almizan.lawfirm.data.local.entity.PaymentEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfReportGenerator {

    fun generateAndShareCaseReport(
        context: Context,
        caseItem: CaseEntity,
        sessions: List<SessionEntity>,
        payments: List<PaymentEntity>,
        documents: List<DocumentEntity>
    ) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val contentWidth = (pageWidth - 2 * margin).toInt()

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas: Canvas = page.canvas

        val navyColor = Color.parseColor("#1A237E")
        val goldColor = Color.parseColor("#C5A059")
        val darkText = Color.parseColor("#121621")
        val mutedText = Color.parseColor("#5A6275")

        val headerBgPaint = Paint().apply { color = navyColor }
        val goldLinePaint = Paint().apply { color = goldColor; strokeWidth = 3f }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5C98B")
            textSize = 12f
            textAlign = Paint.Align.RIGHT
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyColor
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 11f
            textAlign = Paint.Align.LEFT
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 10f
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 95f, headerBgPaint)
        canvas.drawLine(0f, 95f, pageWidth.toFloat(), 95f, goldLinePaint)
        canvas.drawText("مكتب الميزان للمحاماة والاستشارات القانونية", pageWidth - margin, 42f, titlePaint)
        canvas.drawText("تقرير ملف قضية تفصيلي — رقم (${caseItem.caseNumber} / ${caseItem.caseYear})", pageWidth - margin, 70f, subtitlePaint)

        var y = 125f

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - 50f) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                y = 45f
            }
        }

        fun drawRtlParagraph(text: String, paint: TextPaint = bodyPaint, extraSpacing: Float = 8f) {
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1f)
                .build()
            ensureSpace(layout.height + extraSpacing)
            canvas.save()
            canvas.translate(margin, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + extraSpacing
        }

        fun drawSectionHeader(title: String) {
            ensureSpace(35f)
            canvas.drawText(title, pageWidth - margin, y, sectionTitlePaint)
            y += 8f
            canvas.drawLine(margin, y, pageWidth - margin, y, goldLinePaint)
            y += 16f
        }

        drawSectionHeader("أولاً: البيانات الأساسية للقضية")
        val details = listOf(
            "رقم القضية والسنة: ${caseItem.caseNumber} لسنة ${caseItem.caseYear} م",
            "نوع القضية والحالة: ${caseItem.caseType} — (${caseItem.status})",
            "المحكمة المختصة: ${caseItem.courtName}",
            "الدائرة القضائية: ${caseItem.circuitChamber}",
            "اسم الموكل وصفته: ${caseItem.clientName} (${caseItem.clientRole})",
            "اسم الخصم: ${caseItem.opponentName}",
            "موضوع الدعوى: ${caseItem.subject.ifBlank { "غير محدد" }}"
        )
        details.forEach { drawRtlParagraph(it) }
        y += 8f

        drawSectionHeader("ثانياً: البيان المالي والأتعاب")
        val numFmt = NumberFormat.getNumberInstance(Locale.US)
        val totalPaid = payments.sumOf { it.amount }
        val remaining = (caseItem.agreedFees - totalPaid).coerceAtLeast(0.0)
        drawRtlParagraph("إجمالي الأتعاب المتفق عليها: ${numFmt.format(caseItem.agreedFees)}")
        drawRtlParagraph("إجمالي الدفعات المستلمة: ${numFmt.format(totalPaid)}")
        drawRtlParagraph("الرصيد المتبقي: ${numFmt.format(remaining)}")
        y += 8f

        drawSectionHeader("ثالثاً: سجل الجلسات والقرارات (${sessions.size} جلسة)")
        if (sessions.isEmpty()) {
            drawRtlParagraph("لا توجد جلسات مسجلة حتى تاريخه.")
        } else {
            sessions.forEachIndexed { idx, s ->
                val dateStr = DateUtils.formatArabicFullDate(s.sessionDateEpoch)
                drawRtlParagraph("${idx + 1}. جلسة يوم $dateStr (${s.sessionTimeText}):")
                drawRtlParagraph("   • ما تم في الجلسة: ${s.whatHappened}")
                if (s.requiredForNext.isNotBlank()) {
                    drawRtlParagraph("   • المطلوب للجلسة القادمة: ${s.requiredForNext}")
                }
            }
        }
        y += 8f

        drawSectionHeader("رابعاً: قائمة المستندات المؤرشفة (${documents.size} مستند)")
        if (documents.isEmpty()) {
            drawRtlParagraph("لا توجد مرفقات مؤرشفة.")
        } else {
            documents.forEachIndexed { idx, doc ->
                drawRtlParagraph("${idx + 1}. [${doc.category}] ${doc.title}")
            }
        }

        canvas.drawText(
            "تم إصدار التقرير آلياً عبر نظام الميزان للمحاماة — صفحة $pageNumber",
            pageWidth - margin,
            pageHeight - 20f,
            labelPaint
        )

        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val pdfFile = File(reportsDir, "Case_Report_${caseItem.caseNumber}_${caseItem.caseYear}.pdf")
        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "تقرير القضية رقم ${caseItem.caseNumber}/${caseItem.caseYear}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة تقرير القضية PDF"))
    }
}
