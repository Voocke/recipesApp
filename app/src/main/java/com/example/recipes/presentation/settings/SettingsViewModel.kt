package com.example.recipes.presentation.settings

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.repository.RecipeRepository
import com.example.recipes.data.sync.RecipeArchive
import com.example.recipes.data.sync.RecipeSharing
import com.example.recipes.data.sync.google.SyncManager
import com.example.recipes.data.sync.google.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: RecipeRepository,
    private val archive: RecipeArchive,
    private val sharing: RecipeSharing,
    private val syncManager: SyncManager
) : ViewModel() {

    val syncState: StateFlow<SyncState> = syncManager.state

    private val _isLoading = MutableStateFlow(false)
    private val _message = MutableStateFlow<String?>(null)
    private val _isError = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.getRecentlyAdded(),
        _isLoading,
        _message,
        _isError
    ) { recipes, loading, message, isError ->
        SettingsUiState(
            recipeCount = recipes.size,
            isLoading = loading,
            message = message,
            isError = isError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun clearMessage() {
        _message.value = null
        _isError.value = false
    }

    /** Saves all recipes with photos to the file that the user has chosen. */
    fun exportToFile(contentResolver: ContentResolver, uri: Uri) = runTask("Не получилось сохранить") {
        withContext(Dispatchers.IO) {
            val output = contentResolver.openOutputStream(uri) ?: throw IOException("файл не открывается")
            output.use { archive.write(repository.getAllFullRecipes(), it) }
        }
        "Рецепты сохранены в файл"
    }

    fun importFromFile(uri: Uri) = runTask("Не получилось загрузить") {
        val count = archive.import(archive.fetch(uri))
        if (count == 0) "Все рецепты из файла у вас уже есть" else "Добавлено рецептов: $count"
    }

    fun shareRecipes(context: Context) = runTask("Не получилось создать файл") {
        context.startActivity(sharing.shareFile(repository.getAllFullRecipes(), "Книга рецептов"))
        null
    }

    fun signOut() = syncManager.disconnect()

    fun syncNow() = syncManager.syncNow()

    /** Shows progress while [task] runs, then the message it returns. */
    private fun runTask(errorTitle: String, task: suspend () -> String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _message.value = task()
                _isError.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _isError.value = true
                _message.value = "$errorTitle: ${e.localizedMessage ?: "неизвестная ошибка"}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
