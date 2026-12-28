package com.example.recipes

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import com.example.recipes.data.sync.google.SyncManager
import com.example.recipes.navigation.AppNavigation
import com.example.recipes.presentation.incoming.IncomingRecipesDialog
import com.example.recipes.presentation.incoming.IncomingRecipesViewModel
import com.example.recipes.presentation.sign_in.WelcomeDialog
import com.example.recipes.presentation.sign_in.WelcomeViewModel
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.RecipesTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private val WelcomeBlur = 12.dp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var syncManager: SyncManager

    private val incomingRecipes: IncomingRecipesViewModel by viewModels()
    private val welcome: WelcomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (savedInstanceState == null) openRecipeFile(intent)
        addOnNewIntentListener { openRecipeFile(it) }
        setContent {
            RecipesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PaperCream
                ) {
                    val isWelcomeVisible by welcome.isVisible.collectAsState()
                    val incoming by incomingRecipes.state.collectAsState()
                    // A received file is more urgent, the offer to sign in waits
                    val showWelcome = isWelcomeVisible && incoming == null
                    val blurRadius by animateDpAsState(
                        targetValue = if (showWelcome) WelcomeBlur else 0.dp,
                        label = "welcomeBlur"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            // Does nothing on Android 11 and older
                            .graphicsLayer {
                                val radius = blurRadius.toPx()
                                renderEffect = if (radius > 0f) BlurEffect(radius, radius) else null
                                clip = true
                            }
                    ) {
                        AppNavigation()
                    }
                    IncomingRecipesDialog(incomingRecipes)
                    if (showWelcome) WelcomeDialog(welcome)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        syncManager.syncIfStale()
    }

    private fun openRecipeFile(intent: Intent) {
        // The app opened from the list of recent apps gets the old file again
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        val uri = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            else -> null
        }
        if (uri != null) incomingRecipes.open(uri)
    }
}
