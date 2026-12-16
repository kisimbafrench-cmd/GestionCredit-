package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.FinanceFormatters
import com.example.model.Transaction
import com.example.model.TransactionCategories
import com.example.model.TransactionType
import com.example.ui.components.TransactionCard
import com.example.ui.theme.LocalFinanceColors
import com.example.viewmodel.PeriodFilter
import com.example.viewmodel.TransactionFilterState

/**
 * Écran listant toutes les transactions avec recherche, filtres multicritères,
 * modification au clic et suppression par balayage avec confirmation.
 */
@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    filterState: TransactionFilterState,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onPeriodFilterChange: (PeriodFilter) -> Unit,
    onResetFilters: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onDeleteConfirmed: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCategoryFilters by remember { mutableStateOf(false) }
    var transactionPendingDelete by remember { mutableStateOf<Transaction?>(null) }

    val availableCategories = remember(filterState.typeFilter) {
        when (filterState.typeFilter) {
            TransactionType.EXPENSE -> TransactionCategories.expenseCategories
            TransactionType.INCOME -> TransactionCategories.incomeCategories
            null -> TransactionCategories.allCategories
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .animateContentSize()
        ) {
            // En-tête et barre de recherche
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transactions (${transactions.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    IconButton(
                        onClick = { showCategoryFilters = !showCategoryFilters },
                        modifier = Modifier.testTag("toggle_category_filters_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = "Afficher ou masquer les filtres par catégorie",
                            tint = if (showCategoryFilters || filterState.categoryFilter != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = filterState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_transactions_input"),
                    placeholder = { Text("Rechercher par description...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (filterState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Effacer la recherche"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Filtres par type (Tous, Dépenses, Revenus)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = filterState.typeFilter == null,
                            onClick = { onTypeFilterChange(null) },
                            label = { Text("Tous") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.typeFilter == TransactionType.EXPENSE,
                            onClick = { onTypeFilterChange(TransactionType.EXPENSE) },
                            label = { Text("Dépenses") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.typeFilter == TransactionType.INCOME,
                            onClick = { onTypeFilterChange(TransactionType.INCOME) },
                            label = { Text("Revenus") }
                        )
                    }

                    // Séparateur visuel puis filtres de période
                    items(PeriodFilter.entries) { period ->
                        FilterChip(
                            selected = filterState.periodFilter == period,
                            onClick = { onPeriodFilterChange(period) },
                            label = { Text(period.label) }
                        )
                    }
                }

                // Rangée dépliable de filtres par catégorie
                AnimatedVisibility(visible = showCategoryFilters || filterState.categoryFilter != null) {
                    LazyRow(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = filterState.categoryFilter == null,
                                onClick = { onCategoryFilterChange(null) },
                                label = { Text("Toutes catégories") }
                            )
                        }
                        items(availableCategories) { category ->
                            FilterChip(
                                selected = filterState.categoryFilter == category,
                                onClick = {
                                    val next = if (filterState.categoryFilter == category) null else category
                                    onCategoryFilterChange(next)
                                },
                                label = { Text(category) }
                            )
                        }
                    }
                }
            }

            // Liste des transactions ou état vide
            if (transactions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Aucun résultat trouvé",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Essayez d'élargir la période ou de réinitialiser les filtres.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (filterState != TransactionFilterState()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(onClick = onResetFilters) {
                            Text("Réinitialiser les filtres")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = transactions,
                        key = { it.id }
                    ) { transaction ->
                        SwipeableTransactionItem(
                            transaction = transaction,
                            onClick = { onTransactionClick(transaction) },
                            onRequestDelete = { transactionPendingDelete = transaction },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    // Boîte de dialogue de confirmation avant suppression
    transactionPendingDelete?.let { tx ->
        val label = tx.description.ifBlank { tx.category }
        AlertDialog(
            onDismissRequest = { transactionPendingDelete = null },
            title = { Text("Supprimer la transaction ?") },
            text = {
                Text(
                    "Voulez-vous vraiment supprimer « $label » (${FinanceFormatters.formatFcfa(tx.amount)}) ?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteConfirmed(tx)
                        transactionPendingDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionPendingDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

/**
 * Élément glissable vers la gauche pour demander la suppression d'une transaction.
 */
@Composable
private fun SwipeableTransactionItem(
    transaction: Transaction,
    onClick: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onRequestDelete()
            }
            // Retourne false pour conserver la carte jusqu'à la confirmation utilisateur
            false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val isTriggered = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val bgColor by animateColorAsState(
                targetValue = if (isTriggered) {
                    financeColors.expense
                } else {
                    financeColors.expenseContainer
                },
                label = "swipeBgColor"
            )
            val iconTint by animateColorAsState(
                targetValue = if (isTriggered) {
                    MaterialTheme.colorScheme.onError
                } else {
                    financeColors.expense
                },
                label = "swipeIconTint"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Supprimer cette transaction",
                    tint = iconTint
                )
            }
        }
    ) {
        TransactionCard(
            transaction = transaction,
            onClick = onClick
        )
    }
}
