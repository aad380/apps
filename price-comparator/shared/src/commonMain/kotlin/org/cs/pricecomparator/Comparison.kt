package org.cs.pricecomparator

import kotlin.math.roundToLong

/** What is compared. Amounts are entered in the small unit, prices are shown per 1000 of them. */
enum class Measure(val amountTitle: String, val smallUnit: String, val bigUnit: String) {
    VOLUME("Обʼєм", "мл", "літр"),
    WEIGHT("Вага", "г", "кілограм"),
}

/** One row. [amount] and [price] keep the text exactly as typed, so it may be not a number yet. */
data class Offer(
    val id: Int,
    val brand: String = "",
    val amount: String = "",
    val price: String = "",
) {
    /** Price of one litre or kilogram, or null while the row is not filled in properly. */
    val unitPrice: Double?
        get() {
            val amount = parseNumber(amount)?.takeIf { it > 0 } ?: return null
            val price = parseNumber(price) ?: return null
            return price * 1000 / amount
        }
}

data class Comparison(
    val id: Int,
    val name: String = "",
    val measure: Measure = Measure.VOLUME,
    val offers: List<Offer> = emptyList(),
) {
    /** Ids of the cheapest rows. Empty until there are two prices to compare. */
    val bestOfferIds: Set<Int>
        get() {
            // Compare what the user sees: equal prices on screen are equal.
            val prices = offers.mapNotNull { offer -> offer.unitPrice?.let { offer.id to toKopecks(it) } }
            if (prices.size < 2) return emptySet()
            val best = prices.minOf { it.second }
            return prices.filter { it.second == best }.map { it.first }.toSet()
        }
}

private val NUMBER = Regex("""\d+([.,]\d*)?|[.,]\d+""")

/** Parses a non-negative number with either a comma or a dot. */
fun parseNumber(text: String): Double? {
    val compact = text.filterNot { it.isWhitespace() }
    if (!NUMBER.matches(compact)) return null
    return compact.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
}

/** Formats as "26,67". Common Kotlin has no String.format. */
fun formatPrice(price: Double): String {
    val kopecks = toKopecks(price)
    return "${kopecks / 100},${(kopecks % 100).toString().padStart(2, '0')}"
}

private fun toKopecks(price: Double): Long = (price * 100).roundToLong()
