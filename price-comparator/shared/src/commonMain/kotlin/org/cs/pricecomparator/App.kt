package org.cs.pricecomparator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val BRAND_WEIGHT = 1.3f
private const val NUMBER_WEIGHT = 1f
private val DELETE_SIZE = 36.dp

@Composable
fun App() {
    val state = remember { ComparatorState() }
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.comparisons, key = { it.id }) { ComparisonCard(it, state) }
                    item {
                        Button(onClick = state::addComparison, modifier = Modifier.fillMaxWidth()) {
                            Text("Додати таблицю")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonCard(comparison: Comparison, state: ComparatorState) {
    val measure = comparison.measure
    val best = comparison.bestOfferIds
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = comparison.name,
                onValueChange = { state.update(comparison.copy(name = it)) },
                label = { Text("Товар") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Measure.entries.forEach {
                    FilterChip(
                        selected = it == measure,
                        onClick = { state.update(comparison.copy(measure = it)) },
                        label = { Text(it.amountTitle) },
                    )
                }
                Text(
                    "за 1 ${measure.bigUnit}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            TableRow {
                HeaderCell("Бренд", BRAND_WEIGHT)
                HeaderCell("${measure.amountTitle}, ${measure.smallUnit}", NUMBER_WEIGHT)
                HeaderCell("Ціна, грн", NUMBER_WEIGHT)
                HeaderCell("За ${measure.bigUnit}, грн", NUMBER_WEIGHT, TextAlign.End)
                Box(Modifier.size(DELETE_SIZE, 1.dp))
            }
            comparison.offers.forEach { offer ->
                OfferRow(
                    offer = offer,
                    isBest = offer.id in best,
                    onChange = { state.updateOffer(comparison, it) },
                    onRemove = { state.removeOffer(comparison, offer.id) },
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { state.addOffer(comparison) }) { Text("Додати рядок") }
                TextButton(onClick = { state.removeComparison(comparison.id) }) { Text("Видалити таблицю") }
            }
        }
    }
}

@Composable
private fun OfferRow(offer: Offer, isBest: Boolean, onChange: (Offer) -> Unit, onRemove: () -> Unit) {
    val highlight = if (isBest) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    TableRow(Modifier.background(highlight, RoundedCornerShape(6.dp))) {
        InputCell(offer.brand, "Бренд", BRAND_WEIGHT) { onChange(offer.copy(brand = it)) }
        InputCell(offer.amount, "Кількість", NUMBER_WEIGHT, isNumber = true) { onChange(offer.copy(amount = it)) }
        InputCell(offer.price, "Ціна", NUMBER_WEIGHT, isNumber = true) { onChange(offer.copy(price = it)) }
        Text(
            text = offer.unitPrice?.let(::formatPrice) ?: "—",
            modifier = Modifier.weight(NUMBER_WEIGHT),
            textAlign = TextAlign.End,
            fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(DELETE_SIZE).semantics { contentDescription = "Видалити рядок" },
        ) {
            Text("×", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun TableRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun RowScope.HeaderCell(text: String, weight: Float, align: TextAlign = TextAlign.Start) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        textAlign = align,
        style = MaterialTheme.typography.labelMedium,
    )
}

/** Compact input: four Material text fields do not fit into a phone-wide row. */
@Composable
private fun RowScope.InputCell(
    value: String,
    description: String,
    weight: Float,
    isNumber: Boolean = false,
    onChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isWrong = isNumber && value.isNotBlank() && parseNumber(value) == null
    val shape = RoundedCornerShape(6.dp)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isNumber) KeyboardType.Decimal else KeyboardType.Text,
        ),
        modifier = Modifier
            .weight(weight)
            .semantics { contentDescription = description }
            .background(colors.surface, shape)
            .border(1.dp, if (isWrong) colors.error else colors.outlineVariant, shape)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    )
}
