package org.cs.pricecomparator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ComparisonTest {
    private fun unitPrice(amount: String, price: String) =
        Offer(1, amount = amount, price = price).unitPrice?.let(::formatPrice)

    @Test
    fun calculatesPricePerLitreOrKilogram() {
        assertEquals("25,00", unitPrice("1000", "25"))
        assertEquals("26,67", unitPrice("900", "24"))
        assertEquals("28,75", unitPrice("800", "23"))
    }

    @Test
    fun acceptsCommaDotAndSpaces() {
        assertEquals("25,50", unitPrice("1 000", "25,5"))
        assertEquals("25,50", unitPrice("1000", "25.50"))
    }

    @Test
    fun hasNoUnitPriceForBadInput() {
        for ((amount, price) in listOf("" to "25", "1000" to "", "0" to "25", "abc" to "25", "1000" to "-5", "1e3" to "5")) {
            assertNull(unitPrice(amount, price), "amount='$amount' price='$price'")
        }
    }

    @Test
    fun formatsKopecksWithLeadingZero() {
        assertEquals("0,05", formatPrice(0.05))
        assertEquals("7,00", formatPrice(6.999))
    }

    @Test
    fun findsCheapestOffers() {
        val offers = listOf(
            Offer(1, amount = "1000", price = "30"),
            Offer(2, amount = "900", price = "24"),
            Offer(3, amount = "450", price = "12"),
            Offer(4),
        )
        assertEquals(setOf(2, 3), Comparison(1, offers = offers).bestOfferIds)
    }

    @Test
    fun hasNothingToCompareWithOnePrice() {
        val offers = listOf(Offer(1, amount = "1000", price = "30"), Offer(2))
        assertEquals(emptySet(), Comparison(1, offers = offers).bestOfferIds)
    }
}
