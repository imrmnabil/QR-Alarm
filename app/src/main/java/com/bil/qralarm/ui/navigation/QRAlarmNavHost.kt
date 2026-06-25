package com.bil.qralarm.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bil.qralarm.ui.alarmedit.AddEditAlarmScreen
import com.bil.qralarm.ui.home.HomeScreen
import com.bil.qralarm.ui.scancode.AddScanCodeScreen
import com.bil.qralarm.ui.settings.SettingsScreen

@Composable
fun QRAlarmNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onAddAlarm = { navController.navigate(Routes.alarmEdit()) },
                onEditAlarm = { id -> navController.navigate(Routes.alarmEdit(id)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            route = Routes.ALARM_EDIT,
            arguments = listOf(
                navArgument(Routes.ALARM_ID_ARG) {
                    type = NavType.LongType
                    defaultValue = Routes.NEW_ALARM_ID
                },
            ),
        ) {
            AddEditAlarmScreen(onClose = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onAddCode = { navController.navigate(Routes.ADD_SCAN_CODE) },
            )
        }
        composable(Routes.ADD_SCAN_CODE) {
            AddScanCodeScreen(onClose = { navController.popBackStack() })
        }
    }
}
