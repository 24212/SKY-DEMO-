package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.model.CurrencyOption
import com.example.data.model.FinanceCatalog
import com.example.data.model.FinanceFormatters
import com.example.data.model.TransactionType
import com.example.ui.theme.LocalSmartSpendColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormSheet(
    currency: CurrencyOption,
    initialType: TransactionType = TransactionType.EXPENSE,
    editingTransaction: TransactionEntity? = null,
    checkDuplicate: (editingId: Long?, title: String, amount: Double, type: TransactionType, dateMillis: Long) -> Boolean,
    onDismiss: () -> Unit,
    onSave: (
        editingId: Long?,
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        dateMillis: Long,
        paymentMethod: String,
        description: String
    ) -> Unit
) {
    val ext = LocalSmartSpendColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(editingTransaction, initialType) {
        mutableStateOf(
            editingTransaction?.let { TransactionType.fromValue(it.type) } ?: initialType
        )
    }
    var title by remember(editingTransaction) { mutableStateOf(editingTransaction?.title ?: "") }
    var amountText by remember(editingTransaction) {
        mutableStateOf(
            editingTransaction?.amount?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    val availableCategories = if (type == TransactionType.INCOME) {
        FinanceCatalog.incomeCategories
    } else {
        FinanceCatalog.expenseCategories
    }
    var category by remember(editingTransaction, type) {
        mutableStateOf(
            if (editingTransaction != null && editingTransaction.category in availableCategories) {
                editingTransaction.category
            } else {
                availableCategories.first()
            }
        )
    }
    var dateMillis by remember(editingTransaction) {
        mutableLongStateOf(editingTransaction?.dateMillis ?: System.currentTimeMillis())
    }
    var paymentMethod by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.paymentMethod ?: FinanceCatalog.paymentMethods.first())
    }
    var description by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.description ?: "")
    }

    var titleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var duplicateWarningShown by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { chosen ->
                            dateMillis = chosen
                            dateError = null
                            duplicateWarningShown = false
                        }
                        showDatePicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingTransaction == null) "Add Transaction" else "Edit Transaction",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Type Toggle
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TransactionType.entries.forEachIndexed { idx, option ->
                    SegmentedButton(
                        selected = type == option,
                        onClick = {
                            type = option
                            val cats = if (option == TransactionType.INCOME) {
                                FinanceCatalog.incomeCategories
                            } else {
                                FinanceCatalog.expenseCategories
                            }
                            if (category !in cats) category = cats.first()
                            duplicateWarningShown = false
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = TransactionType.entries.size
                        ),
                        modifier = Modifier.testTag("type_toggle_${option.value.lowercase()}")
                    ) {
                        Text(option.label)
                    }
                }
            }

            // Title Field
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = null
                    duplicateWarningShown = false
                },
                label = { Text("Transaction Title *") },
                placeholder = {
                    Text(if (type == TransactionType.INCOME) "e.g., Monthly Salary" else "e.g., Groceries & Dining")
                },
                isError = titleError != null,
                supportingText = titleError?.let { err -> { Text(err) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_title_input")
            )

            // Amount Field
            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountText = filtered
                        amountError = null
                        duplicateWarningShown = false
                    }
                },
                label = { Text("Amount (${currency.symbol}) *") },
                placeholder = { Text("0.00") },
                prefix = { Text("${currency.symbol} ") },
                isError = amountError != null,
                supportingText = amountError?.let { err -> { Text(err) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_amount_input")
            )

            // Category Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category *",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("category_chip_${cat.lowercase()}")
                        )
                    }
                }
            }

            // Date Picker Trigger
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Date *",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("transaction_date_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Choose transaction date"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = FinanceFormatters.formatDateShort(dateMillis),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (dateError != null) {
                    Text(
                        text = dateError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Payment Method Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FinanceCatalog.paymentMethods.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method) }
                        )
                    }
                }
            }

            // Description / Notes
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (Optional)") },
                placeholder = { Text("Merchant, notes, or reference") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_description_input")
            )

            // Duplicate Warning Banner
            if (duplicateWarningShown) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.warningContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, ext.warning)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "Possible duplicate",
                            tint = ext.warning
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "A matching transaction already exists for this date and amount. Tap Save again to confirm.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        val parsedAmount = amountText.toDoubleOrNull()
                        val oneDayAhead = System.currentTimeMillis() + 86_400_000L

                        var valid = true
                        if (trimmedTitle.isEmpty()) {
                            titleError = "Transaction title is required."
                            valid = false
                        }
                        if (parsedAmount == null || parsedAmount <= 0.0) {
                            amountError = "Enter a valid amount greater than zero."
                            valid = false
                        }
                        if (dateMillis > oneDayAhead) {
                            dateError = "Transaction date cannot be in the future."
                            valid = false
                        }
                        if (!valid) return@Button

                        val isDup = checkDuplicate(
                            editingTransaction?.id,
                            trimmedTitle,
                            parsedAmount!!,
                            type,
                            dateMillis
                        )
                        if (isDup && !duplicateWarningShown) {
                            duplicateWarningShown = true
                            return@Button
                        }

                        onSave(
                            editingTransaction?.id,
                            trimmedTitle,
                            parsedAmount,
                            type,
                            category,
                            dateMillis,
                            paymentMethod,
                            description
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (type == TransactionType.INCOME) ext.income else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_transaction_button")
                ) {
                    Text(
                        text = if (duplicateWarningShown) "Confirm Save"
                        else if (editingTransaction == null) "Save ${type.label}"
                        else "Update"
                    )
                }
            }
        }
    }
}
