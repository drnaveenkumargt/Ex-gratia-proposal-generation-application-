package com.example.util.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AttachmentType
import com.example.data.ProposalEntity
import com.example.util.PhotoWatermarkUtil
import java.io.File

/**
 * Shared A4 drawing primitives for bundled Unicode Kannada PDF generation.
 * Uses Android's HarfBuzz text shaper via StaticLayout + bundled Noto Sans Kannada TTF
 * so Kannada conjuncts/ottaksharas render sharply with zero font garbling.
 */
class PdfCanvasHelper(context: Context) {
    val pageWidth = 595
    val pageHeight = 842
    val margin = 36f
    val contentWidth = pageWidth - margin * 2f

    val kannadaRegular: Typeface =
        ResourcesCompat.getFont(context, R.font.noto_sans_kannada) ?: Typeface.DEFAULT
    val kannadaBold: Typeface = Typeface.create(kannadaRegular, Typeface.BOLD)

    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B")
        strokeWidth = 0.7f
        style = Paint.Style.STROKE
    }

    val lightLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        strokeWidth = 0.5f
        style = Paint.Style.STROKE
    }

    val fillHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E6F2EE")
        style = Paint.Style.FILL
    }

    val fillSubtlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F4F7F6")
        style = Paint.Style.FILL
    }

    fun textPaint(
        size: Float = 9.5f,
        bold: Boolean = false,
        colorHex: String = "#0F172A"
    ): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        color = Color.parseColor(colorHex)
        typeface = if (bold) kannadaBold else kannadaRegular
    }

    fun buildLayout(
        text: String,
        paint: TextPaint,
        width: Float,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        lineMult: Float = 1.18f
    ): StaticLayout {
        val safeWidth = width.toInt().coerceAtLeast(16)
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, safeWidth)
            .setAlignment(align)
            .setLineSpacing(1.5f, lineMult)
            .setIncludePad(true)
            .build()
    }

    fun drawTextBlock(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        size: Float = 9.5f,
        bold: Boolean = false,
        colorHex: String = "#0F172A",
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        lineMult: Float = 1.18f
    ): Float {
        val layout = buildLayout(text, textPaint(size, bold, colorHex), width, align, lineMult)
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    fun drawPageFrame(canvas: Canvas, pageNumber: Int, totalLabel: String, officerLine: String) {
        // Subtle outer formal border
        val outer = RectF(18f, 18f, pageWidth - 18f, pageHeight - 18f)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.6f
            style = Paint.Style.STROKE
        }
        canvas.drawRect(outer, borderPaint)

        // Footer
        val footerY = pageHeight - 33f
        canvas.drawLine(margin, footerY - 3f, pageWidth - margin, footerY - 3f, lightLinePaint)
        drawTextBlock(
            canvas,
            totalLabel,
            margin,
            footerY,
            contentWidth * 0.6f,
            size = 7.2f,
            colorHex = "#64748B"
        )
        drawTextBlock(
            canvas,
            "Page $pageNumber  |  $officerLine",
            margin + contentWidth * 0.5f,
            footerY,
            contentWidth * 0.5f,
            size = 7.2f,
            colorHex = "#64748B",
            align = Layout.Alignment.ALIGN_OPPOSITE
        )
    }

    fun drawSectionTitle(
        canvas: Canvas,
        y: Float,
        title: String,
        subtitle: String? = null
    ): Float {
        var curY = y
        val h1 = drawTextBlock(
            canvas, title, margin, curY, contentWidth,
            size = 12f, bold = true, colorHex = "#0B4F41",
            align = Layout.Alignment.ALIGN_CENTER
        )
        curY += h1 + 2f
        if (!subtitle.isNullOrBlank()) {
            val h2 = drawTextBlock(
                canvas, subtitle, margin, curY, contentWidth,
                size = 8.8f, bold = false, colorHex = "#334155",
                align = Layout.Alignment.ALIGN_CENTER
            )
            curY += h2 + 4f
        }
        val accentLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B6B58")
            strokeWidth = 1.4f
        }
        canvas.drawLine(margin, curY, pageWidth - margin, curY, accentLine)
        return curY + 8f
    }

    /**
     * Draws a multi-column bordered table row and returns the new Y coordinate.
     */
    fun drawTableRow(
        canvas: Canvas,
        y: Float,
        colWidths: List<Float>,
        cells: List<String>,
        size: Float = 8.5f,
        bold: Boolean = false,
        isHeader: Boolean = false,
        padH: Float = 5f,
        padV: Float = 4f,
        aligns: List<Layout.Alignment>? = null
    ): Float {
        val layouts = cells.mapIndexed { idx, txt ->
            val w = (colWidths[idx] - padH * 2f).coerceAtLeast(10f)
            val align = aligns?.getOrNull(idx) ?: Layout.Alignment.ALIGN_NORMAL
            buildLayout(txt, textPaint(size, bold || isHeader, if (isHeader) "#0B4F41" else "#0F172A"), w, align, 1.12f)
        }
        val rowHeight = (layouts.maxOfOrNull { it.height } ?: 14) + padV * 2f

        var curX = margin
        for (i in colWidths.indices) {
            val rect = RectF(curX, y, curX + colWidths[i], y + rowHeight)
            if (isHeader) canvas.drawRect(rect, fillHeaderPaint)
            canvas.drawRect(rect, linePaint)
            canvas.save()
            canvas.translate(curX + padH, y + padV)
            layouts[i].draw(canvas)
            canvas.restore()
            curX += colWidths[i]
        }
        return y + rowHeight
    }

    fun startNewPage(pdf: PdfDocument, pageNum: Int): PdfDocument.Page {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        return pdf.startPage(pageInfo)
    }

    /**
     * Renders GPS Watermarked photos (Before & After PM) and any attached document scans,
     * keeping strict A4 page breaks with zero bleed.
     */
    fun appendPhotoAndDocumentPages(
        pdf: PdfDocument,
        startPageNum: Int,
        proposal: ProposalEntity,
        bundleLabel: String
    ): Int {
        var pageNum = startPageNum
        val officerFoot = "${proposal.vetOfficerName} (${proposal.vetOfficerKvc})"

        // Page for Before & After GPS Photos
        val gpsPhotos = listOf(AttachmentType.BEFORE_PM, AttachmentType.AFTER_PM)
            .filter { proposal.photoPathFor(it).isNotBlank() && File(proposal.photoPathFor(it)).exists() }

        if (gpsPhotos.isNotEmpty()) {
            val page = startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = drawSectionTitle(
                canvas, margin,
                "ಜಿ.ಪಿ.ಎಸ್ ಛಾಯಾಚಿತ್ರಗಳು (GPS Watermarked Postmortem Photos)",
                "${proposal.institutionName}  •  ಫಲಾನುಭವಿ: ${proposal.beneficiaryTitle} ${proposal.beneficiaryName}"
            )
            val slotHeight = 310f
            for (type in gpsPhotos) {
                val label = if (type == AttachmentType.BEFORE_PM) {
                    "1. ${type.labelKn} (${type.labelEn})"
                } else {
                    "2. ${type.labelKn} (${type.labelEn})"
                }
                val lat = if (type == AttachmentType.BEFORE_PM) proposal.beforePmLat else proposal.afterPmLat
                val lon = if (type == AttachmentType.BEFORE_PM) proposal.beforePmLon else proposal.afterPmLon
                val capTime = if (type == AttachmentType.BEFORE_PM) proposal.beforePmTime else proposal.afterPmTime
                val coordLine = if (lat != null && lon != null) {
                    String.format("Lat: %.6f, Lon: %.6f  |  %s", lat, lon, capTime)
                } else {
                    "Captured: $capTime"
                }

                y += drawTextBlock(canvas, label, margin, y, contentWidth, size = 9.5f, bold = true, colorHex = "#0B4F41") + 2f
                y += drawTextBlock(canvas, coordLine, margin, y, contentWidth, size = 8f, colorHex = "#475569") + 4f

                val frame = RectF(margin, y, pageWidth - margin, y + slotHeight)
                canvas.drawRect(frame, fillSubtlePaint)
                canvas.drawRect(frame, linePaint)

                val bmp = PhotoWatermarkUtil.decodeScaledForPdf(
                    proposal.photoPathFor(type),
                    maxWidth = 1000,
                    maxHeight = 700
                )
                if (bmp != null) {
                    drawBitmapFitInside(canvas, bmp, frame, padding = 4f)
                    bmp.recycle()
                }
                y += slotHeight + 16f
            }
            drawPageFrame(canvas, pageNum, bundleLabel, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        // Document Scans (Passbook, Aadhaar, Caste Certificate, FIR, Lab Report) - 1 per page
        val docTypes = listOf(
            AttachmentType.PASSBOOK,
            AttachmentType.AADHAAR,
            AttachmentType.CASTE_CERT,
            AttachmentType.FIR,
            AttachmentType.LAB_REPORT
        ).filter { proposal.photoPathFor(it).isNotBlank() && File(proposal.photoPathFor(it)).exists() }

        for (type in docTypes) {
            val page = startNewPage(pdf, pageNum)
            val canvas = page.canvas
            var y = drawSectionTitle(
                canvas, margin,
                "ಲಗತ್ತು ದಾಖಲೆ: ${type.labelKn}",
                "${type.labelEn}  •  ಫಲಾನುಭವಿ: ${proposal.beneficiaryName} (${proposal.village})"
            )
            val availHeight = pageHeight - y - 70f
            val frame = RectF(margin, y + 8f, pageWidth - margin, y + availHeight)
            canvas.drawRect(frame, fillSubtlePaint)
            canvas.drawRect(frame, linePaint)

            val bmp = PhotoWatermarkUtil.decodeScaledForPdf(
                proposal.photoPathFor(type),
                maxWidth = 1100,
                maxHeight = 1400
            )
            if (bmp != null) {
                drawBitmapFitInside(canvas, bmp, frame, padding = 8f)
                bmp.recycle()
            }
            drawPageFrame(canvas, pageNum, bundleLabel, officerFoot)
            pdf.finishPage(page)
            pageNum++
        }

        return pageNum
    }

    private fun drawBitmapFitInside(canvas: Canvas, bmp: android.graphics.Bitmap, bounds: RectF, padding: Float) {
        val availW = bounds.width() - padding * 2f
        val availH = bounds.height() - padding * 2f
        val scale = minOf(availW / bmp.width.toFloat(), availH / bmp.height.toFloat())
        val drawW = bmp.width * scale
        val drawH = bmp.height * scale
        val left = bounds.left + (bounds.width() - drawW) / 2f
        val top = bounds.top + (bounds.height() - drawH) / 2f
        val dest = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(bmp, null, dest, null)
    }

    fun yesNoKn(value: Boolean): String = if (value) "ಹೌದು (Yes)" else "ಇಲ್ಲ (No)"
    fun attachedKn(value: Boolean): String = if (value) "ಲಗತ್ತಿಸಿದೆ ✓" else "ಇಲ್ಲ"
}
