package com.example.recipes.presentation.cooking

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.recipes.domain.IngredientLine
import com.example.recipes.domain.findTimersInStep
import com.example.recipes.presentation.detail.formatServings
import com.example.recipes.presentation.home.formatCookingTime
import com.example.recipes.ui.components.CraftDialog
import com.example.recipes.ui.components.withBoldQuantity
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.CookingStep
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.Terracotta
import com.example.recipes.ui.theme.TitleMedium
import kotlinx.coroutines.launch

private val ActionShape = RoundedCornerShape(12.dp)
private const val MAX_TIMER_MINUTES = 24 * 60

/**
 * Shows recipe steps one at a time in large text, keeps the screen on, and runs timers.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CookingScreen(
    recipeId: Long,
    servings: Int,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CookingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pagerState = rememberPagerState { uiState.steps.size }
    val coroutineScope = rememberCoroutineScope()
    var showIngredients by rememberSaveable { mutableStateOf(false) }
    var showFinishDialog by rememberSaveable { mutableStateOf(false) }
    var customTimerStep by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(recipeId, servings) {
        viewModel.loadRecipe(recipeId, servings)
    }

    KeepScreenOn()

    fun finish() {
        if (uiState.timers.isEmpty()) {
            onFinish()
        } else {
            showFinishDialog = true
        }
    }
    BackHandler(enabled = uiState.timers.isNotEmpty()) { finish() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PaperCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.title,
                        style = ScriptTitle,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { finish() }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закончить готовку",
                            tint = InkDark
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showIngredients = true }) {
                        Text(text = "Ингредиенты", style = ScriptLabel, color = Terracotta)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperCream)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BakedMilk)
                    .navigationBarsPadding()
            ) {
                if (uiState.timers.isNotEmpty()) {
                    TimerPanel(
                        timers = uiState.timers,
                        onTogglePause = viewModel::toggleTimerPause,
                        onAddMinute = viewModel::addMinuteToTimer,
                        onRemove = viewModel::removeTimer
                    )
                }
                StepNavigation(
                    isFirst = pagerState.currentPage == 0,
                    isLast = pagerState.currentPage >= uiState.steps.lastIndex,
                    onPrevious = {
                        coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    },
                    onNext = {
                        coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    onFinish = { finish() }
                )
            }
        }
    ) { paddingValues ->
        if (uiState.steps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Terracotta)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                StepProgress(current = pagerState.currentPage + 1, total = uiState.steps.size)
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    StepPage(
                        instruction = uiState.steps[page],
                        onStartTimer = { seconds -> viewModel.startTimer(page + 1, seconds) },
                        onCustomTimer = { customTimerStep = page + 1 }
                    )
                }
            }
        }
    }

    if (showIngredients) {
        ModalBottomSheet(
            onDismissRequest = { showIngredients = false },
            containerColor = PaperCream
        ) {
            IngredientsSheet(ingredients = uiState.ingredients, servings = servings)
        }
    }

    customTimerStep?.let { stepNumber ->
        CustomTimerDialog(
            onStart = { minutes ->
                viewModel.startTimer(stepNumber, minutes * 60)
                customTimerStep = null
            },
            onDismiss = { customTimerStep = null }
        )
    }

    if (showFinishDialog) {
        CraftDialog(
            title = "Закончить готовку?",
            confirmText = "Закончить",
            onConfirm = {
                showFinishDialog = false
                onFinish()
            },
            onDismiss = { showFinishDialog = false },
            dismissText = "Остаться"
        ) {
            Text("Запущенные таймеры выключатся.")
        }
    }
}

@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun StepProgress(current: Int, total: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Шаг $current из $total", style = TitleMedium, color = InkDark)
        LinearProgressIndicator(
            progress = { current.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
            color = Terracotta,
            trackColor = DottedBorderColor
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepPage(
    instruction: String,
    onStartTimer: (seconds: Int) -> Unit,
    onCustomTimer: () -> Unit
) {
    val suggestedTimers = remember(instruction) { findTimersInStep(instruction) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(text = instruction, style = CookingStep, color = InkDark)
            Spacer(modifier = Modifier.height(28.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestedTimers.forEach { seconds ->
                    TimerButton(
                        text = "Таймер на ${formatTimerLength(seconds)}",
                        onClick = { onStartTimer(seconds) }
                    )
                }
                TimerButton(text = "Свой таймер", onClick = onCustomTimer)
            }
        }
    }
}

private fun formatTimerLength(seconds: Int): String =
    if (seconds % 60 == 0) formatCookingTime(seconds / 60) else "$seconds сек"

@Composable
private fun TimerButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        shape = ActionShape,
        border = BorderStroke(1.5.dp, Terracotta),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Terracotta)
    ) {
        Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = ScriptLabel)
    }
}

@Composable
private fun StepNavigation(
    isFirst: Boolean,
    isLast: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onPrevious,
            enabled = !isFirst,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 60.dp),
            shape = ActionShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkDark)
        ) {
            Text(text = "Назад", style = ScriptTitle)
        }
        Button(
            onClick = if (isLast) onFinish else onNext,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 60.dp),
            shape = ActionShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Terracotta,
                contentColor = Color.White
            )
        ) {
            Text(text = if (isLast) "Готово" else "Дальше", style = ScriptTitle)
        }
    }
}

@Composable
private fun IngredientsSheet(ingredients: List<IngredientLine>, servings: Int) {
    Text(
        text = "Ингредиенты на ${formatServings(servings)}",
        style = ScriptTitle,
        color = InkDark,
        modifier = Modifier.padding(horizontal = 24.dp)
    )
    LazyColumn(
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ingredients) { line ->
            Text(
                text = line.withBoldQuantity(),
                style = MaterialTheme.typography.bodyLarge,
                color = InkDark
            )
        }
    }
}

@Composable
private fun CustomTimerDialog(
    onStart: (minutes: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var input by rememberSaveable { mutableStateOf("") }
    val minutes = input.toIntOrNull()?.takeIf { it in 1..MAX_TIMER_MINUTES }

    CraftDialog(
        title = "Свой таймер",
        confirmText = "Запустить",
        onConfirm = { minutes?.let(onStart) },
        onDismiss = onDismiss,
        confirmEnabled = minutes != null
    ) {
        OutlinedTextField(
            value = input,
            onValueChange = { value -> input = value.filter { it.isDigit() }.take(4) },
            label = { Text("Минуты") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkDark),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                focusedLabelColor = Terracotta,
                unfocusedLabelColor = InkDark,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Terracotta
            ),
            shape = ActionShape
        )
    }
}
