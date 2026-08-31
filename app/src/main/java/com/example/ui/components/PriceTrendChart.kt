package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Crop
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimePrimary
import com.example.ui.theme.MintGreenLight
import com.example.ui.viewmodel.PriceTimeframe

@Composable
fun PriceTrendChart(
    crop: Crop,
    selectedTimeframe: PriceTimeframe,
    onTimeframeSelected: (PriceTimeframe) -> Unit,
    showMspBaseline: Boolean = true,
    showPredictiveCurve: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Generate timeframe data based on selection
    val baseData = when (selectedTimeframe) {
        PriceTimeframe.SEVEN_DAYS -> crop.priceTrend7D
        PriceTimeframe.ONE_MONTH -> listOf(
            crop.currentPrice * 0.92,
            crop.currentPrice * 0.90,
            crop.currentPrice * 0.94,
            crop.currentPrice * 0.93,
            crop.currentPrice * 0.97,
            crop.currentPrice * 0.98,
            crop.currentPrice
        )
        PriceTimeframe.THREE_MONTHS -> listOf(
            crop.currentPrice * 0.85,
            crop.currentPrice * 0.88,
            crop.currentPrice * 0.84,
            crop.currentPrice * 0.91,
            crop.currentPrice * 0.95,
            crop.currentPrice * 0.97,
            crop.currentPrice
        )
        PriceTimeframe.ONE_YEAR -> listOf(
            crop.currentPrice * 0.78,
            crop.currentPrice * 0.82,
            crop.currentPrice * 0.88,
            crop.currentPrice * 0.83,
            crop.currentPrice * 0.92,
            crop.currentPrice * 0.96,
            crop.currentPrice
        )
        PriceTimeframe.FIVE_YEARS -> listOf(
            crop.currentPrice * 0.60,
            crop.currentPrice * 0.68,
            crop.currentPrice * 0.75,
            crop.currentPrice * 0.85,
            crop.currentPrice * 0.92,
            crop.currentPrice * 0.96,
            crop.currentPrice
        )
    }

    val labels = when (selectedTimeframe) {
        PriceTimeframe.SEVEN_DAYS -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today")
        PriceTimeframe.ONE_MONTH -> listOf("W1", "W2", "W3", "W4", "W5", "W6", "Now")
        PriceTimeframe.THREE_MONTHS -> listOf("Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Now")
        PriceTimeframe.ONE_YEAR -> listOf("Q1", "Q2", "Q3", "Q4", "Q1", "Q2", "Now")
        PriceTimeframe.FIVE_YEARS -> listOf("2022", "2023", "2024", "2025", "2026", "2027", "Now")
    }

    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_price_chart")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Bar: Chart title, current price & scrubbing value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${crop.name} Price Intelligence",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark
                    )
                    val activePrice = if (selectedIndex != null && selectedIndex!! in baseData.indices) {
                        baseData[selectedIndex!!]
                    } else {
                        crop.currentPrice
                    }
                    val activeLabel = if (selectedIndex != null && selectedIndex!! in labels.indices) {
                        labels[selectedIndex!!]
                    } else {
                        "Current Spot Price"
                    }

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹${activePrice.toInt()}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ForestGreenDark
                        )
                        Text(
                            text = " / quintal ($activeLabel)",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
                        )
                    }
                }

                // AI Forecast Indicator
                if (showPredictiveCurve) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(HarvestGold.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🤖 AI Forecast: +4.2%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Timeframe Selector Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PriceTimeframe.values().forEach { tf ->
                    val isSelected = selectedTimeframe == tf
                    Surface(
                        onClick = { onTimeframeSelected(tf) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) ForestGreenPrimary else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .testTag("timeframe_${tf.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tf.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .pointerInput(baseData) {
                        detectTapGestures { offset ->
                            val itemWidth = size.width / (baseData.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / itemWidth).toInt().coerceIn(0, baseData.size - 1)
                            selectedIndex = idx
                        }
                    }
                    .pointerInput(baseData) {
                        detectDragGestures(
                            onDrag = { change, _ ->
                                val itemWidth = size.width / (baseData.size - 1).coerceAtLeast(1)
                                val idx = (change.position.x / itemWidth).toInt().coerceIn(0, baseData.size - 1)
                                selectedIndex = idx
                            },
                            onDragEnd = { selectedIndex = null },
                            onDragCancel = { selectedIndex = null }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val width = size.width
                    val height = size.height
                    val paddingBottom = 20.dp.toPx()
                    val chartHeight = height - paddingBottom

                    val minVal = (baseData.minOrNull() ?: 1000.0) * 0.95
                    val maxVal = (baseData.maxOrNull() ?: 3000.0) * 1.05
                    val range = (maxVal - minVal).coerceAtLeast(1.0)

                    val stepX = width / (baseData.size - 1).coerceAtLeast(1)

                    // Draw Horizontal Grid Lines
                    val gridSteps = 3
                    for (i in 0..gridSteps) {
                        val y = chartHeight * (i.toFloat() / gridSteps)
                        drawLine(
                            color = Color(0xFFF1F5F9),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw MSP Line if applicable
                    if (showMspBaseline && crop.mspPrice in minVal..maxVal) {
                        val mspY = chartHeight - (((crop.mspPrice - minVal) / range) * chartHeight).toFloat()
                        drawLine(
                            color = HarvestGold,
                            start = Offset(0f, mspY),
                            end = Offset(width, mspY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // Build Chart Path
                    val fillPath = Path()
                    val strokePath = Path()

                    baseData.forEachIndexed { i, value ->
                        val x = i * stepX
                        val y = chartHeight - (((value - minVal) / range) * chartHeight).toFloat()

                        if (i == 0) {
                            strokePath.moveTo(x, y)
                            fillPath.moveTo(x, chartHeight)
                            fillPath.lineTo(x, y)
                        } else {
                            val prevX = (i - 1) * stepX
                            val prevY = chartHeight - (((baseData[i - 1] - minVal) / range) * chartHeight).toFloat()
                            val cx1 = (prevX + x) / 2
                            val cy1 = prevY
                            val cx2 = (prevX + x) / 2
                            val cy2 = y
                            strokePath.cubicTo(cx1, cy1, cx2, cy2, x, y)
                            fillPath.cubicTo(cx1, cy1, cx2, cy2, x, y)
                        }

                        if (i == baseData.size - 1) {
                            fillPath.lineTo(x, chartHeight)
                            fillPath.close()
                        }
                    }

                    // Draw Gradient Fill under line
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                LimePrimary.copy(alpha = 0.35f),
                                MintGreenLight.copy(alpha = 0.05f)
                            ),
                            startY = 0f,
                            endY = chartHeight
                        )
                    )

                    // Draw Smooth Line
                    drawPath(
                        path = strokePath,
                        color = ForestGreenPrimary,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )

                    // Draw Highlight Points & Scrub Indicator
                    baseData.forEachIndexed { i, value ->
                        val x = i * stepX
                        val y = chartHeight - (((value - minVal) / range) * chartHeight).toFloat()

                        val isPointSelected = selectedIndex == i

                        if (isPointSelected) {
                            // Vertical guide line
                            drawLine(
                                color = ForestGreenPrimary.copy(alpha = 0.6f),
                                start = Offset(x, 0f),
                                end = Offset(x, chartHeight),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                            // Outer ring
                            drawCircle(
                                color = MintGreenLight,
                                radius = 10.dp.toPx(),
                                center = Offset(x, y)
                            )
                            // Core point
                            drawCircle(
                                color = ForestGreenPrimary,
                                radius = 5.dp.toPx(),
                                center = Offset(x, y)
                            )
                        } else if (i == baseData.size - 1 || i == 0) {
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = ForestGreenPrimary,
                                radius = 3.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }

            // Bottom X-Axis Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (selectedIndex == idx) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedIndex == idx) ForestGreenPrimary else Color(0xFF94A3B8)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend indicators (MSP vs Real vs Prediction)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(ForestGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Market Price", fontSize = 11.sp, color = Color(0xFF64748B))
                }

                if (showMspBaseline) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(3.dp)
                                .background(HarvestGold)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Govt MSP Baseline", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(LimeBright)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Prediction", fontSize = 11.sp, color = Color(0xFF64748B))
                }
            }
        }
    }
}
