package com.mathdroid.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.mathdroid.app.presentation.screen.home.HomeScreen
import com.mathdroid.app.presentation.screen.calculator.CalculatorScreen
import com.mathdroid.app.presentation.screen.statistics.StatisticsScreen
import com.mathdroid.app.presentation.screen.settings.SettingsScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Calculator : Screen("calculator")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
}

@Composable
fun MathDroidNavGraph() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = false, onClick = { navController.navigate(Screen.Home.route) }, label = { Text("Home") }, icon = { Icon(Icons.Default.Home, null) })
                NavigationBarItem(selected = false, onClick = { navController.navigate(Screen.Calculator.route) }, label = { Text("Calc") }, icon = { Icon(Icons.Default.Calculate, null) })
                NavigationBarItem(selected = false, onClick = { navController.navigate(Screen.Settings.route) }, label = { Text("Settings") }, icon = { Icon(Icons.Default.Settings, null) })
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.Home.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Calculator.route) { CalculatorScreen() }
            composable(Screen.Statistics.route) { StatisticsScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
