package com.example.recipes.presentation.cooking

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.repository.RecipeRepository
import com.example.recipes.domain.IngredientLine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CookingViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CookingUiState())
    val uiState: StateFlow<CookingUiState> = _uiState.asStateFlow()

    private var nextTimerId = 0L

    /**
     * Loads the recipe with ingredients recalculated for [servings].
     */
    fun loadRecipe(recipeId: Long, servings: Int) {
        viewModelScope.launch {
            val details = repository.getRecipeById(recipeId).firstOrNull() ?: return@launch
            val scale = servings.toDouble() / details.recipe.servings.coerceAtLeast(1)
            _uiState.update { state ->
                state.copy(
                    title = details.recipe.title,
                    steps = details.steps.sortedBy { it.stepNumber }.map { it.instruction },
                    ingredients = details.ingredients
                        .sortedBy { it.orderIndex }
                        .map { IngredientLine.parse(it.text).scaledBy(scale) }
                )
            }
        }
    }

    fun startTimer(stepNumber: Int, seconds: Int) {
        val timer = CookingTimer(
            id = nextTimerId++,
            stepNumber = stepNumber,
            endsAt = SystemClock.elapsedRealtime() + seconds * 1000L
        )
        _uiState.update { it.copy(timers = it.timers + timer) }
    }

    fun toggleTimerPause(timerId: Long) =
        updateTimer(timerId) { it.togglePause(SystemClock.elapsedRealtime()) }

    fun addMinuteToTimer(timerId: Long) =
        updateTimer(timerId) { it.plusMinute(SystemClock.elapsedRealtime()) }

    fun removeTimer(timerId: Long) {
        _uiState.update { state -> state.copy(timers = state.timers.filter { it.id != timerId }) }
    }

    private fun updateTimer(timerId: Long, change: (CookingTimer) -> CookingTimer) {
        _uiState.update { state ->
            state.copy(timers = state.timers.map { if (it.id == timerId) change(it) else it })
        }
    }
}
