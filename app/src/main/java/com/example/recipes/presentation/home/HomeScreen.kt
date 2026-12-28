package com.example.recipes.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.recipes.data.local.entities.Recipe
import com.example.recipes.ui.components.GlassMenu
import com.example.recipes.ui.components.GlassMenuButton
import com.example.recipes.ui.components.GlassSwitch
import com.example.recipes.ui.components.GlassTint
import com.example.recipes.ui.components.ScotchTape
import com.example.recipes.ui.components.dashedBorder
import com.example.recipes.ui.components.glass
import com.example.recipes.ui.components.glassSource
import com.example.recipes.ui.components.rememberGlassMenuState
import com.example.recipes.ui.components.rememberGlassState
import com.example.recipes.ui.components.statusBarScrim
import com.example.recipes.ui.components.tablecloth
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.accentColor

enum class ShowcaseSection {
    RECENTLY_OPENED,
    BOOKMARKS
}

/**
 * Lists that the glass switch at the bottom chooses between.
 *
 * @param shortTitle Fits on one line of the switch next to the add button.
 */
private enum class RecipeList(val title: String, val shortTitle: String) {
    ADDED("Недавно добавленные", "Добавленные"),
    OPENED("Недавно открытые", "Открытые")
}

/** Position of the list title in the grid, after the header, showcase, search, and categories. */
private const val LIST_TITLE_INDEX = 4

/**
 * Formats cooking time into craft compact text, e.g. "1 ч 10 мин", "20 мин".
 * Returns null when the time is not set.
 */
fun formatCookingTime(minutes: Int): String? {
    return when {
        minutes <= 0 -> null
        minutes >= 60 -> {
            val hours = minutes / 60
            val rem = minutes % 60
            if (rem > 0) "$hours ч $rem мин" else "$hours ч"
        }
        else -> "$minutes мин"
    }
}

/** Distance from the edges of the screen to the content. */
private val ScreenMargin = 16.dp

/** Distance between recipe cards. */
private val CardGap = 12.dp

private const val ALL_CATEGORIES = "Все категории"

/** Height of the glass switch at the bottom with the gaps around it. */
private val BottomSwitchSpace = 80.dp

private val GridCardShape = RoundedCornerShape(12.dp)
private val PhotoCornerShape = RoundedCornerShape(8.dp)
private val CategoryBadgeShape = RoundedCornerShape(6.dp)
private val PolaroidCardShape = RoundedCornerShape(8.dp)
private val PolaroidPhotoShape = RoundedCornerShape(4.dp)
private val TabShape = RoundedCornerShape(14.dp)
private val CardBorderColor = DottedBorderColor.copy(alpha = 0.6f)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onRecipeClick: (Long) -> Unit,
    onAddRecipeClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentList by rememberSaveable { mutableStateOf(RecipeList.ADDED) }
    var currentShowcaseSection by rememberSaveable { mutableStateOf(ShowcaseSection.RECENTLY_OPENED) }

    val focusManager = LocalFocusManager.current
    val categoryMenuState = rememberGlassMenuState()
    val glassState = rememberGlassState()
    val gridState = rememberLazyGridState()
    val recentlyOpenedListState = rememberLazyListState()
    val bookmarksListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val isScrolled by remember { derivedStateOf { gridState.canScrollBackward } }

    val currentShowcaseListState = when (currentShowcaseSection) {
        ShowcaseSection.RECENTLY_OPENED -> recentlyOpenedListState
        ShowcaseSection.BOOKMARKS -> bookmarksListState
    }

    LaunchedEffect(currentShowcaseSection) {
        currentShowcaseListState.scrollToItem(0)
    }

    Box(modifier = modifier) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PaperCream,
            bottomBar = {
                Row(
                    modifier = Modifier
                        .windowInsetsPadding(
                            WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                        )
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassSwitch(
                        options = RecipeList.entries.map { it.shortTitle },
                        selectedIndex = currentList.ordinal,
                        onSelect = { index ->
                            currentList = RecipeList.entries[index]
                            // Without this the grid keeps following the recipe that was on top
                            if (gridState.firstVisibleItemIndex > LIST_TITLE_INDEX) {
                                coroutineScope.launch { gridState.scrollToItem(LIST_TITLE_INDEX) }
                            }
                        },
                        glassState = glassState,
                        modifier = Modifier.weight(1f)
                    )
                    // As tall as the switch
                    FloatingActionButton(
                        onClick = onAddRecipeClick,
                        // Tinted so that the main action stays visible on the light page
                        modifier = Modifier.glass(glassState, CircleShape, tint = GlassTint.ACCENT),
                        containerColor = Color.Transparent,
                        contentColor = Color.White,
                        shape = CircleShape,
                        // A shadow would show through the glass
                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Добавить рецепт",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        ) { paddingValues ->
            val displayedRecipes = when (currentList) {
                RecipeList.ADDED -> uiState.recentlyAdded
                RecipeList.OPENED -> uiState.recentlyOpenedInCategory
            }

            val showcaseItems = remember(currentShowcaseSection, uiState.recentlyOpened, uiState.favorites, uiState.recentlyAdded) {
                when (currentShowcaseSection) {
                    ShowcaseSection.RECENTLY_OPENED -> {
                        if (uiState.recentlyOpened.isNotEmpty()) uiState.recentlyOpened else uiState.recentlyAdded.take(5)
                    }
                    ShowcaseSection.BOOKMARKS -> uiState.favorites
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarScrim(isVisible = isScrolled)
                    .glassSource(glassState)
                    .tablecloth()
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
                // Recipes scroll under the status bar and the glass switch, but the last ones can be raised above it
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding() + 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(CardGap),
                verticalArrangement = Arrangement.spacedBy(CardGap)
            ) {
                // 1. Top App Header
                item(span = { GridItemSpan(2) }, contentType = "header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RecipesBook",
                            modifier = Modifier.weight(1f),
                            fontFamily = HandwrittenFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = InkDark
                        )
                        IconButton(onClick = onSettingsClick) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Настройки",
                                tint = InkDark
                            )
                        }
                    }
                }

                // 2. Showcase Header with Sections for Recently Opened and Bookmarks
                item(span = { GridItemSpan(2) }, contentType = "showcase") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ScreenMargin)
                                .selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShowcaseTabButton(
                                title = "Недавние",
                                isSelected = currentShowcaseSection == ShowcaseSection.RECENTLY_OPENED,
                                count = uiState.recentlyOpened.size,
                                onClick = {
                                    if (currentShowcaseSection == ShowcaseSection.RECENTLY_OPENED) {
                                        coroutineScope.launch { recentlyOpenedListState.animateScrollToItem(0) }
                                    } else {
                                        currentShowcaseSection = ShowcaseSection.RECENTLY_OPENED
                                    }
                                }
                            )

                            ShowcaseTabButton(
                                title = "Избранное",
                                isSelected = currentShowcaseSection == ShowcaseSection.BOOKMARKS,
                                count = uiState.favorites.size,
                                onClick = {
                                    if (currentShowcaseSection == ShowcaseSection.BOOKMARKS) {
                                        coroutineScope.launch { bookmarksListState.animateScrollToItem(0) }
                                    } else {
                                        currentShowcaseSection = ShowcaseSection.BOOKMARKS
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (showcaseItems.isEmpty() && uiState.isLoading) {
                            // About as tall as the cards, so that the page doesn't jump when they load
                            Spacer(modifier = Modifier.height(215.dp))
                        } else if (showcaseItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = ScreenMargin)
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .dashedBorder(
                                        color = DottedBorderColor,
                                        strokeWidth = 1.5.dp,
                                        cornerRadius = 12.dp
                                    )
                                    .background(BakedMilk.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (currentShowcaseSection == ShowcaseSection.RECENTLY_OPENED) {
                                        "Здесь появятся недавно открытые рецепты"
                                    } else {
                                        "Добавляйте рецепты в избранное, чтобы они были под рукой"
                                    },
                                    fontFamily = HandwrittenFamily,
                                    fontSize = 16.sp,
                                    color = InkWashed,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            // Horizontal LazyRow of Polaroid cards
                            LazyRow(
                                state = currentShowcaseListState,
                                // No fixed height: the cards grow with the system font size
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = ScreenMargin, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(
                                    items = showcaseItems,
                                    key = { "${currentShowcaseSection.name}_${it.recipe.rid}" },
                                    contentType = { "showcase_polaroid" }
                                ) { details ->
                                    ShowcasePolaroidCard(
                                        recipe = details.recipe,
                                        onClick = { onRecipeClick(details.recipe.rid) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Search Bar above list of categories/tags
                item(span = { GridItemSpan(2) }, contentType = "search_bar") {
                    RecipeSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 4. Button that opens the category menu
                item(span = { GridItemSpan(2) }, contentType = "categories") {
                    // The item takes the whole width, and the button only as much as it needs
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        GlassMenuButton(
                            state = categoryMenuState,
                            text = uiState.selectedCategory ?: ALL_CATEGORIES,
                            isActive = uiState.selectedCategory != null,
                            onClick = {
                                focusManager.clearFocus()
                                categoryMenuState.isExpanded = true
                            }
                        )
                    }
                }

                // 5. Title of the current list with Decorative Stroke
                item(span = { GridItemSpan(2) }, contentType = "section_title") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                            // The item takes the whole width, and the stroke only as much as the title
                            .wrapContentWidth(Alignment.Start)
                            .width(IntrinsicSize.Max)
                    ) {
                        Text(
                            text = currentList.title,
                            fontFamily = HandwrittenFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = InkDark
                        )
                        val strokeColor = accentColor
                        // Decorative hand-drawn stroke flourish cached once per measurement
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .padding(top = 2.dp)
                                .drawWithCache {
                                    val path = Path().apply {
                                        moveTo(2f, size.height * 0.65f)
                                        quadraticTo(
                                            size.width * 0.45f,
                                            1f,
                                            size.width * 0.82f,
                                            size.height * 0.8f
                                        )
                                        quadraticTo(
                                            size.width * 0.94f,
                                            size.height * 0.4f,
                                            size.width,
                                            size.height * 0.65f
                                        )
                                    }
                                    val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                    onDrawBehind {
                                        drawPath(
                                            path = path,
                                            color = strokeColor,
                                            style = stroke
                                        )
                                    }
                                }
                        )
                    }
                }

                // 6. Vertical Grid Items (2 columns)
                if (displayedRecipes.isEmpty() && !uiState.isLoading) {
                    item(span = { GridItemSpan(2) }, contentType = "empty_search_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestaurantMenu,
                                contentDescription = null,
                                tint = accentColor.copy(alpha = 0.45f),
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = when {
                                    uiState.searchQuery.isNotBlank() ->
                                        "Рецепты по запросу «${uiState.searchQuery}» не найдены"
                                    currentList == RecipeList.OPENED && uiState.selectedCategory != null ->
                                        "В категории «${uiState.selectedCategory}» нет недавно открытых рецептов"
                                    currentList == RecipeList.OPENED -> "Нет недавно открытых рецептов"
                                    uiState.selectedCategory != null ->
                                        "В категории «${uiState.selectedCategory}» пока нет рецептов"
                                    else -> "Ваша кулинарная книга пока пуста"
                                },
                                fontFamily = HandwrittenFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = InkDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when {
                                    uiState.searchQuery.isNotBlank() -> "Попробуйте изменить поисковый запрос"
                                    currentList == RecipeList.OPENED -> "Откройте любой рецепт, и он появится здесь"
                                    uiState.selectedCategory != null -> "Добавьте рецепт или выберите другую категорию"
                                    else -> "Запишите свой первый семейный рецепт!"
                                },
                                fontFamily = HandwrittenFamily,
                                fontSize = 16.sp,
                                color = InkWashed,
                                textAlign = TextAlign.Center
                            )

                            if (uiState.searchQuery.isBlank() && currentList == RecipeList.ADDED) {
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = onAddRecipeClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accentColor
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Добавить рецепт",
                                        fontFamily = HandwrittenFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = displayedRecipes,
                        key = { _, item -> item.recipe.rid },
                        contentType = { _, _ -> "recipe_grid_card" }
                    ) { index, item ->
                        val isInFirstColumn = index % 2 == 0
                        RecipeGridCard(
                            recipe = item.recipe,
                            onRecipeClick = { onRecipeClick(item.recipe.rid) },
                            onToggleFavorite = { isFav ->
                                viewModel.onToggleFavorite(item.recipe.rid, isFav)
                            },
                            modifier = Modifier.padding(
                                start = if (isInFirstColumn) ScreenMargin else 0.dp,
                                end = if (isInFirstColumn) 0.dp else ScreenMargin
                            )
                        )
                    }
                }
            }
        }

        val categoryOptions = listOf(ALL_CATEGORIES) + uiState.categories
        // Not found means that all categories are shown, and that is the first option
        val selectedOption = uiState.categories
            .indexOfFirst { it.equals(uiState.selectedCategory, ignoreCase = true) } + 1
        val systemBars = WindowInsets.systemBars.asPaddingValues()
        GlassMenu(
            state = categoryMenuState,
            title = "Категории",
            options = categoryOptions,
            selectedIndex = selectedOption,
            onSelect = { index ->
                if (index != selectedOption) viewModel.onCategorySelected(uiState.categories.getOrNull(index - 1))
            },
            glassState = glassState,
            safeArea = PaddingValues(
                top = systemBars.calculateTopPadding() + 8.dp,
                bottom = systemBars.calculateBottomPadding() + BottomSwitchSpace
            )
        )
    }
}

/**
 * Craft search bar for finding recipes by title.
 */
@Composable
fun RecipeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Название, ингредиент или тег",
                fontFamily = HandwrittenFamily,
                fontSize = 18.sp,
                color = InkWashed
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Поиск",
                tint = if (query.isNotBlank()) accentColor else InkWashed
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Очистить поиск",
                        tint = InkWashed
                    )
                }
            }
        },
        textStyle = TextStyle(
            fontFamily = HandwrittenFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = InkDark
        ),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = DottedBorderColor,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = accentColor
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * Filter tab button for showcase sections (Recently Opened / Bookmarks).
 */
@Composable
private fun ShowcaseTabButton(
    title: String,
    isSelected: Boolean,
    count: Int,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) accentColor else BakedMilk
    val textColor = if (isSelected) Color.White else InkDark
    val borderModifier = if (isSelected) Modifier else Modifier.border(1.dp, DottedBorderColor, TabShape)

    Box(
        modifier = Modifier
            .clip(TabShape)
            .background(bgColor, TabShape)
            .then(borderModifier)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                fontFamily = HandwrittenFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 18.sp,
                color = textColor
            )
            if (count > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White.copy(alpha = 0.25f) else DottedBorderColor)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "$count",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = textColor
                    )
                }
            }
        }
    }
}

/**
 * Upper showcase card styled like a classic white Polaroid photo with corner tape.
 */
@Composable
private fun ShowcasePolaroidCard(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(170.dp)
            .padding(top = 8.dp) // Room for top tape
    ) {
        // Polaroid Frame Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(3.dp, PolaroidCardShape)
                .clip(PolaroidCardShape)
                .background(Color.White)
                .border(1.dp, CardBorderColor, PolaroidCardShape)
                .clickable(onClick = onClick)
                .padding(8.dp)
        ) {
            RecipePhoto(recipe = recipe, shape = PolaroidPhotoShape)

            Spacer(modifier = Modifier.height(8.dp))

            // Handwritten signature below photo
            Text(
                text = recipe.title,
                fontFamily = HandwrittenFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = InkDark
            )

            val subtitle = remember(recipe.category, recipe.cookingTime) {
                listOfNotNull(recipe.category.ifBlank { null }, formatCookingTime(recipe.cookingTime))
                    .joinToString(" • ")
            }
            Text(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = HandwrittenFamily,
                fontSize = 16.sp,
                color = InkWashed
            )
        }

        // One strip: two would run into the strips of the next card
        ScotchTape(
            rotationDegrees = -25f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-10).dp, y = (-4).dp)
                .size(48.dp, 16.dp)
        )
    }
}

/**
 * Card for the 2-column LazyVerticalGrid.
 */
@Composable
private fun RecipeGridCard(
    recipe: Recipe,
    onRecipeClick: () -> Unit,
    onToggleFavorite: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedTime = remember(recipe.cookingTime) { formatCookingTime(recipe.cookingTime) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp) // Room for top tape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, GridCardShape)
                .clip(GridCardShape)
                .background(Color.White)
                .border(1.dp, CardBorderColor, GridCardShape)
                .clickable(onClick = onRecipeClick)
                .padding(8.dp)
        ) {
            RecipePhoto(recipe = recipe, shape = PhotoCornerShape) {
                IconButton(
                    onClick = { onToggleFavorite(!recipe.isFavorite) },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    // Dark or terracotta inside a white outline stays visible on any photo
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = if (recipe.isFavorite) "Убрать из избранного" else "Добавить в избранное",
                        tint = if (recipe.isFavorite) accentColor else InkDark.copy(alpha = 0.45f)
                    )
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Handwritten title
            Text(
                text = recipe.title,
                fontFamily = HandwrittenFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 21.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = InkDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Footer: Colored category badge + time with clock icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category badge
                Box(
                    modifier = Modifier
                        // A long category gets shorter, the time always fits
                        .weight(1f, fill = false)
                        .clip(CategoryBadgeShape)
                        .background(accentColor.copy(alpha = 0.1f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = recipe.category,
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = accentColor
                    )
                }

                // Time with clock icon
                if (formattedTime != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Время приготовления",
                            tint = InkWashed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            color = InkWashed
                        )
                    }
                }
            }
        }

        // Scotch tape on corner
        ScotchTape(
            rotationDegrees = -20f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-6).dp, y = (-2).dp)
                .size(44.dp, 14.dp)
        )
    }
}

/**
 * Dish photo of a card, or a placeholder, with a draft badge.
 *
 * @param overlay Content over the photo.
 */
@Composable
private fun RecipePhoto(
    recipe: Recipe,
    shape: Shape,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val photoGlassState = rememberGlassState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(125.dp)
            .clip(shape)
    ) {
        val photoModifier = Modifier
            .fillMaxSize()
            .glassSource(photoGlassState)
            .background(BakedMilk)

        if (!recipe.imgPath.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(recipe.imgPath)
                    .size(width = 500, height = 400)
                    .crossfade(true)
                    .build(),
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = photoModifier
            )
        } else {
            RecipePlaceholder(category = recipe.category, modifier = photoModifier)
        }

        if (recipe.isDraft) {
            Text(
                text = "Черновик",
                fontFamily = HandwrittenFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkDark,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .glass(photoGlassState, CategoryBadgeShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        overlay()
    }
}

/**
 * Placeholder graphic when recipe has no custom photo.
 */
@Composable
private fun RecipePlaceholder(
    category: String,
    modifier: Modifier = Modifier
) {
    val color = accentColor
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.RestaurantMenu,
            contentDescription = null,
            tint = color.copy(alpha = 0.5f),
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = category,
            fontFamily = HandwrittenFamily,
            fontSize = 16.sp,
            color = color.copy(alpha = 0.7f)
        )
    }
}
