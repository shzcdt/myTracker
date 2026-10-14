package com.daygrid.app.ui.detail

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daygrid.app.R
import com.daygrid.app.core.formatDouble
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.domain.CellLevel
import com.daygrid.app.domain.Palettes
import com.daygrid.app.domain.buildDayCells
import com.daygrid.app.domain.firstDayOfWeek
import com.daygrid.app.ui.components.ValueDialog
import java.time.LocalDate

private val CELL_SIZE = 12.dp
private val GRID_COLUMNS = 53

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
    val today = viewModel.today

    var dialogDate by remember { mutableStateOf<LocalDate?>(null) }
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
                    YearGrid(
                        habit = currentHabit,
                        entries = entries,
                        today = today,
                        darkTheme = isSystemInDarkTheme(),
                        onDayClick = { date ->
                            if (currentHabit.archived) return@YearGrid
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
fun YearGrid(
    habit: Habit,
    entries: Map<Long, Double>,
    today: LocalDate,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    onDayClick: (LocalDate) -> Unit,
) {
    val palette = Palettes.byId(habit.colorSchemeId)
    val cells = remember(habit, entries, today) {
        buildDayCells(habit, entries, today, firstDayOfWeek(), GRID_COLUMNS)
    }
    val cellPx = with(LocalDensity.current) { CELL_SIZE.toPx() }
    val ringColor = MaterialTheme.colorScheme.onSurfaceVariant
    val emptyColor = Color(palette.color(CellLevel.EMPTY, darkTheme)).copy(alpha = 0.45f)
    val markedCount = cells.count { !it.isFuture && it.level != CellLevel.EMPTY }
    val totalCount = cells.count { !it.isFuture }
    val description = stringResource(R.string.stat_description, markedCount, totalCount)
    val clickHandler by rememberUpdatedState(onDayClick)

    Row(modifier = modifier.horizontalScroll(rememberScrollState())) {
        Canvas(
            modifier = Modifier
                .size(CELL_SIZE * GRID_COLUMNS, CELL_SIZE * 7)
                .semantics { contentDescription = description }
                .pointerInput(cells) {
                    detectTapGestures { offset ->
                        val col = (offset.x / cellPx).toInt().coerceIn(0, GRID_COLUMNS - 1)
                        val row = (offset.y / cellPx).toInt().coerceIn(0, 6)
                        val cell = cells[col * 7 + row]
                        if (!cell.isFuture) clickHandler(cell.date)
                    }
                },
        ) {
            cells.forEachIndexed { index, cell ->
                val col = index / 7
                val row = index % 7
                val center = androidx.compose.ui.geometry.Offset(
                    col * cellPx + cellPx / 2f,
                    row * cellPx + cellPx / 2f,
                )
                val fillColor = if (cell.isFuture) emptyColor else Color(palette.color(cell.level, darkTheme))
                drawCircle(color = fillColor, radius = cellPx * 0.32f, center = center)
                if (cell.isToday(today)) {
                    drawCircle(
                        color = ringColor,
                        radius = cellPx * 0.44f,
                        center = center,
                        style = Stroke(width = cellPx * 0.09f),
                    )
                }
            }
        }
    }
}
