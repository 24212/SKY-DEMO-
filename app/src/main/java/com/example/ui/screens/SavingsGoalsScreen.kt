package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.sp
import com.example.data.local.SavingsGoalEntity
import com.example.data.model.CurrencyOption
import com.example.data.model.FinanceCatalog
import com.example.data.model.FinanceFormatters
import com.example.ui.SmartSpendUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.goalIconFor
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSmartSpendColors
import kotlin.math.max
import kotlin.math.min

@Composable
fun SavingsGoalsScreen(
    uiState: SmartSpendUiState,
    onSaveGoal: (
        editingId: Long?,
        title: String,
        targetAmount: Double,
        currentAmount: Double,
        targetDateMillis: Long,
        iconName: String
    ) -> Unit,
    onAddMoney: (SavingsGoalEntity, Double) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    val currency = uiState.currency
    val goals = uiState.savingsGoals

    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val totalSaved = goals.sumOf { it.currentAmount }
    val totalTarget = goals.sumOf { it.targetAmount }
    val overallPct = if (totalTarget > 0.0) ((totalSaved / totalTarget) * 100.0).toInt().coerceIn(0, 100) else 0

    if (showGoalDialog) {
        SavingsGoalFormDialog(
            currency = currency,
            editingGoal = editingGoal,
            onDismiss = {
                showGoalDialog = false
                editingGoal = null
            },
            onSave = { id, title, target, current, dateMillis, icon ->
                onSaveGoal(id, title, target, current, dateMillis, icon)
                showGoalDialog = false
                editingGoal = null
            }
        )
    }

    if (contributingGoal != null) {
        AddMoneyToGoalDialog(
            goal = contributingGoal!!,
            currency = currency,
            onDismiss = { contributingGoal = null },
            onConfirm = { amount ->
                onAddMoney(contributingGoal!!, amount)
                contributingGoal = null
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
                            text = "Savings Goals",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Track milestones & build financial freedom",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingGoal = null
                            showGoalDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("create_goal_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Create goal", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Goal")
                    }
                }
            }

            // Aggregate Savings Overview Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TOTAL SAVED ACROSS ${goals.size} GOALS",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.income
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = FinanceFormatters.formatCurrency(totalSaved, currency),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.income.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "$overallPct%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ext.income,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { if (totalTarget > 0) (totalSaved / totalTarget).toFloat().coerceIn(0f, 1f) else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = ext.income,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Combined Target: ${FinanceFormatters.formatCurrency(totalTarget, currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (goals.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Savings,
                        title = "No Savings Goals Yet",
                        message = "Create your first goal (like an Emergency Fund, Travel, or Tech Upgrade) and add contributions anytime.",
                        actionLabel = "Create Savings Goal",
                        onActionClick = {
                            editingGoal = null
                            showGoalDialog = true
                        }
                    )
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    SavingsGoalCard(
                        goal = goal,
                        currency = currency,
                        onAddMoney = { contributingGoal = goal },
                        onEdit = {
                            editingGoal = goal
                            showGoalDialog = true
                        },
                        onDelete = { onDeleteGoal(goal) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoalEntity,
    currency: CurrencyOption,
    onAddMoney: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalSmartSpendColors.current
    val ratio = if (goal.targetAmount > 0.0) (goal.currentAmount / goal.targetAmount).toFloat() else 0f
    val pct = min((ratio * 100f).toInt(), 100)
    val remaining = max(goal.targetAmount - goal.currentAmount, 0.0)
    val isAchieved = goal.currentAmount >= goal.targetAmount && goal.targetAmount > 0.0
    val accent = if (isAchieved) ext.income else ElectricPurple
    val daysRemaining = ((goal.targetDateMillis - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}"),
        borderColor = if (isAchieved) ext.income.copy(alpha = 0.5f) else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = goalIconFor(goal.iconName),
                    contentDescription = goal.title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (goal.isSample) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "SAMPLE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "Target: ${FinanceFormatters.formatDateShort(goal.targetDateMillis)} • ${if (daysRemaining == 0L) "Due" else "$daysRemaining days left"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit ${goal.title}", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${goal.title}", tint = ext.expense, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = FinanceFormatters.formatCurrency(goal.currentAmount, currency),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isAchieved) ext.income else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "of ${FinanceFormatters.formatCurrency(goal.targetAmount, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAchieved) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Achieved",
                            tint = ext.income,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (isAchieved) "Achieved!" else "$pct% done",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = if (isAchieved) ext.income else ElectricBlue,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAchieved) "Milestone reached!" else "${FinanceFormatters.formatCurrency(remaining, currency)} to go",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onAddMoney,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ext.income,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("add_money_goal_${goal.id}")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add money", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Money", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SavingsGoalFormDialog(
    currency: CurrencyOption,
    editingGoal: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, Double, Double, Long, String) -> Unit
) {
    var title by remember(editingGoal) { mutableStateOf(editingGoal?.title ?: "") }
    var targetText by remember(editingGoal) {
        mutableStateOf(editingGoal?.targetAmount?.toLong()?.toString() ?: "")
    }
    var currentText by remember(editingGoal) {
        mutableStateOf(editingGoal?.currentAmount?.toLong()?.toString() ?: "0")
    }
    var targetDateMillis by remember(editingGoal) {
        mutableLongStateOf(editingGoal?.targetDateMillis ?: (System.currentTimeMillis() + 90L * 86_400_000L))
    }
    var iconName by remember(editingGoal) {
        mutableStateOf(editingGoal?.iconName ?: FinanceCatalog.goalIcons.first())
    }
    var titleError by remember { mutableStateOf<String?>(null) }
    var targetError by remember { mutableStateOf<String?>(null) }
    var currentError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = targetDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { targetDateMillis = it }
                        showDatePicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = state) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingGoal == null) "Create Savings Goal" else "Edit Savings Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; titleError = null },
                    label = { Text("Goal Title *") },
                    placeholder = { Text("e.g., Emergency Fund") },
                    isError = titleError != null,
                    supportingText = titleError?.let { e -> { Text(e) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_title_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw ->
                        val f = raw.filter { it.isDigit() || it == '.' }
                        if (f.count { it == '.' } <= 1) {
                            targetText = f; targetError = null
                        }
                    },
                    label = { Text("Target Amount (${currency.symbol}) *") },
                    prefix = { Text("${currency.symbol} ") },
                    isError = targetError != null,
                    supportingText = targetError?.let { e -> { Text(e) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_target_input")
                )
                OutlinedTextField(
                    value = currentText,
                    onValueChange = { raw ->
                        val f = raw.filter { it.isDigit() || it == '.' }
                        if (f.count { it == '.' } <= 1) {
                            currentText = f; currentError = null
                        }
                    },
                    label = { Text("Current Saved (${currency.symbol})") },
                    prefix = { Text("${currency.symbol} ") },
                    isError = currentError != null,
                    supportingText = currentError?.let { e -> { Text(e) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = "Pick target date", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Target: ${FinanceFormatters.formatDateShort(targetDateMillis)}")
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FinanceCatalog.goalIcons.forEach { ic ->
                        FilterChip(
                            selected = iconName == ic,
                            onClick = { iconName = ic },
                            label = { Text(ic) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    val target = targetText.toDoubleOrNull()
                    val current = currentText.ifBlank { "0" }.toDoubleOrNull()
                    var ok = true
                    if (trimmed.isEmpty()) {
                        titleError = "Goal title cannot be empty."; ok = false
                    }
                    if (target == null || target <= 0.0) {
                        targetError = "Target amount must be > 0."; ok = false
                    }
                    if (current == null || current < 0.0) {
                        currentError = "Current saved cannot be negative."; ok = false
                    }
                    if (!ok) return@Button
                    onSave(editingGoal?.id, trimmed, target!!, current!!, targetDateMillis, iconName)
                },
                modifier = Modifier.testTag("save_goal_button")
            ) {
                Text(if (editingGoal == null) "Create" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMoneyToGoalDialog(
    goal: SavingsGoalEntity,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val presets = listOf(500, 1000, 2500, 5000)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Money to ${goal.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Current: ${FinanceFormatters.formatCurrency(goal.currentAmount, currency)} / ${FinanceFormatters.formatCurrency(goal.targetAmount, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            onClick = {
                                amountText = preset.toString()
                                error = null
                            }
                        ) {
                            Text(
                                text = "+${currency.symbol}$preset",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        val f = raw.filter { it.isDigit() || it == '.' }
                        if (f.count { it == '.' } <= 1) {
                            amountText = f; error = null
                        }
                    },
                    label = { Text("Contribution Amount (${currency.symbol})") },
                    prefix = { Text("${currency.symbol} ") },
                    isError = error != null,
                    supportingText = error?.let { e -> { Text(e) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_contribution_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = amountText.toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        error = "Enter an amount greater than zero."
                        return@Button
                    }
                    onConfirm(value)
                },
                modifier = Modifier.testTag("confirm_add_money_button")
            ) { Text("Add Funds") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
