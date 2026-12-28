package com.example.recipes

import com.example.recipes.data.local.dao.ShoppingDao
import com.example.recipes.data.local.entities.ShoppingItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeShoppingDao : ShoppingDao {
    private val items = MutableStateFlow<List<ShoppingItem>>(emptyList())
    private var nextId = 1L

    override fun getAll(): Flow<List<ShoppingItem>> = items

    override suspend fun getUnchecked(): List<ShoppingItem> = items.value.filter { !it.isChecked }

    override suspend fun save(items: List<ShoppingItem>) {
        val saved = items.map { if (it.id == 0L) it.copy(id = nextId++) else it }
        val savedIds = saved.map { it.id }.toSet()
        this.items.value = (this.items.value.filter { it.id !in savedIds } + saved).sortedBy { it.id }
    }

    override suspend fun setChecked(id: Long, isChecked: Boolean) {
        items.value = items.value.map { if (it.id == id) it.copy(isChecked = isChecked) else it }
    }

    override suspend fun delete(items: List<ShoppingItem>) {
        this.items.value -= items.toSet()
    }
}
