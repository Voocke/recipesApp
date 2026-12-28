package com.example.recipes.data.sync

import com.example.recipes.data.local.relations.RecipeFullDetails
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private const val FORMAT_VERSION = 1

/** The recipes were saved by a newer version of the app, and this one could spoil them. */
class NewerFormatException : IOException()

/**
 * Recipes of one device or of the cloud, by their `syncId`.
 * In these recipes `imgPath` is only a file name, because the folder differs between devices.
 *
 * @param deleted Time when each deleted recipe was deleted.
 */
data class SyncData(
    val recipes: Map<String, RecipeFullDetails> = emptyMap(),
    val deleted: Map<String, Long> = emptyMap()
) {

    /** Differs between two sets of data if at least one recipe was changed, added or deleted. */
    val versions: Map<String, Pair<Boolean, Long>>
        get() = recipes.mapValues { (_, details) -> false to details.recipe.updatedAt } +
            deleted.mapValues { (_, deletedAt) -> true to deletedAt }

    /** For every recipe keeps the last thing that happened to it on either side. */
    fun mergeWith(other: SyncData): SyncData {
        val mergedRecipes = mutableMapOf<String, RecipeFullDetails>()
        val mergedDeleted = mutableMapOf<String, Long>()

        for (id in recipes.keys + deleted.keys + other.recipes.keys + other.deleted.keys) {
            val newest = listOfNotNull(recipes[id], other.recipes[id]).maxByOrNull { it.recipe.updatedAt }
            val deletedAt = listOfNotNull(deleted[id], other.deleted[id]).maxOrNull()
            if (newest != null && (deletedAt == null || newest.recipe.updatedAt > deletedAt)) {
                mergedRecipes[id] = newest
            } else if (deletedAt != null) {
                mergedDeleted[id] = deletedAt
            }
        }
        return SyncData(mergedRecipes, mergedDeleted)
    }

    fun toJson(backupService: RecipeBackupService): String =
        JSONObject()
            .put("version", FORMAT_VERSION)
            .put("recipes", JSONArray(backupService.serializeRecipesToJson(recipes.values.toList())))
            .put("deleted", JSONObject().also { json -> deleted.forEach { (id, time) -> json.put(id, time) } })
            .toString()

    companion object {
        fun fromJson(json: String, backupService: RecipeBackupService): SyncData {
            val root = JSONObject(json)
            if (root.optInt("version") > FORMAT_VERSION) {
                throw NewerFormatException()
            }
            val deleted = root.optJSONObject("deleted") ?: JSONObject()
            return SyncData(
                recipes = backupService.parseRecipesFromJson(json).associateBy { it.recipe.syncId },
                deleted = deleted.keys().asSequence().associateWith { deleted.getLong(it) }
            )
        }
    }
}
