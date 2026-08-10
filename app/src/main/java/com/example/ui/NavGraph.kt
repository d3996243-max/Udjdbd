package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.IosBottomNavigationBar
import com.example.ui.screens.ImportConfigScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.MainConnectScreen
import com.example.ui.screens.ServerListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CyberBackground
import com.example.viewmodel.VpnViewModel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.components.WelcomeIntroOverlay

object NavRoutes {
    const val MAIN = "main"
    const val SERVERS = "servers"
    const val IMPORT = "import"
    const val LOGS = "logs"
    const val SETTINGS = "settings"
}

@Composable
fun AmneziaNavGraph(
    viewModel: VpnViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.MAIN
    var showWelcomeIntro by remember { mutableStateOf(true) }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                IosBottomNavigationBar(
                    currentRoute = currentRoute,
                    onTabSelected = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(NavRoutes.MAIN) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            },
            containerColor = CyberBackground,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CyberBackground)
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.MAIN,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(220)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                    popExitTransition = { fadeOut(animationSpec = tween(220)) }
                ) {
                    composable(NavRoutes.MAIN) {
                        MainConnectScreen(
                            viewModel = viewModel,
                            onNavigateToServers = { navController.navigate(NavRoutes.SERVERS) },
                            onNavigateToImport = { navController.navigate(NavRoutes.IMPORT) },
                            onNavigateToLogs = { navController.navigate(NavRoutes.LOGS) },
                            onNavigateToSettings = { navController.navigate(NavRoutes.SETTINGS) }
                        )
                    }

                    composable(NavRoutes.SERVERS) {
                        ServerListScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() },
                            onImportClick = { navController.navigate(NavRoutes.IMPORT) }
                        )
                    }

                    composable(NavRoutes.IMPORT) {
                        ImportConfigScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.LOGS) {
                        LogsScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (showWelcomeIntro) {
            WelcomeIntroOverlay(
                onDismiss = { showWelcomeIntro = false }
            )
        }
    }
}

