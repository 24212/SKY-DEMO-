package com.example.data.repository

import com.example.data.local.BudgetDao
import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsGoalDao
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.FinanceCatalog
import com.example.data.model.TransactionType
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val transactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = savingsGoalDao.getAllGoals()
    val userPreferences: Flow<UserPreferences> = preferencesRepository.userPreferences

    suspend fun ensureInitialSampleData() {
        val prefs = preferencesRepository.userPreferences.first()
        if (!prefs.hasSeededSampleData && transactionDao.countTransactions() == 0) {
            seedSampleData()
        }
    }

    suspend fun seedSampleData() {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val todayDay = now.get(Calendar.DAY_OF_MONTH)

        fun dateInMonthOffset(monthOffset: Int, preferredDay: Int): Long {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, monthOffset)
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                val safeDay = if (monthOffset == 0) {
                    preferredDay.coerceAtMost(todayDay).coerceAtLeast(1)
                } else {
                    preferredDay.coerceAtMost(maxDay).coerceAtLeast(1)
                }
                set(Calendar.DAY_OF_MONTH, safeDay)
                set(Calendar.HOUR_OF_DAY, 11)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        // Current month sample transactions matching prompt INR showcase examples
        val sampleTransactions = listOf(
            TransactionEntity(
                title = "Monthly Salary",
                amount = 35000.0,
                type = TransactionType.INCOME.value,
                category = "Salary",
                dateMillis = dateInMonthOffset(0, 1),
                paymentMethod = "Bank Transfer",
                description = "Monthly tech payroll credit (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Freelance UI Project",
                amount = 5000.0,
                type = TransactionType.INCOME.value,
                category = "Freelance",
                dateMillis = dateInMonthOffset(0, 10),
                paymentMethod = "UPI",
                description = "Landing page consulting milestone (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Groceries & Dining",
                amount = 2500.0,
                type = TransactionType.EXPENSE.value,
                category = "Food",
                dateMillis = dateInMonthOffset(0, 6),
                paymentMethod = "UPI",
                description = "Supermarket essentials & cafe meals (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Apparel & Electronics",
                amount = 3000.0,
                type = TransactionType.EXPENSE.value,
                category = "Shopping",
                dateMillis = dateInMonthOffset(0, 12),
                paymentMethod = "Credit Card",
                description = "Work accessories and seasonal wardrobe (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Metro Pass & Fuel",
                amount = 1500.0,
                type = TransactionType.EXPENSE.value,
                category = "Transport",
                dateMillis = dateInMonthOffset(0, 15),
                paymentMethod = "UPI",
                description = "Daily commute card recharge and petrol (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Streaming & Cinema",
                amount = 1000.0,
                type = TransactionType.EXPENSE.value,
                category = "Entertainment",
                dateMillis = dateInMonthOffset(0, 18),
                paymentMethod = "Credit Card",
                description = "Weekend movie tickets & OTT renewal (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Electricity & Fiber Wi-Fi",
                amount = 2000.0,
                type = TransactionType.EXPENSE.value,
                category = "Bills",
                dateMillis = dateInMonthOffset(0, 20),
                paymentMethod = "Bank Transfer",
                description = "Monthly utility and broadband bill (Sample)",
                isSample = true
            ),
            // Previous month sample records so MoM insights & multi-month charts show real deltas
            TransactionEntity(
                title = "Monthly Salary",
                amount = 35000.0,
                type = TransactionType.INCOME.value,
                category = "Salary",
                dateMillis = dateInMonthOffset(-1, 1),
                paymentMethod = "Bank Transfer",
                description = "Previous month payroll credit (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Groceries & Meals",
                amount = 2000.0,
                type = TransactionType.EXPENSE.value,
                category = "Food",
                dateMillis = dateInMonthOffset(-1, 9),
                paymentMethod = "UPI",
                description = "Previous month food spend — enables 25% MoM Food insight (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Home Essentials",
                amount = 2800.0,
                type = TransactionType.EXPENSE.value,
                category = "Shopping",
                dateMillis = dateInMonthOffset(-1, 14),
                paymentMethod = "Debit Card",
                description = "Household supplies (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Utilities & Broadband",
                amount = 2100.0,
                type = TransactionType.EXPENSE.value,
                category = "Bills",
                dateMillis = dateInMonthOffset(-1, 19),
                paymentMethod = "Bank Transfer",
                description = "Previous month bills (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Commute & Cab Rides",
                amount = 1650.0,
                type = TransactionType.EXPENSE.value,
                category = "Transport",
                dateMillis = dateInMonthOffset(-1, 22),
                paymentMethod = "UPI",
                description = "Local travel (Sample)",
                isSample = true
            ),
            // Two months ago sample records for smooth 3+ month trend graphs
            TransactionEntity(
                title = "Monthly Salary",
                amount = 34000.0,
                type = TransactionType.INCOME.value,
                category = "Salary",
                dateMillis = dateInMonthOffset(-2, 1),
                paymentMethod = "Bank Transfer",
                description = "Payroll credit (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Monthly Living & Dining",
                amount = 6400.0,
                type = TransactionType.EXPENSE.value,
                category = "Food",
                dateMillis = dateInMonthOffset(-2, 15),
                paymentMethod = "UPI",
                description = "Consolidated monthly expenses (Sample)",
                isSample = true
            ),
            TransactionEntity(
                title = "Utility Bills",
                amount = 1950.0,
                type = TransactionType.EXPENSE.value,
                category = "Bills",
                dateMillis = dateInMonthOffset(-2, 20),
                paymentMethod = "Bank Transfer",
                description = "Power & Internet (Sample)",
                isSample = true
            )
        )

        val sampleBudgets = listOf(
            BudgetEntity(FinanceCatalog.MONTHLY_OVERALL_BUDGET_KEY, 15000.0, isSample = true),
            BudgetEntity("Food", 3000.0, isSample = true),
            BudgetEntity("Shopping", 3200.0, isSample = true),
            BudgetEntity("Transport", 2000.0, isSample = true),
            BudgetEntity("Entertainment", 1500.0, isSample = true),
            BudgetEntity("Bills", 2500.0, isSample = true)
        )

        val sampleGoals = listOf(
            SavingsGoalEntity(
                title = "Emergency Fund",
                targetAmount = 100000.0,
                currentAmount = 62000.0,
                targetDateMillis = dateInMonthOffset(6, 25),
                iconName = "Emergency",
                isSample = true
            ),
            SavingsGoalEntity(
                title = "MacBook / Workstation",
                targetAmount = 85000.0,
                currentAmount = 34000.0,
                targetDateMillis = dateInMonthOffset(4, 15),
                iconName = "Tech",
                isSample = true
            ),
            SavingsGoalEntity(
                title = "Goa & Coorg Trip",
                targetAmount = 25000.0,
                currentAmount = 18500.0,
                targetDateMillis = dateInMonthOffset(2, 20),
                iconName = "Travel",
                isSample = true
            )
        )

        transactionDao.insertAll(sampleTransactions)
        budgetDao.insertAll(sampleBudgets)
        savingsGoalDao.insertAll(sampleGoals)
        preferencesRepository.markSampleDataSeeded(true)
    }

    suspend fun addTransaction(transaction: TransactionEntity): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(id: Long) =
        transactionDao.deleteTransactionById(id)

    suspend fun upsertBudget(category: String, limitAmount: Double) {
        budgetDao.upsertBudget(
            BudgetEntity(
                category = category,
                limitAmount = limitAmount,
                isSample = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBudget(category: String) =
        budgetDao.deleteBudget(category)

    suspend fun addSavingsGoal(goal: SavingsGoalEntity): Long =
        savingsGoalDao.insertGoal(goal)

    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) =
        savingsGoalDao.updateGoal(goal)

    suspend fun addMoneyToGoal(goalId: Long, amount: Double) =
        savingsGoalDao.addContribution(goalId, amount)

    suspend fun deleteSavingsGoal(goalId: Long) =
        savingsGoalDao.deleteGoalById(goalId)

    suspend fun clearSampleDataOnly() {
        transactionDao.deleteSampleTransactions()
        budgetDao.deleteSampleBudgets()
        savingsGoalDao.deleteSampleGoals()
    }

    suspend fun clearAllData() {
        transactionDao.deleteAllTransactions()
        budgetDao.deleteAllBudgets()
        savingsGoalDao.deleteAllGoals()
        preferencesRepository.markSampleDataSeeded(true)
    }

    suspend fun updateProfile(name: String, email: String, accountLabel: String) =
        preferencesRepository.updateProfile(name, email, accountLabel)

    suspend fun updateCurrency(currencyCode: String) =
        preferencesRepository.updateCurrency(currencyCode)

    suspend fun updateThemeMode(themeModeId: String) =
        preferencesRepository.updateThemeMode(themeModeId)
}
