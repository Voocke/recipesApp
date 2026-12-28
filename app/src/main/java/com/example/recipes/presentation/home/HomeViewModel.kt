package com.example.recipes.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.repository.RecipeRepository
import com.example.recipes.domain.matchesSearch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HomeUiState> = combine(
        repository.getRecentlyOpened().distinctUntilChanged(),
        repository.getFavorites().distinctUntilChanged(),
        repository.getRecentlyAdded().distinctUntilChanged(),
        _selectedCategory,
        _searchQuery
    ) { opened, favs, added, category, query ->
        val foundOpened = opened.filter { it.matchesSearch(query) }
        HomeUiState(
            recentlyOpened = foundOpened,
            recentlyOpenedInCategory = foundOpened.filter { it.isInCategory(category) },
            favorites = favs.filter { it.matchesSearch(query) },
            recentlyAdded = added.filter { it.isInCategory(category) && it.matchesSearch(query) },
            selectedCategory = category,
            searchQuery = query,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    /**
     * Updates the search query filter.
     */
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    /**
     * Toggles category filter. If clicked again on the already selected category,
     * clears filter back to null.
     */
    fun onCategorySelected(category: String?) {
        _selectedCategory.value = if (category != null && _selectedCategory.value?.equals(category, ignoreCase = true) == true) {
            null
        } else {
            category
        }
    }

    /**
     * Toggles favorite status for a recipe by its ID.
     */
    fun onToggleFavorite(recipeId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(recipeId, isFavorite)
        }
    }
}

private fun RecipeFullDetails.isInCategory(category: String?): Boolean =
    category.isNullOrBlank() ||
        recipe.category.equals(category, ignoreCase = true) ||
        tags.any { it.name.equals(category, ignoreCase = true) }
