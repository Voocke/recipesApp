package com.example.recipes.presentation.detail

import android.graphics.Color as AndroidColor
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DinnerDining
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.recipes.presentation.home.formatCookingTime
import com.example.recipes.ui.components.GlassState
import com.example.recipes.ui.components.RecipeParamPill
import com.example.recipes.ui.components.StatusBarIcons
import com.example.recipes.ui.components.StickyNote
import com.example.recipes.ui.components.WavyCutShape
import com.example.recipes.ui.components.glass
import com.example.recipes.ui.components.glassSource
import com.example.recipes.ui.components.rememberGlassState
import com.example.recipes.ui.components.statusBarScrim
import com.example.recipes.ui.components.tablecloth
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.HeadlineLarge
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.TitleMedium
import com.example.recipes.ui.theme.accentColor

fun formatDifficulty(difficulty: String): String = when (difficulty.lowercase().trim()) {
    "easy", "легко", "простой" -> "Легко"
    "medium", "средне", "средний" -> "Средне"
    "hard", "сложно", "сложный" -> "Сложно"
    else -> difficulty
}

fun formatServings(count: Int): String {
    val rem10 = count % 10
    val rem100 = count % 100
    return when {
        rem100 in 11..19 -> "$count порций"
        rem10 == 1 -> "$count порция"
        rem10 in 2..4 -> "$count порции"
        else -> "$count порций"
    }
}

private val HeaderWavyShape = WavyCutShape(waveCount = 18, waveHeight = 12.dp)

/** Leaves room for the title under a tall photo. */
private const val MAX_PHOTO_SCREEN_SHARE = 0.7f

/** In dp. Keeps a panorama tall enough for the buttons over it. */
private const val MIN_PHOTO_HEIGHT = 160f

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onEditRecipe: () -> Unit = {},
    onStartCooking: (servings: Int) -> Unit = {},
    viewModel: RecipeDetailViewModel = hiltViewModel(),
    shareViewModel: ShareViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var showShareSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(recipeId) {
        viewModel.loadRecipe(recipeId)
    }

    val details = uiState.recipe

    // The recipe can disappear while it is open, if it was deleted on another device
    var wasShown by remember { mutableStateOf(false) }
    LaunchedEffect(details == null, uiState.isLoading) {
        if (details != null) {
            wasShown = true
        } else if (wasShown && !uiState.isLoading) {
            onNavigateBack()
        }
    }

    if (showShareSheet && details != null) {
        ShareSheet(
            hasPhoto = !details.recipe.imgPath.isNullOrBlank(),
            onShareText = {
                showShareSheet = false
                shareViewModel.shareText(context, viewModel.getShareText(), details.recipe.imgPath)
            },
            onShareFile = {
                showShareSheet = false
                shareViewModel.shareFile(context, details)
            },
            onDismiss = { showShareSheet = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PaperCream,
        bottomBar = {
            if (details != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = BakedMilk,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        // Dotted divider line
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                        ) {
                            drawLine(
                                color = DottedBorderColor,
                                start = Offset(0f, 1f),
                                end = Offset(size.width, 1f),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RecipeAction(
                                icon = Icons.Outlined.Edit,
                                description = "Редактировать рецепт",
                                onClick = onEditRecipe
                            )
                            RecipeAction(
                                icon = if (details.recipe.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                description = if (details.recipe.isFavorite) "Убрать из избранного" else "Добавить в избранное",
                                onClick = viewModel::toggleFavorite
                            )
                            RecipeAction(
                                icon = Icons.Outlined.Share,
                                description = "Поделиться рецептом",
                                onClick = { showShareSheet = true }
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading || details == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .tablecloth()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = accentColor)
            }
        } else {
            val recipe = details.recipe

            // The photo is as large as fits: full width, cropped only if that makes it too tall or too low
            var photoRatio by rememberSaveable(recipe.imgPath) { mutableStateOf<Float?>(null) }
            var isPhotoDark by rememberSaveable(recipe.imgPath) { mutableStateOf(false) }
            val window = LocalConfiguration.current
            val headerHeight by animateDpAsState(
                targetValue = photoRatio?.let { ratio ->
                    (window.screenWidthDp / ratio)
                        .coerceAtMost(window.screenHeightDp * MAX_PHOTO_SCREEN_SHARE)
                        .coerceAtLeast(MIN_PHOTO_HEIGHT)
                        .dp
                } ?: 260.dp,
                label = "headerHeight"
            )

            val scrollState = rememberScrollState()
            val density = LocalDensity.current
            val statusBarHeight = WindowInsets.statusBars.getTop(density)
            val isPhotoUnderStatusBar by remember(density, statusBarHeight) {
                derivedStateOf {
                    scrollState.value < with(density) { headerHeight.toPx() } - statusBarHeight
                }
            }
            StatusBarIcons(areWhite = isPhotoDark && isPhotoUnderStatusBar)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarScrim(isVisible = !isPhotoUnderStatusBar)
                    .tablecloth()
                    // No padding at the top: the photo goes under the transparent status bar
                    .padding(bottom = paddingValues.calculateBottomPadding())
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                    .verticalScroll(scrollState)
            ) {
                // 1. Header: Dish photo with custom WavyCutShape and a glass back button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(headerHeight)
                ) {
                    val photoGlassState = rememberGlassState()
                    val photoModifier = Modifier
                        .fillMaxSize()
                        .glassSource(photoGlassState)
                        .clip(HeaderWavyShape)
                        .background(BakedMilk)

                    if (!recipe.imgPath.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(recipe.imgPath)
                                .size(width = 1200, height = 1600)
                                // Pixels of hardware bitmaps can't be read to find out if the photo is dark
                                .allowHardware(false)
                                .crossfade(true)
                                .build(),
                            contentDescription = recipe.title,
                            contentScale = ContentScale.Crop,
                            onSuccess = { state ->
                                val photo = state.painter.intrinsicSize
                                if (photo.isSpecified && photo.height > 0f) photoRatio = photo.width / photo.height
                                isPhotoDark = state.result.drawable.isDarkAtTop()
                            },
                            modifier = photoModifier
                        )
                    } else {
                        Box(
                            modifier = photoModifier,
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.RestaurantMenu,
                                    contentDescription = null,
                                    tint = accentColor.copy(alpha = 0.45f),
                                    modifier = Modifier.size(60.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = recipe.category,
                                    fontFamily = HandwrittenFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = accentColor.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    PhotoButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        description = "Назад",
                        onClick = onNavigateBack,
                        glassState = photoGlassState,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Info Block: Title, Cuisine Badge, Source Subtitle, 3 Param Pills
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Cuisine & Category badges
                    val badges = remember(details) {
                        val list = mutableListOf<String>()
                        if (recipe.isDraft) {
                            list.add("Черновик")
                        }
                        if (recipe.category.isNotBlank()) {
                            list.add(recipe.category)
                        }
                        details.tags.forEach { tag ->
                            if (tag.name.isNotBlank() && list.none { it.equals(tag.name, ignoreCase = true) }) {
                                list.add(tag.name)
                            }
                        }
                        list
                    }

                    if (badges.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            badges.forEach { badgeText ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        // Opaque, because the tablecloth makes the text hard to read
                                        .background(PaperCream)
                                        .border(1.dp, DottedBorderColor, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontFamily = HandwrittenFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = accentColor
                                    )
                                }
                            }
                        }
                    }

                    // Handwritten style title
                    Text(
                        text = recipe.title,
                        style = HeadlineLarge,
                        color = InkDark
                    )

                    // Source subtitle in italics
                    if (!recipe.source.isNullOrBlank()) {
                        Text(
                            text = "от ${recipe.source}",
                            fontFamily = HandwrittenFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 18.sp,
                            color = InkWashed
                        )
                    }

                    // 3 Param Pills: TIME, SERVES, DIFFICULTY
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        formatCookingTime(recipe.cookingTime)?.let { cookingTime ->
                            RecipeParamPill(
                                icon = Icons.Outlined.Timer,
                                label = "Время",
                                value = cookingTime,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        RecipeParamPill(
                            icon = Icons.Outlined.People,
                            label = "Порции",
                            value = formatServings(recipe.servings),
                            modifier = Modifier.weight(1f)
                        )

                        RecipeParamPill(
                            icon = Icons.Outlined.DinnerDining,
                            label = "Сложность",
                            value = formatDifficulty(recipe.difficulty),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (details.steps.isNotEmpty()) {
                        Button(
                            onClick = { onStartCooking(uiState.servings) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = "Начать готовить", style = TitleMedium)
                        }
                    }
                }

                // 3. Block «Ingredients»: servings and checklist
                if (details.ingredients.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(22.dp))
                    IngredientsSection(
                        uiState = uiState,
                        onServingsChange = viewModel::changeServings,
                        onCheckedChange = viewModel::toggleIngredient,
                        onResetChecks = viewModel::uncheckAllIngredients,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 4. Block «Method»: Step-by-step instructions in numbered cards
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Способ приготовления",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = InkDark
                    )

                    details.steps.sortedBy { it.stepNumber }.forEach { step ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(1.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(BakedMilk)
                                .border(1.dp, DottedBorderColor, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${step.stepNumber}",
                                        color = Color.White,
                                        fontFamily = HandwrittenFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = step.instruction,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkDark,
                                    lineHeight = 22.sp,
                                    // Puts the first line at the center of the number
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Block «Notes»: Tilted yellow sticker with red pushpin
                if (!recipe.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Заметки шефа",
                            fontFamily = HandwrittenFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = InkDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        StickyNote(
                            noteText = recipe.notes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

/** Whether dark status bar icons would be hard to see over this photo. */
private fun Drawable.isDarkAtTop(): Boolean {
    val bitmap = (this as? BitmapDrawable)?.bitmap ?: return false
    val samples = 8
    var luminance = 0f
    for (row in 0 until samples) {
        for (column in 0 until samples) {
            val x = bitmap.width * column / samples
            val y = bitmap.height / 4 * row / samples
            luminance += AndroidColor.luminance(bitmap.getPixel(x, y))
        }
    }
    return luminance / (samples * samples) < 0.2f
}

/** Round glass button over the dish photo. */
@Composable
private fun PhotoButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    glassState: GlassState,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .glass(glassState, CircleShape)
            .size(42.dp)
    ) {
        Icon(imageVector = icon, contentDescription = description, tint = InkDark)
    }
}

@Composable
private fun RecipeAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = accentColor,
            modifier = Modifier.size(30.dp)
        )
    }
}
