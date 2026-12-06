package com.daygrid.app.ui.habits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.daygrid.app.ui.list.HabitListViewModel

/**
 * v0.2 habits list: active habits with icon and subtitle, plus a
 * collapsible archive section. Row menu = edit / archive / delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onOpenHabit: (Long) -> Unit,
    onEditHabit: (Long) -> Unit,
    onCreateHabit: () -> Unit,
    viewModel: HabitListViewModel = hiltViewModel(),
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val archived by viewModel.archived.collectAsStateWithLifecycle()
    var archiveExpanded by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.habits_title)) },
                actions = {
                    TextButton(onClick = onCreateHabit) {
                        Text(stringResource(R.string.add_habit))
                    }
                },
            )
        },
    ) { padding ->
        if (habits.isEmpty() && archived.isEmpty()) {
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

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (habits.isNotEmpty()) {
                item(key = "active-header") {
                    Text(
                        stringResource(R.string.active_section),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(habits, key = { it.id }) { habit ->
                    HabitRow(
                        habit = habit,
                        archivedMode = false,
                        onOpen = { onOpenHabit(habit.id) },
                        onEdit = { onEditHabit(habit.id) },
                        onToggleArchive = { viewModel.setArchived(habit, !habit.archived) },
                        onRequestDelete = { deleteTarget = habit },
                    )
                }
            }
            if (archived.isNotEmpty()) {
                item(key = "archive-header") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { archiveExpanded = !archiveExpanded },
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.List,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(R.string.archived_section),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                            )
                            Icon(
                                if (archiveExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                            )
                        }
                    }
                }
                items(archived, key = { "archived-${it.id}" }) { habit ->
                    AnimatedVisibility(visible = archiveExpanded) {
                        HabitRow(
                            habit = habit,
                            archivedMode = true,
                            onOpen = { onOpenHabit(habit.id) },
                            onEdit = { onEditHabit(habit.id) },
                            onToggleArchive = { viewModel.setArchived(habit, false) },
                            onRequestDelete = { deleteTarget = habit },
                        )
                    }
                }
            }
        }
    }

    deleteTarget?.let { habit ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text)) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(habit); deleteTarget = null }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun HabitRow(
    habit: Habit,
    archivedMode: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onToggleArchive: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val menuOpen = remember { mutableStateOf(false) }
    val tint = Color(Palettes.byId(habit.colorSchemeId).iconTint())
    val subtitle = when {
        habit.type == HabitType.QUANTITATIVE && habit.dailyGoal != null ->
            stringResource(R.string.subtitle_goal, formatDouble(habit.dailyGoal))
        else -> stringResource(R.string.subtitle_daily)
    }

    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBox(habit.iconId, tint, sizeDp = 48, iconSizeDp = 24)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = { menuOpen.value = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.cd_more))
                }
                DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit_habit)) },
                        onClick = { menuOpen.value = false; onEdit() },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(if (archivedMode) R.string.unarchive else R.string.archive)) },
                        onClick = { menuOpen.value = false; onToggleArchive() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        onClick = { menuOpen.value = false; onRequestDelete() },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                    )
                }
            }
        }
    }
}
