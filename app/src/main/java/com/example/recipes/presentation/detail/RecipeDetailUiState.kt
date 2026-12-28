package com.example.recipes.presentation.detail

import com.example.recipes.data.local.entities.Ingredient
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.domain.IngredientLine

const val MAX_SERVINGS = 99

data class RecipeDetailUiState(
    val recipe: RecipeFullDetails? = null,
    val checkedCount: Int = 0,
    val totalIngredientsCount: Int = 0,
    val isLoading: Boolean = false,
    /** Set when the user changes servings; the saved recipe stays the same. */
    val chosenServings: Int? = null
) {
    val originalServings: Int get() = recipe?.recipe?.servings?.coerceAtLeast(1) ?: 1

    val servings: Int get() = chosenServings ?: originalServings

    /** The ingredient with its amount recalculated for [servings]. */
    fun lineFor(ingredient: Ingredient): IngredientLine =
        IngredientLine.parse(ingredient.text).scaledBy(servings.toDouble() / originalServings)
}
