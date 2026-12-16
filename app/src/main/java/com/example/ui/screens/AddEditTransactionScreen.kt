package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FinanceFormatters
import com.example.model.Transaction
import com.example.model.TransactionCategories
import com.example.model.TransactionType
import com.example.ui.theme.LocalFinanceColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Écran formulaire permettant d'ajouter ou de modifier une transaction.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    transactionId: Long,
    loadTransaction: suspend (Long) -> Transaction?,
    onSave: (
        id: Long,
        amount: Double,
        type: TransactionType,
        category: String,
        date: LocalDate,
        description: String
    ) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = transactionId > 0L
    val financeColors = LocalFinanceColors.current

    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var description by remember { mutableStateOf("") }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    // Pré-remplit les champs si on ouvre une transaction existante pour modification
    LaunchedEffect(transactionId) {
        if (isEditing) {
            loadTransaction(transactionId)?.let { tx ->
                amountText = if (tx.amount % 1.0 == 0.0) {
                    tx.amount.toLong().toString()
                } else {
                    tx.amount.toString()
                }
                selectedType = tx.type
                selectedCategory = tx.category
                selectedDate = tx.date
                description = tx.description
            }
        } else {
            amountText = ""
            selectedType = TransactionType.EXPENSE
            selectedCategory = ""
            selectedDate = LocalDate.now()
            description = ""
        }
        amountError = null
        categoryError = null
    }

    val availableCategories = TransactionCategories.forType(selectedType)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEditing) "Modifier la transaction" else "Nouvelle transaction",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Sélecteur Dépense / Revenu via FilterChips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Type d'opération",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = selectedType == TransactionType.EXPENSE,
                        onClick = {
                            selectedType = TransactionType.EXPENSE
                            if (selectedCategory !in TransactionCategories.expenseCategories) {
                                selectedCategory = ""
                            }
                        },
                        label = { Text("Dépense") },
                        leadingIcon = if (selectedType == TransactionType.EXPENSE) {
                            { Icon(Icons.Rounded.Check, contentDescription = null) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = financeColors.expenseContainer,
                            selectedLabelColor = financeColors.expense,
                            selectedLeadingIconColor = financeColors.expense
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("chip_type_expense")
                    )

                    FilterChip(
                        selected = selectedType == TransactionType.INCOME,
                        onClick = {
                            selectedType = TransactionType.INCOME
                            if (selectedCategory !in TransactionCategories.incomeCategories) {
                                selectedCategory = ""
                            }
                        },
                        label = { Text("Revenu") },
                        leadingIcon = if (selectedType == TransactionType.INCOME) {
                            { Icon(Icons.Rounded.Check, contentDescription = null) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = financeColors.incomeContainer,
                            selectedLabelColor = financeColors.income,
                            selectedLeadingIconColor = financeColors.income
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("chip_type_income")
                    )
                }
            }

            // Champ montant numérique en FCFA
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    // Autorise chiffres, point ou virgule décimale
                    val cleaned = input.filter { it.isDigit() || it == '.' || it == ',' }
                    amountText = cleaned
                    amountError = null
                },
                label = { Text("Montant (FCFA)") },
                placeholder = { Text("Ex : 15000") },
                suffix = { Text("FCFA") },
                isError = amountError != null,
                supportingText = {
                    AnimatedVisibility(visible = amountError != null) {
                        Text(text = amountError.orEmpty())
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input")
            )

            // Liste déroulante des catégories (obligatoire)
            ExposedDropdownMenuBox(
                expanded = categoryDropdownExpanded,
                onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Catégorie *") },
                    placeholder = { Text("Sélectionner une catégorie") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded)
                    },
                    isError = categoryError != null,
                    supportingText = {
                        AnimatedVisibility(visible = categoryError != null) {
                            Text(text = categoryError.orEmpty())
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("category_dropdown")
                )

                ExposedDropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false }
                ) {
                    availableCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                selectedCategory = category
                                categoryError = null
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Champ Date déclenchant le DatePicker Material 3
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = FinanceFormatters.formatDateFullFr(selectedDate),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Date") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Choisir une date"
                        )
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("date_input")
                )
                // Couche transparente cliquable pour ouvrir le sélecteur de date
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            // Champ Description facultatif
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Ex : Courses du marché, Loyer...") },
                minLines = 2,
                maxLines = 4,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("description_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Boutons d'action Enregistrer / Annuler
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("cancel_transaction_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Annuler")
                }

                Button(
                    onClick = {
                        val parsedAmount = amountText.replace(',', '.').toDoubleOrNull()
                        var hasError = false
                        if (parsedAmount == null || parsedAmount <= 0.0) {
                            amountError = "Veuillez saisir un montant supérieur à 0 FCFA."
                            hasError = true
                        }
                        if (selectedCategory.isBlank()) {
                            categoryError = "La catégorie est obligatoire."
                            hasError = true
                        }
                        if (!hasError && parsedAmount != null) {
                            onSave(
                                if (isEditing) transactionId else 0L,
                                parsedAmount,
                                selectedType,
                                selectedCategory,
                                selectedDate,
                                description
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("save_transaction_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Enregistrer")
                }
            }
        }
    }

    // Sélecteur de date Material 3
    if (showDatePicker) {
        val initialMillis = remember(selectedDate) {
            selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
