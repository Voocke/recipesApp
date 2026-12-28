package com.example.recipes.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.ScriptBody
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.accentColor

/**
 * Dialog in the craft style. The cross next to the title dismisses it.
 *
 * @param isConfirmRunning Shows progress on the confirm button and ignores taps on it. Its size and color stay the same.
 * @param discardText Optional second button before confirm, e.g. "Не сохранять".
 */
@Composable
fun CraftDialog(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    isConfirmRunning: Boolean = false,
    discardText: String? = null,
    onDiscard: () -> Unit = {},
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = ScriptTitle,
                    color = InkDark,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    // Lines up the cross, not its touch area, with the dialog content
                    modifier = Modifier.offset(x = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = InkDark
                    )
                }
            }
        },
        text = {
            ProvideTextStyle(ScriptBody.copy(color = InkDark), content = content)
        },
        confirmButton = {
            Button(
                onClick = { if (!isConfirmRunning) onConfirm() },
                enabled = confirmEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                    // The default gray is almost invisible on the paper color
                    disabledContainerColor = accentColor.copy(alpha = 0.4f),
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = confirmText,
                        style = ScriptLabel,
                        modifier = Modifier.alpha(if (isConfirmRunning) 0f else 1f)
                    )
                    if (isConfirmRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (discardText != null) {
                TextButton(onClick = onDiscard) {
                    Text(text = discardText, style = ScriptLabel, color = accentColor)
                }
            }
        },
        containerColor = PaperCream,
        shape = RoundedCornerShape(16.dp)
    )
}
