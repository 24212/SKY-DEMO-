package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BudgetAlertLevel
import com.example.data.model.BudgetStatus
import com.example.data.model.CurrencyOption
import com.example.data.model.FinanceCatalog
import com.example.data.model.FinanceFormatters
import com.example.ui.SmartSpendUiState
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSmartSpendColors
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetPlannerScreen(
    uiState: SmartSpendUiState,
    onSaveBudget: (category: String, limitAmount: Double) -> Unit,
    onDeleteBudget: (category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    val overview = uiState.overview
    val currency = uiState.currency

    var editingBudgetCategory by remember { mutableStateOf<String?>(null) }
    var editingInitialAmount by remember { mutableStateOf("") }
    var showAddCategoryBudgetDialog by remember { mutableStateOf(false) }

    if (editingBudgetCategory != null) {
        BudgetEditDialog(
            categoryKey = editingBudgetCategory!!,
            initialAmount = editingInitialAmount,
            currency = currency,
            onDismiss = { editingBudgetCategory = null },
            onSave = { amount ->
                onSaveBudget(editingBudgetCategory!!, amount)
                editingBudgetCategory = null
            }
        )
    }

    if (showAddCategoryBudgetDialog) {
        val existingCategories = uiState.budgets.map { it.category }.toSet()
        val available = FinanceCatalog.expenseCategories.filter { it !in existingCategories }
            .ifEmpty { FinanceCatalog.expenseCategories }
        var pickedCategory by remember { mutableStateOf(available.first()) }
        var amountInput by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddCategoryBudgetDialog = false },
            title = { Text("Set Category Budget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Choose Expense Category",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FinanceCatalog.expenseCategories.forEach { cat ->
                            FilterChip(
                                selected = pickedCategory == cat,
                                onClick = { pickedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() || it == '.' }
                            if (filtered.count { it == '.' } <= 1) {
                                amountInput = filtered
                                errorText = null
                            }
                        },
                        label = { Text("Monthly Limit (${currency.symbol})") },
                        prefix = { Text("${currency.symbol} ") },
                        isError = errorText != null,
                        supportingText = errorText?.let { e -> { Text(e) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("category_budget_amount_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = amountInput.toDoubleOrNull()
                        if (parsed == null || parsed <= 0.0) {
                            errorText = "Enter a budget amount greater than zero."
                            return@Button
                        }
                        onSaveBudget(pickedCategory, parsed)
                        showAddCategoryBudgetDialog = false
                    },
                    modifier = Modifier.testTag("save_category_budget_button")
                ) {
                    Text("Save Limit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryBudgetDialog = false }) { Text("Cancel") }
            }
        )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Budget Planner",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Monitor monthly spending limits & alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showAddCategoryBudgetDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_category_budget_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add category budget", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Category")
                    }
                }
            }

            // Overall Monthly Budget Card
            item {
                val overall = overview.overallBudgetStatus
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "MONTHLY OVERALL BUDGET",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = overall?.let {
                                    FinanceFormatters.formatCurrency(it.limitAmount, currency)
                                } ?: "Not Configured",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                editingBudgetCategory = FinanceCatalog.MONTHLY_OVERALL_BUDGET_KEY
                                editingInitialAmount = overall?.limitAmount?.toLong()?.toString() ?: ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("edit_overall_budget_button")
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit overall budget", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (overall == null) "Set Limit" else "Edit")
                        }
                    }

                    if (overall != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        val barColor = when (overall.alertLevel) {
                            BudgetAlertLevel.EXCEEDED -> ext.expense
                            BudgetAlertLevel.WARNING -> ext.warning
                            BudgetAlertLevel.HEALTHY -> ext.income
                        }
                        LinearProgressIndicator(
                            progress = { overall.utilizationRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Spent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = FinanceFormatters.formatCurrency(overall.spentAmount, currency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Utilization", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${overall.utilizationPercent}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = barColor
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (overall.remainingAmount >= 0) "Remaining" else "Over By",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = FinanceFormatters.formatCurrency(abs(overall.remainingAmount), currency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (overall.remainingAmount >= 0) ext.income else ext.expense
                                )
                            }
                        }
                    }
                }
            }

            // Budget Warnings & Overspending Notifications
            if (overview.activeBudgetAlerts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Active Budget Alerts",
                        subtitle = "${overview.activeBudgetAlerts.size} limit notification(s)"
                    )
                }
                items(overview.activeBudgetAlerts, key = { "alert_${it.category}" }) { alert ->
                    val isExceeded = alert.alertLevel == BudgetAlertLevel.EXCEEDED
                    val accent = if (isExceeded) ext.expense else ext.warning
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = accent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = "Budget alert",
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isExceeded) "${alert.category} Overspent!" else "${alert.category} Near Limit",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent
                                )
                                Text(
                                    text = if (isExceeded) {
                                        "Exceeded by ${FinanceFormatters.formatCurrency(abs(alert.remainingAmount), currency)} (${alert.utilizationPercent}% used)."
                                    } else {
                                        "${alert.utilizationPercent}% utilized — ${FinanceFormatters.formatCurrency(alert.remainingAmount, currency)} remaining."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Category-Wise Budgets
            item {
                SectionHeader(
                    title = "Category-Wise Budgets",
                    subtitle = "${overview.categoryBudgetStatuses.size} active category limits"
                )
            }

            if (overview.categoryBudgetStatuses.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.AccountBalance,
                        title = "No Category Budgets",
                        message = "Set spending limits for categories like Food, Shopping, Transport, and Bills to get live warning alerts.",
                        actionLabel = "Add Category Budget",
                        onActionClick = { showAddCategoryBudgetDialog = true }
                    )
                }
            } else {
                items(overview.categoryBudgetStatuses, key = { it.category }) { status ->
                    CategoryBudgetCard(
                        status = status,
                        currency = currency,
                        onEdit = {
                            editingBudgetCategory = status.category
                            editingInitialAmount = status.limitAmount.toLong().toString()
                        },
                        onDelete = { onDeleteBudget(status.category) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun CategoryBudgetCard(
    status: BudgetStatus,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalSmartSpendColors.current
    val statusColor = when (status.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> ext.expense
        BudgetAlertLevel.WARNING -> ext.warning
        BudgetAlertLevel.HEALTHY -> ext.income
    }
    val statusBadge = when (status.alertLevel) {
        BudgetAlertLevel.EXCEEDED -> "EXCEEDED"
        BudgetAlertLevel.WARNING -> "NEAR LIMIT"
        BudgetAlertLevel.HEALTHY -> "ON TRACK"
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_card_${status.category.lowercase()}"),
        borderColor = if (status.alertLevel != BudgetAlertLevel.HEALTHY) statusColor.copy(alpha = 0.45f) else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIconBadge(category = status.category)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = status.category,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (status.alertLevel == BudgetAlertLevel.HEALTHY) {
                                    Icons.Outlined.CheckCircle
                                } else {
                                    Icons.Outlined.WarningAmber
                                },
                                contentDescription = statusBadge,
                                tint = statusColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = statusBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${FinanceFormatters.formatCurrency(status.spentAmount, currency)} of ${FinanceFormatters.formatCurrency(status.limitAmount, currency)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit ${status.category} budget", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${status.category} budget", tint = ext.expense, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { status.utilizationRatio.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${status.utilizationPercent}% used",
                style = MaterialTheme.typography.labelSmall,
                color = statusColor
            )
            Text(
                text = if (status.remainingAmount >= 0) {
                    "Remaining: ${FinanceFormatters.formatCurrency(status.remainingAmount, currency)}"
                } else {
                    "Over by: ${FinanceFormatters.formatCurrency(abs(status.remainingAmount), currency)}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (status.remainingAmount >= 0) MaterialTheme.colorScheme.onSurfaceVariant else ext.expense
            )
        }
    }
}

@Composable
private fun BudgetEditDialog(
    categoryKey: String,
    initialAmount: String,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var input by remember(initialAmount) { mutableStateOf(initialAmount) }
    var error by remember { mutableStateOf<String?>(null) }
    val title = if (categoryKey == FinanceCatalog.MONTHLY_OVERALL_BUDGET_KEY) {
        "Set Monthly Overall Budget"
    } else {
        "Edit $categoryKey Budget"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        input = filtered
                        error = null
                    }
                },
                label = { Text("Monthly Limit (${currency.symbol})") },
                prefix = { Text("${currency.symbol} ") },
                isError = error != null,
                supportingText = error?.let { e -> { Text(e) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = input.toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        error = "Amount must be greater than zero."
                        return@Button
                    }
                    onSave(value)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
