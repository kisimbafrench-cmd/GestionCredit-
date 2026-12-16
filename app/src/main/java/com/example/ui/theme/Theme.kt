package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Couleurs sémantiques financières accessibles dans toute l'application
 * sans coder de valeurs hexadécimales en dur dans les Composables.
 */
@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val accent: Color,
    val accentContainer: Color,
    val cardElevated: Color
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceColors(
        income = EmeraldPrimaryDark,
        incomeContainer = EmeraldContainerDark,
        expense = CoralExpenseDark,
        expenseContainer = CoralContainerDark,
        accent = GoldAccentDark,
        accentContainer = GoldContainerDark,
        cardElevated = ObsidianSurfaceVariant
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldPrimaryDark,
    secondary = GoldAccentDark,
    onSecondary = Color(0xFF281D00),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldAccentDark,
    tertiary = Color(0xFF38BDF8),
    background = ObsidianBackground,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    error = CoralExpenseDark,
    onError = Color(0xFF3F0B0E),
    errorContainer = CoralContainerDark,
    onErrorContainer = CoralExpenseDark
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = Color(0xFF043824),
    secondary = GoldAccentLight,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF3A2500),
    tertiary = Color(0xFF0284C7),
    background = AlabasterBackground,
    onBackground = TextPrimaryLight,
    surface = AlabasterSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerHigh = AlabasterSurfaceHigh,
    outline = AlabasterOutline,
    error = CoralExpenseLight,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF5F1112)
)

private val MonBudgetShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MonBudgetTheme(
    darkTheme: Boolean = true, // Thème sombre activé par défaut
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financeColors = if (darkTheme) {
        FinanceColors(
            income = EmeraldPrimaryDark,
            incomeContainer = EmeraldContainerDark,
            expense = CoralExpenseDark,
            expenseContainer = CoralContainerDark,
            accent = GoldAccentDark,
            accentContainer = GoldContainerDark,
            cardElevated = ObsidianSurfaceHigh
        )
    } else {
        FinanceColors(
            income = EmeraldPrimaryLight,
            incomeContainer = EmeraldContainerLight,
            expense = CoralExpenseLight,
            expenseContainer = CoralContainerLight,
            accent = GoldAccentLight,
            accentContainer = GoldContainerLight,
            cardElevated = AlabasterSurfaceVariant
        )
    }

    CompositionLocalProvider(LocalFinanceColors provides financeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MonBudgetTypography,
            shapes = MonBudgetShapes,
            content = content
        )
    }
}
