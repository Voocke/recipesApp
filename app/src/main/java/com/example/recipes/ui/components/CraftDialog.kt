package com.example.recipes.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.ScriptBody
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.Terracotta

/**
 * Dialog in the craft style.
 *
 * @param discardText Optional third button between dismiss and confirm, e.g. "Не сохранять".
 */
@Composable
fun CraftDialog(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "Отмена",
    confirmEnabled: Boolean = true,
    discardText: String? = null,
    onDiscard: () -> Unit = {},
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = ScriptTitle, color = InkDark) },
        text = {
            ProvideTextStyle(ScriptBody.copy(color = InkDark), content = content)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = confirmEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Terracotta,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = confirmText, style = ScriptLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissText, style = ScriptLabel, color = InkDark)
            }
            if (discardText != null) {
                TextButton(onClick = onDiscard) {
                    Text(text = discardText, style = ScriptLabel, color = Terracotta)
                }
            }
        },
        containerColor = PaperCream,
        shape = RoundedCornerShape(16.dp)
    )
}
