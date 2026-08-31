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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Crop
import com.example.data.model.CropCategory
import com.example.ui.components.CropCard
import com.example.ui.components.SearchBarComponent
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight
import com.example.ui.theme.PriceUpGreen
import com.example.ui.viewmodel.MCPHubUiState
import com.example.ui.viewmodel.MCPHubViewModel

@Composable
fun CropsScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortOrder by remember { mutableStateOf("Default") } // Default, HighPrice, Surge, AboveMSP

    val lang = uiState.currentLanguage
    val filteredCrops = uiState.crops.filter { crop ->
        val matchesCategory = uiState.selectedCropCategory == CropCategory.ALL || crop.category == uiState.selectedCropCategory
        val query = uiState.cropSearchQuery.trim()
        val matchesQuery = query.isBlank() ||
                crop.name.contains(query, ignoreCase = true) ||
                crop.hindiName.contains(query, ignoreCase = true) ||
                crop.marathiName.contains(query, ignoreCase = true) ||
                crop.topMandiName.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
    }.let { list ->
        when (sortOrder) {
            "HighPrice" -> list.sortedByDescending { it.currentPrice }
            "Surge" -> list.sortedByDescending { it.priceChangePercent }
            "AboveMSP" -> list.filter { it.isAboveMSP }
            else -> list
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("crops_screen")
    ) {
        item {
            // Header Info Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ForestGreenDark)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    Text(
                        text = com.example.i18n.AppTranslations.cropsTitle(lang),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = com.example.i18n.AppTranslations.cropsSubtitle(lang),
                        fontSize = 12.sp,
                        color = LimeBright
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SearchBarComponent(
                        query = uiState.cropSearchQuery,
                        onQueryChange = { viewModel.updateCropSearch(it) },
                        selectedCategory = uiState.selectedCropCategory,
                        onCategorySelected = { viewModel.selectCropCategory(it) },
                        onVoiceClick = { viewModel.toggleVoiceRecording() }
                    )
                }
            }
        }

        // Sort / Filter Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(18.dp)
                )

                listOf(
                    "Default" to "All Listings",
                    "Surge" to "🔥 Highest Surge",
                    "HighPrice" to "💎 High Value",
                    "AboveMSP" to "✅ Above MSP"
                ).forEach { (key, label) ->
                    val isSelected = sortOrder == key
                    Surface(
                        onClick = { sortOrder = key },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) MintGreenLight else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) ForestGreenPrimary else CardBorder),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) ForestGreenDark else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        // Summary count
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing ${filteredCrops.size} Commodities",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )
                Text(
                    text = "Updated 10 mins ago",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        items(filteredCrops) { crop ->
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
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

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
