package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MCPHubTopBar(
    currentScreen: MCPHubScreen,
    unreadNotificationCount: Int,
    currentLanguage: String,
    onMenuClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    onLanguageClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ForestGreenDark,
        tonalElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = ForestGreenDark,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White,
                actionIconContentColor = Color.White
            ),
            navigationIcon = {
                if (onBackClick != null && currentScreen != MCPHubScreen.DASHBOARD && currentScreen != MCPHubScreen.LANDING) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("topbar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                } else {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("topbar_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "All Pages Menu",
                            tint = LimeBright
                        )
                    }
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onMenuClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(LimePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🌾",
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MCP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Hub",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = LimeBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(HarvestGold)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "AI",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                            }
                        }
                        val localizedScreenTitle = when (currentScreen) {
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
                            else -> currentScreen.title
                        }
                        Text(
                            text = localizedScreenTitle,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            },
            actions = {
                // Language Selector Pill
                val langLabel = when (com.example.i18n.AppTranslations.normalizeLang(currentLanguage)) {
                    "hi" -> "HI (हिंदी)"
                    "mr" -> "MR (मराठी)"
                    else -> "EN"
                }
                Surface(
                    onClick = onLanguageClick,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("language_selector_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Language",
                            tint = LimeBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = langLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                // AI Assistant Quick Action
                IconButton(
                    onClick = onAiClick,
                    modifier = Modifier.testTag("topbar_ai_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "AgriBot AI",
                        tint = LimeBright
                    )
                }

                // Notifications with Badge
                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier.testTag("topbar_notifications_btn")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotificationCount > 0) {
                                Badge(
                                    containerColor = HarvestGold,
                                    contentColor = Color.Black
                                ) {
                                    Text(text = "$unreadNotificationCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Alerts",
                            tint = Color.White
                        )
                    }
                }

                // Profile Quick Button
                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier.testTag("topbar_profile_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )
    }
}
