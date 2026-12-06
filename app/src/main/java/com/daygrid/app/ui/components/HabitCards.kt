package com.daygrid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.domain.CellLevel
import com.daygrid.app.domain.Palettes
import com.daygrid.app.domain.levelFor

/** 14-day mini history as rounded squares, oldest left, today outlined. */
@Composable
fun MiniSquareGrid(
    habitType: HabitType,
    entries: Map<Long, Double>,
    dailyGoal: Double?,
    todayEpochDay: Long,
    paletteId: String,
    darkTheme: Boolean,
    days: Int = 14,
    modifier: Modifier = Modifier,
) {
    val palette = Palettes.byId(paletteId)
    val shape = RoundedCornerShape(6.dp)
    Row(modifier = modifier) {
        for (i in (days - 1) downTo 0) {
            val epochDay = todayEpochDay - i
            val level = levelFor(habitType, entries[epochDay], dailyGoal)
            val color = Color(palette.color(level, darkTheme))
            Box(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(18.dp)
                    .clip(shape)
                    .background(color)
                    .then(
                        if (i == 0) {
                            Modifier.border(
                                1.5.dp,
                                MaterialTheme.colorScheme.onSurface,
                                shape,
                            )
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }
}

/** Rounded tinted square with the habit icon inside. */
@Composable
fun IconBox(
    iconId: String,
    tintBackground: Color,
    modifier: Modifier = Modifier,
    sizeDp: Int = 56,
    iconSizeDp: Int = 28,
) {
    val shape = RoundedCornerShape((sizeDp / 3.5).dp)
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(tintBackground),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(IconCatalog.res(iconId)),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(iconSizeDp.dp),
        )
    }
}

/** Rounded action button: filled = actionable, tinted = already done. */
@Composable
fun PillButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingCheck: Boolean = false,
) {
    val bg = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
    val fg = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingCheck) {
            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(label, color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
    }
}
