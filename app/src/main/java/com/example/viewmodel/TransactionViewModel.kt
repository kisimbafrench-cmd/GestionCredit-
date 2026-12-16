package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TransactionRepository
import com.example.model.FinanceFormatters
import com.example.model.Transaction
import com.example.model.TransactionType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * Filtres de période disponibles pour la liste et les statistiques.
 */
enum class PeriodFilter(val label: String) {
    THIS_MONTH("Ce mois"),
    THREE_MONTHS("3 mois"),
    THIS_YEAR("Année"),
    ALL("Tout")
}

/**
 * État complet des filtres appliqués sur la liste des transactions.
 */
data class TransactionFilterState(
    val typeFilter: TransactionType? = null,
    val categoryFilter: String? = null,
    val periodFilter: PeriodFilter = PeriodFilter.ALL,
    val searchQuery: String = ""
)

/**
 * État réactif du tableau de bord (Accueil).
 */
data class DashboardUiState(
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val currentMonthLabel: String = FinanceFormatters.formatMonthYearFr(YearMonth.now())
)

/**
 * Tranche du graphique circulaire représentant une catégorie de dépense.
 */
data class CategorySlice(
    val category: String,
    val totalAmount: Double,
    val percentage: Float
)

/**
 * Barre mensuelle pour le graphique des dépenses sur 6 mois.
 */
data class MonthlyBarData(
    val yearMonth: YearMonth,
    val label: String,
    val totalExpense: Double
)

/**
 * État réactif de l'écran Statistiques.
 */
data class StatisticsUiState(
    val selectedPeriod: PeriodFilter = PeriodFilter.THIS_MONTH,
    val totalExpenses: Double = 0.0,
    val categorySlices: List<CategorySlice> = emptyList(),
    val monthlyBars: List<MonthlyBarData> = emptyList()
)

/**
 * ViewModel principal gérant l'état des transactions, filtres, statistiques et thème.
 */
class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _filterState = MutableStateFlow(TransactionFilterState())
    val filterState: StateFlow<TransactionFilterState> = _filterState.asStateFlow()

    private val _statsPeriod = MutableStateFlow(PeriodFilter.THIS_MONTH)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    /**
     * Flux brut de toutes les transactions triées par date décroissante.
     */
    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * État du Dashboard calculé automatiquement à chaque mise à jour de Room.
     */
    val dashboardState: StateFlow<DashboardUiState> = allTransactions
        .map { transactions ->
            val currentMonth = YearMonth.now()
            val totalIncome = transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val totalExpense = transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }

            val monthlyTransactions = transactions.filter { YearMonth.from(it.date) == currentMonth }
            val monthlyIncome = monthlyTransactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            val monthlyExpense = monthlyTransactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }

            DashboardUiState(
                totalBalance = totalIncome - totalExpense,
                monthlyIncome = monthlyIncome,
                monthlyExpense = monthlyExpense,
                recentTransactions = transactions.take(5),
                currentMonthLabel = FinanceFormatters.formatMonthYearFr(currentMonth)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState()
        )

    /**
     * Liste filtrée selon type, catégorie, période et recherche textuelle.
     */
    val filteredTransactions: StateFlow<List<Transaction>> =
        combine(allTransactions, _filterState) { transactions, filters ->
            val today = LocalDate.now()
            val query = filters.searchQuery.trim().lowercase()

            transactions.filter { tx ->
                val matchesType = filters.typeFilter == null || tx.type == filters.typeFilter
                val matchesCategory = filters.categoryFilter == null || tx.category == filters.categoryFilter
                val matchesPeriod = matchesPeriodFilter(tx.date, filters.periodFilter, today)
                val matchesQuery = query.isEmpty() ||
                    tx.description.lowercase().contains(query) ||
                    tx.category.lowercase().contains(query)

                matchesType && matchesCategory && matchesPeriod && matchesQuery
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Données agrégées pour les graphiques (PieChart par catégorie + BarChart sur 6 mois).
     */
    val statisticsState: StateFlow<StatisticsUiState> =
        combine(allTransactions, _statsPeriod) { transactions, period ->
            val today = LocalDate.now()
            val expenses = transactions.filter { it.type == TransactionType.EXPENSE }

            // Dépenses filtrées par la période sélectionnée pour le PieChart
            val periodExpenses = expenses.filter { matchesPeriodFilter(it.date, period, today) }
            val totalPeriodExpenses = periodExpenses.sumOf { it.amount }

            val slices = periodExpenses
                .groupBy { it.category }
                .map { (category, list) ->
                    val sum = list.sumOf { it.amount }
                    val pct = if (totalPeriodExpenses > 0.0) ((sum / totalPeriodExpenses) * 100f).toFloat() else 0f
                    CategorySlice(category = category, totalAmount = sum, percentage = pct)
                }
                .sortedByDescending { it.totalAmount }

            // Dépenses des 6 derniers mois pour le BarChart
            val currentMonth = YearMonth.now()
            val lastSixMonths = (5 downTo 0).map { offset -> currentMonth.minusMonths(offset.toLong()) }
            val monthlyBars = lastSixMonths.map { ym ->
                val monthTotal = expenses
                    .filter { YearMonth.from(it.date) == ym }
                    .sumOf { it.amount }
                MonthlyBarData(
                    yearMonth = ym,
                    label = FinanceFormatters.formatShortMonthFr(ym),
                    totalExpense = monthTotal
                )
            }

            StatisticsUiState(
                selectedPeriod = period,
                totalExpenses = totalPeriodExpenses,
                categorySlices = slices,
                monthlyBars = monthlyBars
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsUiState()
        )

    init {
        // Peuple la base avec 6 transactions d'exemple au premier lancement si vide
        viewModelScope.launch {
            repository.seedSampleDataIfEmpty()
        }
    }

    fun toggleTheme() {
        _isDarkTheme.update { !it }
    }

    fun setTypeFilter(type: TransactionType?) {
        _filterState.update { current ->
            // Réinitialise le filtre catégorie si elle ne correspond plus au type choisi
            current.copy(typeFilter = type, categoryFilter = null)
        }
    }

    fun setCategoryFilter(category: String?) {
        _filterState.update { it.copy(categoryFilter = category) }
    }

    fun setPeriodFilter(period: PeriodFilter) {
        _filterState.update { it.copy(periodFilter = period) }
    }

    fun setSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun resetFilters() {
        _filterState.value = TransactionFilterState()
    }

    fun setStatisticsPeriod(period: PeriodFilter) {
        _statsPeriod.value = period
    }

    suspend fun getTransactionById(id: Long): Transaction? = repository.getById(id)

    fun saveTransaction(
        id: Long,
        amount: Double,
        type: TransactionType,
        category: String,
        date: LocalDate,
        description: String
    ) {
        viewModelScope.launch {
            val cleanDescription = description.trim()
            val transaction = Transaction(
                id = id,
                amount = amount,
                type = type,
                category = category,
                date = date,
                description = cleanDescription
            )
            if (id == 0L) {
                repository.insert(transaction)
                _snackbarMessages.emit("Transaction enregistrée")
            } else {
                repository.update(transaction)
                _snackbarMessages.emit("Transaction modifiée")
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
            _snackbarMessages.emit("Transaction supprimée")
        }
    }

    private fun matchesPeriodFilter(date: LocalDate, period: PeriodFilter, today: LocalDate): Boolean {
        return when (period) {
            PeriodFilter.THIS_MONTH -> YearMonth.from(date) == YearMonth.from(today)
            PeriodFilter.THREE_MONTHS -> !date.isBefore(today.minusMonths(3).withDayOfMonth(1))
            PeriodFilter.THIS_YEAR -> date.year == today.year
            PeriodFilter.ALL -> true
        }
    }

    /**
     * Fabrique permettant d'injecter le repository dans TransactionViewModel.
     */
    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
                return TransactionViewModel(repository) as T
            }
            throw IllegalArgumentException("Classe ViewModel inconnue : ${modelClass.name}")
        }
    }
}
