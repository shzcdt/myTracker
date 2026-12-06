package com.daygrid.app.ui.list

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daygrid.app.R
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.domain.Palettes
import com.daygrid.app.domain.levelFor
import com.daygrid.app.ui.components.DeleteConfirmDialog
import com.daygrid.app.ui.components.ValueDialog
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitListScreen(
    onOpenHabit: (Long) -> Unit,
    onEditHabit: (Long) -> Unit,
    onCreateHabit: () -> Unit,
    viewModel: HabitListViewModel = hiltViewModel(),
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val archived by viewModel.archived.collectAsStateWithLifecycle()
    val entries by viewModel.recentEntries.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()
    val darkTheme = isSystemInDarkTheme()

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

    var valueDialogHabit by remember { mutableStateOf<Habit?>(null) }
    var deleteDialogHabit by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.list_title)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateHabit) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_habit))
            }
        },
    ) { padding ->
        if (habits.isEmpty() && archived.isEmpty()) {
            EmptyState(Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(habits, key = { it.id }) { habit ->
                    HabitCard(
                        habit = habit,
                        entries = entries[habit.id].orEmpty(),
                        today = today,
                        darkTheme = darkTheme,
                        archivedMode = false,
                        onClick = { onOpenHabit(habit.id) },
                        onToggleToday = {
                            if (habit.type == HabitType.BOOLEAN) {
                                viewModel.toggleToday(habit)
                            } else {
                                valueDialogHabit = habit
                            }
                        },
                        onEdit = { onEditHabit(habit.id) },
                        onArchive = { viewModel.setArchived(habit, true) },
                        onUnarchive = { viewModel.setArchived(habit, false) },
                        onDelete = { deleteDialogHabit = habit },
                    )
                }
                if (archived.isNotEmpty()) {
                    item(key = "archive-header") {
                        Text(
                            text = stringResource(R.string.archived_section),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    items(archived, key = { "archived-${it.id}" }) { habit ->
                        HabitCard(
                            habit = habit,
                            entries = entries[habit.id].orEmpty(),
                            today = today,
                            darkTheme = darkTheme,
                            archivedMode = true,
                            onClick = { onOpenHabit(habit.id) },
                            onToggleToday = {},
                            onEdit = { onEditHabit(habit.id) },
                            onArchive = { viewModel.setArchived(habit, true) },
                            onUnarchive = { viewModel.setArchived(habit, false) },
                            onDelete = { deleteDialogHabit = habit },
                        )
                    }
                }
            }
        }
    }

    valueDialogHabit?.let { habit ->
        ValueDialog(
            initialValue = entries[habit.id]?.get(today.toEpochDay()),
            onConfirm = { value ->
                viewModel.setValue(habit, today, value)
                valueDialogHabit = null
            },
            onDismiss = { valueDialogHabit = null },
        )
    }
    deleteDialogHabit?.let { habit ->
        DeleteConfirmDialog(
            onConfirm = {
                viewModel.delete(habit)
                deleteDialogHabit = null
            },
            onDismiss = { deleteDialogHabit = null },
        )
    }
}

@Composable
private fun HabitCard(
    habit: Habit,
    entries: Map<Long, Double>,
    today: LocalDate,
    darkTheme: Boolean,
    archivedMode: Boolean,
    onClick: () -> Unit,
    onToggleToday: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onUnarchive: () -> Unit,
    onDelete: () -> Unit,
) {
    val menuOpen = remember { mutableStateOf(false) }
    val moreLabel = stringResource(R.string.cd_more)

    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                MiniGrid(
                    habit = habit,
                    entries = entries,
                    today = today,
                    darkTheme = darkTheme,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (!archivedMode) {
                val marked = entries.containsKey(today.toEpochDay())
                IconButton(onClick = onToggleToday) {
                    Icon(
                        imageVector = if (habit.type == HabitType.BOOLEAN) Icons.Default.Done else Icons.Default.Add,
                        contentDescription = stringResource(R.string.mark_today),
                        tint = if (marked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Box {
                IconButton(onClick = { menuOpen.value = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = moreLabel)
                }
                DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit_habit)) },
                        onClick = { menuOpen.value = false; onEdit() },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(if (archivedMode) R.string.unarchive else R.string.archive)) },
                        onClick = { menuOpen.value = false; if (archivedMode) onUnarchive() else onArchive() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        onClick = { menuOpen.value = false; onDelete() },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                    )
                }
            }
        }
    }
}

@Composable
fun MiniGrid(
    habit: Habit,
    entries: Map<Long, Double>,
    today: LocalDate,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    days: Int = 14,
) {
    val palette = Palettes.byId(habit.colorSchemeId)
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (i in (days - 1) downTo 0) {
            val day = today.minusDays(i.toLong())
            val level = levelFor(habit.type, entries[day.toEpochDay()], habit.dailyGoal)
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Color(palette.color(level, darkTheme))),
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.size(8.dp))
        Text(
            stringResource(R.string.empty_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
