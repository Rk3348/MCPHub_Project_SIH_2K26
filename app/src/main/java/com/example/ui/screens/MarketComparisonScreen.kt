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
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.data.model.Crop
import com.example.data.model.Market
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
fun MarketComparisonScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val crop = uiState.comparisonCrop
    val m1 = uiState.comparisonMarket1
    val m2 = uiState.comparisonMarket2
    val weight = uiState.cargoWeightQuintals

    // Calculate Financials
    val m1Rate = crop.currentPrice
    val m2Rate = if (m2.id == "mandi_azadpur") crop.currentPrice * 1.105 else crop.currentPrice * 0.98

    val m1Gross = m1Rate * weight
    val m2Gross = m2Rate * weight

    val m1Transport = (m1.distanceKm * 20.0).coerceAtLeast(600.0)
    val m2Transport = (m2.distanceKm * 25.0).coerceAtLeast(1200.0)

    val m1Net = m1Gross - m1Transport
    val m2Net = m2Gross - m2Transport

    val netProfitDiff = m2Net - m1Net
    val isM2Better = netProfitDiff > 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("market_comparison_screen")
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
                        text = "Mandi Comparison & Logistics",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Calculate net profit after deducting transport & mandi cess",
                        fontSize = 12.sp,
                        color = LimeBright
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Crop Selection Row
                    Text(
                        text = "SELECT COMMODITY TO COMPARE:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.crops) { c ->
                            val isSelected = c.id == crop.id
                            Surface(
                                onClick = { viewModel.setComparisonCrop(c) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) LimeBright else Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = c.emoji, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = c.name.substringBefore(" "),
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

        // Cargo Weight Slider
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cargo Harvest Load",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenDark
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MintGreenLight)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${weight.toInt()} Quintals (${(weight * 0.1).toInt()} Tonnes)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreenPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Slider(
                        value = weight.toFloat(),
                        onValueChange = { viewModel.updateCargoWeight(it.toDouble()) },
                        valueRange = 10f..300f,
                        steps = 29,
                        colors = SliderDefaults.colors(
                            thumbColor = ForestGreenPrimary,
                            activeTrackColor = ForestGreenPrimary,
                            inactiveTrackColor = MintGreenLight
                        )
                    )
                }
            }
        }

        // Side-by-Side Comparison Cards
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "SIDE-BY-SIDE MANDI FINANCIALS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ForestGreenPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Mandi 1 Card
                    MandiComparisonColumn(
                        market = m1,
                        cropRate = m1Rate,
                        gross = m1Gross,
                        transportCost = m1Transport,
                        netInHand = m1Net,
                        isWinner = !isM2Better,
                        modifier = Modifier.weight(1f)
                    )

                    // Mandi 2 Card
                    MandiComparisonColumn(
                        market = m2,
                        cropRate = m2Rate,
                        gross = m2Gross,
                        transportCost = m2Transport,
                        netInHand = m2Net,
                        isWinner = isM2Better,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Net Verdict Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isM2Better) Color(0xFFF0FDF4) else Color(0xFFFEF3C7)),
                border = BorderStroke(1.dp, if (isM2Better) PriceUpGreen else HarvestGold),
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
                                .background(if (isM2Better) MintGreenLight else HarvestGoldLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = null,
                                tint = if (isM2Better) PriceUpGreen else Color(0xFFB45309),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Profit Optimization Verdict",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ForestGreenDark
                            )
                            Text(
                                text = if (isM2Better)
                                    "✨ Selling at ${m2.name} earns +₹${Math.abs(netProfitDiff).toInt()} EXTRA net profit after travel!"
                                else
                                    "⚠️ Local sale at ${m1.name} saves ₹${Math.abs(netProfitDiff).toInt()} in logistics costs.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isM2Better) ForestGreenPrimary else Color(0xFFB45309)
                            )
                        }
                    }
                }
            }
        }

        // Mandi Switcher Options
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = "Select Other Mandis To Test:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.markets) { m ->
                        val isM1 = m.id == m1.id
                        val isM2 = m.id == m2.id
                        Surface(
                            onClick = {
                                if (!isM1) viewModel.setComparisonMarket2(m)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isM2) MintGreenLight else Color.White,
                            border = BorderStroke(1.dp, if (isM2) ForestGreenPrimary else CardBorder),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${m.name.take(14)} (${m.distanceKm}km)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isM2) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isM2) ForestGreenDark else Color(0xFF475569)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun MandiComparisonColumn(
    market: Market,
    cropRate: Double,
    gross: Double,
    transportCost: Double,
    netInHand: Double,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(if (isWinner) 2.dp else 1.dp, if (isWinner) ForestGreenPrimary else CardBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (isWinner) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MintGreenLight)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("⭐ BEST RETURN", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreenPrimary)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = market.name.take(18),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenDark,
                maxLines = 1
            )
            Text(
                text = "📍 ${market.distanceKm} km away",
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("Mandi Rate", fontSize = 10.sp, color = Color(0xFF64748B))
            Text("₹${cropRate.toInt()}/q", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ForestGreenDark)

            Spacer(modifier = Modifier.height(8.dp))

            Text("Gross Value", fontSize = 10.sp, color = Color(0xFF64748B))
            Text("₹${gross.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))

            Spacer(modifier = Modifier.height(4.dp))

            Text("Transport Cost", fontSize = 10.sp, color = Color(0xFF64748B))
            Text("-₹${transportCost.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFDC2626))

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isWinner) MintGreenLight else Color(0xFFF1F5F9),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("NET IN HAND", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                    Text(
                        "₹${netInHand.toInt()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isWinner) ForestGreenDark else Color(0xFF1E293B)
                    )
                }
            }
        }
    }
}
