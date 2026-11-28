package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.FinanceFormatters
import com.example.data.model.TransactionType
import com.example.ui.components.TransactionFormSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BudgetPlannerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SavingsGoalsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSmartSpendColors
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object SmartSpendRoutes {
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val ANALYTICS = "analytics"
    const val BUDGET = "budget"
    const val SAVINGS = "savings"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val shortLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val allDestinations = listOf(
    NavDestinationItem(SmartSpendRoutes.DASHBOARD, "Dashboard", "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestinationItem(SmartSpendRoutes.TRANSACTIONS, "Transactions", "Txns", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavDestinationItem(SmartSpendRoutes.ANALYTICS, "Analytics", "Charts", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavDestinationItem(SmartSpendRoutes.BUDGET, "Budget Planner", "Budget", Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
    NavDestinationItem(SmartSpendRoutes.SAVINGS, "Savings Goals", "Goals", Icons.Filled.Savings, Icons.Outlined.Savings),
    NavDestinationItem(SmartSpendRoutes.HISTORY, "History", "History", Icons.Filled.History, Icons.Outlined.History),
    NavDestinationItem(SmartSpendRoutes.SETTINGS, "Settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

private val bottomBarDestinations = allDestinations.take(5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartSpendApp(
    viewModel: SmartSpendViewModel,
    uiState: SmartSpendUiState
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val ext = LocalSmartSpendColors.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: SmartSpendRoutes.DASHBOARD
    val currentDestination = allDestinations.firstOrNull { it.route == currentRoute } ?: allDestinations.first()

    // Global Add/Edit Transaction Sheet state
    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    // Global Delete Transaction confirmation state
    var deletingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openAddTransaction(type: TransactionType) {
        editingTransaction = null
        sheetInitialType = type
        showTransactionSheet = true
    }

    fun openEditTransaction(tx: TransactionEntity) {
        editingTransaction = tx
        sheetInitialType = TransactionType.fromValue(tx.type)
        showTransactionSheet = true
    }

    if (showTransactionSheet) {
        TransactionFormSheet(
            currency = uiState.currency,
            initialType = sheetInitialType,
            editingTransaction = editingTransaction,
            checkDuplicate = { id, title, amt, t, date ->
                viewModel.hasPotentialDuplicate(id, title, amt, t, date)
            },
            onDismiss = {
                showTransactionSheet = false
                editingTransaction = null
            },
            onSave = { id, title, amt, t, cat, date, method, desc ->
                viewModel.saveTransaction(id, title, amt, t, cat, date, method, desc)
            }
        )
    }

    if (deletingTransaction != null) {
        val tx = deletingTransaction!!
        AlertDialog(
            onDismissRequest = { deletingTransaction = null },
            title = { Text("Delete Transaction?") },
            text = {
                Text("Remove \"${tx.title}\" (${FinanceFormatters.formatCurrency(tx.amount, uiState.currency)})? Dashboard totals and budgets will recalculate immediately.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(tx)
                        deletingTransaction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.expense),
                    modifier = Modifier.testTag("confirm_delete_tx_button")
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingTransaction = null }) { Text("Cancel") }
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(268.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SidebarContent(
                            uiState = uiState,
                            currentRoute = currentRoute,
                            onSelectRoute = { navigateTo(it) }
                        )
                    }
                }
            ) {
                SmartSpendScaffoldContent(
                    navController = navController,
                    viewModel = viewModel,
                    uiState = uiState,
                    currentDestination = currentDestination,
                    snackbarHostState = snackbarHostState,
                    showDrawerButton = false,
                    showBottomBar = false,
                    onOpenDrawer = {},
                    onNavigate = { navigateTo(it) },
                    onAddTransaction = { openAddTransaction(it) },
                    onEditTransaction = { openEditTransaction(it) },
                    onRequestDeleteTransaction = { deletingTransaction = it }
                )
            }
        } else {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(292.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SidebarContent(
                            uiState = uiState,
                            currentRoute = currentRoute,
                            onSelectRoute = { route ->
                                coroutineScope.launch { drawerState.close() }
                                navigateTo(route)
                            }
                        )
                    }
                }
            ) {
                SmartSpendScaffoldContent(
                    navController = navController,
                    viewModel = viewModel,
                    uiState = uiState,
                    currentDestination = currentDestination,
                    snackbarHostState = snackbarHostState,
                    showDrawerButton = true,
                    showBottomBar = true,
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    onNavigate = { navigateTo(it) },
                    onAddTransaction = { openAddTransaction(it) },
                    onEditTransaction = { openEditTransaction(it) },
                    onRequestDeleteTransaction = { deletingTransaction = it }
                )
            }
        }
    }
}

@Composable
private fun SidebarContent(
    uiState: SmartSpendUiState,
    currentRoute: String,
    onSelectRoute: (String) -> Unit
) {
    val ext = LocalSmartSpendColors.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_smartspend_logo_1795883427023),
                contentDescription = "SmartSpend Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "SmartSpend",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Personal Finance Suite",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Balance Snapshot inside Sidebar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "NET BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FinanceFormatters.formatCurrency(uiState.overview.totalBalance, uiState.currency),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (uiState.overview.totalBalance >= 0) ext.income else ext.expense
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(10.dp))

        // All 7 Sidebar Navigation Links
        allDestinations.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationDrawerItem(
                label = {
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                selected = selected,
                onClick = { onSelectRoute(dest.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("drawer_nav_${dest.route}")
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${uiState.preferences.userName} • ${uiState.currency.code}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartSpendScaffoldContent(
    navController: NavHostController,
    viewModel: SmartSpendViewModel,
    uiState: SmartSpendUiState,
    currentDestination: NavDestinationItem,
    snackbarHostState: SnackbarHostState,
    showDrawerButton: Boolean,
    showBottomBar: Boolean,
    onOpenDrawer: () -> Unit,
    onNavigate: (String) -> Unit,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onRequestDeleteTransaction: (TransactionEntity) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = currentDestination.label,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (showDrawerButton) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = stringResource(R.string.cd_open_drawer)
                            )
                        }
                    }
                },
                actions = {
                    if (currentDestination.route != SmartSpendRoutes.HISTORY) {
                        IconButton(
                            onClick = { onNavigate(SmartSpendRoutes.HISTORY) },
                            modifier = Modifier.testTag("topbar_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Transaction History"
                            )
                        }
                    }
                    if (currentDestination.route != SmartSpendRoutes.SETTINGS) {
                        IconButton(
                            onClick = { onNavigate(SmartSpendRoutes.SETTINGS) },
                            modifier = Modifier.testTag("topbar_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    bottomBarDestinations.forEach { dest ->
                        val selected = currentDestination.route == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onNavigate(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = {
                                Text(
                                    text = dest.shortLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("bottom_nav_${dest.route}")
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentDestination.route == SmartSpendRoutes.DASHBOARD ||
                currentDestination.route == SmartSpendRoutes.TRANSACTIONS
            ) {
                FloatingActionButton(
                    onClick = { onAddTransaction(TransactionType.EXPENSE) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("fab_add_transaction")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.cd_add_transaction)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = SmartSpendRoutes.DASHBOARD
            ) {
                composable(SmartSpendRoutes.DASHBOARD) {
                    DashboardScreen(
                        uiState = uiState,
                        onAddTransaction = onAddTransaction,
                        onEditTransaction = onEditTransaction,
                        onDeleteTransaction = onRequestDeleteTransaction,
                        onNavigateToTransactions = { onNavigate(SmartSpendRoutes.TRANSACTIONS) },
                        onNavigateToAnalytics = { onNavigate(SmartSpendRoutes.ANALYTICS) },
                        onNavigateToBudget = { onNavigate(SmartSpendRoutes.BUDGET) },
                        onClearSampleData = { viewModel.clearSampleDataOnly() }
                    )
                }
                composable(SmartSpendRoutes.TRANSACTIONS) {
                    TransactionsScreen(
                        uiState = uiState,
                        onAddTransaction = onAddTransaction,
                        onEditTransaction = onEditTransaction,
                        onDeleteTransaction = onRequestDeleteTransaction
                    )
                }
                composable(SmartSpendRoutes.ANALYTICS) {
                    AnalyticsScreen(
                        uiState = uiState,
                        onAddTransactionClick = { onAddTransaction(TransactionType.EXPENSE) }
                    )
                }
                composable(SmartSpendRoutes.BUDGET) {
                    BudgetPlannerScreen(
                        uiState = uiState,
                        onSaveBudget = { cat, limit -> viewModel.saveBudget(cat, limit) },
                        onDeleteBudget = { cat -> viewModel.deleteBudget(cat) }
                    )
                }
                composable(SmartSpendRoutes.SAVINGS) {
                    SavingsGoalsScreen(
                        uiState = uiState,
                        onSaveGoal = { id, title, target, current, date, icon ->
                            viewModel.saveSavingsGoal(id, title, target, current, date, icon)
                        },
                        onAddMoney = { goal, amt -> viewModel.addMoneyToGoal(goal, amt) },
                        onDeleteGoal = { goal -> viewModel.deleteSavingsGoal(goal) }
                    )
                }
                composable(SmartSpendRoutes.HISTORY) {
                    HistoryScreen(
                        uiState = uiState,
                        onEditTransaction = onEditTransaction,
                        onDeleteTransaction = onRequestDeleteTransaction,
                        onBuildCsv = { list -> viewModel.buildCsvForTransactions(list) },
                        onNotify = { msg -> viewModel.emitMessage(msg) }
                    )
                }
                composable(SmartSpendRoutes.SETTINGS) {
                    SettingsScreen(
                        uiState = uiState,
                        onUpdateProfile = { n, e, l -> viewModel.updateProfile(n, e, l) },
                        onUpdateCurrency = { c -> viewModel.updateCurrency(c) },
                        onUpdateTheme = { t -> viewModel.updateThemeMode(t) },
                        onClearSampleData = { viewModel.clearSampleDataOnly() },
                        onRestoreSampleData = { viewModel.restoreSampleData() },
                        onClearAllData = { viewModel.clearAllData() }
                    )
                }
            }
        }
    }
}
