package com.example.recipes.presentation.settings

import android.app.Activity
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.activity.result.ActivityResult
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.repository.RecipeRepository
import com.example.recipes.data.sync.RecipeArchive
import com.example.recipes.data.sync.RecipeSharing
import com.example.recipes.data.sync.google.DriveClient
import com.example.recipes.data.sync.google.GoogleAccess
import com.example.recipes.data.sync.google.SignInNeededException
import com.example.recipes.data.sync.google.SyncManager
import com.example.recipes.data.sync.google.SyncState
import com.example.recipes.data.sync.google.describeGoogleError
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val googleAccess: GoogleAccess,
    private val drive: DriveClient,
    private val syncManager: SyncManager
) : ViewModel() {

    val syncState: StateFlow<SyncState> = syncManager.state

    /** Google's sign-in window that the screen has to show. */
    private val _signInWindow = MutableStateFlow<PendingIntent?>(null)
    val signInWindow: StateFlow<PendingIntent?> = _signInWindow.asStateFlow()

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

    fun signIn() = runTask("Не получилось войти", ::describeGoogleError) {
        val result = googleAccess.signIn()
        if (result.hasResolution()) {
            _signInWindow.value = result.pendingIntent
        } else {
            connect(result)
        }
        null
    }

    fun onSignInWindowShown() {
        _signInWindow.value = null
    }

    fun onSignInWindowClosed(result: ActivityResult) {
        // The user has changed their mind, this is not an error
        if (result.resultCode == Activity.RESULT_CANCELED && result.data == null) return
        runTask("Не получилось войти", ::describeGoogleError) {
            try {
                connect(googleAccess.readSignInResult(result.data))
            } catch (e: ApiException) {
                if (e.statusCode != CommonStatusCodes.CANCELED) throw e
            }
            null
        }
    }

    fun signOut() = syncManager.disconnect()

    fun syncNow() = syncManager.syncNow()

    private suspend fun connect(result: AuthorizationResult) {
        val token = result.accessToken ?: throw SignInNeededException()
        val email = withContext(Dispatchers.IO) { drive.accountEmail(token) }
        syncManager.connect(email)
    }

    /** Shows progress while [task] runs, then the message it returns. */
    private fun runTask(
        errorTitle: String,
        describeError: (Exception) -> String = { it.localizedMessage ?: "неизвестная ошибка" },
        task: suspend () -> String?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _message.value = task()
                _isError.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _isError.value = true
                _message.value = "$errorTitle: ${describeError(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
