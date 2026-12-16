package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FinanceFormatters
import com.example.model.Transaction
import com.example.model.TransactionType
import com.example.ui.theme.ChartCategoryColors
import com.example.ui.theme.LocalFinanceColors
import com.example.viewmodel.CategorySlice
import com.example.viewmodel.MonthlyBarData
import kotlin.math.roundToInt

/**
 * Associe chaque catégorie à une icône Material cohérente.
 */
fun categoryIcon(category: String, type: TransactionType): ImageVector {
    return when (category) {
        "Alimentation" -> Icons.Rounded.Restaurant
        "Transport" -> Icons.Rounded.DirectionsCar
        "Logement" -> Icons.Rounded.Home
        "Loisirs" -> Icons.Rounded.SportsEsports
        "Santé" -> Icons.Rounded.LocalHospital
        "Éducation" -> Icons.Rounded.School
        "Salaire" -> Icons.Rounded.Work
        "Freelance" -> Icons.Rounded.LaptopMac
        "Cadeau" -> Icons.Rounded.CardGiftcard
        else -> if (type == TransactionType.INCOME) {
            Icons.Rounded.AccountBalanceWallet
        } else {
            Icons.Rounded.Category
        }
    }
}

/**
 * Associe une couleur stable et contrastée à chaque catégorie de dépense.
 */
fun categoryColor(category: String): Color {
    return when (category) {
        "Alimentation" -> ChartCategoryColors[0]
        "Transport" -> ChartCategoryColors[1]
        "Logement" -> ChartCategoryColors[2]
        "Loisirs" -> ChartCategoryColors[3]
        "Santé" -> ChartCategoryColors[4]
        "Éducation" -> ChartCategoryColors[5]
        else -> ChartCategoryColors[6]
    }
}

/**
 * Carte réutilisable affichant une transaction avec icône, libellé, date et montant en FCFA.
 */
@Composable
fun TransactionCard(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financeColors = LocalFinanceColors.current
    val isIncome = transaction.type == TransactionType.INCOME
    val amountColor = if (isIncome) financeColors.income else financeColors.expense
    val badgeColor = if (isIncome) financeColors.income else categoryColor(transaction.category)
    val titleText = transaction.description.ifBlank { transaction.category }
    val formattedAmount = FinanceFormatters.formatFcfa(
        amount = transaction.amount,
        showSign = true,
        type = transaction.type
    )
    val formattedDate = FinanceFormatters.formatDateShortFr(transaction.date)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_card_${transaction.id}")
            .semantics {
                contentDescription = "${transaction.type.label} $titleText, catégorie ${transaction.category}, le $formattedDate, montant $formattedAmount"
            }
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pastille d'icône catégorielle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(transaction.category, transaction.type),
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${transaction.category} • $formattedDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
                textAlign = TextAlign.End
            )
        }
    }
}

/**
 * Carte statistique compacte affichant un indicateur clé (Revenus / Dépenses du mois).
 */
@Composable
fun StatCard(
    title: String,
    amount: Double,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val formatted = FinanceFormatters.formatFcfa(amount)

    Surface(
        modifier = modifier.semantics {
            contentDescription = "$title : $formatted"
        },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Graphique circulaire (Donut) entièrement dessiné en Canvas Compose.
 */
@Composable
fun ExpensePieChart(
    slices: List<CategorySlice>,
    totalExpenses: Double,
    modifier: Modifier = Modifier
) {
    if (slices.isEmpty() || totalExpenses <= 0.0) {
        EmptyChartState(
            message = "Aucune dépense sur cette période pour tracer la répartition.",
            modifier = modifier
        )
        return
    }

    var selectedIndex by remember(slices) { mutableIntStateOf(-1) }
    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "pieSweepAnimation"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(210.dp)
                .semantics {
                    contentDescription = "Graphique circulaire des dépenses totales de ${FinanceFormatters.formatFcfa(totalExpenses)}"
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 34.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(
                    x = (size.width - diameter) / 2f,
                    y = (size.height - diameter) / 2f
                )
                val arcSize = Size(diameter, diameter)

                // Piste de fond discrète
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                val gapAngle = if (slices.size > 1) 2.5f else 0f

                slices.forEachIndexed { index, slice ->
                    val rawSweep = (slice.percentage / 100f) * 360f * animationProgress
                    val sweep = (rawSweep - gapAngle).coerceAtLeast(1f)
                    val isSelected = selectedIndex == index
                    val sliceStroke = if (isSelected) strokeWidth + 6.dp.toPx() else strokeWidth

                    drawArc(
                        color = categoryColor(slice.category),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = sliceStroke, cap = StrokeCap.Butt)
                    )
                    startAngle += rawSweep
                }
            }

            // Résumé central du Donut
            val focusedSlice = slices.getOrNull(selectedIndex)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 28.dp)
            ) {
                Text(
                    text = focusedSlice?.category ?: "Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FinanceFormatters.formatFcfa(focusedSlice?.totalAmount ?: totalExpenses),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Légende interactive des catégories
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.forEachIndexed { index, slice ->
                val isSelected = selectedIndex == index
                val sliceColor = categoryColor(slice.category)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable {
                            selectedIndex = if (isSelected) -1 else index
                        },
                    shape = MaterialTheme.shapes.small,
                    color = if (isSelected) {
                        sliceColor.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(sliceColor)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = slice.category,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${slice.percentage.roundToInt()} %",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = FinanceFormatters.formatFcfa(slice.totalAmount),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * Graphique en barres des dépenses sur les 6 derniers mois en Canvas Compose pur.
 */
@Composable
fun MonthlyBarChart(
    bars: List<MonthlyBarData>,
    modifier: Modifier = Modifier
) {
    val maxExpense = bars.maxOfOrNull { it.totalExpense } ?: 0.0
    if (bars.isEmpty() || maxExpense <= 0.0) {
        EmptyChartState(
            message = "Enregistrez des dépenses pour visualiser l'évolution sur 6 mois.",
            modifier = modifier
        )
        return
    }

    val financeColors = LocalFinanceColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    var selectedBarIndex by remember(bars) { mutableIntStateOf(bars.lastIndex) }

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "barGrowAnimation"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Infobulle dynamique du mois sélectionné
        val selectedBar = bars.getOrNull(selectedBarIndex)
        if (selectedBar != null) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = financeColors.expenseContainer.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = FinanceFormatters.formatMonthYearFr(selectedBar.yearMonth),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FinanceFormatters.formatFcfa(selectedBar.totalExpense),
                        style = MaterialTheme.typography.labelLarge,
                        color = financeColors.expense
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Zone de dessin Canvas des barres
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .semantics {
                    contentDescription = "Histogramme des dépenses sur les 6 derniers mois"
                }
                .pointerInput(bars) {
                    detectTapGestures { tapOffset ->
                        val slotWidth = size.width.toFloat() / bars.size.coerceAtLeast(1)
                        val tappedIndex = (tapOffset.x / slotWidth)
                            .toInt()
                            .coerceIn(0, bars.lastIndex)
                        selectedBarIndex = tappedIndex
                    }
                }
        ) {
            val gridSteps = 3
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            for (step in 0..gridSteps) {
                val y = size.height - (step.toFloat() / gridSteps) * (size.height - 12.dp.toPx())
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (step == 0) null else dashEffect
                )
            }

            val slotWidth = size.width / bars.size
            val barWidth = (slotWidth * 0.48f).coerceAtMost(38.dp.toPx())
            val maxDrawableHeight = size.height - 14.dp.toPx()

            bars.forEachIndexed { index, bar ->
                val ratio = (bar.totalExpense / maxExpense).toFloat().coerceIn(0f, 1f)
                val barHeight = (ratio * maxDrawableHeight * animProgress).coerceAtLeast(
                    if (bar.totalExpense > 0.0) 6.dp.toPx() else 0f
                )
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight
                val isSelected = index == selectedBarIndex
                val topColor = if (isSelected) financeColors.accent else financeColors.expense
                val bottomColor = topColor.copy(alpha = if (isSelected) 0.55f else 0.35f)

                if (barHeight > 0f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(topColor, bottomColor),
                            startY = top,
                            endY = size.height
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Étiquettes des mois alignées sous chaque barre
        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEachIndexed { index, bar ->
                val isSelected = index == selectedBarIndex
                Text(
                    text = bar.label,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedBarIndex = index }
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

/**
 * État vide élégant affiché lorsqu'aucune donnée n'est disponible pour un graphique.
 */
@Composable
private fun EmptyChartState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.PieChart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
