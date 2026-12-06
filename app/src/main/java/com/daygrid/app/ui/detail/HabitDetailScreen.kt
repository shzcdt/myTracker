package com.daygrid.app.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daygrid.app.R
import com.daygrid.app.core.formatDouble
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.domain.CellLevel
import com.daygrid.app.domain.DAYS_PER_WEEK
import com.daygrid.app.domain.DayCell
import com.daygrid.app.domain.HabitStats
import com.daygrid.app.domain.HabitStatsCalculator
import com.daygrid.app.domain.Palettes
import com.daygrid.app.domain.buildDayCells
import com.daygrid.app.domain.cellXUnits
import com.daygrid.app.domain.dateAtUnit
import com.daygrid.app.domain.firstDayOfWeek
import com.daygrid.app.domain.monthSections
import com.daygrid.app.domain.sectionStartUnits
import com.daygrid.app.domain.sectionWidthUnits
import com.daygrid.app.domain.totalWidthUnits
import com.daygrid.app.ui.components.ValueDialog
import java.time.LocalDate
import java.util.Locale

private val CELL_SIZE = 12.dp
private val LABEL_ROW = 16.dp
private const val APP_GRID_COLUMNS = 53

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: HabitDetailViewModel = hiltViewModel(),
) {
    val habit by viewModel.habit.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val notFound by viewModel.notFound.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()

    // Refresh the local date when the app returns to the foreground
    // (covers the case of the screen surviving past midnight / a timezone change).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshToday()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var dialogDate by remember { mutableStateOf<LocalDate?>(null) }
    var viewMode by remember { mutableStateOf(DetailViewMode.MONTH) }
    var shownMonth by remember { mutableStateOf(java.time.YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }
    val backLabel = stringResource(R.string.navigate_back)
    val editLabel = stringResource(R.string.edit_habit)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(habit?.name.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backLabel)
                    }
                },
                actions = {
                    if (habit != null) {
                        IconButton(onClick = { onEdit(viewModel.habitId) }) {
                            Icon(Icons.Default.Edit, contentDescription = editLabel)
                        }
                    }
                },
            )
        },
    ) { padding ->
        val currentHabit = habit
        when {
            currentHabit != null -> {
                val cells = remember(currentHabit, entries, today) {
                    buildDayCells(currentHabit, entries, today, firstDayOfWeek(), APP_GRID_COLUMNS)
                }
                val stats = remember(cells, entries, today) {
                    HabitStatsCalculator.compute(entries, cells, today)
                }
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!currentHabit.archived) {
                        TodayCard(
                            habit = currentHabit,
                            entries = entries,
                            today = today,
                            onToggle = {
                                val marked = entries.containsKey(today.toEpochDay())
                                if (currentHabit.type == HabitType.BOOLEAN) {
                                    viewModel.setEntry(today, if (marked) null else 1.0)
                                } else {
                                    dialogDate = today
                                }
                            },
                        )
                    }
                    StatsCard(habit = currentHabit, stats = stats)

                    // v0.2: Month / Year switch above the calendar views.
                    SegmentedViewSwitch(
                        monthMode = viewMode == DetailViewMode.MONTH,
                        onMonth = { viewMode = DetailViewMode.MONTH },
                        onYear = { viewMode = DetailViewMode.YEAR },
                    )

                    when (viewMode) {
                        DetailViewMode.MONTH -> {
                            val markedDays = remember(entries, shownMonth) {
                                entries.keys
                                    .map(LocalDate::ofEpochDay)
                                    .filter { java.time.YearMonth.from(it) == shownMonth }
                                    .mapTo(mutableSetOf()) { it.toEpochDay() }
                            }
                            val monthActiveDays = markedDays.size
                            MonthCalendar(
                                month = shownMonth,
                                selected = selectedDate,
                                today = today,
                                markedEpochDays = markedDays,
                                firstDayOfWeekValue = firstDayOfWeek().value,
                                onSelectMonth = { shownMonth = it },
                                onSelect = { selectedDate = it },
                            )
                            Text(
                                stringResource(R.string.month_active_days, monthActiveDays),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            SelectedDayBar(
                                date = selectedDate,
                                today = today,
                                habit = currentHabit,
                                entries = entries,
                                onToggleBoolean = {
                                    val marked = entries.containsKey(selectedDate.toEpochDay())
                                    viewModel.setEntry(selectedDate, if (marked) null else 1.0)
                                },
                                onEditValue = { dialogDate = selectedDate },
                            )
                        }
                        DetailViewMode.YEAR -> YearGrid(
                            cells = cells,
                            habit = currentHabit,
                            today = today,
                            darkTheme = isSystemInDarkTheme(),
                            onDayClick = { date ->
                                if (currentHabit.archived) return@YearGrid
                                selectedDate = date
                                if (currentHabit.type == HabitType.BOOLEAN) {
                                    val marked = entries.containsKey(date.toEpochDay())
                                    viewModel.setEntry(date, if (marked) null else 1.0)
                                } else {
                                    dialogDate = date
                                }
                            },
                        )
                    }
                }
            }
            notFound -> {
                Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.deleted_habit_message),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            else -> {
                Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    dialogDate?.let { date ->
        ValueDialog(
            initialValue = entries[date.toEpochDay()],
            onConfirm = { value ->
                viewModel.setEntry(date, value)
                dialogDate = null
            },
            onDismiss = { dialogDate = null },
        )
    }
}

private enum class DetailViewMode { MONTH, YEAR }

/** v0.2 segmented switch between the month calendar and the year grid. */
@Composable
private fun SegmentedViewSwitch(
    monthMode: Boolean,
    onMonth: () -> Unit,
    onYear: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(4.dp),
    ) {
        SegmentedItem(
            label = stringResource(R.string.view_mode_month),
            selected = monthMode,
            onClick = onMonth,
            modifier = Modifier.weight(1f),
        )
        SegmentedItem(
            label = stringResource(R.string.view_mode_year),
            selected = !monthMode,
            onClick = onYear,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SegmentedItem(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** v0.2 bottom bar for the day selected in the month calendar. */
@Composable
private fun SelectedDayBar(
    date: LocalDate,
    today: LocalDate,
    habit: Habit,
    entries: Map<Long, Double>,
    onToggleBoolean: () -> Unit,
    onEditValue: () -> Unit,
) {
    val marked = entries.containsKey(date.toEpochDay())
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(date.dayOfMonth.toString() + " " + date.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()).replaceFirstChar { it.uppercaseChar() },
                    style = MaterialTheme.typography.titleMedium)
                if (date == today) {
                    Text(
                        stringResource(R.string.today_chip),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (date > today) {
                // future days are not markable
            } else {
                Button(onClick = {
                    when (habit.type) {
                        HabitType.BOOLEAN -> onToggleBoolean()
                        HabitType.QUANTITATIVE -> onEditValue()
                    }
                }) {
                    Text(
                        when {
                            habit.type == HabitType.BOOLEAN && marked -> stringResource(R.string.unmark_today)
                            else -> stringResource(R.string.mark)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayCard(
    habit: Habit,
    entries: Map<Long, Double>,
    today: LocalDate,
    onToggle: () -> Unit,
) {
    val todayValue = entries[today.toEpochDay()]
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.today), style = MaterialTheme.typography.titleMedium)
                if (habit.type == HabitType.QUANTITATIVE && habit.dailyGoal != null) {
                    Text(
                        text = stringResource(
                            R.string.today_progress,
                            todayValue?.let { formatDouble(it) } ?: "0",
                            formatDouble(habit.dailyGoal),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            val marked = todayValue != null
            Button(onClick = onToggle) {
                Text(
                    when {
                        habit.type == HabitType.BOOLEAN && marked -> stringResource(R.string.unmark_today)
                        else -> stringResource(R.string.mark_today)
                    },
                )
            }
        }
    }
}

@Composable
private fun StatsCard(habit: Habit, stats: HabitStats) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = pluralStringResource(R.plurals.stat_days_in_year, stats.activeDays, stats.activeDays),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (habit.type == HabitType.QUANTITATIVE) {
                    Text(
                        text = stringResource(R.string.stat_total_value, formatDouble(stats.totalValue)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.stat_active, stats.activeDays),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.stat_max_streak, stats.maxStreak),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.stat_streak, stats.currentStreak),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun YearGrid(
    cells: List<DayCell>,
    habit: Habit,
    today: LocalDate,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    onDayClick: (LocalDate) -> Unit,
) {
    val palette = Palettes.byId(habit.colorSchemeId)
    val cellPx = with(LocalDensity.current) { CELL_SIZE.toPx() }
    val labelPx = with(LocalDensity.current) { LABEL_ROW.toPx() }
    val ringColor = MaterialTheme.colorScheme.onSurfaceVariant
    val emptyColor = Color(palette.color(CellLevel.EMPTY, darkTheme)).copy(alpha = 0.45f)
    val textStyle = TextStyle(fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val textMeasurer = rememberTextMeasurer()
    val locale = Locale.getDefault()
    val markedCount = cells.count { !it.isFuture && it.level != CellLevel.EMPTY }
    val totalCount = cells.count { !it.isFuture }
    val description = stringResource(R.string.stat_description, markedCount, totalCount)
    val clickHandler by rememberUpdatedState(onDayClick)

    val sections = remember(cells) { monthSections(cells.map { it.date }) }
    val totalUnits = totalWidthUnits(sections)
    val side = cellPx * 0.9f
    val cornerRadius = CornerRadius(side * 0.18f)

    Row(modifier = modifier.horizontalScroll(rememberScrollState())) {
        Canvas(
            modifier = Modifier
                .size(CELL_SIZE * totalUnits, CELL_SIZE * 7 + LABEL_ROW)
                .semantics { contentDescription = description }
                .pointerInput(cells) {
                    detectTapGestures { offset ->
                        val row = (offset.y / cellPx).toInt()
                        if (row < 0 || row >= DAYS_PER_WEEK) return@detectTapGestures
                        val date = dateAtUnit(sections, cells.map { it.date }, offset.x / cellPx, row)
                            ?: return@detectTapGestures
                        if (date > today) return@detectTapGestures
                        clickHandler(date)
                    }
                },
        ) {
            cells.forEachIndexed { index, cellData ->
                val row = index % 7
                val xUnits = cellXUnits(sections, index / 7, cellData.date) ?: 0f
                val left = xUnits * cellPx + (cellPx - side) / 2f
                val top = row * cellPx + (cellPx - side) / 2f
                val fillColor = if (cellData.isFuture) emptyColor else Color(palette.color(cellData.level, darkTheme))
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(left, top),
                    size = Size(side, side),
                    cornerRadius = cornerRadius,
                )
                if (cellData.isToday(today)) {
                    val outlineSide = cellPx * 0.98f
                    val inset = (cellPx - outlineSide) / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = Offset(xUnits * cellPx + inset, row * cellPx + inset),
                        size = Size(outlineSide, outlineSide),
                        cornerRadius = CornerRadius(outlineSide * 0.18f),
                        style = Stroke(width = cellPx * 0.07f),
                    )
                }
            }
            sections.forEach { section ->
                val name = section.month.month.getDisplayName(java.time.format.TextStyle.SHORT, locale)
                val measured = textMeasurer.measure(name, textStyle, maxLines = 1)
                val centerXUnits = sectionStartUnits(sections, sections.indexOf(section)) +
                    sectionWidthUnits(section) / 2f
                drawText(
                    measured,
                    topLeft = Offset(
                        (centerXUnits * cellPx - measured.size.width / 2f).coerceAtLeast(0f),
                        7 * cellPx + labelPx * 0.15f,
                    ),
                )
            }
        }
    }
}
