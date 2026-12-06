package com.daygrid.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daygrid.app.R
import com.daygrid.app.core.formatDouble
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.domain.Palettes
import com.daygrid.app.ui.components.IconBox
import com.daygrid.app.ui.components.MiniSquareGrid
import com.daygrid.app.ui.components.PillButton
import com.daygrid.app.ui.list.HabitListViewModel

/**
 * v0.2 home screen: day progress header plus per-habit cards with the
 * mark pill, quick-add for quantitative habits and a 14-day mini grid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onOpenHabit: (Long) -> Unit,
    onCreateHabit: () -> Unit,
    onOpenHabits: () -> Unit,
    viewModel: HabitListViewModel = hiltViewModel(),
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val entries by viewModel.recentEntries.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()
    val darkTheme = isSystemInDarkTheme()
    var menuOpen by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateHabit) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_habit))
            }
        },
    ) { padding ->
        if (habits.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.empty_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        val marked = habits.count { entries[it.id]?.containsKey(today.toEpochDay()) == true }
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark()
                    Spacer(Modifier.width(10.dp))
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.cd_more))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.tab_habits)) },
                            onClick = { menuOpen = false; onOpenHabits() },
                        )
                    }
                }
                Text(
                    stringResource(R.string.today),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Text(
                    stringResource(R.string.day_progress, marked, habits.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { if (habits.isEmpty()) 0f else marked.toFloat() / habits.size },
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth(),
                )
            }
            items(habits, key = { it.id }) { habit ->
                TodayHabitCard(
                    habit = habit,
                    entries = entries[habit.id].orEmpty(),
                    todayEpochDay = today.toEpochDay(),
                    darkTheme = darkTheme,
                    onOpen = { onOpenHabit(habit.id) },
                    onToggle = {
                        if (habit.type == HabitType.BOOLEAN) viewModel.toggleToday(habit)
                    },
                    onQuickAdd = { viewModel.quickAdd(habit) },
                )
            }
        }
    }
}

/** Small 2×2 green squares brand logo. */
@Composable
private fun BrandMark() {
    val color = MaterialTheme.colorScheme.primary
    Box(Modifier.size(24.dp)) {
        listOf(0 to 0, 13 to 0, 0 to 13, 13 to 13).forEach { (x, y) ->
            Box(
                modifier = Modifier
                    .offset(x = x.dp, y = y.dp)
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color),
            )
        }
    }
}

@Composable
private fun TodayHabitCard(
    habit: Habit,
    entries: Map<Long, Double>,
    todayEpochDay: Long,
    darkTheme: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onQuickAdd: () -> Unit,
) {
    val tint = Color(Palettes.byId(habit.colorSchemeId).iconTint())
    val marked = entries.containsKey(todayEpochDay)
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(habit.iconId, tint, sizeDp = 48, iconSizeDp = 24)
                Text(
                    habit.name,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    maxLines = 1,
                )
                when (habit.type) {
                    HabitType.BOOLEAN ->
                        PillButton(
                            label = stringResource(if (marked) R.string.marked else R.string.mark_today),
                            filled = !marked,
                            onClick = onToggle,
                            leadingCheck = marked,
                        )
                    HabitType.QUANTITATIVE -> {
                        Column(horizontalAlignment = Alignment.End) {
                            val value = entries[todayEpochDay]
                            Text(
                                "${value?.let(::formatDouble) ?: "0"} / ${habit.dailyGoal?.let(::formatDouble) ?: "—"}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            val progress = if (habit.dailyGoal == null || habit.dailyGoal <= 0) 0f
                            else ((value ?: 0.0) / habit.dailyGoal).toFloat().coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .width(120.dp),
                            )
                        }
                        IconButton(onClick = onQuickAdd) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(tint),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.quick_add_cd))
                            }
                        }
                    }
                }
            }
            MiniSquareGrid(
                habitType = habit.type,
                entries = entries,
                dailyGoal = habit.dailyGoal,
                todayEpochDay = todayEpochDay,
                paletteId = habit.colorSchemeId,
                darkTheme = darkTheme,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}
