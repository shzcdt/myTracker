package com.daygrid.app.ui

import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.daygrid.app.ui.components.DaygridBottomBar
import com.daygrid.app.ui.detail.HabitDetailScreen
import com.daygrid.app.ui.edit.HabitEditScreen
import com.daygrid.app.ui.habits.HabitsScreen
import com.daygrid.app.ui.today.TodayScreen

const val DEEP_LINK_PATTERN = "daygrid://habit/{habitId}"
private const val ROUTE_TODAY = "today"
private const val ROUTE_HABITS = "habits"

@Composable
fun AppNavHost(newIntent: Intent?) {
    val navController = rememberNavController()

    LaunchedEffect(newIntent) {
        newIntent?.let { navController.handleDeepLink(it) }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == ROUTE_TODAY || currentRoute == ROUTE_HABITS

    Scaffold(bottomBar = {
        if (showBottomBar) {
            DaygridBottomBar(
                selected = currentRoute ?: ROUTE_TODAY,
                onSelected = { tab ->
                    navController.navigate(tab) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
    }) { padding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_TODAY,
            modifier = Modifier.padding(padding),
        ) {
            composable(ROUTE_TODAY) {
                TodayScreen(
                    onOpenHabit = { id -> navController.navigate("detail/$id") },
                    onCreateHabit = { navController.navigate("edit") },
                    onOpenHabits = { navController.navigate(ROUTE_HABITS) { launchSingleTop = true } },
                )
            }
            composable(ROUTE_HABITS) {
                HabitsScreen(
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
}
