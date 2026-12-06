package com.daygrid.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.daygrid.app.R

/** Bottom tab bar of the v0.2 shell: Today / Habits. */
@Composable
fun DaygridBottomBar(
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        NavigationBarItem(
            selected = selected == "today",
            onClick = { onSelected("today") },
            icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_today)) },
        )
        NavigationBarItem(
            selected = selected == "habits",
            onClick = { onSelected("habits") },
            icon = { Icon(Icons.Default.Done, contentDescription = null) },
            label = { Text(stringResource(R.string.tab_habits)) },
        )
    }
}
