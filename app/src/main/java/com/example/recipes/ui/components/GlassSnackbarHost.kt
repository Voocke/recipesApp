package com.example.recipes.ui.components

import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.Terracotta
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

private val GlassShape = RoundedCornerShape(20.dp)

private val GlassStyle = HazeStyle(
    backgroundColor = PaperCream,
    tint = HazeTint(PaperCream.copy(alpha = 0.45f)),
    blurRadius = 20.dp,
    noiseFactor = 0.05f,
    // Android 12 and older can't blur, so the text needs a denser background there
    fallbackTint = HazeTint(PaperCream.copy(alpha = 0.92f))
)

/** Light edge at the top that fades down, like light on the rim of glass. */
private val GlassEdge = Brush.verticalGradient(listOf(Color.White, DottedBorderColor))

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
                .clip(GlassShape)
                .hazeEffect(state = hazeState, style = GlassStyle)
                .border(1.5.dp, GlassEdge, GlassShape)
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
                        contentColor = Terracotta
                    )
                ) {
                    Text(text = label, style = ScriptLabel)
                }
            }
        }
    }
}
