package com.example.recipes.presentation.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.local.entities.ShoppingItem
import com.example.recipes.data.repository.ShoppingListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val shoppingList: ShoppingListRepository
) : ViewModel() {

    val uiState: StateFlow<ShoppingListUiState> = shoppingList.items
        .map { items -> ShoppingListUiState(items = items) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ShoppingListUiState(isLoading = true)
        )

    fun add(text: String) {
        viewModelScope.launch { shoppingList.add(listOf(text)) }
    }

    fun setChecked(item: ShoppingItem, isChecked: Boolean) {
        viewModelScope.launch { shoppingList.setChecked(item, isChecked) }
    }

    fun remove(items: List<ShoppingItem>) {
        viewModelScope.launch { shoppingList.remove(items) }
    }

    fun restore(items: List<ShoppingItem>) {
        viewModelScope.launch { shoppingList.restore(items) }
    }
}
