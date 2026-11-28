package com.example.data.analytics

import com.example.data.local.BudgetEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.BudgetAlertLevel
import com.example.data.model.BudgetStatus
import com.example.data.model.CategorySlice
import com.example.data.model.CurrencyOption
import com.example.data.model.DashboardOverview
import com.example.data.model.FinanceCatalog
import com.example.data.model.FinanceFormatters
import com.example.data.model.InsightSeverity
import com.example.data.model.MonthlyHistoryGroup
import com.example.data.model.MonthlyPoint
import com.example.data.model.SmartInsight
import com.example.data.model.TransactionType
import com.example.data.model.WeeklyPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object FinanceAnalyticsEngine {

    fun computeDashboardOverview(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        currency: CurrencyOption,
        referenceTimeMillis: Long = System.currentTimeMillis()
    ): DashboardOverview {
        val refCal = Calendar.getInstance().apply { timeInMillis = referenceTimeMillis }
        val currentYear = refCal.get(Calendar.YEAR)
        val currentMonth = refCal.get(Calendar.MONTH)
        val dayOfMonth = refCal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)

        val prevCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.MONTH, -1)
        }
        val prevYear = prevCal.get(Calendar.YEAR)
        val prevMonth = prevCal.get(Calendar.MONTH)

        var totalAllTimeIncome = 0.0
        var totalAllTimeExpense = 0.0
        var currentMonthIncome = 0.0
        var currentMonthExpense = 0.0
        var currentMonthCount = 0

        val currentMonthCategorySpend = mutableMapOf<String, Double>()
        val currentMonthCategoryCounts = mutableMapOf<String, Int>()
        val prevMonthCategorySpend = mutableMapOf<String, Double>()

        transactions.forEach { tx ->
            val isIncome = tx.type == TransactionType.INCOME.value
            if (isIncome) totalAllTimeIncome += tx.amount else totalAllTimeExpense += tx.amount

            val (txYear, txMonth) = FinanceFormatters.monthKeyOf(tx.dateMillis)
            if (txYear == currentYear && txMonth == currentMonth) {
                currentMonthCount++
                if (isIncome) {
                    currentMonthIncome += tx.amount
                } else {
                    currentMonthExpense += tx.amount
                    currentMonthCategorySpend[tx.category] =
                        (currentMonthCategorySpend[tx.category] ?: 0.0) + tx.amount
                    currentMonthCategoryCounts[tx.category] =
                        (currentMonthCategoryCounts[tx.category] ?: 0) + 1
                }
            } else if (txYear == prevYear && txMonth == prevMonth && !isIncome) {
                prevMonthCategorySpend[tx.category] =
                    (prevMonthCategorySpend[tx.category] ?: 0.0) + tx.amount
            }
        }

        val totalBalance = totalAllTimeIncome - totalAllTimeExpense
        val currentMonthSavings = currentMonthIncome - currentMonthExpense
        val savingsRatePercent = if (currentMonthIncome > 0.0) {
            ((currentMonthSavings / currentMonthIncome) * 100.0).toFloat()
        } else {
            0f
        }
        val averageDailyExpense = currentMonthExpense / dayOfMonth

        // Build last 6 months series
        val monthlySeries = (5 downTo 0).map { monthsAgo ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = referenceTimeMillis
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -monthsAgo)
            }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH)
            var mIncome = 0.0
            var mExpense = 0.0
            transactions.forEach { tx ->
                val (ty, tm) = FinanceFormatters.monthKeyOf(tx.dateMillis)
                if (ty == y && tm == m) {
                    if (tx.type == TransactionType.INCOME.value) mIncome += tx.amount
                    else mExpense += tx.amount
                }
            }
            MonthlyPoint(
                year = y,
                monthZeroBased = m,
                shortLabel = FinanceFormatters.formatMonthShort(y, m),
                income = mIncome,
                expense = mExpense
            )
        }

        // Weekly expense analysis (4 weeks of current month)
        val weekBuckets = DoubleArray(4)
        transactions.forEach { tx ->
            if (tx.type == TransactionType.EXPENSE.value) {
                val cal = Calendar.getInstance().apply { timeInMillis = tx.dateMillis }
                if (cal.get(Calendar.YEAR) == currentYear && cal.get(Calendar.MONTH) == currentMonth) {
                    val day = cal.get(Calendar.DAY_OF_MONTH)
                    val weekIndex = ((day - 1) / 7).coerceIn(0, 3)
                    weekBuckets[weekIndex] += tx.amount
                }
            }
        }
        val weeklyExpenses = listOf(
            WeeklyPoint("Week 1", weekBuckets[0]),
            WeeklyPoint("Week 2", weekBuckets[1]),
            WeeklyPoint("Week 3", weekBuckets[2]),
            WeeklyPoint("Week 4", weekBuckets[3])
        )

        // Category breakdown for current month (fallback to all-time expenses if current month empty)
        val breakdownSource = if (currentMonthCategorySpend.isNotEmpty()) {
            currentMonthCategorySpend
        } else {
            val allTimeCat = mutableMapOf<String, Double>()
            transactions.filter { it.type == TransactionType.EXPENSE.value }.forEach { tx ->
                allTimeCat[tx.category] = (allTimeCat[tx.category] ?: 0.0) + tx.amount
            }
            allTimeCat
        }
        val breakdownTotal = breakdownSource.values.sum()
        val categoryBreakdown = breakdownSource.entries
            .sortedByDescending { it.value }
            .map { (cat, amount) ->
                val count = currentMonthCategoryCounts[cat]
                    ?: transactions.count { it.type == TransactionType.EXPENSE.value && it.category == cat }
                CategorySlice(
                    category = cat,
                    amount = amount,
                    percentage = if (breakdownTotal > 0.0) ((amount / breakdownTotal) * 100.0).toFloat() else 0f,
                    transactionCount = count
                )
            }

        // Budgets computation
        val budgetMap = budgets.associateBy { it.category }
        val overallBudgetEntity = budgetMap[FinanceCatalog.MONTHLY_OVERALL_BUDGET_KEY]
        val overallBudgetStatus = overallBudgetEntity?.let {
            BudgetStatus(
                category = "Monthly Overall",
                isOverall = true,
                limitAmount = it.limitAmount,
                spentAmount = currentMonthExpense
            )
        }

        val categoryBudgetStatuses = budgets
            .filter { it.category != FinanceCatalog.MONTHLY_OVERALL_BUDGET_KEY }
            .map { budget ->
                BudgetStatus(
                    category = budget.category,
                    isOverall = false,
                    limitAmount = budget.limitAmount,
                    spentAmount = currentMonthCategorySpend[budget.category] ?: 0.0
                )
            }
            .sortedByDescending { it.utilizationRatio }

        val activeBudgetAlerts = buildList {
            if (overallBudgetStatus != null && overallBudgetStatus.alertLevel != BudgetAlertLevel.HEALTHY) {
                add(overallBudgetStatus)
            }
            addAll(categoryBudgetStatuses.filter { it.alertLevel != BudgetAlertLevel.HEALTHY })
        }

        // Smart Spending Insights derived strictly from real transaction data
        val insights = generateRealSmartInsights(
            transactions = transactions,
            currentMonthIncome = currentMonthIncome,
            currentMonthExpense = currentMonthExpense,
            currentMonthCategorySpend = currentMonthCategorySpend,
            prevMonthCategorySpend = prevMonthCategorySpend,
            overallBudgetStatus = overallBudgetStatus,
            categoryBudgetStatuses = categoryBudgetStatuses,
            currency = currency
        )

        val sampleCount = transactions.count { it.isSample }

        return DashboardOverview(
            totalBalance = totalBalance,
            totalAllTimeIncome = totalAllTimeIncome,
            totalAllTimeExpense = totalAllTimeExpense,
            currentMonthIncome = currentMonthIncome,
            currentMonthExpense = currentMonthExpense,
            currentMonthSavings = currentMonthSavings,
            savingsRatePercent = savingsRatePercent,
            averageDailyExpense = averageDailyExpense,
            currentMonthTransactionCount = currentMonthCount,
            monthlySeries = monthlySeries,
            weeklyExpenses = weeklyExpenses,
            categoryBreakdown = categoryBreakdown,
            overallBudgetStatus = overallBudgetStatus,
            categoryBudgetStatuses = categoryBudgetStatuses,
            activeBudgetAlerts = activeBudgetAlerts,
            smartInsights = insights,
            hasSampleData = sampleCount > 0,
            sampleRecordCount = sampleCount
        )
    }

    private fun generateRealSmartInsights(
        transactions: List<TransactionEntity>,
        currentMonthIncome: Double,
        currentMonthExpense: Double,
        currentMonthCategorySpend: Map<String, Double>,
        prevMonthCategorySpend: Map<String, Double>,
        overallBudgetStatus: BudgetStatus?,
        categoryBudgetStatuses: List<BudgetStatus>,
        currency: CurrencyOption
    ): List<SmartInsight> {
        if (transactions.size < 2) return emptyList()

        val insights = mutableListOf<SmartInsight>()

        // 1. Month-over-month category delta (only when both current and previous month have real data)
        val comparableDeltas = currentMonthCategorySpend.mapNotNull { (category, currSpend) ->
            val prevSpend = prevMonthCategorySpend[category] ?: 0.0
            if (prevSpend > 0.0 && currSpend > 0.0) {
                val pctChange = (((currSpend - prevSpend) / prevSpend) * 100.0).roundToInt()
                if (abs(pctChange) >= 5) Triple(category, pctChange, currSpend - prevSpend) else null
            } else {
                null
            }
        }.sortedByDescending { abs(it.second) }

        comparableDeltas.firstOrNull()?.let { (category, pctChange, _) ->
            if (pctChange > 0) {
                insights.add(
                    SmartInsight(
                        id = "mom_increase_$category",
                        title = "$category Spending Trend",
                        message = "You spent $pctChange% more on $category this month compared to last month.",
                        severity = InsightSeverity.WARNING
                    )
                )
            } else {
                insights.add(
                    SmartInsight(
                        id = "mom_decrease_$category",
                        title = "$category Savings Win",
                        message = "You reduced $category spending by ${abs(pctChange)}% compared to last month.",
                        severity = InsightSeverity.POSITIVE
                    )
                )
            }
        }

        // 2. Overspending or near-limit budget insight
        val worstBudget = (listOfNotNull(overallBudgetStatus) + categoryBudgetStatuses)
            .filter { it.alertLevel != BudgetAlertLevel.HEALTHY }
            .maxByOrNull { it.utilizationRatio }

        worstBudget?.let { b ->
            val label = if (b.isOverall) "overall monthly budget" else "${b.category} budget"
            val msg = if (b.alertLevel == BudgetAlertLevel.EXCEEDED) {
                "Your $label is exceeded by ${FinanceFormatters.formatCurrency(abs(b.remainingAmount), currency)} (${b.utilizationPercent}% used)."
            } else {
                "You have used ${b.utilizationPercent}% of your $label with ${FinanceFormatters.formatCurrency(b.remainingAmount, currency)} remaining."
            }
            insights.add(
                SmartInsight(
                    id = "budget_alert_${b.category}",
                    title = if (b.alertLevel == BudgetAlertLevel.EXCEEDED) "Budget Limit Exceeded" else "Budget Warning",
                    message = msg,
                    severity = InsightSeverity.WARNING
                )
            )
        }

        // 3. Top spending category share this month
        if (currentMonthExpense > 0.0 && currentMonthCategorySpend.isNotEmpty()) {
            val topCat = currentMonthCategorySpend.maxByOrNull { it.value }
            if (topCat != null) {
                val share = ((topCat.value / currentMonthExpense) * 100.0).roundToInt()
                insights.add(
                    SmartInsight(
                        id = "top_category_${topCat.key}",
                        title = "Top Expense Driver",
                        message = "${topCat.key} accounts for $share% (${FinanceFormatters.formatCurrency(topCat.value, currency)}) of this month's expenses.",
                        severity = InsightSeverity.INFO
                    )
                )
            }
        }

        // 4. Savings rate insight
        if (currentMonthIncome > 0.0) {
            val savings = currentMonthIncome - currentMonthExpense
            val rate = ((savings / currentMonthIncome) * 100.0).roundToInt()
            if (rate >= 20) {
                insights.add(
                    SmartInsight(
                        id = "savings_rate_strong",
                        title = "Strong Monthly Savings",
                        message = "You are saving $rate% (${FinanceFormatters.formatCurrency(savings, currency)}) of your income this month.",
                        severity = InsightSeverity.POSITIVE
                    )
                )
            } else if (rate < 0) {
                insights.add(
                    SmartInsight(
                        id = "savings_rate_deficit",
                        title = "Spending Exceeds Income",
                        message = "Expenses exceed income by ${FinanceFormatters.formatCurrency(abs(savings), currency)} this month.",
                        severity = InsightSeverity.WARNING
                    )
                )
            }
        }

        return insights.take(4)
    }

    fun groupTransactionsByMonth(transactions: List<TransactionEntity>): List<MonthlyHistoryGroup> {
        return transactions
            .groupBy { FinanceFormatters.monthKeyOf(it.dateMillis) }
            .entries
            .sortedWith(compareByDescending<Map.Entry<Pair<Int, Int>, List<TransactionEntity>>> { it.key.first }
                .thenByDescending { it.key.second })
            .map { (key, list) ->
                val (year, month) = key
                val income = list.filter { it.type == TransactionType.INCOME.value }.sumOf { it.amount }
                val expense = list.filter { it.type == TransactionType.EXPENSE.value }.sumOf { it.amount }
                MonthlyHistoryGroup(
                    year = year,
                    monthZeroBased = month,
                    monthLabel = FinanceFormatters.formatMonthYear(year, month),
                    totalIncome = income,
                    totalExpense = expense,
                    netSavings = income - expense,
                    transactions = list.sortedByDescending { it.dateMillis }
                )
            }
    }

    fun buildCsvContent(transactions: List<TransactionEntity>, currency: CurrencyOption): String {
        val sb = StringBuilder()
        sb.appendLine("ID,Date,Title,Type,Category,Amount (${currency.code}),Payment Method,Description,Sample Data")
        transactions.sortedByDescending { it.dateMillis }.forEach { tx ->
            val fields = listOf(
                tx.id.toString(),
                FinanceFormatters.formatCsvDate(tx.dateMillis),
                escapeCsv(tx.title),
                tx.type,
                escapeCsv(tx.category),
                String.format(Locale.US, "%.2f", tx.amount),
                escapeCsv(tx.paymentMethod),
                escapeCsv(tx.description),
                if (tx.isSample) "Yes" else "No"
            )
            sb.appendLine(fields.joinToString(","))
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val sanitized = value.replace("\r", " ").replace("\n", " ")
        return if (sanitized.contains(",") || sanitized.contains("\"")) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }

    fun defaultCsvFilename(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "smartspend_transactions_$stamp.csv"
    }
}
