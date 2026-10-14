package com.daygrid.app.ui

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.daygrid.app.ui.detail.HabitDetailScreen
import com.daygrid.app.ui.edit.HabitEditScreen
import com.daygrid.app.ui.list.HabitListScreen

const val DEEP_LINK_PATTERN = "daygrid://habit/{habitId}"

@Composable
fun AppNavHost(newIntent: Intent?) {
    val navController = rememberNavController()

    LaunchedEffect(newIntent) {
        newIntent?.let { navController.handleDeepLink(it) }
    }

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            HabitListScreen(
                onOpenHabit = { id -> navController.navigate("detail/$id") },
                onEditHabit = { id -> navController.navigate("edit?habitId=$id") },
                onCreateHabit = { navController.navigate("edit") },
            )
        }
        composable(
            route = "detail/{habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.LongType }),
            deepLinks = listOf(navDeepLink { uriPattern = DEEP_LINK_PATTERN }),
        ) {
            HabitDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate("edit?habitId=$id") },
            )
        }
        composable(
            route = "edit?habitId={habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.LongType; defaultValue = 0L }),
        ) {
            HabitEditScreen(onDone = { navController.popBackStack() })
        }
    }
}
