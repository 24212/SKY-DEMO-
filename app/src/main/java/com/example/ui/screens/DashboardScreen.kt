package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.BudgetAlertLevel
import com.example.data.model.FinanceFormatters
import com.example.data.model.InsightSeverity
import com.example.data.model.TransactionType
import com.example.ui.SmartSpendUiState
import com.example.ui.components.BudgetAlertBanner
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.IncomeVsExpenseBarChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.MonthlySpendingBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSmartSpendColors
import java.util.Calendar

@Composable
fun DashboardScreen(
    uiState: SmartSpendUiState,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToBudget: () -> Unit,
    onClearSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    val overview = uiState.overview
    val currency = uiState.currency
    val now = Calendar.getInstance()
    val currentMonthLabel = FinanceFormatters.formatMonthYear(
        now.get(Calendar.YEAR),
        now.get(Calendar.MONTH)
    )
    val recentTransactions = uiState.transactions.take(5)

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
            // Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back, ${uiState.preferences.userName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$currentMonthLabel • Financial Overview",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_avatar_1795883430369),
                        contentDescription = stringResource(R.string.cd_profile_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // Sample Data Notice Banner
            if (overview.hasSampleData) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Sample data active",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Showing ${overview.sampleRecordCount} labeled INR sample records for demo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onClearSampleData,
                                modifier = Modifier.testTag("dashboard_clear_sample_button")
                            ) {
                                Text("Remove", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Hero Total Balance Card with Premium Generated Background
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF0A0F1F))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_dashboard_hero_bg_1795883431366),
                        contentDescription = stringResource(R.string.cd_hero_background),
                        contentScale = ContentScale.Crop,
                        alpha = 0.72f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE6080D1B),
                                        Color(0xB30D152A),
                                        Color(0x66121C36)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = "Total balance",
                                    tint = Color(0xFFA78BFA),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "TOTAL NET BALANCE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (overview.savingsRatePercent >= 0) Color(0x3310B981) else Color(0x33F43F5E),
                                border = BorderStroke(
                                    1.dp,
                                    if (overview.savingsRatePercent >= 0) Color(0xFF10B981) else Color(0xFFF43F5E)
                                )
                            ) {
                                Text(
                                    text = "Savings ${overview.savingsRatePercent.toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (overview.savingsRatePercent >= 0) Color(0xFF34D399) else Color(0xFFFB7185),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = FinanceFormatters.formatCurrency(overview.totalBalance, currency),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("dashboard_total_balance")
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onAddTransaction(TransactionType.INCOME) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981),
                                    contentColor = Color(0xFF04261B)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_add_income_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Add Income",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Income", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = { onAddTransaction(TransactionType.EXPENSE) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0x338B5CF6),
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_add_expense_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Add Expense",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Expense", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Active Budget Alerts Banner
            if (overview.activeBudgetAlerts.isNotEmpty()) {
                item {
                    BudgetAlertBanner(
                        alerts = overview.activeBudgetAlerts,
                        currency = currency,
                        onManageClick = onNavigateToBudget
                    )
                }
            }

            // 4 KPI Metric Cards (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiMetricCard(
                            label = "Total Income",
                            value = FinanceFormatters.formatCurrency(overview.currentMonthIncome, currency),
                            subtitle = "All-time: ${FinanceFormatters.formatCompactCurrency(overview.totalAllTimeIncome, currency)}",
                            icon = Icons.Outlined.ArrowDownward,
                            accentColor = ext.income,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_total_income")
                        )
                        KpiMetricCard(
                            label = "Total Expenses",
                            value = FinanceFormatters.formatCurrency(overview.currentMonthExpense, currency),
                            subtitle = "All-time: ${FinanceFormatters.formatCompactCurrency(overview.totalAllTimeExpense, currency)}",
                            icon = Icons.Outlined.ArrowUpward,
                            accentColor = ext.expense,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_total_expenses")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiMetricCard(
                            label = "Monthly Savings",
                            value = FinanceFormatters.formatCurrency(overview.currentMonthSavings, currency, showSign = true),
                            subtitle = "${overview.savingsRatePercent.toInt()}% of monthly income",
                            icon = Icons.Outlined.Savings,
                            accentColor = ElectricBlue,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_monthly_savings")
                        )
                        KpiMetricCard(
                            label = "Avg Daily Spend",
                            value = FinanceFormatters.formatCurrency(overview.averageDailyExpense, currency),
                            subtitle = "${overview.currentMonthTransactionCount} txns this month",
                            icon = Icons.Outlined.AutoGraph,
                            accentColor = ElectricPurple,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_daily_avg")
                        )
                    }
                }
            }

            // Smart Spending Insights (Computed strictly from real stored data)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Insights,
                            contentDescription = "Smart insights",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Smart Spending Insights",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (overview.smartInsights.isEmpty()) {
                        Text(
                            text = "Add at least a few income and expense transactions across categories to unlock data-driven spending insights.",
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
                                    color = color.copy(alpha = 0.11f),
                                    border = BorderStroke(1.dp, color.copy(alpha = 0.28f)),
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
                                            Spacer(modifier = Modifier.height(2.dp))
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

            // Monthly Financial Overview & Overall Budget Utilization
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "Monthly Financial Overview",
                        subtitle = currentMonthLabel,
                        actionLabel = "Budgets",
                        onActionClick = onNavigateToBudget
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val overallBudget = overview.overallBudgetStatus
                    if (overallBudget != null) {
                        val barColor = when (overallBudget.alertLevel) {
                            BudgetAlertLevel.EXCEEDED -> ext.expense
                            BudgetAlertLevel.WARNING -> ext.warning
                            BudgetAlertLevel.HEALTHY -> ext.income
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Monthly Budget Used (${overallBudget.utilizationPercent}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${FinanceFormatters.formatCurrency(overallBudget.spentAmount, currency)} / ${FinanceFormatters.formatCurrency(overallBudget.limitAmount, currency)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = barColor
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { overallBudget.utilizationRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (overallBudget.remainingAmount >= 0) {
                                "${FinanceFormatters.formatCurrency(overallBudget.remainingAmount, currency)} remaining in this month's budget."
                            } else {
                                "Exceeded monthly budget by ${FinanceFormatters.formatCurrency(-overallBudget.remainingAmount, currency)}."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "No monthly overall budget set yet. Open Budget Planner to configure monthly and category limits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Monthly Expense Chart
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "Monthly Expense Trend",
                        subtitle = "Last 6 months spending",
                        actionLabel = "Full Analytics",
                        onActionClick = onNavigateToAnalytics
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MonthlySpendingBarChart(
                        data = overview.monthlySeries,
                        currency = currency
                    )
                }
            }

            // Income vs Expense Comparison Graph
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "Income vs Expense",
                        subtitle = "6-month cashflow comparison"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    IncomeVsExpenseBarChart(
                        data = overview.monthlySeries,
                        currency = currency
                    )
                }
            }

            // Expense Category Breakdown
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "Expense Category Breakdown",
                        subtitle = "Tap any slice or row to inspect"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CategoryDonutChart(
                        slices = overview.categoryBreakdown,
                        currency = currency
                    )
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = "Recent Transactions",
                    subtitle = "Latest ${recentTransactions.size} of ${uiState.transactions.size} entries",
                    actionLabel = "View All",
                    onActionClick = onNavigateToTransactions
                )
            }

            if (recentTransactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.ReceiptLong,
                        title = "No Transactions Yet",
                        message = "Record your first income or expense to populate your live dashboard analytics.",
                        actionLabel = "Add Transaction",
                        onActionClick = { onAddTransaction(TransactionType.EXPENSE) }
                    )
                }
            } else {
                items(recentTransactions, key = { it.id }) { tx ->
                    TransactionRowCard(
                        transaction = tx,
                        currency = currency,
                        onEdit = { onEditTransaction(tx) },
                        onDelete = { onDeleteTransaction(tx) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
