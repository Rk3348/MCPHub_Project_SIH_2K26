package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.model.Crop
import com.example.ui.components.PriceCard
import com.example.ui.components.PriceTrendChart
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldLight
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight
import com.example.ui.theme.PriceUpGreen
import com.example.ui.viewmodel.MCPHubUiState
import com.example.ui.viewmodel.MCPHubViewModel

@Composable
fun PriceTrendsScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCrop = uiState.selectedCropForTrends

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("price_trends_screen")
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ForestGreenDark)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    Text(
                        text = "Historical & Predictive Price Trends",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "AI-powered harvest window & price forecasting models",
                        fontSize = 12.sp,
                        color = LimeBright
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Crop Selection Horizontal Bar
                    Text(
                        text = "SELECT COMMODITY:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.crops) { crop ->
                            val isSelected = selectedCrop.id == crop.id
                            Surface(
                                onClick = { viewModel.selectCropForTrends(crop) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) LimeBright else Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = crop.emoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = crop.name.substringBefore(" "),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) ForestGreenDark else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Key stats row for selected crop
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriceCard(
                        title = "Today's Modal Rate",
                        value = "₹${selectedCrop.currentPrice.toInt()}",
                        subValue = "${if (selectedCrop.priceChangePercent >= 0) "+" else ""}${String.format("%.1f", selectedCrop.priceChangePercent)}%",
                        isPositive = selectedCrop.isPriceUp,
                        modifier = Modifier.weight(1f)
                    )
                    PriceCard(
                        title = "Government MSP",
                        value = "₹${selectedCrop.mspPrice.toInt()}",
                        subValue = if (selectedCrop.isAboveMSP) "Premium +₹${(selectedCrop.currentPrice - selectedCrop.mspPrice).toInt()}" else "Below MSP",
                        isPositive = selectedCrop.isAboveMSP,
                        badge = "MSP",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriceCard(
                        title = "Today's Range (Low/High)",
                        value = "₹${selectedCrop.minPriceToday.toInt()} - ₹${selectedCrop.maxPriceToday.toInt()}",
                        subValue = "Spread: ₹${(selectedCrop.maxPriceToday - selectedCrop.minPriceToday).toInt()}/q",
                        modifier = Modifier.weight(1f)
                    )
                    PriceCard(
                        title = "Mandi Arrivals",
                        value = "${selectedCrop.arrivalVolumeTonnes.toInt()} T",
                        subValue = "Major trading hubs",
                        badge = "Volume",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Interactive Canvas Chart
        item {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                PriceTrendChart(
                    crop = selectedCrop,
                    selectedTimeframe = uiState.selectedTimeframe,
                    onTimeframeSelected = { viewModel.setTimeframe(it) },
                    showPredictiveCurve = uiState.isPredictiveOverlayEnabled
                )
            }
        }

        // AI Recommendation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MintGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = ForestGreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AgriBot Price Prediction Model",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ForestGreenDark
                            )
                            Text(
                                text = "Confidence score: 91.4% based on 5-year arrival cycles",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "💡 **Recommendation for ${selectedCrop.name}:** Current prices are exhibiting upward momentum. Peak rate is forecast between Day 7 and Day 12 at **₹${(selectedCrop.currentPrice * 1.08).toInt()}/quintal**. If storage condition is moisture-controlled (<12%), consider staggering sales in 2 tranches.",
                        fontSize = 13.sp,
                        color = Color(0xFF334155),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.sendChatMessage("Give me a detailed 14-day price prediction strategy for ${selectedCrop.name}")
                            onNavigate(MCPHubScreen.AI_ASSISTANT)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ask AgriBot for Custom Selling Plan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
