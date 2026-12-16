package com.example.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.AddEditTransactionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.viewmodel.TransactionViewModel

/**
 * Définition des routes de navigation de l'application.
 */
object AppRoutes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_TRANSACTIONS = "transactions"
    const val ROUTE_ADD_EDIT_PATTERN = "add_edit?transactionId={transactionId}"
    const val ROUTE_STATISTICS = "statistics"

    fun addEditRoute(transactionId: Long = -1L): String =
        "add_edit?transactionId=$transactionId"
}

private data class BottomNavTab(
    val routePattern: String,
    val targetRoute: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        routePattern = AppRoutes.ROUTE_DASHBOARD,
        targetRoute = AppRoutes.ROUTE_DASHBOARD,
        label = "Accueil",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_dashboard"
    ),
    BottomNavTab(
        routePattern = AppRoutes.ROUTE_TRANSACTIONS,
        targetRoute = AppRoutes.ROUTE_TRANSACTIONS,
        label = "Transactions",
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
        testTag = "nav_tab_transactions"
    ),
    BottomNavTab(
        routePattern = AppRoutes.ROUTE_ADD_EDIT_PATTERN,
        targetRoute = AppRoutes.addEditRoute(-1L),
        label = "Ajouter",
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircle,
        testTag = "nav_tab_add"
    ),
    BottomNavTab(
        routePattern = AppRoutes.ROUTE_STATISTICS,
        targetRoute = AppRoutes.ROUTE_STATISTICS,
        label = "Statistiques",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_tab_statistics"
    )
)

/**
 * Conteneur de navigation principal avec BottomNavigationBar (4 onglets) et SnackbarHost.
 */
@Composable
fun MonBudgetApp(
    viewModel: TransactionViewModel,
    isDarkTheme: Boolean
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val statisticsState by viewModel.statisticsState.collectAsStateWithLifecycle()

    // Affiche les messages de confirmation dans un Snackbar Material 3
    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                bottomNavTabs.forEach { tab ->
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.route == tab.routePattern
                    } == true

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(tab.targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = tab.routePattern != AppRoutes.ROUTE_ADD_EDIT_PATTERN
                                }
                                launchSingleTop = true
                                restoreState = tab.routePattern != AppRoutes.ROUTE_ADD_EDIT_PATTERN
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label, maxLines = 1) },
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.ROUTE_DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(AppRoutes.ROUTE_DASHBOARD) {
                DashboardScreen(
                    uiState = dashboardState,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = viewModel::toggleTheme,
                    onAddClick = {
                        navController.navigate(AppRoutes.addEditRoute(-1L)) {
                            launchSingleTop = true
                        }
                    },
                    onSeeAllClick = {
                        navController.navigate(AppRoutes.ROUTE_TRANSACTIONS) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onTransactionClick = { transaction ->
                        navController.navigate(AppRoutes.addEditRoute(transaction.id)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.ROUTE_TRANSACTIONS) {
                TransactionsScreen(
                    transactions = filteredTransactions,
                    filterState = filterState,
                    onSearchChange = viewModel::setSearchQuery,
                    onTypeFilterChange = viewModel::setTypeFilter,
                    onCategoryFilterChange = viewModel::setCategoryFilter,
                    onPeriodFilterChange = viewModel::setPeriodFilter,
                    onResetFilters = viewModel::resetFilters,
                    onTransactionClick = { transaction ->
                        navController.navigate(AppRoutes.addEditRoute(transaction.id)) {
                            launchSingleTop = true
                        }
                    },
                    onDeleteConfirmed = viewModel::deleteTransaction
                )
            }

            composable(
                route = AppRoutes.ROUTE_ADD_EDIT_PATTERN,
                arguments = listOf(
                    navArgument("transactionId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val transactionId = backStackEntry.arguments?.getLong("transactionId") ?: -1L
                AddEditTransactionScreen(
                    transactionId = transactionId,
                    loadTransaction = viewModel::getTransactionById,
                    onSave = { id, amount, type, category, date, description ->
                        viewModel.saveTransaction(id, amount, type, category, date, description)
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoutes.ROUTE_DASHBOARD) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onCancel = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoutes.ROUTE_DASHBOARD) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(AppRoutes.ROUTE_STATISTICS) {
                StatisticsScreen(
                    uiState = statisticsState,
                    onPeriodChange = viewModel::setStatisticsPeriod
                )
            }
        }
    }
}
