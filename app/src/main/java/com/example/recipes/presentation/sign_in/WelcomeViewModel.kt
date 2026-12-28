package com.example.recipes.presentation.sign_in

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.recipes.data.sync.google.SyncManager
import com.example.recipes.data.sync.google.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

private const val KEY_ANSWERED = "answered"

/** Decides whether to offer signing in. The offer is made only once, at the first launch. */
@HiltViewModel
class WelcomeViewModel @Inject constructor(
    @ApplicationContext context: Context,
    syncManager: SyncManager
) : ViewModel() {

    private val preferences = context.getSharedPreferences("welcome", Context.MODE_PRIVATE)

    val syncState: StateFlow<SyncState> = syncManager.state

    private val _isVisible = MutableStateFlow(!preferences.getBoolean(KEY_ANSWERED, false))
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    init {
        // Already signed in through the settings: there is nothing to offer, even after signing out later
        if (syncManager.state.value.email != null) close()
    }

    fun close() {
        preferences.edit().putBoolean(KEY_ANSWERED, true).apply()
        _isVisible.value = false
    }
}
