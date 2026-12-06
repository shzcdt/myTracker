package com.daygrid.app.ui.components

import androidx.annotation.DrawableRes
import com.daygrid.app.R
import com.daygrid.app.data.model.Habit

/**
 * Catalog of bundled habit icons. The database stores only the string id;
 * the drawables themselves live in res/drawable so the same resource works
 * in Compose (painterResource) and in RemoteViews (setImageViewResource).
 */
object IconCatalog {

    val ALL: List<String> = listOf(
        "star", "book", "run", "drop", "dumbbell", "moon", "pill", "apple",
        "coffee", "code", "sun", "music", "bicycle", "school", "work",
        "money", "food", "game", "art", "language", "heart",
    )

    fun byId(id: String): String =
        if (ALL.contains(id)) id else Habit.DEFAULT_ICON_ID

    @DrawableRes
    fun res(id: String): Int = resById(byId(id))

    private fun resById(id: String): Int = when (id) {
        "book" -> R.drawable.ic_habit_book
        "run" -> R.drawable.ic_habit_run
        "drop" -> R.drawable.ic_habit_drop
        "dumbbell" -> R.drawable.ic_habit_dumbbell
        "moon" -> R.drawable.ic_habit_moon
        "pill" -> R.drawable.ic_habit_pill
        "apple" -> R.drawable.ic_habit_apple
        "coffee" -> R.drawable.ic_habit_coffee
        "code" -> R.drawable.ic_habit_code
        "sun" -> R.drawable.ic_habit_sun
        "music" -> R.drawable.ic_habit_music
        "bicycle" -> R.drawable.ic_habit_bicycle
        "school" -> R.drawable.ic_habit_school
        "work" -> R.drawable.ic_habit_work
        "money" -> R.drawable.ic_habit_money
        "food" -> R.drawable.ic_habit_food
        "game" -> R.drawable.ic_habit_game
        "art" -> R.drawable.ic_habit_art
        "language" -> R.drawable.ic_habit_language
        "heart" -> R.drawable.ic_habit_heart
        else -> R.drawable.ic_habit_star
    }
}
