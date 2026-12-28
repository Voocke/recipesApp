package com.example.recipes.presentation.cooking

import com.example.recipes.domain.IngredientLine

data class CookingUiState(
    val title: String = "",
    val steps: List<String> = emptyList(),
    val ingredients: List<IngredientLine> = emptyList()
)
