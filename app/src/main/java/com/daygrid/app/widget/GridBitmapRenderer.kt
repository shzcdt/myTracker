package com.daygrid.app.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.daygrid.app.domain.CellLevel
import com.daygrid.app.domain.DayCell
import java.time.LocalDate
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Draws the whole year grid into a single transparent ARGB_8888 bitmap, so the
 * widget is one ImageView and never hits RemoteViews list/binder limits.
 * The scrim behind the dots lives on the widget layout background, so the
 * wallpaper shows through a semi-transparent widget.
 */
class GridBitmapRenderer {

    fun render(
        widthPx: Int,
        heightPx: Int,
        cells: List<DayCell>,
        colors: List<Int>,
        todayRingColor: Int,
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
        val cell = min(w.toFloat() / columns, h.toFloat() / 7f)
        val gridWidth = cell * columns
        val gridHeight = cell * 7f
        val originX = (w - gridWidth) / 2f
        val originY = (h - gridHeight) / 2f

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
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
            canvas.drawRect(cx - half, cy - half, cx + half, cy + half, paint)

            if (cellData.isToday(today)) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = cell * OUTLINE_WIDTH_RATIO
                paint.color = todayRingColor
                val outlineHalf = cell * OUTLINE_RATIO / 2f
                canvas.drawRect(cx - outlineHalf, cy - outlineHalf, cx + outlineHalf, cy + outlineHalf, paint)
            }
        }

        // Deliberately no upscale: the widget ImageView is fitXY, so it stretches the
        // small bitmap at draw time and only the budget-sized bitmap crosses the binder.
        return bitmap
    }

    private fun withAlpha(color: Int, alphaFraction: Float): Int =
        (color and 0x00FFFFFF) or ((alphaFraction * 255f).toInt() shl 24)

    companion object {
        const val SQUARE_RATIO = 0.85f
        const val OUTLINE_RATIO = 0.95f
        const val OUTLINE_WIDTH_RATIO = 0.08f
        const val EMPTY_ALPHA = 0.35f
        const val FUTURE_ALPHA = 0.20f
        const val BYTES_PER_PIXEL = 4L // ARGB_8888
        const val MAX_BITMAP_BYTES = 1_000_000L
    }
}
