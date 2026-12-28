package com.example.recipes

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.IntentCompat
import com.example.recipes.data.sync.google.SyncManager
import com.example.recipes.navigation.AppNavigation
import com.example.recipes.presentation.incoming.IncomingRecipesDialog
import com.example.recipes.presentation.incoming.IncomingRecipesViewModel
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.RecipesTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var syncManager: SyncManager

    private val incomingRecipes: IncomingRecipesViewModel by viewModels()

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
                    AppNavigation()
                    IncomingRecipesDialog(incomingRecipes)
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
