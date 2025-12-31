package com.pixelpocket.app.presentation.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.presentation.components.common.FullScreenLoading
import com.pixelpocket.app.presentation.components.common.PixelCard
import com.pixelpocket.app.presentation.components.common.PixelCardType
import com.pixelpocket.app.presentation.components.common.PixelFilterChip
import com.pixelpocket.app.presentation.components.common.parseColorString
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelCategoryColors
import com.pixelpocket.app.presentation.theme.PixelExpenseRed
import com.pixelpocket.app.presentation.theme.PixelIncomeGreen
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Statistics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PixelTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PixelTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                FullScreenLoading()
            } else {
                StatisticsContent(
                    state = state,
                    onPeriodSelected = { viewModel.onEvent(StatisticsEvent.SelectPeriod(it)) }
                )
            }
        }
    }
}

@Composable
private fun StatisticsContent(
    state: StatisticsState,
    onPeriodSelected: (StatisticsPeriod) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PeriodSelector(
                selectedPeriod = state.selectedPeriod,
                onPeriodSelected = onPeriodSelected
            )
        }
        
        item {
            SummaryCard(
                totalIncome = state.totalIncome,
                totalExpense = state.totalExpense,
                netBalance = state.netBalance
            )
        }
        
        if (state.categorySpending.isNotEmpty()) {
            item {
                PixelCard(type = PixelCardType.Elevated) {
                    Column {
                        Text(
                            text = "Spending by Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PixelTextPrimary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PieChart(
                                data = state.categorySpending,
                                modifier = Modifier.size(180.dp)
                            )
                            
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PixelTextSecondary
                                )
                                Text(
                                    text = CurrencyUtils.formatRupiahCompact(state.totalExpense),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PixelTextPrimary
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PixelTextPrimary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            items(state.categorySpending) { spending ->
                CategorySpendingItem(spending = spending)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PeriodSelector(
    selectedPeriod: StatisticsPeriod,
    onPeriodSelected: (StatisticsPeriod) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatisticsPeriod.entries.forEach { period ->
            val isSelected = period == selectedPeriod
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        if (isSelected) BorderStroke(2.dp, PixelBorderLight)
                        else BorderStroke(1.dp, PixelBorderLight),
                        MaterialTheme.shapes.small
                    )
                    .clickable { onPeriodSelected(period) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (period) {
                        StatisticsPeriod.WEEK -> "WEEK"
                        StatisticsPeriod.MONTH -> "MONTH"
                        StatisticsPeriod.YEAR -> "YEAR"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isSelected) PixelTextPrimary else PixelTextSecondary
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    netBalance: Long
) {
    PixelCard(type = PixelCardType.Hero) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SummaryItem(
                label = "INCOME",
                amount = totalIncome,
                color = PixelIncomeGreen
            )
            SummaryItem(
                label = "EXPENSE",
                amount = totalExpense,
                color = PixelExpenseRed
            )
            SummaryItem(
                label = "BALANCE",
                amount = netBalance,
                color = if (netBalance >= 0) PixelIncomeGreen else PixelExpenseRed
            )
        }
    }
}

@Composable
private fun SummaryItem(
    label: String,
    amount: Long,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = PixelTextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = CurrencyUtils.formatRupiahCompact(amount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun PieChart(
    data: List<CategorySpending>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 40.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)
        
        var startAngle = -90f
        
        data.forEachIndexed { index, spending ->
            val sweepAngle = spending.percentage * 360f
            val color = try {
                parseColorString(spending.category.color)
            } catch (e: Exception) {
                PixelCategoryColors.getOrElse(index % PixelCategoryColors.size) { PixelBorderLight }
            }
            
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle.coerceAtLeast(1f),
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            
            startAngle += sweepAngle
        }
    }
}

@Composable
private fun CategorySpendingItem(
    spending: CategorySpending
) {
    PixelCard(type = PixelCardType.Compact) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(parseColorString(spending.category.color))
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = spending.category.icon,
                style = MaterialTheme.typography.titleMedium
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spending.category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = PixelTextPrimary
                )
                Text(
                    text = "${(spending.percentage * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = PixelTextSecondary
                )
            }
            
            Text(
                text = CurrencyUtils.formatRupiah(spending.amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PixelExpenseRed
            )
        }
    }
}
