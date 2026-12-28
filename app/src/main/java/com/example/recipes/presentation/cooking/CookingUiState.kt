package com.example.recipes.presentation.cooking

import com.example.recipes.domain.IngredientLine

data class CookingUiState(
    val title: String = "",
    val steps: List<String> = emptyList(),
    val ingredients: List<IngredientLine> = emptyList(),
    val timers: List<CookingTimer> = emptyList()
)

/**
 * A countdown started from a step. Times are in milliseconds of the same clock as [endsAt],
 * so the countdown stays correct while the screen is not drawn.
 */
data class CookingTimer(
    val id: Long,
    val stepNumber: Int,
    val endsAt: Long,
    val pausedLeft: Long? = null
) {
    val isPaused: Boolean get() = pausedLeft != null

    fun millisLeft(now: Long): Long = pausedLeft ?: (endsAt - now).coerceAtLeast(0)

    fun togglePause(now: Long): CookingTimer =
        if (pausedLeft == null) {
            copy(pausedLeft = millisLeft(now))
        } else {
            copy(endsAt = now + pausedLeft, pausedLeft = null)
        }

    /** Also restarts a timer that has already finished. */
    fun plusMinute(now: Long): CookingTimer {
        val left = millisLeft(now) + 60_000
        return if (isPaused) copy(pausedLeft = left) else copy(endsAt = now + left)
    }
}
