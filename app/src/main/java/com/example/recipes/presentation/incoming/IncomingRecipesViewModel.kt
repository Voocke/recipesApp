package com.example.recipes.presentation.incoming

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.sync.RecipeArchive
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

sealed interface IncomingRecipes {
    data class Found(val titles: List<String>, val file: File) : IncomingRecipes
    data class Added(val count: Int) : IncomingRecipes
    data class Failed(val reason: String) : IncomingRecipes
}

/** Recipes from a file that another app asked to open. */
@HiltViewModel
class IncomingRecipesViewModel @Inject constructor(
    private val archive: RecipeArchive
) : ViewModel() {

    private val _state = MutableStateFlow<IncomingRecipes?>(null)
    val state: StateFlow<IncomingRecipes?> = _state.asStateFlow()

    fun open(uri: Uri) = update {
        val file = archive.fetch(uri)
        IncomingRecipes.Found(archive.readTitles(file), file)
    }

    fun add(file: File) {
        // Closes the question at once, so that a second tap can't add the recipes again
        _state.value = null
        update { IncomingRecipes.Added(archive.import(file)) }
    }

    fun dismiss() {
        _state.value = null
    }

    private fun update(action: suspend () -> IncomingRecipes) {
        viewModelScope.launch {
            _state.value = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                IncomingRecipes.Failed(e.localizedMessage ?: "Неизвестная ошибка")
            }
        }
    }
}
