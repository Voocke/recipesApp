package com.example.recipes.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * An ingredient as the user typed it ("200 г муки", "Мука — 200 г", "2-3 зубчика чеснока"),
 * with the amount and unit recognized inside the text. Lines without an amount stay unchanged.
 */
class IngredientLine private constructor(
    private val before: String,
    private val quantity: String,
    private val after: String,
    private val amount: ClosedRange<Double>?,
    private val measure: Measure?
) {
    val text: String = before + quantity + after

    /** Where the amount and unit are in [text], or null if there is no amount. */
    val quantityRange: IntRange? =
        if (amount == null) null else before.length until before.length + quantity.length

    private val name: String =
        (before.trimEnd(' ', ':', '-', '–', '—', '(') + after).trim().lowercase()

    fun scaledBy(factor: Double): IngredientLine {
        if (amount == null || factor == 1.0) return this
        return withAmount(amount.start * factor..amount.endInclusive * factor)
    }

    /** Adds up two lines about the same product, or returns null if they can't be combined. */
    fun combinedWith(other: IngredientLine): IngredientLine? {
        if (name != other.name || measure != other.measure) return null
        if (amount == null && other.amount == null) return this
        if (amount == null || other.amount == null) return null
        return withAmount(
            amount.start + other.amount.start..amount.endInclusive + other.amount.endInclusive
        )
    }

    private fun withAmount(newAmount: ClosedRange<Double>): IngredientLine {
        val from = roundAmount(newAmount.start)
        val to = roundAmount(newAmount.endInclusive)
        val number = if (from == to) formatAmount(from) else "${formatAmount(from)}–${formatAmount(to)}"
        val unit = measure?.wordFor(to)
        return IngredientLine(
            before = before,
            quantity = if (unit == null) number else "$number $unit",
            after = after,
            amount = newAmount,
            measure = measure
        )
    }

    companion object {
        fun parse(text: String): IngredientLine {
            val line = text.replace(Whitespace, " ").trim()
            return Amount.findAll(line).firstNotNullOfOrNull { match -> fromMatch(line, match) }
                ?: IngredientLine(before = line, quantity = "", after = "", amount = null, measure = null)
        }

        private fun fromMatch(line: String, match: MatchResult): IngredientLine? {
            val start = match.range.first
            val tail = line.substring(match.range.last + 1)
            val measure = Measure.entries.firstOrNull { it.lengthAt(tail) > 0 }

            // "3 яйца" needs no unit, but in "Мука 1 сорт" or "2 % молоко" the number is not an amount
            val isPlainCount = tail.isEmpty() ||
                (start == 0 && tail.startsWith(" ") && !tail.startsWith(" %"))
            if (measure == null && !isPlainCount) return null

            val from = parseNumber(match.groupValues[1])
            val to = match.groupValues[2].ifEmpty { null }?.let(::parseNumber) ?: from
            if (!from.isFinite() || !to.isFinite()) return null

            val quantityEnd = match.range.last + 1 + (measure?.lengthAt(tail) ?: 0)
            return IngredientLine(
                before = line.substring(0, start),
                quantity = line.substring(start, quantityEnd),
                after = line.substring(quantityEnd),
                amount = from..to,
                measure = measure
            )
        }
    }
}

/** Units with the word forms Russian needs after a number: 1 стакан, 2 стакана, 5 стаканов. */
internal enum class Measure(
    private val one: String,
    private val few: String,
    private val many: String,
    pattern: String
) {
    KILOGRAM("кг", "кг", "кг", """кг\.?|килограмм\p{L}*"""),
    GRAM("г", "г", "г", """г\.?|гр\.?|грамм\p{L}*"""),
    MILLILITER("мл", "мл", "мл", """мл\.?|миллилитр\p{L}*"""),
    LITER("л", "л", "л", """л\.?|литр\p{L}*"""),
    TABLESPOON("ст. л.", "ст. л.", "ст. л.", """ст\.? ?л(?:ож\p{L}*|\.)?|столов\p{L}* лож\p{L}*"""),
    TEASPOON("ч. л.", "ч. л.", "ч. л.", """ч\.? ?л(?:ож\p{L}*|\.)?|чайн\p{L}* лож\p{L}*"""),
    PIECE("шт.", "шт.", "шт.", """шт\.?|штук\p{L}*"""),
    GLASS("стакан", "стакана", "стаканов", """стакан(?:а|ов|ы)?"""),
    CLOVE("зубчик", "зубчика", "зубчиков", """зубчик(?:а|ов|и)?"""),
    PINCH("щепотка", "щепотки", "щепоток", """щепот(?:ка|ки|ок|ку)"""),
    BUNCH("пучок", "пучка", "пучков", """пуч(?:ок|ка|ков|ки)"""),
    CAN("банка", "банки", "банок", """бан(?:ка|ки|ок|ку)"""),
    PACK("упаковка", "упаковки", "упаковок", """упаков(?:ка|ки|ок|ку)|уп\.?"""),
    SLICE("ломтик", "ломтика", "ломтиков", """ломтик(?:а|ов|и)?"""),
    CHUNK("кусок", "куска", "кусков", """кус(?:ок|ка|ков|ки)"""),
    SPRIG("веточка", "веточки", "веточек", """веточ(?:ка|ки|ек|ку)"""),
    HEAD("головка", "головки", "головок", """голов(?:ка|ки|ок|ку)"""),
    ONION("луковица", "луковицы", "луковиц", """луковиц[аыу]?"""),
    EGG("яйцо", "яйца", "яиц", """яйц[оа]|яиц""");

    private val regex = Regex("""^ ?(?:$pattern)(?!\p{L})""", RegexOption.IGNORE_CASE)

    /** Length of this unit at the very start of [text], or 0 if the text starts with something else. */
    fun lengthAt(text: String): Int = regex.find(text)?.value?.length ?: 0

    fun wordFor(amount: BigDecimal): String {
        val isWhole = amount.stripTrailingZeros().scale() <= 0
        if (!isWhole) return few
        val count = amount.toLong()
        return when {
            count % 100 in 11L..14L -> many
            count % 10 == 1L -> one
            count % 10 in 2L..4L -> few
            else -> many
        }
    }
}

// 1 1/2 | 1 500 | 1/2 | 1½ | 0,5
private const val NUMBER =
    """(?:\d+ \d+/\d+|\d{1,3}(?: \d{3})+(?!\d)|\d+/\d+|(?:\d+ ?)?[¼½¾⅓⅔⅛]|\d+(?:[.,]\d+)?)"""

private val Amount = Regex("""(?<![\p{L}\d.,/])($NUMBER)(?: ?[-–—] ?($NUMBER))?""")
private val Thousands = Regex("""\d{1,3}(?: \d{3})+""")
private val Whitespace = Regex("""[\s\u00A0]+""")
private val Fractions = mapOf(
    '¼' to 0.25, '½' to 0.5, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3, '⅛' to 0.125
)

private fun parseNumber(text: String): Double {
    if (Thousands.matches(text)) return text.replace(" ", "").toDouble()
    return text.split(" ").sumOf { part -> parseNumberPart(part) }
}

private fun parseNumberPart(part: String): Double {
    val fraction = Fractions[part.last()]
    if (fraction != null) return (part.dropLast(1).toDoubleOrNull() ?: 0.0) + fraction
    if ('/' in part) return part.substringBefore('/').toDouble() / part.substringAfter('/').toDouble()
    return part.replace(',', '.').toDouble()
}

private fun roundAmount(value: Double): BigDecimal {
    val decimals = when {
        value >= 100 -> 0
        value >= 10 -> 1
        else -> 2
    }
    // A tiny amount must not turn into zero
    return BigDecimal(value.coerceAtLeast(0.01)).setScale(decimals, RoundingMode.HALF_UP)
}

private fun formatAmount(value: BigDecimal): String =
    value.stripTrailingZeros().toPlainString().replace('.', ',')
