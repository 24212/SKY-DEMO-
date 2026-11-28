package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.analytics.FinanceAnalyticsEngine
import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SmartSpendDatabase
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.CurrencyOption
import com.example.data.model.DashboardOverview
import com.example.data.model.FinanceFormatters
import com.example.data.model.MonthlyHistoryGroup
import com.example.data.model.TransactionType
import com.example.data.model.UserPreferences
import com.example.data.repository.FinanceRepository
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SmartSpendUiState(
    val isLoading: Boolean = true,
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val overview: DashboardOverview = FinanceAnalyticsEngine.computeDashboardOverview(
        transactions = emptyList(),
        budgets = emptyList(),
        currency = CurrencyOption.INR
    ),
    val historyGroups: List<MonthlyHistoryGroup> = emptyList()
) {
    val currency: CurrencyOption get() = preferences.currency
    val themeMode: AppThemeMode get() = AppThemeMode.fromId(preferences.themeModeId)
}

class SmartSpendViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SmartSpendDatabase.getInstance(application)
    private val preferencesRepository = UserPreferencesRepository(application)
    private val repository = FinanceRepository(
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao(),
        savingsGoalDao = database.savingsGoalDao(),
        preferencesRepository = preferencesRepository
    )

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<SmartSpendUiState> = combine(
        repository.transactions,
        repository.budgets,
        repository.savingsGoals,
        repository.userPreferences
    ) { transactions, budgets, goals, prefs ->
        val overview = FinanceAnalyticsEngine.computeDashboardOverview(
            transactions = transactions,
            budgets = budgets,
            currency = prefs.currency
        )
        val historyGroups = FinanceAnalyticsEngine.groupTransactionsByMonth(transactions)
        SmartSpendUiState(
            isLoading = false,
            transactions = transactions,
            budgets = budgets,
            savingsGoals = goals,
            preferences = prefs,
            overview = overview,
            historyGroups = historyGroups
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SmartSpendUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialSampleData()
        }
    }

    fun hasPotentialDuplicate(
        editingId: Long?,
        title: String,
        amount: Double,
        type: TransactionType,
        dateMillis: Long
    ): Boolean {
        val targetDate = FinanceFormatters.formatCsvDate(dateMillis)
        return uiState.value.transactions.any { existing ->
            existing.id != editingId &&
                existing.title.equals(title.trim(), ignoreCase = true) &&
                existing.amount == amount &&
                existing.type == type.value &&
                FinanceFormatters.formatCsvDate(existing.dateMillis) == targetDate
        }
    }

    fun saveTransaction(
        editingId: Long?,
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        dateMillis: Long,
        paymentMethod: String,
        description: String
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                id = editingId ?: 0L,
                title = title.trim(),
                amount = amount,
                type = type.value,
                category = category,
                dateMillis = dateMillis,
                paymentMethod = paymentMethod,
                description = description.trim(),
                isSample = false
            )
            if (editingId == null) {
                repository.addTransaction(entity)
                _messages.tryEmit("${type.label} added: ${entity.title}")
            } else {
                repository.updateTransaction(entity)
                _messages.tryEmit("Transaction updated: ${entity.title}")
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction.id)
            _messages.tryEmit("Deleted \"${transaction.title}\"")
        }
    }

    fun saveBudget(category: String, limitAmount: Double) {
        viewModelScope.launch {
            repository.upsertBudget(category, limitAmount)
            val label = if (category == "MONTHLY_OVERALL") "Monthly overall budget" else "$category budget"
            _messages.tryEmit("$label saved")
        }
    }

    fun deleteBudget(category: String) {
        viewModelScope.launch {
            repository.deleteBudget(category)
            _messages.tryEmit("Budget removed")
        }
    }

    fun saveSavingsGoal(
        editingId: Long?,
        title: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDateMillis: Long,
        iconName: String
    ) {
        viewModelScope.launch {
            val entity = SavingsGoalEntity(
                id = editingId ?: 0L,
                title = title.trim(),
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                targetDateMillis = targetDateMillis,
                iconName = iconName,
                isSample = false
            )
            if (editingId == null) {
                repository.addSavingsGoal(entity)
                _messages.tryEmit("Savings goal \"${entity.title}\" created")
            } else {
                repository.updateSavingsGoal(entity)
                _messages.tryEmit("Savings goal \"${entity.title}\" updated")
            }
        }
    }

    fun addMoneyToGoal(goal: SavingsGoalEntity, amountToAdd: Double) {
        viewModelScope.launch {
            repository.addMoneyToGoal(goal.id, amountToAdd)
            val formatted = FinanceFormatters.formatCurrency(amountToAdd, uiState.value.currency)
            val reached = (goal.currentAmount + amountToAdd) >= goal.targetAmount
            if (reached) {
                _messages.tryEmit("Goal achieved! Added $formatted to \"${goal.title}\"")
            } else {
                _messages.tryEmit("Added $formatted to \"${goal.title}\"")
            }
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(goal.id)
            _messages.tryEmit("Removed goal \"${goal.title}\"")
        }
    }

    fun updateProfile(name: String, email: String, accountLabel: String) {
        viewModelScope.launch {
            repository.updateProfile(name, email, accountLabel)
            _messages.tryEmit("Profile saved")
        }
    }

    fun updateCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            repository.updateCurrency(currency.code)
            _messages.tryEmit("Currency switched to ${currency.displayName}")
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode.id)
            _messages.tryEmit("Theme changed to ${mode.label}")
        }
    }

    fun clearSampleDataOnly() {
        viewModelScope.launch {
            repository.clearSampleDataOnly()
            _messages.tryEmit("Sample demonstration data removed")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _messages.tryEmit("All financial records cleared")
        }
    }

    fun restoreSampleData() {
        viewModelScope.launch {
            repository.clearSampleDataOnly()
            repository.seedSampleData()
            _messages.tryEmit("INR sample demonstration data restored")
        }
    }

    fun buildCsvForTransactions(list: List<TransactionEntity>): String {
        return FinanceAnalyticsEngine.buildCsvContent(list, uiState.value.currency)
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }
}
