package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Type d'opération financière : dépense ou revenu.
 */
enum class TransactionType(val label: String) {
    EXPENSE("Dépense"),
    INCOME("Revenu")
}

/**
 * Catégories prédéfinies selon le type de transaction.
 */
object TransactionCategories {
    val expenseCategories: List<String> = listOf(
        "Alimentation",
        "Transport",
        "Logement",
        "Loisirs",
        "Santé",
        "Éducation",
        "Autres"
    )

    val incomeCategories: List<String> = listOf(
        "Salaire",
        "Freelance",
        "Cadeau",
        "Autres"
    )

    val allCategories: List<String> = (expenseCategories + incomeCategories).distinct()

    fun forType(type: TransactionType): List<String> =
        if (type == TransactionType.EXPENSE) expenseCategories else incomeCategories
}

/**
 * Entité Room représentant une transaction financière personnelle.
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: LocalDate,
    val description: String
)

/**
 * Utilitaires de formatage monétaire (FCFA) et de dates en français.
 */
object FinanceFormatters {
    private val frenchLocale = Locale.forLanguageTag("fr-FR")

    private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", frenchLocale)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", frenchLocale)
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", frenchLocale)
    private val shortMonthFormatter = DateTimeFormatter.ofPattern("MMM", frenchLocale)

    /**
     * Formate un montant en FCFA avec séparateur de milliers français (ex: "125 000 FCFA").
     */
    fun formatFcfa(amount: Double, showSign: Boolean = false, type: TransactionType? = null): String {
        val formatter = NumberFormat.getNumberInstance(frenchLocale).apply {
            minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
            maximumFractionDigits = 2
        }
        val formattedNumber = formatter.format(kotlin.math.abs(amount))
            .replace('\u202F', ' ')
            .replace('\u00A0', ' ')

        val prefix = when {
            showSign && type == TransactionType.INCOME -> "+"
            showSign && type == TransactionType.EXPENSE -> "-"
            amount < 0 -> "-"
            else -> ""
        }
        return "$prefix$formattedNumber FCFA"
    }

    /**
     * Formate une date complète en français (ex: "16 décembre 2026").
     */
    fun formatDateFullFr(date: LocalDate): String = date.format(fullDateFormatter)

    /**
     * Formate une date courte en français (ex: "16 déc. 2026").
     */
    fun formatDateShortFr(date: LocalDate): String = date.format(shortDateFormatter)

    /**
     * Formate le mois et l'année avec majuscule initiale (ex: "Décembre 2026").
     */
    fun formatMonthYearFr(yearMonth: YearMonth): String {
        val raw = yearMonth.format(monthYearFormatter)
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(frenchLocale) else it.toString() }
    }

    /**
     * Formate l'abréviation du mois pour les graphiques (ex: "déc.").
     */
    fun formatShortMonthFr(yearMonth: YearMonth): String = yearMonth.format(shortMonthFormatter)
}
