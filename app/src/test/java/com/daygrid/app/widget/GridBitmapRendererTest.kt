package com.daygrid.app.widget

import android.graphics.Bitmap
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.domain.DayCell
import com.daygrid.app.domain.GridCalculator
import com.daygrid.app.domain.Palettes
import com.daygrid.app.domain.buildDayCells
import com.daygrid.app.domain.cellXUnits
import com.daygrid.app.domain.monthSections
import com.daygrid.app.domain.totalWidthUnits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.min

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GridBitmapRendererTest {

    private val renderer = GridBitmapRenderer()

    // 2026-10-14 is a Wednesday
    private val today: LocalDate = LocalDate.of(2026, 10, 14)
    private val width = 200
    private val height = 100
    private val columns = 12
    private val colors = Palettes.GREEN.light
    private val ringColor = 0xFF000000.toInt()

    private fun render(): Bitmap {
        val habit = Habit(
            id = 1,
            name = "test",
            type = HabitType.BOOLEAN,
            colorSchemeId = "green",
            dailyGoal = null,
            archived = false,
        )
        val entries = mapOf(today.minusDays(1).toEpochDay() to 1.0)
        val cells: List<DayCell> = buildDayCells(habit, entries, today, DayOfWeek.MONDAY, columns)
        return renderer.render(
            width, height, cells, colors,
            todayRingColor = ringColor,
            labelColor = 0xFF888888.toInt(),
            locale = java.util.Locale.ENGLISH,
            today = today,
        )
    }

    /** Cell centers computed the same way as the renderer for pixel asserts. */
    private fun centerOf(index: Int): Pair<Int, Int> {
        val dates = GridCalculator.cells(today, columns, DayOfWeek.MONDAY)
        val sections = monthSections(dates)
        val totalUnits = totalWidthUnits(sections)
        val labelStrip = height * GridBitmapRenderer.MONTH_LABEL_SHARE
        val gridHeight = height - labelStrip
        val cell = min(width / totalUnits, gridHeight / 7f)
        val originX = (width - totalUnits * cell) / 2f
        val originY = (gridHeight - cell * 7f) / 2f
        val xUnits = cellXUnits(sections, index / 7, dates[index]) ?: 0f
        val cx = originX + xUnits * cell + cell / 2f
        val cy = originY + (index % 7) * cell + cell / 2f
        return cx.toInt() to cy.toInt()
    }

    @Test
    fun backgroundIsTransparentArgb() {
        val bitmap = render()
        assertEquals(Bitmap.Config.ARGB_8888, bitmap.config)
        val corner = bitmap.getPixel(0, 0)
        assertEquals(0, (corner ushr 24) and 0xFF)
    }

    @Test
    fun emptyDayIsSemiTransparent() {
        val bitmap = render()
        // Index 0: an old day with no entry -> empty cell at ~35% alpha
        val (cx, cy) = centerOf(0)
        val pixel = bitmap.getPixel(cx, cy)
        val expectedAlpha = (GridBitmapRenderer.EMPTY_ALPHA * 255f).toInt()
        assertEquals(expectedAlpha, (pixel ushr 24) and 0xFF)
        // premultiplied-alpha roundtrip can shift channels by 1
        assertColorClose(colors[0], pixel)
    }

    @Test
    fun markedDayIsOpaque() {
        val bitmap = render()
        // Yesterday (index of today minus 1) is marked -> opaque L4 cell
        val todayIndex = 79 // (12-1)*7 + 2 (Wednesday offset in a Monday-first column)
        val (cx, cy) = centerOf(todayIndex - 1)
        val pixel = bitmap.getPixel(cx, cy)
        assertEquals(255, (pixel ushr 24) and 0xFF)
        assertEquals(colors[4] and 0xFFFFFF, pixel and 0xFFFFFF)
    }

    @Test
    fun futureDayIsFainterThanEmpty() {
        val bitmap = render()
        val todayIndex = 79
        val (cx, cy) = centerOf(todayIndex + 1)
        val pixel = bitmap.getPixel(cx, cy)
        val expectedAlpha = (GridBitmapRenderer.FUTURE_ALPHA * 255f).toInt()
        assertEquals(expectedAlpha, (pixel ushr 24) and 0xFF)
    }

    @Test
    fun hugeCanvasIsScaledDownToBudget() {
        val cells: List<DayCell> = buildDayCells(
            Habit(1, "t", HabitType.BOOLEAN, "green", null, false),
            emptyMap(),
            today,
            DayOfWeek.MONDAY,
            columns = 53,
        )
        val bitmap = renderer.render(
            4096, 4096, cells, colors,
            todayRingColor = ringColor,
            labelColor = 0xFF888888.toInt(),
            locale = java.util.Locale.ENGLISH,
            today = today,
        )
        assertTrue(bitmap.byteCount <= GridBitmapRenderer.MAX_BITMAP_BYTES)
        assertTrue(bitmap.byteCount <= GridBitmapRenderer.MAX_BITMAP_BYTES)
    }

    private fun assertColorClose(expected: Int, actual: Int) {
        listOf(16, 8, 0).forEach { shift ->
            val diff = ((expected ushr shift) and 0xFF) - ((actual ushr shift) and 0xFF)
            assertTrue("channel $shift: $diff", kotlin.math.abs(diff) <= 2)
        }
    }
}
