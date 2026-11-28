package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.analytics.FinanceAnalyticsEngine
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

@Composable
fun HistoryScreen(
    uiState: SmartSpendUiState,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onBuildCsv: (List<TransactionEntity>) -> String,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = LocalSmartSpendColors.current
    val currency = uiState.currency

    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredTransactions = remember(uiState.transactions, searchQuery, selectedType, selectedCategory) {
        uiState.transactions.filter { tx ->
            val matchesQuery = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.category.contains(searchQuery, ignoreCase = true) ||
                tx.paymentMethod.contains(searchQuery, ignoreCase = true) ||
                tx.description.contains(searchQuery, ignoreCase = true)
            val matchesType = selectedType == null || tx.type == selectedType
            val matchesCategory = selectedCategory == "All" || tx.category == selectedCategory
            matchesQuery && matchesType && matchesCategory
        }
    }

    val groupedByMonth = remember(filteredTransactions) {
        FinanceAnalyticsEngine.groupTransactionsByMonth(filteredTransactions)
    }

    // Zero-permission Storage Access Framework CSV saver (Google Play compliant)
    val csvCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val csvPayload = onBuildCsv(filteredTransactions)
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(csvPayload.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onNotify("Exported ${filteredTransactions.size} transactions to CSV")
            }.onFailure { err ->
                onNotify("CSV export failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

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
            // Header + CSV Export & Share Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text(
                            text = "Transaction History",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Monthly ledger summaries & zero-permission CSV export",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (filteredTransactions.isEmpty()) {
                                    onNotify("No transactions available to export")
                                } else {
                                    csvCreateLauncher.launch(FinanceAnalyticsEngine.defaultCsvFilename())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_csv_button")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = "Save CSV", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export CSV")
                        }
                        OutlinedButton(
                            onClick = {
                                if (filteredTransactions.isEmpty()) {
                                    onNotify("No transactions available to share")
                                } else {
                                    val csvText = onBuildCsv(filteredTransactions)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_SUBJECT, "SmartSpend Transactions Export")
                                        putExtra(Intent.EXTRA_TEXT, csvText)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share CSV Data"))
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_csv_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share CSV", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share CSV")
                        }
                    }
                }
            }

            // Search & Filter Controls
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search complete history...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search history") },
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
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedType == null,
                                onClick = { selectedType = null },
                                label = { Text("All") }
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
                        items(listOf("All") + FinanceCatalog.allCategories) { cat ->
                            if (cat != "All") {
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == cat) "All" else cat
                                    },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                }
            }

            if (groupedByMonth.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.History,
                        title = "No History Records Found",
                        message = "Adjust your filters or add transactions to inspect monthly financial summaries."
                    )
                }
            } else {
                groupedByMonth.forEach { group ->
                    item(key = "header_${group.year}_${group.monthZeroBased}") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = group.monthLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${group.transactions.size} transactions",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Net ${FinanceFormatters.formatCurrency(group.netSavings, currency, showSign = true)}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (group.netSavings >= 0) ext.income else ext.expense
                                    )
                                    Text(
                                        text = "+${FinanceFormatters.formatCompactCurrency(group.totalIncome, currency)}  /  -${FinanceFormatters.formatCompactCurrency(group.totalExpense, currency)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    items(group.transactions, key = { "hist_${it.id}" }) { tx ->
                        TransactionRowCard(
                            transaction = tx,
                            currency = currency,
                            onEdit = { onEditTransaction(tx) },
                            onDelete = { onDeleteTransaction(tx) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
