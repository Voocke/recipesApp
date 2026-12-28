package com.example.recipes

import com.example.recipes.data.local.entities.Recipe
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.sync.JsonRecipeBackupService
import com.example.recipes.data.sync.NewerFormatException
import com.example.recipes.data.sync.SyncData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncDataTest {

    private val backupService = JsonRecipeBackupService()

    private fun recipe(id: String, title: String, updatedAt: Long) =
        id to RecipeFullDetails(Recipe(title = title, syncId = id, createdAt = 1L, updatedAt = updatedAt))

    private fun SyncData.titles() = recipes.values.map { it.recipe.title }.toSet()

    @Test
    fun mergeKeepsRecipesOfBothSides() {
        val phone = SyncData(mapOf(recipe("a", "Борщ", 10L)))
        val cloud = SyncData(mapOf(recipe("b", "Плов", 10L)))

        assertEquals(setOf("Борщ", "Плов"), cloud.mergeWith(phone).titles())
    }

    @Test
    fun laterEditWins() {
        val phone = SyncData(mapOf(recipe("a", "Новый борщ", 20L)))
        val cloud = SyncData(mapOf(recipe("a", "Борщ", 10L)))

        assertEquals(setOf("Новый борщ"), cloud.mergeWith(phone).titles())
        assertEquals(setOf("Новый борщ"), phone.mergeWith(cloud).titles())
    }

    @Test
    fun deletionRemovesOlderRecipe() {
        val phone = SyncData(deleted = mapOf("a" to 20L))
        val cloud = SyncData(mapOf(recipe("a", "Борщ", 10L)))

        val merged = cloud.mergeWith(phone)
        assertTrue(merged.recipes.isEmpty())
        assertEquals(mapOf("a" to 20L), merged.deleted)
    }

    @Test
    fun editAfterDeletionBringsRecipeBack() {
        val phone = SyncData(mapOf(recipe("a", "Борщ", 30L)))
        val cloud = SyncData(deleted = mapOf("a" to 20L))

        val merged = cloud.mergeWith(phone)
        assertEquals(setOf("Борщ"), merged.titles())
        assertTrue(merged.deleted.isEmpty())
    }

    @Test
    fun versionsShowWhetherAnythingChanged() {
        val cloud = SyncData(mapOf(recipe("a", "Борщ", 10L)), deleted = mapOf("b" to 5L))

        assertEquals(cloud.versions, cloud.mergeWith(cloud).versions)
        assertNotEquals(cloud.versions, cloud.mergeWith(SyncData(mapOf(recipe("a", "Борщ", 11L)))).versions)
    }

    @Test
    fun jsonKeepsRecipesAndDeletions() {
        val data = SyncData(mapOf(recipe("a", "Борщ", 10L)), deleted = mapOf("b" to 5L))

        val restored = SyncData.fromJson(data.toJson(backupService), backupService)
        assertEquals(data.versions, restored.versions)
        assertEquals(setOf("Борщ"), restored.titles())
    }

    @Test(expected = NewerFormatException::class)
    fun dataOfNewerVersionIsRejected() {
        SyncData.fromJson("""{"version": 2, "recipes": []}""", backupService)
    }
}
