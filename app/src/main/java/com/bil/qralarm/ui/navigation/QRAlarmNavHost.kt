package com.bil.qralarm.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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

    // Same Material cross-fade as the default, but snappy (the library default is a
    // sluggish 700ms fade). Predictive back seeks this quick fade with the gesture.
    val spec = tween<Float>(durationMillis = 180)
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(spec) },
        exitTransition = { fadeOut(spec) },
        popEnterTransition = { fadeIn(spec) },
        popExitTransition = { fadeOut(spec) },
    ) {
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
