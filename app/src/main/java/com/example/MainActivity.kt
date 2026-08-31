package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.LanguageSelectorDialog
import com.example.ui.components.MCPHubBottomNavigation
import com.example.ui.components.MCPHubNavigationDrawerSheet
import com.example.ui.components.MCPHubTopBar
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.screens.AIAssistantScreen
import com.example.ui.screens.CropsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MarketComparisonScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PriceTrendsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SignupScreen
import com.example.ui.theme.MCPHubTheme
import com.example.ui.viewmodel.MCPHubViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MCPHubTheme {
                MCPHubApp()
            }
        }
    }
}

@Composable
fun MCPHubApp(
    viewModel: MCPHubViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MCPHubScreen.LANDING.route
    val currentScreen = MCPHubScreen.fromRoute(currentRoute)

    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var isLanguageDialogOpen by remember { mutableStateOf(false) }

    val isAuthOrLanding = currentScreen == MCPHubScreen.LANDING ||
            currentScreen == MCPHubScreen.LOGIN ||
            currentScreen == MCPHubScreen.SIGNUP

    if (isLanguageDialogOpen) {
        LanguageSelectorDialog(
            currentLanguage = uiState.currentLanguage,
            onLanguageSelected = {
                viewModel.setLanguage(it)
                isLanguageDialogOpen = false
            },
            onDismiss = { isLanguageDialogOpen = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isAuthOrLanding,
        drawerContent = {
            MCPHubNavigationDrawerSheet(
                currentScreen = currentScreen,
                isLoggedIn = uiState.isLoggedIn,
                currentLanguage = uiState.currentLanguage,
                onNavigate = { screen ->
                    coroutineScope.launch { drawerState.close() }
                    if (screen.route != currentRoute) {
                        navController.navigate(screen.route) {
                            popUpTo(MCPHubScreen.DASHBOARD.route)
                            launchSingleTop = true
                        }
                    }
                },
                onClose = {
                    coroutineScope.launch { drawerState.close() }
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(MCPHubScreen.LANDING.route) {
                        popUpTo(MCPHubScreen.LANDING.route) { inclusive = true }
                    }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (!isAuthOrLanding) {
                    MCPHubTopBar(
                        currentScreen = currentScreen,
                        unreadNotificationCount = uiState.notifications.count { !it.isRead },
                        currentLanguage = uiState.currentLanguage,
                        onMenuClick = {
                            coroutineScope.launch { drawerState.open() }
                        },
                        onLanguageClick = {
                            isLanguageDialogOpen = true
                        },
                        onNotificationClick = {
                            navController.navigate(MCPHubScreen.NOTIFICATIONS.route)
                        },
                        onProfileClick = {
                            navController.navigate(MCPHubScreen.PROFILE.route)
                        },
                        onAiClick = {
                            navController.navigate(MCPHubScreen.AI_ASSISTANT.route)
                        }
                    )
                }
            },
            bottomBar = {
                if (!isAuthOrLanding) {
                    MCPHubBottomNavigation(
                        currentScreen = currentScreen,
                        currentLanguage = uiState.currentLanguage,
                        onNavigate = { screen ->
                            if (screen.route != currentRoute) {
                                navController.navigate(screen.route) {
                                    popUpTo(MCPHubScreen.DASHBOARD.route)
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = MCPHubScreen.LANDING.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFF8FAF7))
            ) {
                composable(MCPHubScreen.LANDING.route) {
                    LandingScreen(
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        },
                        onLoginDemo = {
                            viewModel.loginDemoUser()
                            navController.navigate(MCPHubScreen.DASHBOARD.route)
                        }
                    )
                }

                composable(MCPHubScreen.LOGIN.route) {
                    LoginScreen(
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        },
                        onLoginSuccess = { profile ->
                            viewModel.loginDemoUser(profile)
                            navController.navigate(MCPHubScreen.DASHBOARD.route) {
                                popUpTo(MCPHubScreen.LANDING.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(MCPHubScreen.SIGNUP.route) {
                    SignupScreen(
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        },
                        onSignupSuccess = { profile ->
                            viewModel.loginDemoUser(profile)
                            navController.navigate(MCPHubScreen.DASHBOARD.route) {
                                popUpTo(MCPHubScreen.LANDING.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(MCPHubScreen.DASHBOARD.route) {
                    DashboardScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.CROPS.route) {
                    CropsScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.MARKETS.route) {
                    MarketsScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.PRICE_TRENDS.route) {
                    PriceTrendsScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.MARKET_COMPARISON.route) {
                    MarketComparisonScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.AI_ASSISTANT.route) {
                    AIAssistantScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.REPORTS.route) {
                    ReportsScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.NOTIFICATIONS.route) {
                    NotificationsScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.PROFILE.route) {
                    ProfileScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }

                composable(MCPHubScreen.SETTINGS.route) {
                    SettingsScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigate = { screen ->
                            navController.navigate(screen.route)
                        }
                    )
                }
            }
        }
    }
}
