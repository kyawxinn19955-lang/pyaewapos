package com.example.pos.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pos.data.entity.Sale
import com.example.pos.util.AppLanguage
import com.example.pos.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ChartTimeframe {
    WEEKLY, MONTHLY
}

data class ChartBarData(
    val label: String,
    val subLabel: String,
    val fullTitle: String,
    val revenue: Double,
    val orderCount: Int,
    val isCurrentPeriod: Boolean = false
)

@Composable
fun SalesBarChart(
    sales: List<Sale>,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedTimeframe by remember { mutableStateOf(ChartTimeframe.WEEKLY) }
    var selectedBarIndex by remember { mutableIntStateOf(-1) }

    // Recompute data points based on selected timeframe
    val chartData = remember(sales, selectedTimeframe) {
        when (selectedTimeframe) {
            ChartTimeframe.WEEKLY -> generateWeeklySalesData(sales)
            ChartTimeframe.MONTHLY -> generateMonthlySalesData(sales)
        }
    }

    // Reset selection if timeframe changes or out of bounds
    LaunchedEffect(selectedTimeframe) {
        // Default select the last non-zero bar or the last bar
        val lastIdx = chartData.indexOfLast { it.revenue > 0 }.takeIf { it >= 0 } ?: (chartData.size - 1)
        selectedBarIndex = lastIdx
    }

    val maxRevenue = remember(chartData) {
        val maxVal = chartData.maxOfOrNull { it.revenue } ?: 0.0
        if (maxVal <= 0.0) 100000.0 else maxVal * 1.15 // 15% headroom for aesthetic spacing
    }

    val totalChartRevenue = remember(chartData) {
        chartData.sumOf { it.revenue }
    }

    val totalOrders = remember(chartData) {
        chartData.sumOf { it.orderCount }
    }

    val avgRevenue = remember(chartData, totalChartRevenue) {
        if (chartData.isNotEmpty()) totalChartRevenue / chartData.size else 0.0
    }

    val highestBar = remember(chartData) {
        chartData.maxByOrNull { it.revenue }
    }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sales_revenue_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Title and Timeframe Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (appLanguage == AppLanguage.MYANMAR) "အရောင်းဝင်ငွေဇယား" else "Revenue Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedTimeframe == ChartTimeframe.WEEKLY) {
                                if (appLanguage == AppLanguage.MYANMAR) "လွန်ခဲ့သော ၇ ရက် အရောင်း" else "Daily Breakdown (7 Days)"
                            } else {
                                if (appLanguage == AppLanguage.MYANMAR) "လအလိုက် အရောင်း" else "Monthly Overview (Last 6 Months)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Timeframe Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedTimeframe == ChartTimeframe.WEEKLY,
                        onClick = { selectedTimeframe = ChartTimeframe.WEEKLY },
                        label = {
                            Text(
                                text = if (appLanguage == AppLanguage.MYANMAR) "အပတ်စဉ်" else "Weekly",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.height(32.dp)
                    )

                    FilterChip(
                        selected = selectedTimeframe == ChartTimeframe.MONTHLY,
                        onClick = { selectedTimeframe = ChartTimeframe.MONTHLY },
                        label = {
                            Text(
                                text = if (appLanguage == AppLanguage.MYANMAR) "လစဉ်" else "Monthly",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.height(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Total in period and peak performance summary badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (appLanguage == AppLanguage.MYANMAR) "ကာလအတွင်း စုစုပေါင်း" else "Period Total Revenue",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(totalChartRevenue),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (highestBar != null && highestBar.revenue > 0) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (appLanguage == AppLanguage.MYANMAR) "အမြင့်ဆုံးရောင်းရငွေ" else "Peak: ${highestBar.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(
                            text = CurrencyFormatter.format(highestBar.revenue),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Tooltip Banner for Selected Bar
            val currentSelected = chartData.getOrNull(selectedBarIndex)
            if (currentSelected != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(8.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentSelected.fullTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${currentSelected.orderCount} ${if (appLanguage == AppLanguage.MYANMAR) "ဘောက်ချာ" else "orders"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = CurrencyFormatter.format(currentSelected.revenue),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(30.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bar Chart Canvas & Interactive Columns
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                // Background grid lines (Y-axis intervals: 100%, 66%, 33%, 0%)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 28.dp)
                ) {
                    val height = size.height
                    val width = size.width
                    val lineStroke = 1.dp.toPx()
                    val gridColor = Color.LightGray.copy(alpha = 0.3f)
                    val avgLineColor = Color(0xFFFFA000).copy(alpha = 0.6f)

                    // 3 horizontal guideline levels
                    val levels = listOf(0.0f, 0.33f, 0.66f, 1.0f)
                    for (lvl in levels) {
                        val y = height * (1f - lvl)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = lineStroke
                        )
                    }

                    // Average dashed line if > 0
                    if (avgRevenue > 0 && maxRevenue > 0) {
                        val avgY = (height * (1f - (avgRevenue / maxRevenue).toFloat())).coerceIn(0f, height)
                        drawLine(
                            color = avgLineColor,
                            start = Offset(0f, avgY),
                            end = Offset(width, avgY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }
                }

                // Interactive Bar Columns
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartData.forEachIndexed { index, item ->
                        val isSelected = index == selectedBarIndex
                        val isPeak = highestBar != null && highestBar.revenue > 0 && item.revenue == highestBar.revenue

                        val barHeightFraction = if (maxRevenue > 0) {
                            (item.revenue / maxRevenue).toFloat().coerceIn(0.02f, 1.0f)
                        } else {
                            0.02f
                        }

                        val animatedHeight by animateFloatAsState(
                            targetValue = if (item.revenue > 0) barHeightFraction else 0.03f,
                            animationSpec = tween(durationMillis = 600, delayMillis = index * 40),
                            label = "bar_anim_$index"
                        )

                        val primaryColor = MaterialTheme.colorScheme.primary
                        val secondaryColor = MaterialTheme.colorScheme.tertiary
                        val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

                        val barBrush = remember(isSelected, isPeak, item.revenue) {
                            when {
                                item.revenue == 0.0 -> Brush.verticalGradient(
                                    colors = listOf(surfaceVariant, surfaceVariant)
                                )
                                isPeak -> Brush.verticalGradient(
                                    colors = listOf(Color(0xFF2E7D32), Color(0xFF4CAF50))
                                )
                                isSelected -> Brush.verticalGradient(
                                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.7f))
                                )
                                else -> Brush.verticalGradient(
                                    colors = listOf(primaryColor.copy(alpha = 0.65f), primaryColor.copy(alpha = 0.35f))
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    selectedBarIndex = index
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            // Compact revenue text above bar if selected or peak
                            if ((isSelected || isPeak) && item.revenue > 0) {
                                Text(
                                    text = formatCompactNumber(item.revenue),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPeak) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // Bar Capsule
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (isSelected) 0.65f else 0.52f)
                                    .fillMaxHeight(0.72f * animatedHeight)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .background(barBrush)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // X-axis label
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )

                            // Sub-label (day of month or week indicator)
                            Text(
                                text = item.subLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chart Legend & Helper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(10.dp, 8.dp)
                        ) {}
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (appLanguage == AppLanguage.MYANMAR) "အရောင်း" else "Sales Revenue",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.size(10.dp, 8.dp)
                        ) {}
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (appLanguage == AppLanguage.MYANMAR) "အများဆုံးနေ့" else "Peak",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = if (appLanguage == AppLanguage.MYANMAR) "တိုင်တစ်ခုချင်းနှိပ်၍ အသေးစိတ်ကြည့်ပါ" else "Tap bars for details",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

/**
 * Generates daily sales data for the last 7 days (or current week)
 */
private fun generateWeeklySalesData(sales: List<Sale>): List<ChartBarData> {
    val result = mutableListOf<ChartBarData>()
    val calendar = Calendar.getInstance()
    val todayMillis = calendar.timeInMillis

    // Go back 6 days to get the 7-day window ending today
    calendar.add(Calendar.DAY_OF_YEAR, -6)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    val dayFormat = SimpleDateFormat("EEE", Locale.US)
    val numFormat = SimpleDateFormat("d", Locale.US)
    val fullFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.US)

    for (i in 0 until 7) {
        val startOfDay = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val endOfDay = calendar.timeInMillis

        val matchingSales = sales.filter { it.timestamp in startOfDay until endOfDay }
        val dayRevenue = matchingSales.sumOf { it.grandTotal }
        val dayOrders = matchingSales.size

        val dateObj = Date(startOfDay)
        val isToday = (todayMillis >= startOfDay && todayMillis < endOfDay)

        result.add(
            ChartBarData(
                label = dayFormat.format(dateObj),
                subLabel = numFormat.format(dateObj),
                fullTitle = (if (isToday) "Today, " else "") + fullFormat.format(dateObj),
                revenue = dayRevenue,
                orderCount = dayOrders,
                isCurrentPeriod = isToday
            )
        )
    }

    return result
}

/**
 * Generates monthly sales data for the last 6 months
 */
private fun generateMonthlySalesData(sales: List<Sale>): List<ChartBarData> {
    val result = mutableListOf<ChartBarData>()
    val calendar = Calendar.getInstance()
    val nowMillis = calendar.timeInMillis

    // Go back 5 months to get 6 months total ending in current month
    calendar.add(Calendar.MONTH, -5)
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    val monthFormat = SimpleDateFormat("MMM", Locale.US)
    val yearFormat = SimpleDateFormat("yy", Locale.US)
    val fullFormat = SimpleDateFormat("MMMM yyyy", Locale.US)

    for (i in 0 until 6) {
        val startOfMonth = calendar.timeInMillis
        calendar.add(Calendar.MONTH, 1)
        val endOfMonth = calendar.timeInMillis

        val matchingSales = sales.filter { it.timestamp in startOfMonth until endOfMonth }
        val monthRevenue = matchingSales.sumOf { it.grandTotal }
        val monthOrders = matchingSales.size

        val dateObj = Date(startOfMonth)
        val isCurrentMonth = (nowMillis >= startOfMonth && nowMillis < endOfMonth)

        result.add(
            ChartBarData(
                label = monthFormat.format(dateObj),
                subLabel = yearFormat.format(dateObj),
                fullTitle = (if (isCurrentMonth) "This Month: " else "") + fullFormat.format(dateObj),
                revenue = monthRevenue,
                orderCount = monthOrders,
                isCurrentPeriod = isCurrentMonth
            )
        )
    }

    return result
}

/**
 * Helper to format large revenue numbers compactly on bar labels (e.g. 1.5K, 250K, 1.2M)
 */
private fun formatCompactNumber(value: Double): String {
    return when {
        value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000)
        value >= 1_000 -> String.format(Locale.US, "%.0fK", value / 1_000)
        value > 0 -> String.format(Locale.US, "%.0f", value)
        else -> "0"
    }
}
