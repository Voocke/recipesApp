package com.example.recipes.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.recipes.presentation.sign_in.GoogleWindowHost
import com.example.recipes.presentation.sign_in.SignInViewModel
import com.example.recipes.ui.components.DashedCard
import com.example.recipes.ui.components.GlassSnackbarHost
import com.example.recipes.ui.components.glassSource
import com.example.recipes.ui.components.rememberGlassState
import com.example.recipes.ui.components.tablecloth
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.accentColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    signInViewModel: SignInViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val signInState by signInViewModel.state.collectAsState()
    val context = LocalContext.current
    val contentResolver = context.contentResolver
    val snackbarHostState = remember { SnackbarHostState() }
    val glassState = rememberGlassState()

    LaunchedEffect(uiState.message) {
        val msg = uiState.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    GoogleWindowHost(signInViewModel)
    LaunchedEffect(signInState.error) {
        signInState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            signInViewModel.clearError()
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            viewModel.exportToFile(contentResolver, uri)
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importFromFile(uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PaperCream,
        snackbarHost = { GlassSnackbarHost(snackbarHostState, glassState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Настройки",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = InkDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = InkDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PaperCream
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .glassSource(glassState)
                .tablecloth()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats Header Card
            item {
                DashedCard(
                    backgroundColor = BakedMilk,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Кулинарная книга",
                                fontFamily = HandwrittenFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = InkDark
                            )
                            Text(
                                text = "Всего сохранено рецептов: ${uiState.recipeCount}",
                                fontFamily = HandwrittenFamily,
                                fontSize = 18.sp,
                                color = InkWashed
                            )
                        }
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = accentColor,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }

            // Section 1: files with recipes
            item {
                Text(
                    text = "Файл с рецептами",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InkDark,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
            }

            // Export Card
            item {
                DashedCard(
                    backgroundColor = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Сохранить все рецепты",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Рецепты и фото попадут в один файл. Его можно хранить как копию, перенести на другой телефон или отправить.",
                        fontFamily = HandwrittenFamily,
                        fontSize = 16.sp,
                        color = InkWashed
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CraftActionButton(
                            text = "Сохранить в файл",
                            icon = Icons.Default.Download,
                            containerColor = accentColor,
                            contentColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                                createDocumentLauncher.launch("recipes_$dateStr.zip")
                            }
                        )

                        CraftActionButton(
                            text = "Поделиться",
                            icon = Icons.Default.Share,
                            containerColor = BakedMilk,
                            contentColor = InkDark,
                            borderColor = DottedBorderColor,
                            onClick = {
                                viewModel.shareRecipes(context)
                            }
                        )
                    }
                }
            }

            // Import Card
            item {
                DashedCard(
                    backgroundColor = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Загрузить рецепты",
                        fontFamily = HandwrittenFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Рецепты из файла добавятся к вашим. Старые копии в формате JSON тоже подходят.",
                        fontFamily = HandwrittenFamily,
                        fontSize = 16.sp,
                        color = InkWashed
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    CraftActionButton(
                        text = "Выбрать файл",
                        icon = Icons.Default.Upload,
                        containerColor = accentColor,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            openDocumentLauncher.launch(arrayOf("*/*"))
                        }
                    )
                }
            }

            item {
                Text(
                    text = "Синхронизация",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InkDark,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            item {
                SyncCard(
                    state = syncState,
                    isSigningIn = signInState.isRunning,
                    onSignIn = signInViewModel::signIn,
                    onSignOut = viewModel::signOut,
                    onSync = viewModel::syncNow
                )
            }
        }
    }
}

/**
 * Reusable craft action button with optional leading icon and dashed/solid border.
 */
@Composable
internal fun CraftActionButton(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    val shape = RoundedCornerShape(10.dp)
    val borderModifier = if (borderColor != null) {
        Modifier.border(1.dp, borderColor, shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor, shape)
            .then(borderModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                fontFamily = HandwrittenFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = contentColor
            )
        }
    }
}
