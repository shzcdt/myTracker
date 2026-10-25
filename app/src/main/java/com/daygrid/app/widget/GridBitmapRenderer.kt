package com.daygrid.app.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.daygrid.app.domain.CellLevel
import com.daygrid.app.domain.DayCell
import com.daygrid.app.domain.DEFAULT_GAP_UNITS
import com.daygrid.app.domain.MonthSection
import com.daygrid.app.domain.cellXUnits
import com.daygrid.app.domain.monthSections
import com.daygrid.app.domain.sectionStartUnits
import com.daygrid.app.domain.sectionWidthUnits
import com.daygrid.app.domain.totalWidthUnits
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Draws the habit grid into a single transparent ARGB_8888 bitmap: month
 * sections of rounded squares separated by gaps, today outline and a short
 * month label centered under each section. One ImageView, no RemoteViews
 * lists; the scrim lives on the widget layout background.
 */
class GridBitmapRenderer {

    fun render(
        widthPx: Int,
        heightPx: Int,
        cells: List<DayCell>,
        colors: List<Int>,
        todayRingColor: Int,
        labelColor: Int,
        locale: Locale,
        today: LocalDate,
    ): Bitmap {
        var w = widthPx.coerceAtLeast(1)
        var h = heightPx.coerceAtLeast(1)
        // Binder transactions start failing near ~1MB; keep the bitmap under a safe budget.
        while (w.toLong() * h * BYTES_PER_PIXEL > MAX_BITMAP_BYTES && w > 1 && h > 1) {
            val scale = sqrt(MAX_BITMAP_BYTES.toDouble() / (w.toLong() * h * BYTES_PER_PIXEL))
            w = (w * scale).toInt().coerceAtLeast(1)
            h = (h * scale).toInt().coerceAtLeast(1)
        }

        val columns = (cells.size / 7).coerceAtLeast(1)
        val sections = monthSections(cells.map { it.date })
        val totalUnits = totalWidthUnits(sections, DEFAULT_GAP_UNITS)
        val labelStrip = h * MONTH_LABEL_SHARE
        val gridHeight = h - labelStrip
        val cell = min(w / totalUnits, gridHeight / 7f)
        val originX = (w - totalUnits * cell) / 2f
        val originY = (gridHeight - cell * 7f) / 2f

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cornerRadius = cell * SQUARE_RATIO * CORNER_RATIO
        cells.forEachIndexed { index, cellData ->
            val row = index % 7
            val xUnits = cellXUnits(sections, index / 7, cellData.date, DEFAULT_GAP_UNITS) ?: 0f
            val cx = originX + xUnits * cell + cell / 2f
            val cy = originY + row * cell + cell / 2f

            paint.style = Paint.Style.FILL
            paint.color = when {
                cellData.isFuture -> withAlpha(colors[CellLevel.EMPTY.ordinal], FUTURE_ALPHA)
                cellData.level == CellLevel.EMPTY -> withAlpha(colors[CellLevel.EMPTY.ordinal], EMPTY_ALPHA)
                else -> colors[cellData.level.ordinal]
            }
            val half = cell * SQUARE_RATIO / 2f
            canvas.drawRoundRect(cx - half, cy - half, cx + half, cy + half, cornerRadius, cornerRadius, paint)

            if (cellData.isToday(today)) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = cell * OUTLINE_WIDTH_RATIO
                paint.color = todayRingColor
                val outlineHalf = cell * OUTLINE_RATIO / 2f
                val outlineRadius = cell * OUTLINE_RATIO * CORNER_RATIO
                canvas.drawRoundRect(
                    cx - outlineHalf, cy - outlineHalf, cx + outlineHalf, cy + outlineHalf,
                    outlineRadius, outlineRadius, paint,
                )
            }
        }

        drawSectionLabels(canvas, sections, w, cell, originX, gridHeight, labelStrip, labelColor, locale)
        return bitmap
    }

    /** Short month name centered under each month section. */
    private fun drawSectionLabels(
        canvas: Canvas,
        sections: List<com.daygrid.app.domain.MonthSection>,
        widthPx: Int,
        cell: Float,
        originX: Float,
        gridHeight: Float,
        labelStrip: Float,
        labelColor: Int,
        locale: Locale,
    ) {
        val fontSize = min(labelStrip * 0.8f, cell * 0.55f)
        if (fontSize < MIN_LABEL_FONT_PX || sections.isEmpty()) return

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor
            textSize = fontSize
        }
        val baseline = gridHeight + labelStrip * 0.75f
        sections.forEach { section ->
            val name = section.month.month.getDisplayName(TextStyle.SHORT, locale)
            val textWidth = textPaint.measureText(name)
            val centerUnits = sectionStartUnits(sections, sections.indexOf(section), DEFAULT_GAP_UNITS) +
                sectionWidthUnits(section) / 2f
            val x = (originX + centerUnits * cell - textWidth / 2f)
                .coerceIn(0f, (widthPx - textWidth).coerceAtLeast(0f))
            canvas.drawText(name, x, baseline, textPaint)
        }
    }

    private fun withAlpha(color: Int, alphaFraction: Float): Int =
        (color and 0x00FFFFFF) or ((alphaFraction * 255f).toInt() shl 24)

    companion object {
        const val SQUARE_RATIO = 0.85f
        const val CORNER_RATIO = 0.22f
        const val OUTLINE_RATIO = 0.95f
        const val OUTLINE_WIDTH_RATIO = 0.08f
        const val EMPTY_ALPHA = 0.35f
        const val FUTURE_ALPHA = 0.20f
        const val MONTH_LABEL_SHARE = 0.12f
        const val MIN_LABEL_FONT_PX = 9f
        const val BYTES_PER_PIXEL = 4L // ARGB_8888
        const val MAX_BITMAP_BYTES = 1_000_000L
    }
}
