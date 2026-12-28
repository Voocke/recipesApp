package com.example.recipes.data.repository

import com.example.recipes.data.local.dao.RecipeDao
import com.example.recipes.data.local.dao.TagDao
import com.example.recipes.data.local.entities.DeletedRecipe
import com.example.recipes.data.local.entities.Ingredient
import com.example.recipes.data.local.entities.Recipe
import com.example.recipes.data.local.entities.RecipeStep
import com.example.recipes.data.local.entities.RecipeTagCross
import com.example.recipes.data.local.entities.Tag
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.local.relations.RecipeWithTags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao,
    private val tagDao: TagDao
) {

    // Queries
    fun getRecentlyAdded(): Flow<List<RecipeFullDetails>> = recipeDao.getRecentlyAdded()

    suspend fun getAllFullRecipes(): List<RecipeFullDetails> = recipeDao.getAllFullRecipes()

    fun getRecentlyOpened(): Flow<List<RecipeFullDetails>> = recipeDao.getRecentlyOpened()

    fun getFavorites(): Flow<List<RecipeFullDetails>> = recipeDao.getFavorites()

    fun getRecipeById(rid: Long): Flow<RecipeFullDetails?> = recipeDao.getRecipeById(rid)

    fun getAllRecipesWithTags(): Flow<List<RecipeWithTags>> = recipeDao.getRecipesWithTags()

    suspend fun getAllTags(): List<Tag> = tagDao.getAll()

    suspend fun searchRecipes(query: String): List<Recipe> = recipeDao.findByTitle(query)

    suspend fun count(): Int = recipeDao.count()

    // Updates
    suspend fun updateLastViewed(rid: Long, timestamp: Long) = recipeDao.updateLastViewed(rid, timestamp)

    suspend fun toggleFavorite(rid: Long, isFavorite: Boolean) {
        recipeDao.toggleFavorite(rid, isFavorite)
        recipeDao.markUpdated(rid, System.currentTimeMillis())
    }

    suspend fun setIngredientChecked(ingredientId: Long, isChecked: Boolean) =
        recipeDao.setIngredientChecked(ingredientId, isChecked)

    suspend fun uncheckIngredients(recipeId: Long) = recipeDao.uncheckIngredients(recipeId)

    suspend fun updateRecipe(recipe: Recipe) =
        recipeDao.updateRecipe(recipe.copy(updatedAt = System.currentTimeMillis()))

    suspend fun updateFullRecipe(
        recipe: Recipe,
        ingredients: List<Ingredient> = emptyList(),
        steps: List<RecipeStep> = emptyList(),
        tags: List<Tag> = emptyList()
    ) {
        recipeDao.updateFullRecipe(recipe.copy(updatedAt = System.currentTimeMillis()), ingredients, steps, tags)
    }

    // Inserts
    suspend fun insertRecipe(recipe: Recipe): Long = recipeDao.insertRecipe(recipe)

    suspend fun insertTag(tag: Tag): Long = tagDao.insertTag(tag)

    suspend fun insertRecipeWithTags(recipe: Recipe, tags: List<Tag>) =
        recipeDao.insertRecipeWithTags(recipe, tags)

    suspend fun insertFullRecipe(
        recipe: Recipe,
        ingredients: List<Ingredient> = emptyList(),
        steps: List<RecipeStep> = emptyList(),
        tags: List<Tag> = emptyList()
    ): Long = recipeDao.insertFullRecipe(recipe, ingredients, steps, tags)

    suspend fun insertFullRecipe(details: RecipeFullDetails): Long =
        recipeDao.insertFullRecipe(details)

    // Import from a file

    /** Leaves out recipes that are already here in the same or a newer version. */
    suspend fun filterNew(recipes: List<RecipeFullDetails>): List<RecipeFullDetails> = recipes.filter { details ->
        val current = recipeDao.findBySyncId(details.recipe.syncId)
        current == null || current.updatedAt < details.recipe.updatedAt
    }

    suspend fun importRecipes(recipes: List<RecipeFullDetails>) {
        // Imported now, so that a recipe deleted earlier isn't deleted again by the next sync
        val now = System.currentTimeMillis()
        recipes.forEach { recipeDao.insertOrUpdateNewer(it.copy(recipe = it.recipe.copy(updatedAt = now))) }
    }

    // Synchronization
    fun observeChanges(): Flow<String> = recipeDao.observeVersion().distinctUntilChanged()

    suspend fun getDeletions(): List<DeletedRecipe> = recipeDao.getDeletions()

    suspend fun forgetDeletions() = recipeDao.forgetDeletions()

    suspend fun applyRemoteRecipe(details: RecipeFullDetails) = recipeDao.insertOrUpdateNewer(details)

    suspend fun applyRemoteDeletion(syncId: String, deletedAt: Long) =
        recipeDao.applyRemoteDeletion(syncId, deletedAt)

    suspend fun addTagToRecipe(recipeId: Long, tagId: Long) {
        tagDao.insertRecipeTag(RecipeTagCross(recipeId, tagId))
    }

    // Deletes
    suspend fun deleteRecipe(vararg recipe: Recipe) {
        recipe.forEach { deleteRecipeById(it.rid) }
    }

    suspend fun deleteRecipeById(recipeId: Long) {
        recipeDao.deleteAndRemember(recipeId, System.currentTimeMillis())
    }

    suspend fun deleteRecipeTag(crossRef: RecipeTagCross) {
        tagDao.deleteRecipeTag(crossRef)
    }

    suspend fun deleteTag(tag: Tag) {
        tagDao.deleteTag(tag)
    }
}
