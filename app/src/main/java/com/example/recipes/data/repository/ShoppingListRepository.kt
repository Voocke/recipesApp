package com.example.recipes.data.repository

import com.example.recipes.data.local.dao.ShoppingDao
import com.example.recipes.data.local.entities.ShoppingItem
import com.example.recipes.domain.IngredientLine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingListRepository @Inject constructor(private val shoppingDao: ShoppingDao) {

    private val addMutex = Mutex()

    val items: Flow<List<ShoppingItem>> = shoppingDao.getAll()

    /**
     * Adds ingredient lines, summing up products that are already waiting to be bought:
     * "200 г муки" and "300 г муки" become "500 г муки".
     */
    suspend fun add(lines: List<String>) = addMutex.withLock {
        val pending = shoppingDao.getUnchecked().toMutableList()
        for (line in lines.map { IngredientLine.parse(it) }) {
            if (line.text.isEmpty()) continue
            val match = pending.withIndex().firstNotNullOfOrNull { (index, item) ->
                IngredientLine.parse(item.text).combinedWith(line)?.let { sum -> index to sum.text }
            }
            if (match == null) {
                pending += ShoppingItem(text = line.text)
            } else {
                val (index, text) = match
                pending[index] = pending[index].copy(text = text)
            }
        }
        shoppingDao.save(pending)
    }

    suspend fun setChecked(item: ShoppingItem, isChecked: Boolean) =
        shoppingDao.setChecked(item.id, isChecked)

    suspend fun remove(items: List<ShoppingItem>) = shoppingDao.delete(items)

    /** Puts removed [items] back in their places. */
    suspend fun restore(items: List<ShoppingItem>) = shoppingDao.save(items)
}
