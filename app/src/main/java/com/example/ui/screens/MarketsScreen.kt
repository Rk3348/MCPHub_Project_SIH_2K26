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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Market
import com.example.ui.components.MarketCard
import com.example.ui.components.SearchBarComponent
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.MintGreenLight
import com.example.ui.viewmodel.MCPHubUiState
import com.example.ui.viewmodel.MCPHubViewModel

@Composable
fun MarketsScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val states = listOf("All", "Maharashtra", "Madhya Pradesh", "Delhi NCR", "Punjab", "Gujarat", "Andhra Pradesh")

    val filteredMarkets = uiState.markets.filter { market ->
        val matchesState = uiState.selectedMarketState == "All" || market.state.contains(uiState.selectedMarketState, ignoreCase = true)
        val matchesQuery = uiState.marketSearchQuery.isBlank() ||
                market.name.contains(uiState.marketSearchQuery, ignoreCase = true) ||
                market.district.contains(uiState.marketSearchQuery, ignoreCase = true) ||
                market.state.contains(uiState.marketSearchQuery, ignoreCase = true) ||
                market.topCrops.any { it.contains(uiState.marketSearchQuery, ignoreCase = true) }
        matchesState && matchesQuery
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("markets_screen")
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
                        text = "APMC Mandis & Marketing Yards",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Browse trading volumes, daily arrivals, and direct contacts",
                        fontSize = 12.sp,
                        color = LimeBright
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SearchBarComponent(
                        query = uiState.marketSearchQuery,
                        onQueryChange = { viewModel.updateMarketSearch(it) },
                        placeholder = "Search mandi by name, district, or crop..."
                    )
                }
            }
        }

        // State Filter Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                states.forEach { state ->
                    val isSelected = uiState.selectedMarketState == state
                    Surface(
                        onClick = { viewModel.selectMarketState(state) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) ForestGreenPrimary else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) ForestGreenPrimary else CardBorder),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Found ${filteredMarkets.size} Mandis",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )
                Text(
                    text = "Sorted by proximity",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        items(filteredMarkets) { market ->
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                MarketCard(
                    market = market,
                    onClick = {
                        viewModel.selectMarketForDetail(market)
                        viewModel.setComparisonMarket1(market)
                        onNavigate(MCPHubScreen.MARKET_COMPARISON)
                    },
                    onCallClick = {
                        viewModel.selectMarketForDetail(market)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
