package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FinanceFormatters
import com.example.data.model.InsightSeverity
import com.example.ui.SmartSpendUiState
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.IncomeVsExpenseBarChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.MonthlySpendingBarChart
import com.example.ui.components.SavingsTrendAreaChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyExpenseChart
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LocalSmartSpendColors

@Composable
fun AnalyticsScreen(
    uiState: SmartSpendUiState,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    val overview = uiState.overview
    val currency = uiState.currency

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Financial Analytics",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Live visualizations computed from your local Room ledger",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.transactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.BarChart,
                        title = "Analytics Ready for Data",
                        message = "Record income and expense entries to view monthly bar charts, category breakdowns, weekly analysis, and savings trends.",
                        actionLabel = "Add First Transaction",
                        onActionClick = onAddTransactionClick
                    )
                }
            } else {
                // Quick Analytics Metrics
                item {
                    val topCategory = overview.categoryBreakdown.firstOrNull()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiMetricCard(
                            label = "Savings Rate",
                            value = "${overview.savingsRatePercent.toInt()}%",
                            subtitle = FinanceFormatters.formatCurrency(overview.currentMonthSavings, currency, showSign = true),
                            icon = Icons.Outlined.TrendingUp,
                            accentColor = if (overview.savingsRatePercent >= 0) ext.income else ext.expense,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            label = "Top Category",
                            value = topCategory?.category ?: "None",
                            subtitle = topCategory?.let {
                                "${it.percentage.toInt()}% • ${FinanceFormatters.formatCompactCurrency(it.amount, currency)}"
                            } ?: "No expenses",
                            icon = Icons.Outlined.PieChart,
                            accentColor = ElectricPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Chart 1: Monthly Spending Bar Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(
                            title = "1. Monthly Spending Bar Chart",
                            subtitle = "Tap any month to inspect exact spend"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        MonthlySpendingBarChart(
                            data = overview.monthlySeries,
                            currency = currency
                        )
                    }
                }

                // Chart 2: Income vs Expense Comparison
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(
                            title = "2. Income vs Expense Comparison",
                            subtitle = "Side-by-side 6-month cashflow balance"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        IncomeVsExpenseBarChart(
                            data = overview.monthlySeries,
                            currency = currency
                        )
                    }
                }

                // Chart 3: Category-Wise Expense Pie/Donut Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(
                            title = "3. Category-Wise Expense Breakdown",
                            subtitle = "Interactive distribution by expense category"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        CategoryDonutChart(
                            slices = overview.categoryBreakdown,
                            currency = currency
                        )
                    }
                }

                // Chart 4: Weekly Expense Analysis
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(
                            title = "4. Weekly Expense Analysis",
                            subtitle = "Current month spending pace across weeks 1–4"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        WeeklyExpenseChart(
                            points = overview.weeklyExpenses,
                            currency = currency
                        )
                    }
                }

                // Chart 5: Savings Trend Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(
                            title = "5. Savings Trend Curve",
                            subtitle = "Monthly net savings trajectory (Income − Expense)"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SavingsTrendAreaChart(
                            data = overview.monthlySeries,
                            currency = currency
                        )
                    }
                }

                // Smart Data-Driven Insights
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Insights,
                                contentDescription = "Smart Analytics Insights",
                                tint = ElectricBlue
                            )
                            Text(
                                text = "Automated Financial Insights",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (overview.smartInsights.isEmpty()) {
                            Text(
                                text = "More transaction history is required before comparative spending insights can be generated.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                overview.smartInsights.forEach { insight ->
                                    val color = when (insight.severity) {
                                        InsightSeverity.POSITIVE -> ext.income
                                        InsightSeverity.WARNING -> ext.warning
                                        InsightSeverity.INFO -> ext.electricBlue
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = color.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = when (insight.severity) {
                                                    InsightSeverity.POSITIVE -> Icons.Outlined.TrendingUp
                                                    InsightSeverity.WARNING -> Icons.Outlined.WarningAmber
                                                    InsightSeverity.INFO -> Icons.Outlined.Info
                                                },
                                                contentDescription = insight.title,
                                                tint = color,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = insight.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = color
                                                )
                                                Text(
                                                    text = insight.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
