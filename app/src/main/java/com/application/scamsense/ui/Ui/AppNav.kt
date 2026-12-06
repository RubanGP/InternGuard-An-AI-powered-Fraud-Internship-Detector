package com.application.scamsense.ui.Ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.application.scamsense.ui.Ui.screens.HistoryScreen
import com.application.scamsense.ui.Ui.screens.HomeScreen
import com.application.scamsense.ui.Ui.screens.ReportsScreen
import com.application.scamsense.ui.Ui.screens.ResultScreen
import com.application.scamsense.ui.Ui.screens.ScanScreen
import com.application.scamsense.ui.Ui.screens.SettingsScreen

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Filled.Home),
    SCAN("scan", "Scan", Icons.Filled.Search),
    HISTORY("history", "History", Icons.Filled.History),
    REPORTS("reports", "Reports", Icons.Filled.Flag),
    SETTINGS("settings", "Settings", Icons.Filled.Settings)
}

private const val RESULT = "result"

/**
 * openResultId: set when the user taps an alert. The app then shows that alert's result screen.
 * onResultOpened: called once it has been handled, so it is not opened again.
 */
@Composable
fun ScamSenseApp(
    vm: AppViewModel = viewModel(),
    openResultId: Long? = null,
    onResultOpened: () -> Unit = {}
) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    LaunchedEffect(openResultId) {
        if (openResultId != null) {
            if (vm.openFromAlert(openResultId)) nav.navigate(RESULT) { launchSingleTop = true }
            onResultOpened()
        }
    }

    fun goTab(r: String) = nav.navigate(r) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    Tab.entries.forEach { tab ->
                        val selected = route == tab.route || (route == RESULT && tab == Tab.SCAN)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { goTab(tab.route) },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent,
                                selectedIconColor = MaterialTheme.colorScheme.onBackground,
                                selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Tab.HOME.route,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(200)) },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { fadeOut(tween(150)) }
        ) {
            composable(Tab.HOME.route) {
                HomeScreen(vm,
                    onScan = { goTab(Tab.SCAN.route) },
                    onHistory = { goTab(Tab.HISTORY.route) },
                    onReports = { goTab(Tab.REPORTS.route) },
                    onSettings = { goTab(Tab.SETTINGS.route) })
            }
            composable(Tab.SCAN.route) { ScanScreen(vm, onResult = { nav.navigate(RESULT) }) }
            composable(RESULT) { ResultScreen(vm, onBack = { nav.popBackStack() }) }
            composable(Tab.HISTORY.route) { HistoryScreen(vm) }
            composable(Tab.REPORTS.route) { ReportsScreen(vm) }
            composable(Tab.SETTINGS.route) { SettingsScreen(vm) }
        }
    }
}