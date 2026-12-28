package com.example.recipes.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.accentColor
import dev.chrisbanes.haze.HazeState

private val SnackbarShape = RoundedCornerShape(20.dp)

/**
 * Notifications on frosted glass.
 *
 * @param hazeState State passed to `Modifier.hazeSource` on the content behind the notification.
 */
@Composable
fun GlassSnackbarHost(
    hostState: SnackbarHostState,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth()
                .glass(hazeState, SnackbarShape)
                .heightIn(min = 56.dp)
                .padding(start = 18.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = data.visuals.message,
                style = ScriptLabel,
                color = InkDark,
                modifier = Modifier.weight(1f)
            )
            data.visuals.actionLabel?.let { label ->
                TextButton(
                    onClick = { data.performAction() },
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = Color.White.copy(alpha = 0.65f),
                        contentColor = accentColor
                    )
                ) {
                    Text(text = label, style = ScriptLabel)
                }
            }
        }
    }
}
