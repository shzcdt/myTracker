package com.daygrid.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.daygrid.app.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val CELL_SHAPE = RoundedCornerShape(12.dp)

/**
 * Month calendar of the v0.2 detail screen: navigable month, marked/today/
 * future day states, tap selects a day (returned via [onSelect]).
 */
@Composable
fun MonthCalendar(
    month: YearMonth,
    selected: LocalDate,
    today: LocalDate,
    markedEpochDays: Set<Long>,
    firstDayOfWeekValue: Int, // java.time.DayOfWeek value, locale-based
    onSelectMonth: (YearMonth) -> Unit,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onSelectMonth(month.minusMonths(1)) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
            }
            Text(
                monthDisplayName(month),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            if (month != YearMonth.from(today)) {
                androidx.compose.material3.Card(
                    modifier = Modifier.clickable { onSelectMonth(YearMonth.from(today)) },
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        stringResource(R.string.today_chip),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            IconButton(onClick = { onSelectMonth(month.plusMonths(1)) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }

        val weekDays = (0..6).map { i ->
            java.time.DayOfWeek.of((firstDayOfWeekValue - 1 + i) % 7 + 1)
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            weekDays.forEach { dow ->
                Text(
                    dow.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
            }
        }

        val leadingEmpty = (month.atDay(1).dayOfWeek.value - firstDayOfWeekValue + 7) % 7
        val daysInMonth = month.lengthOfMonth()
        val rows = (leadingEmpty + daysInMonth + 6) / 7
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            repeat(rows) { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                    repeat(7) { col ->
                        val index = row * 7 + col - leadingEmpty
                        val day = if (index in 0 until daysInMonth) month.atDay(index + 1) else null
                        Box(modifier = Modifier.weight(1f).padding(horizontal = 2.dp)) {
                            if (day != null) {
                                DayCell(
                                    date = day,
                                    today = today,
                                    selected = day == selected,
                                    marked = markedEpochDays.contains(day.toEpochDay()),
                                    onClick = { onSelect(day) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    today: LocalDate,
    selected: Boolean,
    marked: Boolean,
    onClick: () -> Unit,
) {
    val isToday = date == today
    val isFuture = date > today
    val bg = when {
        selected -> MaterialTheme.colorScheme.primary
        marked -> MaterialTheme.colorScheme.primaryContainer
        isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .clip(CELL_SHAPE)
            .background(bg)
            .then(if (isToday && !selected) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, CELL_SHAPE) else Modifier)
            .clickable(onClick = onClick, enabled = !isFuture),
        contentAlignment = Alignment.Center,
    ) {
        Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.bodyMedium, color = fg)
    }
}

@Composable
private fun monthDisplayName(month: YearMonth): String {
    val name = month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    return stringResource(R.string.month_year_title, name, month.year)
}
