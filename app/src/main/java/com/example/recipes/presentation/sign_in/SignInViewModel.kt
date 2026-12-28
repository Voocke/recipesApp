package com.example.recipes.presentation.sign_in

import android.app.Activity
import android.app.PendingIntent
import androidx.activity.result.ActivityResult
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.sync.google.DriveClient
import com.example.recipes.data.sync.google.GoogleAccess
import com.example.recipes.data.sync.google.SignInNeededException
import com.example.recipes.data.sync.google.SyncManager
import com.example.recipes.data.sync.google.describeGoogleError
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * @param isRunning True from the tap on the button until the end, also while Google's window is open.
 * @param window Google's window that the screen has to show.
 */
data class SignInState(
    val isRunning: Boolean = false,
    val error: String? = null,
    val window: PendingIntent? = null
)

/** Connects a Google account. After that [SyncManager.state] has its email. */
@HiltViewModel
class SignInViewModel @Inject constructor(
    private val googleAccess: GoogleAccess,
    private val drive: DriveClient,
    private val syncManager: SyncManager
) : ViewModel() {

    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    fun signIn() = runTask {
        val result = googleAccess.signIn()
        if (result.hasResolution()) {
            _state.update { it.copy(window = result.pendingIntent) }
        } else {
            connect(result)
        }
    }

    fun onWindowShown() {
        _state.update { it.copy(window = null) }
    }

    fun onWindowClosed(result: ActivityResult) {
        // The user has changed their mind, this is not an error
        if (result.resultCode == Activity.RESULT_CANCELED && result.data == null) {
            _state.update { it.copy(isRunning = false) }
            return
        }
        runTask {
            try {
                connect(googleAccess.readSignInResult(result.data))
            } catch (e: ApiException) {
                if (e.statusCode != CommonStatusCodes.CANCELED) throw e
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    private suspend fun connect(result: AuthorizationResult) {
        val token = result.accessToken ?: throw SignInNeededException()
        val email = withContext(Dispatchers.IO) { drive.accountEmail(token) }
        syncManager.connect(email)
    }

    private fun runTask(task: suspend () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isRunning = true, error = null) }
            try {
                task()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = "Не получилось войти: ${describeGoogleError(e)}") }
            } finally {
                // With Google's window the sign-in goes on until the window is closed
                _state.update { it.copy(isRunning = it.window != null) }
            }
        }
    }
}
