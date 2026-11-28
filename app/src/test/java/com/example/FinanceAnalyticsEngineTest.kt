package com.example

import com.example.data.analytics.FinanceAnalyticsEngine
import com.example.data.local.BudgetEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.BudgetAlertLevel
import com.example.data.model.CurrencyOption
import com.example.data.model.FinanceCatalog
import com.example.data.model.FinanceFormatters
import com.example.data.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class FinanceAnalyticsEngineTest {

    @Test
    fun calculatesBalanceSavingsRateInsightsAndBudgetAlertsAccurately() {
        val refCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 20, 12, 0, 0)
        }
        val currDate = refCal.timeInMillis
        val prevCal = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 15, 12, 0, 0)
        }
        val prevDate = prevCal.timeInMillis

        val transactions = listOf(
            TransactionEntity(1, "Salary", 35000.0, TransactionType.INCOME.value, "Salary", currDate, "Bank Transfer"),
            TransactionEntity(2, "Freelance", 5000.0, TransactionType.INCOME.value, "Freelance", currDate, "UPI"),
            TransactionEntity(3, "Food", 2500.0, TransactionType.EXPENSE.value, "Food", currDate, "UPI"),
            TransactionEntity(4, "Shopping", 3000.0, TransactionType.EXPENSE.value, "Shopping", currDate, "Credit Card"),
            TransactionEntity(5, "Prev Food", 2000.0, TransactionType.EXPENSE.value, "Food", prevDate, "UPI")
        )
        val budgets = listOf(
            BudgetEntity(FinanceCatalog.MONTHLY_OVERALL_BUDGET_KEY, 6000.0),
            BudgetEntity("Shopping", 2500.0)
        )

        val overview = FinanceAnalyticsEngine.computeDashboardOverview(
            transactions = transactions,
            budgets = budgets,
            currency = CurrencyOption.INR,
            referenceTimeMillis = currDate
        )

        assertEquals(40000.0, overview.currentMonthIncome, 0.01)
        assertEquals(5500.0, overview.currentMonthExpense, 0.01)
        assertEquals(34500.0, overview.currentMonthSavings, 0.01)
        assertEquals(32500.0, overview.totalBalance, 0.01)
        assertEquals(BudgetAlertLevel.WARNING, overview.overallBudgetStatus?.alertLevel)
        assertEquals(BudgetAlertLevel.EXCEEDED, overview.categoryBudgetStatuses.first().alertLevel)
        assertTrue(overview.smartInsights.any { it.message.contains("25% more on Food") })
    }

    @Test
    fun formatsIndianCurrencyAndEscapesCsvProperly() {
        assertEquals("₹35,000", FinanceFormatters.formatCurrency(35000.0, CurrencyOption.INR))
        assertEquals("₹1,25,000", FinanceFormatters.formatCurrency(125000.0, CurrencyOption.INR))

        val tx = TransactionEntity(
            id = 7,
            title = "Coffee, Cake & \"Snacks\"",
            amount = 450.5,
            type = TransactionType.EXPENSE.value,
            category = "Food",
            dateMillis = FinanceFormatters.startOfDayMillis(2026, Calendar.NOVEMBER, 10),
            paymentMethod = "UPI",
            description = "Team outing"
        )
        val csv = FinanceAnalyticsEngine.buildCsvContent(listOf(tx), CurrencyOption.INR)
        assertTrue(csv.contains("\"Coffee, Cake & \"\"Snacks\"\"\""))
        assertTrue(csv.contains("450.50"))
    }
}
