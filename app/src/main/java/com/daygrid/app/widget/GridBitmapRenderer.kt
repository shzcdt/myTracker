package com.daygrid.app.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.daygrid.app.domain.CellLevel
import com.daygrid.app.domain.DayCell
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Draws the habit grid into a single transparent ARGB_8888 bitmap: rounded
 * squares, today outline and short month labels under the columns, so the
 * widget is one ImageView and never hits RemoteViews list/binder limits.
 * The scrim behind the grid lives on the widget layout background.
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

        val labelStrip = h * MONTH_LABEL_SHARE
        val gridHeight = h - labelStrip
        val columns = (cells.size / 7).coerceAtLeast(1)
        val cell = min(w.toFloat() / columns, gridHeight / 7f)
        val gridWidth = cell * columns
        val gridBottom = cell * 7f
        val originX = (w - gridWidth) / 2f
        val originY = (gridHeight - gridBottom) / 2f

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cornerRadius = cell * SQUARE_RATIO * CORNER_RATIO
        cells.forEachIndexed { index, cellData ->
            val col = index / 7
            val row = index % 7
            val cx = originX + col * cell + cell / 2f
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

        drawMonthLabels(canvas, cells, w, cell, originX, gridBottom, labelStrip, labelColor, locale)
        return bitmap
    }

    /** Short month name under the first column of each new month; column 0 is partial, skip it. */
    private fun drawMonthLabels(
        canvas: Canvas,
        cells: List<DayCell>,
        widthPx: Int,
        cell: Float,
        originX: Float,
        gridBottom: Float,
        labelStrip: Float,
        labelColor: Int,
        locale: Locale,
    ) {
        val columns = cells.size / 7
        val fontSize = min(labelStrip * 0.8f, cell * 0.55f)
        if (fontSize < MIN_LABEL_FONT_PX || columns < 2) return

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor
            textSize = fontSize
        }
        val baseline = gridBottom + labelStrip * 0.75f
        for (col in 1 until columns) {
            val date = cells[col * 7].date
            val prev = cells[(col - 1) * 7].date
            if (date.month == prev.month) continue
            val name = date.month.getDisplayName(TextStyle.SHORT, locale)
            val textWidth = textPaint.measureText(name)
            val x = (originX + col * cell + cell / 2f - textWidth / 2f)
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
