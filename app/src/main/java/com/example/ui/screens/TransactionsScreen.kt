package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.model.FinanceCatalog
import com.example.data.model.FinanceFormatters
import com.example.data.model.TransactionType
import com.example.ui.SmartSpendUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSmartSpendColors
import java.util.Calendar

private enum class DateRangeFilter(val label: String) {
    ALL("All Time"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    LAST_7_DAYS("Last 7 Days")
}

private enum class TransactionSortOrder(val label: String) {
    DATE_DESC("Date: Newest"),
    DATE_ASC("Date: Oldest"),
    AMOUNT_DESC("Amount: High → Low"),
    AMOUNT_ASC("Amount: Low → High")
}

@Composable
fun TransactionsScreen(
    uiState: SmartSpendUiState,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    val currency = uiState.currency

    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDateRange by remember { mutableStateOf(DateRangeFilter.ALL) }
    var sortOrder by remember { mutableStateOf(TransactionSortOrder.DATE_DESC) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredTransactions = remember(
        uiState.transactions,
        searchQuery,
        selectedType,
        selectedCategory,
        selectedDateRange,
        sortOrder
    ) {
        val now = Calendar.getInstance()
        val curYear = now.get(Calendar.YEAR)
        val curMonth = now.get(Calendar.MONTH)
        val prevCal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        val prevYear = prevCal.get(Calendar.YEAR)
        val prevMonth = prevCal.get(Calendar.MONTH)
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 86_400_000L

        val filtered = uiState.transactions.filter { tx ->
            val matchesQuery = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.category.contains(searchQuery, ignoreCase = true) ||
                tx.paymentMethod.contains(searchQuery, ignoreCase = true) ||
                tx.description.contains(searchQuery, ignoreCase = true)

            val matchesType = selectedType == null || tx.type == selectedType
            val matchesCategory = selectedCategory == "All" || tx.category == selectedCategory

            val (ty, tm) = FinanceFormatters.monthKeyOf(tx.dateMillis)
            val matchesDate = when (selectedDateRange) {
                DateRangeFilter.ALL -> true
                DateRangeFilter.THIS_MONTH -> ty == curYear && tm == curMonth
                DateRangeFilter.LAST_MONTH -> ty == prevYear && tm == prevMonth
                DateRangeFilter.LAST_7_DAYS -> tx.dateMillis >= sevenDaysAgo
            }
            matchesQuery && matchesType && matchesCategory && matchesDate
        }

        when (sortOrder) {
            TransactionSortOrder.DATE_DESC -> filtered.sortedByDescending { it.dateMillis }
            TransactionSortOrder.DATE_ASC -> filtered.sortedBy { it.dateMillis }
            TransactionSortOrder.AMOUNT_DESC -> filtered.sortedByDescending { it.amount }
            TransactionSortOrder.AMOUNT_ASC -> filtered.sortedBy { it.amount }
        }
    }

    val filteredIncome = filteredTransactions
        .filter { it.type == TransactionType.INCOME.value }
        .sumOf { it.amount }
    val filteredExpense = filteredTransactions
        .filter { it.type == TransactionType.EXPENSE.value }
        .sumOf { it.amount }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Add Income & Add Expense Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onAddTransaction(TransactionType.INCOME) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.income),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tx_add_income_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add Income",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Income", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onAddTransaction(TransactionType.EXPENSE) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tx_add_expense_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add Expense",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Expense", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Search Bar & Sort Dropdown
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search title, category, method...") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = "Search")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("transactions_search_input")
                    )

                    Box {
                        OutlinedButton(
                            onClick = { showSortMenu = true },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("transactions_sort_button")
                        ) {
                            Icon(Icons.Outlined.Sort, contentDescription = "Sort transactions")
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            TransactionSortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = order.label,
                                            fontWeight = if (order == sortOrder) FontWeight.Bold else FontWeight.Normal,
                                            color = if (order == sortOrder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        sortOrder = order
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Type & Date Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedType == null,
                                onClick = { selectedType = null },
                                label = { Text("All Types") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedType == TransactionType.INCOME.value,
                                onClick = { selectedType = TransactionType.INCOME.value },
                                label = { Text("Income") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedType == TransactionType.EXPENSE.value,
                                onClick = { selectedType = TransactionType.EXPENSE.value },
                                label = { Text("Expenses") }
                            )
                        }
                        items(DateRangeFilter.entries) { range ->
                            FilterChip(
                                selected = selectedDateRange == range,
                                onClick = { selectedDateRange = range },
                                label = { Text(range.label) }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val categories = listOf("All") + FinanceCatalog.allCategories
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }
            }

            // Filtered Summary Strip
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${filteredTransactions.size} matching (${sortOrder.label})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Net: ${FinanceFormatters.formatCurrency(filteredIncome - filteredExpense, currency, showSign = true)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (filteredIncome >= filteredExpense) ext.income else ext.expense
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${FinanceFormatters.formatCompactCurrency(filteredIncome, currency)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ext.income
                            )
                            Text(
                                text = "-${FinanceFormatters.formatCompactCurrency(filteredExpense, currency)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ext.expense
                            )
                        }
                    }
                }
            }

            // Transaction List
            if (filteredTransactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.ReceiptLong,
                        title = "No Matching Transactions",
                        message = if (uiState.transactions.isEmpty()) {
                            "Start tracking your finances by adding your first income or expense."
                        } else {
                            "Try clearing your search query or adjusting the active category/date filters."
                        },
                        actionLabel = if (uiState.transactions.isEmpty()) "Add Transaction" else "Reset Filters",
                        onActionClick = {
                            if (uiState.transactions.isEmpty()) {
                                onAddTransaction(TransactionType.EXPENSE)
                            } else {
                                searchQuery = ""
                                selectedType = null
                                selectedCategory = "All"
                                selectedDateRange = DateRangeFilter.ALL
                            }
                        }
                    )
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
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
