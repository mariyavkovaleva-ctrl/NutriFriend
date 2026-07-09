package com.neurodietolog.calories.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.ui.screens.AddFoodScreen
import com.neurodietolog.calories.ui.screens.DiaryScreen
import com.neurodietolog.calories.ui.screens.ProfileScreen
import com.neurodietolog.calories.ui.screens.SettingsScreen
import com.neurodietolog.calories.ui.screens.StatsScreen

sealed class Dest(val route: String, val label: String, val icon: ImageVector) {
    data object Diary : Dest("diary", "Дневник", Icons.Filled.Today)
    data object Add : Dest("add", "Добавить", Icons.Filled.Add)
    data object Stats : Dest("stats", "Статистика", Icons.Filled.BarChart)
    data object Settings : Dest("settings", "Настройки", Icons.Filled.Settings)
}

private val bottomItems = listOf(Dest.Diary, Dest.Add, Dest.Stats, Dest.Settings)

@Composable
fun MainScaffold(vm: AppViewModel) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                bottomItems.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Dest.Diary.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Dest.Diary.route) { DiaryScreen(vm) }
            composable(Dest.Add.route) {
                AddFoodScreen(vm, onDone = { navController.navigate(Dest.Diary.route) })
            }
            composable(Dest.Stats.route) { StatsScreen(vm) }
            composable(Dest.Settings.route) {
                SettingsScreen(vm, onOpenProfile = { navController.navigate("profile") })
            }
            composable("profile") { ProfileScreen(vm, onBack = { navController.popBackStack() }) }
        }
    }
}
