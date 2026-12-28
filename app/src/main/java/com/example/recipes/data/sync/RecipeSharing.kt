package com.example.recipes.data.sync

import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.recipes.MainActivity
import com.example.recipes.data.local.relations.RecipeFullDetails
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private val ForbiddenInFileName = Regex("""[^\p{L}\p{N} _-]""")
private const val MAX_FILE_NAME_LENGTH = 60

/** Prepares the system "Share" window for recipes. */
@Singleton
class RecipeSharing @Inject constructor(
    @ApplicationContext private val context: Context,
    private val archive: RecipeArchive
) {

    /** A file that this app opens on another phone. */
    suspend fun shareFile(recipes: List<RecipeFullDetails>, name: String): Intent = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "shared")
        folder.mkdirs()
        // Not deleted right after sending: the other app may still be reading the file
        val dayAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
        folder.listFiles()?.filter { it.lastModified() < dayAgo }?.forEach { it.delete() }

        val fileName = name.replace(ForbiddenInFileName, "").trim().take(MAX_FILE_NAME_LENGTH).ifEmpty { "Рецепт" }
        val file = File(folder, "$fileName.zip")
        file.outputStream().use { archive.write(recipes, it) }
        chooser(Intent(Intent.ACTION_SEND).setType("application/zip").withFile(uriFor(file)))
    }

    /** Text that anyone can read, with the photo if there is one. */
    fun shareText(text: String, photoPath: String?): Intent {
        val intent = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, text)
        val photo = photoPath?.let { File(it) }?.takeIf { it.isFile }
        return chooser(
            if (photo != null) intent.setType("image/jpeg").withFile(uriFor(photo)) else intent.setType("text/plain")
        )
    }

    private fun uriFor(file: File): Uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)

    private fun Intent.withFile(uri: Uri): Intent = apply {
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    private fun chooser(intent: Intent): Intent =
        Intent.createChooser(intent, null)
            // This app opens such files too, but there is no point in sending a recipe to itself
            .putExtra(
                Intent.EXTRA_EXCLUDE_COMPONENTS,
                arrayOf(ComponentName(context, MainActivity::class.java))
            )
}
