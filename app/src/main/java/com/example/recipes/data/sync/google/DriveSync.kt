package com.example.recipes.data.sync.google

import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.local.storage.InternalStorageManager
import com.example.recipes.data.repository.RecipeRepository
import com.example.recipes.data.sync.RecipeBackupService
import com.example.recipes.data.sync.SyncData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.coroutineContext

private const val RECIPES_FILE = "recipes.json"
private val PhotoName = Regex("""[\w-]+\.jpg""")

/**
 * Makes the recipes on this device and on Google Drive the same.
 *
 * Drive has one file with all recipes and a file for every photo. Photos never change: a new photo has a new name.
 * If two devices write at the same moment, the lost changes are still on their device and get to Drive next time.
 */
@Singleton
class DriveSync @Inject constructor(
    private val drive: DriveClient,
    private val repository: RecipeRepository,
    private val backupService: RecipeBackupService,
    private val imageStorage: InternalStorageManager
) {

    suspend fun sync(token: String) = withContext(Dispatchers.IO) {
        val (recipeFiles, otherFiles) = drive.listFiles(token).partition { it.name == RECIPES_FILE }
        val photoFiles = otherFiles.filter { PhotoName.matches(it.name) }

        // Two devices that sync for the first time together can create two files
        val remote = recipeFiles
            .map { SyncData.fromJson(drive.download(token, it.id).decodeToString(), backupService).withSafePhotoNames() }
            .fold(SyncData(), SyncData::mergeWith)
        val local = readLocal()
        val merged = remote.mergeWith(local)

        // Before the recipes, so that a recipe never refers to a photo that isn't there yet
        syncPhotos(token, merged, photoFiles)
        applyToDevice(merged, local)

        if (recipeFiles.size != 1 || merged.versions != remote.versions) {
            val json = merged.toJson(backupService).toByteArray()
            val file = recipeFiles.firstOrNull()
            if (file == null) {
                drive.create(token, RECIPES_FILE, "application/json", json)
            } else {
                drive.update(token, file.id, "application/json", json)
            }
            recipeFiles.drop(1).forEach { drive.delete(token, it.id) }
        }

        val usedPhotos = merged.photoNames()
        photoFiles.filter { it.name !in usedPhotos }.forEach { drive.delete(token, it.id) }
    }

    private suspend fun readLocal() = SyncData(
        recipes = repository.getAllFullRecipes().associate { details ->
            details.recipe.syncId to details.copy(
                recipe = details.recipe.copy(imgPath = details.recipe.imgPath?.let { File(it).name }),
                // Check marks belong to cooking on this device
                ingredients = details.ingredients.map { it.copy(isChecked = false) }
            )
        },
        deleted = repository.getDeletions().associate { it.syncId to it.deletedAt }
    ).withSafePhotoNames()

    private suspend fun syncPhotos(token: String, merged: SyncData, photoFiles: List<DriveFile>) {
        val remotePhotos = photoFiles.associateBy { it.name }
        for (name in merged.photoNames()) {
            coroutineContext.ensureActive()
            val localPhoto = imageStorage.imageFile(name)
            val remotePhoto = remotePhotos[name]
            if (remotePhoto == null && localPhoto.isFile) {
                drive.create(token, name, "image/jpeg", localPhoto.readBytes())
            } else if (remotePhoto != null && !localPhoto.isFile) {
                imageStorage.saveImage(drive.download(token, remotePhoto.id), name)
            }
        }
    }

    private suspend fun applyToDevice(merged: SyncData, local: SyncData) {
        for ((id, details) in merged.recipes) {
            val localRecipe = local.recipes[id]?.recipe
            if (localRecipe == null || localRecipe.updatedAt < details.recipe.updatedAt) {
                repository.applyRemoteRecipe(
                    details.withPhoto(details.recipe.imgPath?.let { imageStorage.imageFile(it).absolutePath })
                )
            }
        }
        for ((id, deletedAt) in merged.deleted) {
            if (id in local.recipes) repository.applyRemoteDeletion(id, deletedAt)
        }
    }

    private fun SyncData.photoNames(): Set<String> = recipes.values.mapNotNullTo(mutableSetOf()) { it.recipe.imgPath }

    /** The name becomes a path on this device, so it must not lead out of the photo folder. */
    private fun SyncData.withSafePhotoNames() = copy(
        recipes = recipes.mapValues { (_, details) ->
            details.withPhoto(details.recipe.imgPath?.takeIf { PhotoName.matches(it) })
        }
    )

    private fun RecipeFullDetails.withPhoto(path: String?) = copy(recipe = recipe.copy(imgPath = path))
}
