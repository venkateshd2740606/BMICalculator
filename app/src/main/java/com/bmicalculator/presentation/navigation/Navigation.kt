package com.bmicalculator.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.bmicalculator.ads.AdManager
import com.bmicalculator.analytics.AnalyticsManager
import com.bmicalculator.domain.model.UserPreferences
import com.bmicalculator.presentation.ui.screens.bmi.*

sealed class Screen(val route: String) {
    data object Calculator : Screen("calculator")
    data object Results : Screen("results")
    data object History : Screen("history")
    data object Settings : Screen("settings")
}

@Composable
fun BMICalculatorNavHost(
    navController: NavHostController,
    adManager: AdManager,
    analyticsManager: AnalyticsManager,
    preferences: UserPreferences,
    startDestination: String = Screen.Calculator.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != Screen.Results.route) {
                NavigationBar {
                    listOf(
                        Triple(Screen.Calculator.route, Icons.Default.Calculate, "Calculator"),
                        Triple(Screen.History.route, Icons.Default.History, "History"),
                        Triple(Screen.Settings.route, Icons.Default.Settings, "Settings")
                    ).forEach { (route, icon, label) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, null) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination, Modifier.padding(padding)) {
            composable(Screen.Calculator.route) {
                CalculatorScreen(onShowResults = { navController.navigate(Screen.Results.route) })
            }
            composable(Screen.Results.route) {
                ResultsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.History.route) { HistoryScreen() }
            composable(Screen.Settings.route) { BmiSettingsScreen() }
        }
    }
}
