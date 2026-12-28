package com.example.recipes.presentation.detail

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipes.data.local.relations.RecipeFullDetails
import com.example.recipes.data.sync.RecipeSharing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class ShareViewModel @Inject constructor(private val sharing: RecipeSharing) : ViewModel() {

    fun shareText(context: Context, text: String, photoPath: String?) {
        context.startActivity(sharing.shareText(text, photoPath))
    }

    fun shareFile(context: Context, details: RecipeFullDetails) {
        // Bookmarks and check marks are personal. The new time puts the recipe first in the other person's list
        val sharedDetails = details.copy(
            recipe = details.recipe.copy(isFavorite = false, createdAt = System.currentTimeMillis()),
            ingredients = details.ingredients.map { it.copy(isChecked = false) }
        )
        viewModelScope.launch {
            try {
                context.startActivity(sharing.shareFile(listOf(sharedDetails), details.recipe.title))
            } catch (e: IOException) {
                Toast.makeText(context, "Не получилось создать файл", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
