package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight

@Composable
fun MCPHubBottomNavigation(
    currentScreen: MCPHubScreen,
    onNavigate: (MCPHubScreen) -> Unit,
    currentLanguage: String = "en",
    modifier: Modifier = Modifier
) {
    val bottomTabs = listOf(
        MCPHubScreen.DASHBOARD,
        MCPHubScreen.CROPS,
        MCPHubScreen.MARKETS,
        MCPHubScreen.PRICE_TRENDS,
        MCPHubScreen.AI_ASSISTANT
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = modifier.testTag("bottom_nav_bar")
    ) {
        bottomTabs.forEach { screen ->
            val isSelected = currentScreen == screen
            val icon = if (isSelected) screen.filledIcon else screen.outlinedIcon

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = screen.title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = when (screen) {
                            MCPHubScreen.DASHBOARD -> com.example.i18n.AppTranslations.navDashboard(currentLanguage)
                            MCPHubScreen.CROPS -> com.example.i18n.AppTranslations.navCrops(currentLanguage)
                            MCPHubScreen.MARKETS -> com.example.i18n.AppTranslations.navMarkets(currentLanguage)
                            MCPHubScreen.PRICE_TRENDS -> com.example.i18n.AppTranslations.navTrends(currentLanguage)
                            MCPHubScreen.AI_ASSISTANT -> com.example.i18n.AppTranslations.navAiAssistant(currentLanguage)
                            else -> screen.title
                        },
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ForestGreenDark,
                    selectedTextColor = ForestGreenPrimary,
                    indicatorColor = MintGreenLight,
                    unselectedIconColor = Color(0xFF64748B),
                    unselectedTextColor = Color(0xFF64748B)
                ),
                modifier = Modifier.testTag("nav_tab_${screen.name.lowercase()}")
            )
        }
    }
}

@Composable
fun MCPHubNavigationRail(
    currentScreen: MCPHubScreen,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val railTabs = listOf(
        MCPHubScreen.DASHBOARD,
        MCPHubScreen.CROPS,
        MCPHubScreen.MARKETS,
        MCPHubScreen.PRICE_TRENDS,
        MCPHubScreen.MARKET_COMPARISON,
        MCPHubScreen.AI_ASSISTANT,
        MCPHubScreen.REPORTS,
        MCPHubScreen.NOTIFICATIONS,
        MCPHubScreen.PROFILE,
        MCPHubScreen.SETTINGS
    )

    NavigationRail(
        containerColor = ForestGreenDark,
        contentColor = Color.White,
        modifier = modifier.testTag("nav_rail")
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LimePrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🌾", fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            railTabs.forEach { screen ->
                val isSelected = currentScreen == screen
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onNavigate(screen) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) screen.filledIcon else screen.outlinedIcon,
                            contentDescription = screen.title
                        )
                    },
                    label = {
                        Text(
                            text = screen.title.take(8),
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = ForestGreenDark,
                        selectedTextColor = LimeBright,
                        indicatorColor = LimeBright,
                        unselectedIconColor = Color.White.copy(alpha = 0.7f),
                        unselectedTextColor = Color.White.copy(alpha = 0.7f)
                    )
                )
            }
        }
    }
}

@Composable
fun MCPHubNavigationDrawerSheet(
    currentScreen: MCPHubScreen,
    isLoggedIn: Boolean,
    onNavigate: (MCPHubScreen) -> Unit,
    onClose: () -> Unit,
    onLogout: () -> Unit,
    currentLanguage: String = "en",
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        tonalElevation = 16.dp,
        modifier = modifier
            .fillMaxHeight()
            .width(310.dp)
            .testTag("app_navigation_drawer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Drawer Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ForestGreenDark)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(LimePrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🌾", fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "MCPHub Agri",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Market Intelligence",
                                    fontSize = 12.sp,
                                    color = LimeBright
                                )
                            }
                        }

                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Menu",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isLoggedIn) "Logged in as Farmer Ramesh Patel" else "Guest Mode • Sign in for personalized mandi alerts",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Sections
            DrawerSectionHeader("PRIMARY DASHBOARD")
            DrawerNavItem(MCPHubScreen.DASHBOARD, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.CROPS, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.MARKETS, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.PRICE_TRENDS, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

            DrawerSectionHeader("ANALYTICS & AI")
            DrawerNavItem(MCPHubScreen.MARKET_COMPARISON, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.AI_ASSISTANT, currentScreen, onNavigate, onClose, badge = "AI", currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.REPORTS, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.NOTIFICATIONS, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

            DrawerSectionHeader("ACCOUNT & ONBOARDING")
            DrawerNavItem(MCPHubScreen.PROFILE, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.SETTINGS, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            DrawerNavItem(MCPHubScreen.LANDING, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)

            if (!isLoggedIn) {
                DrawerNavItem(MCPHubScreen.LOGIN, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
                DrawerNavItem(MCPHubScreen.SIGNUP, currentScreen, onNavigate, onClose, currentLanguage = currentLanguage)
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = {
                        onLogout()
                        onClose()
                    },
                    color = Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🚪 Log Out",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF94A3B8),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerNavItem(
    screen: MCPHubScreen,
    currentScreen: MCPHubScreen,
    onNavigate: (MCPHubScreen) -> Unit,
    onClose: () -> Unit,
    badge: String? = null,
    currentLanguage: String = "en"
) {
    val isSelected = currentScreen == screen
    val localizedTitle = when (screen) {
        MCPHubScreen.DASHBOARD -> com.example.i18n.AppTranslations.navDashboard(currentLanguage)
        MCPHubScreen.CROPS -> com.example.i18n.AppTranslations.navCrops(currentLanguage)
        MCPHubScreen.MARKETS -> com.example.i18n.AppTranslations.navMarkets(currentLanguage)
        MCPHubScreen.MARKET_COMPARISON -> com.example.i18n.AppTranslations.navCompare(currentLanguage)
        MCPHubScreen.PRICE_TRENDS -> com.example.i18n.AppTranslations.navTrends(currentLanguage)
        MCPHubScreen.AI_ASSISTANT -> com.example.i18n.AppTranslations.navAiAssistant(currentLanguage)
        MCPHubScreen.REPORTS -> com.example.i18n.AppTranslations.navReports(currentLanguage)
        MCPHubScreen.NOTIFICATIONS -> com.example.i18n.AppTranslations.navNotifications(currentLanguage)
        MCPHubScreen.PROFILE -> com.example.i18n.AppTranslations.navProfile(currentLanguage)
        MCPHubScreen.SETTINGS -> com.example.i18n.AppTranslations.navSettings(currentLanguage)
        MCPHubScreen.LANDING -> com.example.i18n.AppTranslations.navLanding(currentLanguage)
        MCPHubScreen.LOGIN -> com.example.i18n.AppTranslations.navLogin(currentLanguage)
        MCPHubScreen.SIGNUP -> com.example.i18n.AppTranslations.navSignup(currentLanguage)
        else -> screen.title
    }
    Surface(
        onClick = {
            onNavigate(screen)
            onClose()
        },
        color = if (isSelected) MintGreenLight else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag("drawer_nav_${screen.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isSelected) screen.filledIcon else screen.outlinedIcon,
                contentDescription = screen.title,
                tint = if (isSelected) ForestGreenPrimary else Color(0xFF475569),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = localizedTitle,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) ForestGreenDark else Color(0xFF1E293B),
                modifier = Modifier.weight(1f)
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(HarvestGold)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            } else if (isSelected) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
