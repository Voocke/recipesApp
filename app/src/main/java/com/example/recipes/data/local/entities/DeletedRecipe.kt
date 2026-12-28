package com.example.recipes.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Remembers a deleted recipe, so that synchronization deletes it on other devices instead of bringing it back. */
@Entity(tableName = "deleted_recipes")
data class DeletedRecipe(
    @PrimaryKey val syncId: String,
    val deletedAt: Long
)
