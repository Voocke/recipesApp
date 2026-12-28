package com.example.recipes.data.sync.google

import android.content.Context
import com.example.recipes.data.repository.RecipeRepository
import com.example.recipes.data.sync.NewerFormatException
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton

private const val KEY_EMAIL = "email"
private const val KEY_LAST_SYNC = "last_sync"

/** Several edits in a row are sent together. */
private const val CHANGES_DELAY_MS = 5_000L

/** How old the last sync must be to look for changes when the app is opened again. */
private const val STALE_AFTER_MS = 5 * 60_000L

/**
 * @param email Connected Google account, null if synchronization is off.
 * @param lastSyncAt Null if there was no successful sync yet.
 * @param needsSignIn Google no longer gives access, for example because it has expired.
 */
data class SyncState(
    val email: String? = null,
    val lastSyncAt: Long? = null,
    val isRunning: Boolean = false,
    val error: String? = null,
    val needsSignIn: Boolean = false
)

/** Decides when to synchronize and remembers the connected account. */
@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext context: Context,
    private val repository: RecipeRepository,
    private val access: GoogleAccess,
    private val driveSync: DriveSync
) {
    private val preferences = context.getSharedPreferences("sync", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    private val _state = MutableStateFlow(
        SyncState(
            email = preferences.getString(KEY_EMAIL, null),
            lastSyncAt = preferences.getLong(KEY_LAST_SYNC, 0L).takeIf { it > 0L }
        )
    )
    val state: StateFlow<SyncState> = _state.asStateFlow()

    /** Synchronizes now and after every change, while the app is running and an account is connected. */
    @OptIn(FlowPreview::class)
    fun start() {
        scope.launch {
            _state.map { it.email }.distinctUntilChanged().collectLatest { email ->
                if (email != null) {
                    repository.observeChanges().debounce(CHANGES_DELAY_MS).collect { sync() }
                }
            }
        }
    }

    suspend fun connect(email: String) {
        // Waits for a running sync, which may belong to the previous account
        mutex.withLock {
            // Recipes deleted without this account were deleted only from the device, so Drive must bring them back.
            // When the same account only renews its access, its deletions still have to get to Drive
            if (_state.value.email != email) repository.forgetDeletions()
            preferences.edit().putString(KEY_EMAIL, email).remove(KEY_LAST_SYNC).apply()
            _state.value = SyncState(email = email)
        }
        syncNow()
    }

    /** Recipes stay both on the device and on Drive. */
    fun disconnect() {
        preferences.edit().clear().apply()
        _state.value = SyncState()
    }

    fun syncNow() {
        scope.launch { sync() }
    }

    /** Brings changes from other devices when the user returns to the app. */
    fun syncIfStale() {
        val lastSyncAt = _state.value.lastSyncAt ?: return
        if (System.currentTimeMillis() - lastSyncAt > STALE_AFTER_MS) syncNow()
    }

    private suspend fun sync() = mutex.withLock {
        val email = _state.value.email ?: return@withLock
        updateIfConnected(email) { it.copy(isRunning = true, error = null, needsSignIn = false) }
        try {
            syncWithValidToken(email)
            val now = System.currentTimeMillis()
            updateIfConnected(email) { it.copy(lastSyncAt = now) }
            if (_state.value.email == email) preferences.edit().putLong(KEY_LAST_SYNC, now).apply()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Without a connection signing in again doesn't help
            val needsSignIn = e is SignInNeededException ||
                e is ApiException && e.statusCode != CommonStatusCodes.NETWORK_ERROR
            updateIfConnected(email) { it.copy(error = describeGoogleError(e), needsSignIn = needsSignIn) }
        } finally {
            updateIfConnected(email) { it.copy(isRunning = false) }
        }
    }

    private suspend fun syncWithValidToken(email: String) {
        val token = access.getToken(email)
        try {
            driveSync.sync(token)
        } catch (e: DriveException) {
            if (e.code != HttpURLConnection.HTTP_UNAUTHORIZED) throw e
            access.forgetToken(token)
            driveSync.sync(access.getToken(email))
        }
    }

    /** The account may be disconnected or changed while a sync is running. */
    private fun updateIfConnected(email: String, change: (SyncState) -> SyncState) {
        _state.update { if (it.email == email) change(it) else it }
    }
}

fun describeGoogleError(error: Exception): String = when {
    error is SignInNeededException -> "Google просит войти ещё раз"
    error is ApiException && error.statusCode == CommonStatusCodes.DEVELOPER_ERROR ->
        "Google не узнал приложение. Проверьте имя пакета и SHA-1 в Google Cloud"
    error is ApiException && error.statusCode == CommonStatusCodes.NETWORK_ERROR -> "Нет связи с Google"
    error is ApiException -> "Ошибка Google ${error.statusCode}: ${error.message}"
    error is DriveException && error.reason == "storageQuotaExceeded" -> "На Google Диске закончилось место"
    error is DriveException && error.reason == "accessNotConfigured" -> "В Google Cloud не включён Google Drive API"
    error is DriveException -> "Google Диск ответил ошибкой ${error.code}" + error.reason?.let { " ($it)" }.orEmpty()
    error is NewerFormatException -> "Рецепты на Диске от более новой версии. Обновите приложение на этом телефоне"
    error is IOException -> "Нет связи с Google Диском"
    else -> error.localizedMessage ?: "Неизвестная ошибка"
}
