package com.example.recipes.data.sync

import android.content.Context
import android.net.Uri
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.local.storage.InternalStorageManager
import com.example.recipes.data.repository.RecipeRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

private const val RECIPES_ENTRY = "recipes.json"
private const val PHOTOS_FOLDER = "photos/"

/** Far above any real photo or recipe list. The file may come from a stranger, so its size is not trusted. */
private const val MAX_ENTRY_BYTES = 30 * 1024 * 1024

/**
 * File with recipes and their photos: a zip with `recipes.json` and the `photos` folder.
 * In the JSON, `imgPath` is the name of an entry in this zip.
 */
@Singleton
class RecipeArchive @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupService: RecipeBackupService,
    private val repository: RecipeRepository,
    private val imageStorage: InternalStorageManager
) {

    suspend fun write(recipes: List<RecipeFullDetails>, output: OutputStream) = withContext(Dispatchers.IO) {
        val photos = recipes.mapNotNull { it.photoFile() }.distinctBy { it.name }
        val json = backupService.serializeRecipesToJson(
            recipes.map { it.withPhoto(it.photoFile()?.let { photo -> PHOTOS_FOLDER + photo.name }) }
        )
        ZipOutputStream(output.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(RECIPES_ENTRY))
            zip.write(json.toByteArray())
            zip.closeEntry()
            photos.forEach { photo ->
                zip.putNextEntry(ZipEntry(PHOTOS_FOLDER + photo.name))
                photo.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /** Copies the chosen or received file, because access to [uri] can end at any moment. */
    suspend fun fetch(uri: Uri): File = withContext(Dispatchers.IO) {
        val file = File(context.cacheDir, "incoming_recipes")
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Файл не открывается")
        input.use { source -> file.outputStream().use { source.copyTo(it) } }
        file
    }

    /** Reads titles without adding anything. */
    suspend fun readTitles(file: File): List<String> = withContext(Dispatchers.IO) {
        reportingWrongFormat {
            if (file.isZip()) ZipFile(file).use { readRecipes(it) } else readRecipes(file)
        }.map { it.recipe.title }
    }

    /**
     * Adds recipes from [file]: an archive, or a plain JSON made by older versions.
     *
     * @return How many were added or updated. Recipes that are already here are left as they are.
     */
    suspend fun import(file: File): Int = withContext(Dispatchers.IO) {
        val recipes = reportingWrongFormat {
            if (file.isZip()) {
                ZipFile(file).use { zip ->
                    repository.filterNew(readRecipes(zip)).map { it.withPhoto(savePhoto(zip, it.recipe.imgPath)) }
                }
            } else {
                repository.filterNew(readRecipes(file))
            }
        }
        repository.importRecipes(recipes)
        recipes.size
    }

    private fun readRecipes(zip: ZipFile): List<RecipeFullDetails> {
        val entry = zip.getEntry(RECIPES_ENTRY) ?: throw IOException(WRONG_FORMAT)
        return parse(zip.getInputStream(entry).use { it.readLimited() })
    }

    private fun readRecipes(file: File): List<RecipeFullDetails> =
        parse(file.inputStream().use { it.readLimited() })

    private fun parse(json: ByteArray): List<RecipeFullDetails> =
        backupService.parseRecipesFromJson(json.toString(Charsets.UTF_8))
            .ifEmpty { throw IOException(WRONG_FORMAT) }

    private fun savePhoto(zip: ZipFile, entryName: String?): String? {
        val entry = entryName?.let { zip.getEntry(it) } ?: return null
        return imageStorage.saveImage(zip.getInputStream(entry).use { it.readLimited() })
    }

    private fun RecipeFullDetails.photoFile(): File? =
        recipe.imgPath?.let { File(it) }?.takeIf { it.isFile }

    private fun RecipeFullDetails.withPhoto(path: String?) = copy(recipe = recipe.copy(imgPath = path))

    private fun File.isZip(): Boolean = inputStream().use { it.read() == 'P'.code && it.read() == 'K'.code }

    private fun InputStream.readLimited(): ByteArray {
        val result = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val count = read(buffer)
            if (count == -1) return result.toByteArray()
            result.write(buffer, 0, count)
            if (result.size() > MAX_ENTRY_BYTES) throw IOException("Файл слишком большой")
        }
    }

    private inline fun <T> reportingWrongFormat(block: () -> T): T = try {
        block()
    } catch (e: JSONException) {
        throw IOException(WRONG_FORMAT, e)
    } catch (e: IllegalArgumentException) {
        throw IOException(WRONG_FORMAT, e)
    } catch (e: ZipException) {
        throw IOException(WRONG_FORMAT, e)
    }

    private companion object {
        const val WRONG_FORMAT = "В этом файле нет рецептов"
    }
}
