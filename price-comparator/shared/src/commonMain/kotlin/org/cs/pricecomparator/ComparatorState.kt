package org.cs.pricecomparator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** All tables on the screen. Kept in memory only. */
class ComparatorState {
    private var lastId = 0

    var comparisons by mutableStateOf(
        listOf(
            example("Молоко", Measure.VOLUME),
            example("Гречка", Measure.WEIGHT),
        )
    )
        private set

    fun addComparison() {
        comparisons += Comparison(nextId(), offers = List(2) { Offer(nextId()) })
    }

    fun removeComparison(id: Int) {
        comparisons = comparisons.filterNot { it.id == id }
    }

    /** Replaces the comparison that has the same id. */
    fun update(comparison: Comparison) {
        comparisons = comparisons.map { if (it.id == comparison.id) comparison else it }
    }

    fun addOffer(comparison: Comparison) =
        update(comparison.copy(offers = comparison.offers + Offer(nextId())))

    fun removeOffer(comparison: Comparison, offerId: Int) =
        update(comparison.copy(offers = comparison.offers.filterNot { it.id == offerId }))

    fun updateOffer(comparison: Comparison, offer: Offer) =
        update(comparison.copy(offers = comparison.offers.map { if (it.id == offer.id) offer else it }))

    private fun nextId() = ++lastId

    private fun example(name: String, measure: Measure) = Comparison(
        id = nextId(),
        name = name,
        measure = measure,
        offers = listOf(
            Offer(nextId(), "Бренд1", "1000", "25"),
            Offer(nextId(), "Бренд2", "900", "24"),
            Offer(nextId(), "Бренд3", "800", "23"),
        ),
    )
}
