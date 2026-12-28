package com.example.recipes.presentation.home

import androidx.compose.runtime.Immutable
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.presentation.add_recipe.StandardCategories

@Immutable
data class HomeUiState(
    val recentlyOpened: List<RecipeFullDetails> = emptyList(),
    /** [recentlyOpened] from the selected category. */
    val recentlyOpenedInCategory: List<RecipeFullDetails> = emptyList(),
    val favorites: List<RecipeFullDetails> = emptyList(),
    val recentlyAdded: List<RecipeFullDetails> = emptyList(),
    /** Standard categories and the user's own. */
    val categories: List<String> = StandardCategories,
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false
)
