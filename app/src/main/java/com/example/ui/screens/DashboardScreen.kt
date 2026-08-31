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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Crop
import com.example.data.model.Market
import com.example.data.model.MockData
import com.example.ui.components.CropCard
import com.example.ui.components.NotificationCard
import com.example.ui.components.PriceCard
import com.example.ui.components.PriceTrendChart
import com.example.ui.components.SearchBarComponent
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldLight
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight
import com.example.ui.viewmodel.MCPHubUiState
import com.example.ui.viewmodel.MCPHubViewModel

@Composable
fun DashboardScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.currentLanguage
    val filteredCrops = if (uiState.cropSearchQuery.isBlank()) {
        uiState.crops
    } else {
        val query = uiState.cropSearchQuery.trim()
        uiState.crops.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.hindiName.contains(query, ignoreCase = true) ||
            it.marathiName.contains(query, ignoreCase = true) ||
            it.topMandiName.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("dashboard_screen")
    ) {
        // Welcome Banner & Location Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ForestGreenDark, ForestGreenPrimary)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Namaste, ${uiState.farmerProfile.name} 👋",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = LimeBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${uiState.farmerProfile.district}, ${uiState.farmerProfile.state} • Preferred: ${uiState.farmerProfile.preferredMandi}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Weather mini pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "⛅ 28°C", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Crop Search Bar
                    SearchBarComponent(
                        query = uiState.cropSearchQuery,
                        onQueryChange = { viewModel.updateCropSearch(it) },
                        placeholder = "Search crop rates (e.g. Onion, Wheat, Cotton)...",
                        onVoiceClick = { viewModel.toggleVoiceRecording() }
                    )
                }
            }
        }

        // Quick Stats KPI Cards (Horizontal Row)
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(
                    text = "TODAY'S MARKET HIGHLIGHTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ForestGreenPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PriceCard(
                        title = "Top Gain (Onion)",
                        value = "₹2,850/q",
                        subValue = "+8.78% today",
                        isPositive = true,
                        badge = "Surge",
                        modifier = Modifier.weight(1f)
                    )
                    PriceCard(
                        title = "Wheat (Khanna)",
                        value = "₹2,450/q",
                        subValue = "+₹175 above MSP",
                        isPositive = true,
                        badge = "Stable",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PriceCard(
                        title = "Daily Arrivals",
                        value = "38,400 T",
                        subValue = "Across 54 Mandis",
                        modifier = Modifier.weight(1f)
                    )
                    PriceCard(
                        title = "Cotton Export",
                        value = "₹7,350/q",
                        subValue = "-1.7% dip",
                        isPositive = false,
                        badge = "Hold",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // AI Assistant Entry Point Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0F5132), Color(0xFF1E7E34))
                        )
                    )
                    .clickable { onNavigate(MCPHubScreen.AI_ASSISTANT) }
                    .padding(16.dp)
                    .testTag("dashboard_ai_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(LimeBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = ForestGreenDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Ask MCPHub AgriBot",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(HarvestGold)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("AI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                        Text(
                            text = "\"Should I sell my 50 quintals of Onion now or wait 7 days?\"",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            lineHeight = 16.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = LimeBright,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Interactive Price Chart Section
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Interactive Price Chart",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenDark
                        )
                        Text(
                            text = "Touch & drag line to inspect spot prices",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Surface(
                        onClick = { onNavigate(MCPHubScreen.PRICE_TRENDS) },
                        color = MintGreenLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Full Analytics →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                PriceTrendChart(
                    crop = uiState.selectedCropForTrends,
                    selectedTimeframe = uiState.selectedTimeframe,
                    onTimeframeSelected = { viewModel.setTimeframe(it) }
                )
            }
        }

        // Market Comparison Tool Quick Entry
        item {
            Card(
                onClick = { onNavigate(MCPHubScreen.MARKET_COMPARISON) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("dashboard_comparison_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MintGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Market Comparison & Logistics",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenDark
                        )
                        Text(
                            text = "Compare Lasalgaon (₹2,850) vs Azadpur Delhi (₹3,150). Extra profit: +₹3,300!",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = ForestGreenPrimary
                    )
                }
            }
        }

        // Current Crop Price Cards (Live directory)
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = com.example.i18n.AppTranslations.currentCropPrices(lang),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark
                    )

                    Surface(
                        onClick = { onNavigate(MCPHubScreen.CROPS) },
                        color = Color.Transparent
                    ) {
                        Text(
                            text = "${com.example.i18n.AppTranslations.viewAll(lang)} (${uiState.crops.size}) →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        items(filteredCrops.take(4)) { crop ->
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                CropCard(
                    crop = crop,
                    onClick = {
                        viewModel.selectCrop(crop)
                        viewModel.selectCropForTrends(crop)
                        onNavigate(MCPHubScreen.PRICE_TRENDS)
                    }
                )
            }
        }

        // Recent Notifications & Advisories
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Alerts & Advisories",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark
                    )

                    Surface(
                        onClick = { onNavigate(MCPHubScreen.NOTIFICATIONS) },
                        color = Color.Transparent
                    ) {
                        Text(
                            text = "All Alerts →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        items(uiState.notifications.take(2)) { notif ->
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                NotificationCard(
                    item = notif,
                    onItemClick = {
                        viewModel.markNotificationAsRead(notif.id)
                        if (notif.cropId != null) {
                            val targetCrop = uiState.crops.find { it.id == notif.cropId }
                            if (targetCrop != null) {
                                viewModel.selectCrop(targetCrop)
                                viewModel.selectCropForTrends(targetCrop)
                                onNavigate(MCPHubScreen.PRICE_TRENDS)
                            }
                        }
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
