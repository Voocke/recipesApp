package com.example.recipes.presentation.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.PaperCream
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.TitleMedium
import com.example.recipes.ui.theme.accentColor

/** Lets the user choose how to send a recipe. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSheet(
    hasPhoto: Boolean,
    onShareText: () -> Unit,
    onShareFile: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PaperCream) {
        Text(
            text = "Поделиться рецептом",
            style = ScriptTitle,
            color = InkDark,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        ShareOption(
            icon = Icons.Outlined.Image,
            title = if (hasPhoto) "Фото и текст" else "Текст",
            description = "Прочитает любой, приложение не нужно",
            onClick = onShareText
        )
        ShareOption(
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            title = "Файл для приложения",
            description = "Откроется в «Книге рецептов», и рецепт добавится туда целиком",
            onClick = onShareFile
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ShareOption(icon: ImageVector, title: String, description: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
        Column {
            Text(text = title, style = TitleMedium, color = InkDark)
            Text(text = description, style = ScriptLabel, color = InkWashed)
        }
    }
}
