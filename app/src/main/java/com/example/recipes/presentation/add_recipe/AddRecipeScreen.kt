package com.example.recipes.presentation.add_recipe

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DinnerDining
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.recipes.presentation.detail.formatDifficulty
import com.example.recipes.ui.components.CategoryChip
import com.example.recipes.ui.components.CraftDialog
import com.example.recipes.ui.components.DashedCard
import com.example.recipes.ui.components.ScotchTape
import com.example.recipes.ui.components.StepperButton
import com.example.recipes.ui.components.dashedBorder
import com.example.recipes.ui.components.tablecloth
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.StickerYellow
import com.example.recipes.ui.theme.accentColor

private val DifficultyLevels = listOf("Легко", "Средне", "Сложно")
private const val CHIPS_IN_ROW = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeScreen(
    recipeId: Long? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onRecipeDeleted: () -> Unit = onNavigateBack,
    viewModel: AddRecipeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    var showAddCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmationDialog by rememberSaveable { mutableStateOf(false) }
    var showUnsavedChangesDialog by rememberSaveable { mutableStateOf(false) }

    val isFinished = uiState.isSuccess || uiState.isDeleted
    val hasUnsavedChanges = !isFinished && viewModel.hasUnsavedChanges(uiState)
    fun handleBack() {
        when {
            // Leaving now would cancel the save
            uiState.isSaving -> Unit
            hasUnsavedChanges -> showUnsavedChangesDialog = true
            else -> onNavigateBack()
        }
    }
    BackHandler(enabled = uiState.isSaving || hasUnsavedChanges) { handleBack() }

    LaunchedEffect(recipeId) {
        if (recipeId != null && recipeId > 0L) {
            viewModel.loadRecipe(recipeId)
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onRecipeDeleted()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImagePicked(uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PaperCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.editingRecipeId != null) "Редактировать рецепт" else "Новый рецепт",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = InkDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { handleBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = InkDark
                        )
                    }
                },
                actions = {
                    // Delete button in edit mode
                    if (uiState.editingRecipeId != null) {
                        IconButton(onClick = { showDeleteConfirmationDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Удалить рецепт",
                                tint = accentColor
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PaperCream
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .tablecloth()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Photo Zone: Dashed card with scotch tape at corners
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                DashedCard(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    backgroundColor = BakedMilk,
                    borderColor = DottedBorderColor,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    if (!uiState.imagePath.isNullOrBlank()) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = uiState.imagePath,
                                contentDescription = "Фото блюда",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Изменить фото",
                                    fontFamily = HandwrittenFamily,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddAPhoto,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Добавить фото блюда",
                                fontFamily = HandwrittenFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkDark
                            )
                            Text(
                                text = "Нажмите, чтобы выбрать из галереи",
                                fontFamily = HandwrittenFamily,
                                fontSize = 16.sp,
                                color = InkWashed
                            )
                        }
                    }
                }

                // Scotch tape on corners
                ScotchTape(
                    rotationDegrees = -25f,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-8).dp, y = (-6).dp)
                        .size(52.dp, 16.dp)
                )

                ScotchTape(
                    rotationDegrees = 25f,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-6).dp)
                        .size(52.dp, 16.dp)
                )
            }

            // 2. Title Field: "Recipe title..." with counter "0/80"
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Название рецепта...",
                        fontFamily = HandwrittenFamily,
                        fontSize = 20.sp,
                        color = InkWashed
                    )
                },
                supportingText = {
                    Text(
                        text = uiState.charCount,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontFamily = HandwrittenFamily,
                        fontSize = 16.sp,
                        color = InkWashed
                    )
                },
                textStyle = TextStyle(
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InkDark
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = DottedBorderColor,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // 3. Time, servings and difficulty
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetadataCard(
                    icon = Icons.Outlined.Timer,
                    label = "Время",
                    value = "${uiState.cookingTime} мин",
                    decreaseDescription = "Меньше времени",
                    increaseDescription = "Больше времени",
                    onDecrease = { viewModel.updateTime(uiState.cookingTime - 5) },
                    onIncrease = { viewModel.updateTime(uiState.cookingTime + 5) },
                    canDecrease = uiState.cookingTime > 0,
                    modifier = Modifier.weight(1f)
                )

                MetadataCard(
                    icon = Icons.Outlined.People,
                    label = "Порции",
                    value = "${uiState.servings}",
                    decreaseDescription = "Меньше порций",
                    increaseDescription = "Больше порций",
                    onDecrease = { viewModel.updateServings(uiState.servings - 1) },
                    onIncrease = { viewModel.updateServings(uiState.servings + 1) },
                    canDecrease = uiState.servings > 1,
                    modifier = Modifier.weight(1f)
                )

                val difficulty = formatDifficulty(uiState.difficulty)
                val level = DifficultyLevels.indexOf(difficulty).coerceAtLeast(0)
                MetadataCard(
                    icon = Icons.Outlined.DinnerDining,
                    label = "Сложность",
                    value = difficulty,
                    decreaseDescription = "Проще",
                    increaseDescription = "Сложнее",
                    onDecrease = { viewModel.updateDifficulty(DifficultyLevels[level - 1]) },
                    onIncrease = { viewModel.updateDifficulty(DifficultyLevels[level + 1]) },
                    canDecrease = level > 0,
                    canIncrease = level < DifficultyLevels.lastIndex,
                    modifier = Modifier.weight(1f)
                )
            }

            // 4A. Block «Meal Type» (Приём пищи: Завтрак / Обед / Ужин)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Приём пищи",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealTypeOptions.forEach { meal ->
                        CategoryChip(
                            category = meal,
                            isSelected = uiState.mealType.equals(meal, ignoreCase = true),
                            onClick = { viewModel.selectMealType(meal) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4B. Block «Category»: standard and custom categories, and a button to add one
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Категория блюда",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkDark
                )

                val allCategories = remember(uiState.customCategories) {
                    (DefaultCategoryOptions + uiState.customCategories).distinct()
                }

                // The last cell, null, is the button that adds a category
                (allCategories + null).chunked(CHIPS_IN_ROW).forEach { rowCategories ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowCategories.forEach { category ->
                            if (category == null) {
                                AddCategoryButton(
                                    onClick = { showAddCategoryDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                CategoryChip(
                                    category = category,
                                    isSelected = uiState.category.equals(category, ignoreCase = true),
                                    onClick = { viewModel.selectCategory(category) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        // Keeps the chips of an incomplete row as wide as the others
                        repeat(CHIPS_IN_ROW - rowCategories.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 5. Block «Ingredients»: count badge, list with checkboxes, button to add a line
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ингредиенты",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkDark
                    )

                    val ingredientCount = uiState.ingredients.count { it.isNotBlank() }
                    if (ingredientCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$ingredientCount",
                                fontFamily = HandwrittenFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = accentColor
                            )
                        }
                    }
                }

                // Dynamic Ingredient lines
                uiState.ingredients.forEachIndexed { index, ingredient ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = false,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                uncheckedColor = DottedBorderColor
                            ),
                            modifier = Modifier.size(36.dp)
                        )

                        OutlinedTextField(
                            value = ingredient,
                            onValueChange = { viewModel.updateIngredient(index, it) },
                            placeholder = {
                                Text(
                                    text = "например, 200 г муки",
                                    fontFamily = HandwrittenFamily,
                                    fontSize = 16.sp,
                                    color = InkWashed
                                )
                            },
                            textStyle = TextStyle(
                                fontFamily = HandwrittenFamily,
                                fontSize = 18.sp,
                                color = InkDark
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = DottedBorderColor,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { viewModel.removeIngredient(index) }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Удалить строку",
                                tint = InkWashed
                            )
                        }
                    }
                }

                AddLineButton(text = "Добавить строку", onClick = viewModel::addIngredientLine)
            }

            // 6. Block «Method»: numbered steps, button to add a step
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Способ приготовления",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkDark
                )

                // Dynamic Step lines
                uiState.steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 14.dp, end = 8.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                color = Color.White,
                                fontFamily = HandwrittenFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        OutlinedTextField(
                            value = step,
                            onValueChange = { viewModel.updateStep(index, it) },
                            placeholder = {
                                Text(
                                    text = "Опишите шаг ${index + 1}...",
                                    fontFamily = HandwrittenFamily,
                                    fontSize = 16.sp,
                                    color = InkWashed
                                )
                            },
                            textStyle = TextStyle(
                                fontFamily = HandwrittenFamily,
                                fontSize = 18.sp,
                                color = InkDark
                            ),
                            singleLine = false,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = DottedBorderColor,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { viewModel.removeStep(index) },
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Удалить шаг",
                                tint = InkWashed
                            )
                        }
                    }
                }

                AddLineButton(text = "Добавить шаг", onClick = viewModel::addStepLine)
            }

            // 7. Block «Notes»: Notes input field
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Заметки",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkDark
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(10.dp))
                        .background(StickerYellow, RoundedCornerShape(10.dp))
                        .border(1.dp, DottedBorderColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                ) {
                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = { viewModel.updateNotes(it) },
                        placeholder = {
                            Text(
                                text = "Секреты шефа, советы, подача...",
                                fontFamily = HandwrittenFamily,
                                fontSize = 18.sp,
                                color = InkWashed
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = HandwrittenFamily,
                            fontSize = 18.sp,
                            color = InkDark
                        ),
                        singleLine = false,
                        minLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 8. Save Recipe Primary Button
            Button(
                onClick = { viewModel.saveRecipe() },
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                )
            ) {
                Text(
                    text = when {
                        uiState.isSaving -> "Сохранение..."
                        uiState.editingRecipeId != null && !uiState.isDraft -> "Сохранить изменения"
                        else -> "Сохранить рецепт"
                    },
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }

            // 9. Delete Recipe Button (in edit mode)
            if (uiState.editingRecipeId != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirmationDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = accentColor
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Удалить рецепт",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showUnsavedChangesDialog) {
        val savesAsDraft = uiState.editingRecipeId == null || uiState.isDraft

        CraftDialog(
            title = "Сохранить изменения?",
            confirmText = if (savesAsDraft) "В черновик" else "Сохранить",
            onConfirm = {
                showUnsavedChangesDialog = false
                viewModel.saveRecipe(isDraft = savesAsDraft)
            },
            onDismiss = { showUnsavedChangesDialog = false },
            discardText = "Не сохранять",
            onDiscard = {
                showUnsavedChangesDialog = false
                onNavigateBack()
            }
        ) {
            Text(
                if (savesAsDraft) {
                    "Рецепт ещё не сохранён. Можно оставить его как черновик и дописать позже."
                } else {
                    "Вы изменили рецепт, но не сохранили изменения."
                }
            )
        }
    }

    if (showDeleteConfirmationDialog) {
        CraftDialog(
            title = "Удалить рецепт?",
            confirmText = "Удалить",
            onConfirm = {
                showDeleteConfirmationDialog = false
                viewModel.deleteRecipe()
            },
            onDismiss = { showDeleteConfirmationDialog = false }
        ) {
            Text("Вы действительно хотите удалить рецепт «${uiState.title.ifBlank { "Без названия" }}»?\n\nЭто действие нельзя будет отменить.")
        }
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onAdd = { category ->
                viewModel.addCustomCategory(category)
                showAddCategoryDialog = false
            },
            onDismiss = { showAddCategoryDialog = false }
        )
    }
}

@Composable
private fun AddCategoryDialog(onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }

    CraftDialog(
        title = "Новая категория",
        confirmText = "Добавить",
        onConfirm = { onAdd(name) },
        onDismiss = onDismiss,
        confirmEnabled = name.isNotBlank()
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = {
                Text(
                    text = "например, Заготовки",
                    fontFamily = HandwrittenFamily,
                    fontSize = 16.sp,
                    color = InkWashed
                )
            },
            textStyle = TextStyle(
                fontFamily = HandwrittenFamily,
                fontSize = 18.sp,
                color = InkDark
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (name.isNotBlank()) onAdd(name) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = DottedBorderColor,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Card that shows a recipe parameter and changes it with two buttons. */
@Composable
private fun MetadataCard(
    icon: ImageVector,
    label: String,
    value: String,
    decreaseDescription: String,
    increaseDescription: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrease: Boolean = true,
    canIncrease: Boolean = true
) {
    Column(
        modifier = modifier
            .background(BakedMilk, RoundedCornerShape(12.dp))
            .border(1.dp, DottedBorderColor, RoundedCornerShape(12.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Above the label, because a long label needs the whole width of the card
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontFamily = HandwrittenFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = InkWashed
        )
        Text(
            text = value,
            fontFamily = HandwrittenFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = InkDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StepperButton(
                icon = Icons.Default.Remove,
                description = decreaseDescription,
                onClick = onDecrease,
                enabled = canDecrease
            )
            StepperButton(
                icon = Icons.Default.Add,
                description = increaseDescription,
                onClick = onIncrease,
                enabled = canIncrease
            )
        }
    }
}

/** Dashed button under a list that adds one more line to it. */
@Composable
private fun AddLineButton(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .dashedBorder(
                color = DottedBorderColor,
                strokeWidth = 1.5.dp,
                cornerRadius = 10.dp
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            fontFamily = HandwrittenFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = accentColor
        )
    }
}

/** Chip-sized button that adds a custom category. */
@Composable
private fun AddCategoryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Добавить категорию",
            tint = accentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "Своя",
            fontFamily = HandwrittenFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            color = accentColor
        )
    }
}
