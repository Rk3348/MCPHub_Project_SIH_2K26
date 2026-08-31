package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LanguageSelectorDialog
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight
import com.example.ui.viewmodel.MCPHubUiState
import com.example.ui.viewmodel.MCPHubViewModel

@Composable
fun SettingsScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    var isLanguageDialogOpen by remember { mutableStateOf(false) }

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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("settings_screen")
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ForestGreenDark)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    Text(
                        text = "App Settings & Preferences",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Language, pricing units, notifications, and offline sync",
                        fontSize = 12.sp,
                        color = LimeBright
                    )
                }
            }
        }

        // Section 1: Regional & Units
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("REGIONAL & LOCALIZATION", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreenPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingRowItem(
                            icon = Icons.Default.Language,
                            title = "App Language",
                            subtitle = uiState.currentLanguage,
                            onClick = { isLanguageDialogOpen = true }
                        )

                        SettingRowItem(
                            icon = Icons.Default.Tune,
                            title = "Price & Weight Units",
                            subtitle = "₹ Indian Rupee / Quintal (100 kg)",
                            onClick = {}
                        )
                    }
                }
            }
        }

        // Section 2: Notifications & Feeds
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Text("NOTIFICATIONS & ALERTS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreenPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingToggleItem(
                            icon = Icons.Default.Notifications,
                            title = "Mandi Price Alerts",
                            subtitle = "Instant alert when crop price crosses ±5%",
                            checked = uiState.isPriceAlertEnabled,
                            onCheckedChange = { viewModel.togglePriceAlerts() }
                        )

                        SettingToggleItem(
                            icon = Icons.Default.TrendingUp,
                            title = "AI Predictive Overlay",
                            subtitle = "Show forecast trajectories on charts",
                            checked = uiState.isPredictiveOverlayEnabled,
                            onCheckedChange = { viewModel.togglePredictiveOverlay() }
                        )

                        SettingToggleItem(
                            icon = Icons.Default.WifiOff,
                            title = "Offline Mandi Cache",
                            subtitle = "Store last synced rates for poor connectivity",
                            checked = uiState.isOfflineCacheEnabled,
                            onCheckedChange = { viewModel.toggleOfflineCache() }
                        )
                    }
                }
            }
        }

        // Section 3: About & Support
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("SUPPORT & LEGAL", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreenPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingRowItem(
                            icon = Icons.Default.HelpOutline,
                            title = "Kisan Helpline & Support",
                            subtitle = "Toll-Free 1800-180-1551",
                            onClick = {}
                        )

                        SettingRowItem(
                            icon = Icons.Default.Policy,
                            title = "Terms & Data Privacy",
                            subtitle = "National Agriculture Market (e-NAM) guidelines",
                            onClick = {}
                        )
                    }
                }
            }
        }

        // App Version Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("MCPHub v1.0.0 (Production Build)", fontSize = 12.sp, color = Color(0xFF94A3B8))
                Text("Empowering Indian Agriculture with AI & Open Mandi Feeds", fontSize = 11.sp, color = Color(0xFFCBD5E1))
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun SettingRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MintGreenLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
        }

        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
    }
}

@Composable
private fun SettingToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MintGreenLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ForestGreenPrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFE2E8F0)
            )
        )
    }
}
