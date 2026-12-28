package com.example.recipes.presentation.shopping

import com.example.recipes.data.local.entities.ShoppingItem

data class ShoppingListUiState(
    val items: List<ShoppingItem> = emptyList(),
    val isLoading: Boolean = false
) {
    val checkedItems: List<ShoppingItem> get() = items.filter { it.isChecked }

    val shareText: String
        get() = items.filter { !it.isChecked }.joinToString("\n") { "• ${it.text}" }
}
