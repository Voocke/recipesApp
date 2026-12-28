package com.example.recipes.presentation.shopping

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.recipes.data.local.entities.ShoppingItem
import com.example.recipes.domain.IngredientLine
import com.example.recipes.ui.components.CraftBottomBar
import com.example.recipes.ui.components.CraftNavItem
import com.example.recipes.ui.components.GlassSnackbarHost
import com.example.recipes.ui.components.IngredientRow
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.ScriptBody
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.Terracotta
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    onNavigateBack: () -> Unit,
    onRecipesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShoppingListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = remember { HazeState() }

    fun removeWithUndo(items: List<ShoppingItem>, message: String) {
        viewModel.remove(items)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Вернуть",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.restore(items)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PaperCream,
        snackbarHost = { GlassSnackbarHost(snackbarHostState, hazeState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Покупки", style = ScriptTitle, color = InkDark) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = InkDark
                        )
                    }
                },
                actions = {
                    if (uiState.checkedItems.isNotEmpty()) {
                        TextButton(
                            onClick = { removeWithUndo(uiState.checkedItems, "Купленное убрано") }
                        ) {
                            Text(text = "Убрать купленное", style = ScriptLabel, color = Terracotta)
                        }
                    }
                    if (uiState.shareText.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, uiState.shareText)
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "Поделиться списком покупок")
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Поделиться списком",
                                tint = InkDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperCream)
            )
        },
        bottomBar = {
            CraftBottomBar(
                currentRoute = CraftNavItem.Shopping.route,
                onNavigate = { route ->
                    when (route) {
                        CraftNavItem.Shopping.route -> Unit
                        CraftNavItem.Settings.route -> onSettingsClick()
                        else -> onRecipesClick()
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .padding(paddingValues)
        ) {
            AddItemField(
                onAdd = viewModel::add,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            if (uiState.items.isEmpty()) {
                if (!uiState.isLoading) EmptyShoppingList()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 4.dp, end = 4.dp, bottom = 16.dp)
                ) {
                    items(items = uiState.items, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier.animateItem(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IngredientRow(
                                line = remember(item.text) { IngredientLine.parse(item.text) },
                                isChecked = item.isChecked,
                                onCheckedChange = { viewModel.setChecked(item, it) },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { removeWithUndo(listOf(item), "Удалено: ${item.text}") }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Удалить: ${item.text}",
                                    tint = InkWashed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddItemField(onAdd: (String) -> Unit, modifier: Modifier = Modifier) {
    var text by rememberSaveable { mutableStateOf("") }

    fun submit() {
        if (text.isBlank()) return
        onAdd(text)
        text = ""
    }

    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = "Например, 1 л молока", style = ScriptBody, color = InkWashed) },
        trailingIcon = {
            IconButton(onClick = { submit() }, enabled = text.isNotBlank()) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Добавить в список")
            }
        },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkDark),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { submit() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Terracotta,
            unfocusedBorderColor = DottedBorderColor,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTrailingIconColor = Terracotta,
            unfocusedTrailingIconColor = Terracotta,
            cursorColor = Terracotta
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun EmptyShoppingList() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = null,
                tint = Terracotta,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Покупать пока нечего", style = ScriptTitle, color = InkDark)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Откройте рецепт и нажмите «В список покупок» или впишите продукт выше",
                style = ScriptBody,
                color = InkDark,
                textAlign = TextAlign.Center
            )
        }
    }
}
