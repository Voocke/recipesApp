package com.example.recipes.domain

private val Duration = Regex(
    """(\d+(?:[.,]\d+)?)(?:\s*[-–—]\s*\d+(?:[.,]\d+)?)?\s*(час\p{L}*|ч|минут\p{L}*|мин|секунд\p{L}*|сек)(?!\p{L})""",
    RegexOption.IGNORE_CASE
)
private const val MAX_TIMER_SECONDS = 24 * 60 * 60

/**
 * Finds cooking times mentioned in a step, in seconds. "10-15 минут" gives the shorter time,
 * so the dish can be checked before it is overcooked; "1 час 30 минут" is one timer.
 */
fun findTimersInStep(instruction: String): List<Int> {
    val timers = mutableListOf<Int>()
    var previousEnd = 0
    var previousWasHours = false

    for (match in Duration.findAll(instruction)) {
        val unit = match.groupValues[2].lowercase()
        val isHours = unit.startsWith("ч")
        val secondsInUnit = when {
            isHours -> 3600
            unit.startsWith("м") -> 60
            else -> 1
        }
        val seconds = (match.groupValues[1].replace(',', '.').toDouble() * secondsInUnit).toInt()

        val between = instruction.substring(previousEnd, match.range.first).trim(' ', '.')
        val continuesHours = previousWasHours && !isHours && (between.isEmpty() || between == "и")
        if (continuesHours) {
            timers[timers.lastIndex] += seconds
        } else {
            timers += seconds
        }
        previousEnd = match.range.last + 1
        previousWasHours = isHours
    }
    return timers.filter { it in 1..MAX_TIMER_SECONDS }.distinct()
}
