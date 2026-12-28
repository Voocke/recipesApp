package com.example.recipes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.recipes.data.local.entities.ShoppingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {

    @Query("SELECT * FROM shopping_items ORDER BY isChecked, id")
    fun getAll(): Flow<List<ShoppingItem>>

    @Query("SELECT * FROM shopping_items WHERE isChecked = 0 ORDER BY id")
    suspend fun getUnchecked(): List<ShoppingItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(items: List<ShoppingItem>)

    @Query("UPDATE shopping_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun setChecked(id: Long, isChecked: Boolean)

    @Delete
    suspend fun delete(items: List<ShoppingItem>)
}
