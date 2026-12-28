package com.example.recipes.data.sync

import com.example.recipes.data.local.relations.RecipeFullDetails

/** Turns recipes into JSON and back. */
interface RecipeBackupService {
    fun parseRecipesFromJson(jsonString: String): List<RecipeFullDetails>
    fun serializeRecipesToJson(recipes: List<RecipeFullDetails>): String
}
