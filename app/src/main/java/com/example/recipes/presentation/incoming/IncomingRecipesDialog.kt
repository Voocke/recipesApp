package com.example.recipes.presentation.incoming

import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.recipes.ui.components.CraftDialog

private const val MAX_TITLES = 5

/** Asks before adding recipes from a received file. */
@Composable
fun IncomingRecipesDialog(viewModel: IncomingRecipesViewModel) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    when (val current = state) {
        null -> Unit

        is IncomingRecipes.Found -> CraftDialog(
            title = if (current.titles.size == 1) "Добавить рецепт?" else "Добавить рецепты?",
            confirmText = "Добавить",
            onConfirm = { viewModel.add(current.file) },
            onDismiss = viewModel::dismiss
        ) {
            Text(describeTitles(current.titles))
        }

        is IncomingRecipes.Added -> LaunchedEffect(current) {
            val message = when (current.count) {
                0 -> "Эти рецепты у вас уже есть"
                1 -> "Рецепт добавлен"
                else -> "Добавлено рецептов: ${current.count}"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.dismiss()
        }

        is IncomingRecipes.Failed -> CraftDialog(
            title = "Не получилось открыть файл",
            confirmText = "Понятно",
            onConfirm = viewModel::dismiss,
            onDismiss = viewModel::dismiss
        ) {
            Text(current.reason)
        }
    }
}

private fun describeTitles(titles: List<String>): String {
    val shown = titles.take(MAX_TITLES).joinToString("\n") { "«$it»" }
    val hiddenCount = titles.size - MAX_TITLES
    return if (hiddenCount > 0) "$shown\nи ещё $hiddenCount" else shown
}
