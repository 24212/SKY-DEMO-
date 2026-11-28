package com.example.data.model

import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class TransactionType(val value: String, val label: String) {
    INCOME("INCOME", "Income"),
    EXPENSE("EXPENSE", "Expense");

    companion object {
        fun fromValue(value: String): TransactionType =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: EXPENSE
    }
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val displayName: String,
    val locale: Locale
) {
    INR("INR", "₹", "Indian Rupee (₹)", Locale("en", "IN")),
    USD("USD", "$", "US Dollar ($)", Locale.US),
    EUR("EUR", "€", "Euro (€)", Locale.GERMANY),
    GBP("GBP", "£", "British Pound (£)", Locale.UK),
    JPY("JPY", "¥", "Japanese Yen (¥)", Locale.JAPAN);

    companion object {
        fun fromCode(code: String): CurrencyOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INR
    }
}

object FinanceCatalog {
    const val MONTHLY_OVERALL_BUDGET_KEY = "MONTHLY_OVERALL"

    val expenseCategories = listOf(
        "Food",
        "Shopping",
        "Transport",
        "Entertainment",
        "Bills",
        "Health",
        "Education",
        "Other"
    )

    val incomeCategories = listOf(
        "Salary",
        "Freelance",
        "Investment",
        "Other"
    )

    val allCategories = (expenseCategories + incomeCategories).distinct()

    val paymentMethods = listOf(
        "UPI",
        "Credit Card",
        "Debit Card",
        "Bank Transfer",
        "Cash",
        "Digital Wallet"
    )

    val goalIcons = listOf(
        "Emergency",
        "Travel",
        "Tech",
        "Home",
        "Education",
        "Vehicle"
    )
}

object FinanceFormatters {
    fun formatCurrency(amount: Double, currency: CurrencyOption, showSign: Boolean = false): String {
        val absValue = abs(amount)
        val formattedNumber = if (currency == CurrencyOption.INR) {
            formatIndianNumber(absValue)
        } else if (currency == CurrencyOption.JPY) {
            NumberFormat.getNumberInstance(currency.locale).apply {
                maximumFractionDigits = 0
                minimumFractionDigits = 0
            }.format(absValue)
        } else {
            NumberFormat.getNumberInstance(currency.locale).apply {
                maximumFractionDigits = if (absValue % 1.0 == 0.0) 0 else 2
                minimumFractionDigits = 0
            }.format(absValue)
        }
        val sign = when {
            amount < 0 -> "-"
            showSign && amount > 0 -> "+"
            else -> ""
        }
        return "$sign${currency.symbol}$formattedNumber"
    }

    fun formatCompactCurrency(amount: Double, currency: CurrencyOption): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            currency == CurrencyOption.INR && absVal >= 100_000 ->
                "$sign${currency.symbol}${trimDecimal(absVal / 100_000)}L"
            absVal >= 1_000_000 ->
                "$sign${currency.symbol}${trimDecimal(absVal / 1_000_000)}M"
            absVal >= 1_000 ->
                "$sign${currency.symbol}${trimDecimal(absVal / 1_000)}K"
            else ->
                "$sign${currency.symbol}${absVal.toInt()}"
        }
    }

    private fun trimDecimal(value: Double): String {
        val df = DecimalFormat("#.#")
        return df.format(value)
    }

    private fun formatIndianNumber(value: Double): String {
        val hasDecimals = (value * 100).toLong() % 100 != 0L
        val wholePart = value.toLong().toString()
        val formattedWhole = if (wholePart.length <= 3) {
            wholePart
        } else {
            val lastThree = wholePart.takeLast(3)
            val rest = wholePart.dropLast(3)
            val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
            "$groupedRest,$lastThree"
        }
        return if (hasDecimals) {
            val decimalPart = String.format(Locale.US, "%.2f", value).substringAfter(".")
            "$formattedWhole.$decimalPart"
        } else {
            formattedWhole
        }
    }

    fun formatDateShort(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDateDayMonth(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatMonthShort(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    }

    fun formatCsvDate(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    fun startOfDayMillis(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun monthKeyOf(millis: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }
}

data class UserPreferences(
    val userName: String = "Aarav Sharma",
    val userEmail: String = "aarav.sharma@smartspend.app",
    val accountLabel: String = "Personal Wealth Workspace",
    val currencyCode: String = CurrencyOption.INR.code,
    val themeModeId: String = "DARK_NAVY",
    val hasSeededSampleData: Boolean = false
) {
    val currency: CurrencyOption get() = CurrencyOption.fromCode(currencyCode)
}

data class MonthlyPoint(
    val year: Int,
    val monthZeroBased: Int,
    val shortLabel: String,
    val income: Double,
    val expense: Double
) {
    val savings: Double get() = income - expense
}

data class WeeklyPoint(
    val label: String,
    val amount: Double
)

data class CategorySlice(
    val category: String,
    val amount: Double,
    val percentage: Float,
    val transactionCount: Int
)

enum class BudgetAlertLevel {
    HEALTHY,
    WARNING,
    EXCEEDED
}

data class BudgetStatus(
    val category: String,
    val isOverall: Boolean,
    val limitAmount: Double,
    val spentAmount: Double
) {
    val remainingAmount: Double get() = limitAmount - spentAmount
    val utilizationRatio: Float
        get() = if (limitAmount > 0.0) (spentAmount / limitAmount).toFloat() else 0f
    val utilizationPercent: Int
        get() = (utilizationRatio * 100f).toInt()
    val alertLevel: BudgetAlertLevel
        get() = when {
            limitAmount <= 0.0 -> BudgetAlertLevel.HEALTHY
            utilizationRatio >= 1.0f -> BudgetAlertLevel.EXCEEDED
            utilizationRatio >= 0.8f -> BudgetAlertLevel.WARNING
            else -> BudgetAlertLevel.HEALTHY
        }
}

enum class InsightSeverity {
    POSITIVE,
    INFO,
    WARNING
}

data class SmartInsight(
    val id: String,
    val title: String,
    val message: String,
    val severity: InsightSeverity
)

data class MonthlyHistoryGroup(
    val year: Int,
    val monthZeroBased: Int,
    val monthLabel: String,
    val totalIncome: Double,
    val totalExpense: Double,
    val netSavings: Double,
    val transactions: List<com.example.data.local.TransactionEntity>
)

data class DashboardOverview(
    val totalBalance: Double,
    val totalAllTimeIncome: Double,
    val totalAllTimeExpense: Double,
    val currentMonthIncome: Double,
    val currentMonthExpense: Double,
    val currentMonthSavings: Double,
    val savingsRatePercent: Float,
    val averageDailyExpense: Double,
    val currentMonthTransactionCount: Int,
    val monthlySeries: List<MonthlyPoint>,
    val weeklyExpenses: List<WeeklyPoint>,
    val categoryBreakdown: List<CategorySlice>,
    val overallBudgetStatus: BudgetStatus?,
    val categoryBudgetStatuses: List<BudgetStatus>,
    val activeBudgetAlerts: List<BudgetStatus>,
    val smartInsights: List<SmartInsight>,
    val hasSampleData: Boolean,
    val sampleRecordCount: Int
)
