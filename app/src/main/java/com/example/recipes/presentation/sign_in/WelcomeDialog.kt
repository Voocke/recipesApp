package com.example.recipes.presentation.sign_in

import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.recipes.ui.components.CraftDialog
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.accentColor

/** The blur already separates the dialog from the screen, so only a little shade is needed. */
private const val DIM_WITH_BLUR = 0.15f
private const val DIM_WITHOUT_BLUR = 0.4f

/** Offers to sign in with Google at the first launch. */
@Composable
fun WelcomeDialog(viewModel: WelcomeViewModel, signInViewModel: SignInViewModel = hiltViewModel()) {
    val syncState by viewModel.syncState.collectAsState()
    val signInState by signInViewModel.state.collectAsState()
    val context = LocalContext.current

    GoogleWindowHost(signInViewModel)

    LaunchedEffect(syncState.email) {
        if (syncState.email != null) {
            Toast.makeText(context, "Вы вошли, рецепты синхронизируются", Toast.LENGTH_SHORT).show()
            viewModel.close()
        }
    }

    CraftDialog(
        title = "Сохранять рецепты в Google?",
        confirmText = if (signInState.isRunning) "Входим…" else "Войти через Google",
        onConfirm = signInViewModel::signIn,
        onDismiss = viewModel::close,
        confirmEnabled = !signInState.isRunning,
        discardText = "Не сейчас",
        onDiscard = viewModel::close
    ) {
        LightDim()
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Рецепты и фото будут храниться на вашем Google Диске: не пропадут вместе с телефоном и появятся на других ваших устройствах.")
            val error = signInState.error
            Text(
                text = error ?: "Войти можно и позже, в настройках.",
                style = ScriptLabel,
                color = if (error != null) accentColor else InkWashed
            )
        }
    }
}

/** Makes the shade behind the dialog lighter than usual. */
@Composable
private fun LightDim() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    SideEffect {
        window?.setDimAmount(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) DIM_WITH_BLUR else DIM_WITHOUT_BLUR
        )
    }
}
