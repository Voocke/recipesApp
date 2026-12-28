package com.example.recipes.presentation.sign_in

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

/** Shows Google's window with accounts when [viewModel] asks for it. Every place with a sign-in button needs it. */
@Composable
fun GoogleWindowHost(viewModel: SignInViewModel) {
    val state by viewModel.state.collectAsState()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
        onResult = viewModel::onWindowClosed
    )
    LaunchedEffect(state.window) {
        state.window?.let { window ->
            viewModel.onWindowShown()
            launcher.launch(IntentSenderRequest.Builder(window.intentSender).build())
        }
    }
}
