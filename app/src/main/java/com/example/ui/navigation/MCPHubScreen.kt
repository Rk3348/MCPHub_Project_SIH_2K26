package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector

enum class MCPHubScreen(
    val title: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
    val isMainTab: Boolean = false,
    val route: String = ""
) {
    LANDING("Welcome", Icons.Filled.Home, Icons.Outlined.Home, false, "landing"),
    LOGIN("Login", Icons.Filled.Person, Icons.Outlined.Person, false, "login"),
    SIGNUP("Sign Up", Icons.Filled.Person, Icons.Outlined.Person, false, "signup"),
    DASHBOARD("Dashboard", Icons.Filled.Home, Icons.Outlined.Home, true, "dashboard"),
    CROPS("Crops & Prices", Icons.Filled.Grass, Icons.Outlined.Grass, true, "crops"),
    MARKETS("APMC Mandis", Icons.Filled.Storefront, Icons.Outlined.Storefront, true, "markets"),
    PRICE_TRENDS("Price Trends", Icons.Filled.Analytics, Icons.Outlined.Analytics, true, "price_trends"),
    MARKET_COMPARISON("Compare Markets", Icons.Filled.CompareArrows, Icons.Outlined.CompareArrows, false, "market_comparison"),
    AI_ASSISTANT("AgriBot AI", Icons.Filled.Psychology, Icons.Outlined.Psychology, true, "ai_assistant"),
    REPORTS("Market Reports", Icons.Filled.Description, Icons.Outlined.Description, false, "reports"),
    NOTIFICATIONS("Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications, false, "notifications"),
    PROFILE("Farmer Profile", Icons.Filled.Person, Icons.Outlined.Person, false, "profile"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, false, "settings");

    companion object {
        fun fromRoute(route: String?): MCPHubScreen {
            return values().firstOrNull { it.route == route } ?: DASHBOARD
        }
    }
}
