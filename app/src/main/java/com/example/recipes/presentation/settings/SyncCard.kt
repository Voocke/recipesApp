package com.example.recipes.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipes.data.sync.google.SyncState
import com.example.recipes.ui.components.DashedCard
import com.example.recipes.ui.theme.BakedMilk
import com.example.recipes.ui.theme.DottedBorderColor
import com.example.recipes.ui.theme.HandwrittenFamily
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.InkWashed
import com.example.recipes.ui.theme.accentColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Connects a Google account and shows how the synchronization goes. */
@Composable
fun SyncCard(
    state: SyncState,
    isSigningIn: Boolean,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashedCard(backgroundColor = Color.White, modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (state.isRunning || isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = accentColor,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Google Диск",
                    fontFamily = HandwrittenFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkDark
                )
                if (state.email != null) {
                    Text(
                        text = state.email,
                        fontFamily = HandwrittenFamily,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = InkWashed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = describe(state),
            fontFamily = HandwrittenFamily,
            fontSize = 16.sp,
            color = if (state.error != null) accentColor else InkWashed
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (state.email == null) {
            CraftActionButton(
                text = "Войти через Google",
                icon = Icons.AutoMirrored.Filled.Login,
                containerColor = accentColor,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                onClick = onSignIn
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CraftActionButton(
                    text = if (state.needsSignIn) "Войти ещё раз" else "Обновить",
                    icon = if (state.needsSignIn) Icons.AutoMirrored.Filled.Login else Icons.Default.Sync,
                    containerColor = accentColor,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f),
                    onClick = if (state.needsSignIn) onSignIn else onSync
                )
                CraftActionButton(
                    text = "Выйти",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    containerColor = BakedMilk,
                    contentColor = InkDark,
                    borderColor = DottedBorderColor,
                    onClick = onSignOut
                )
            }
        }
    }
}

private fun describe(state: SyncState): String = when {
    state.email == null ->
        "Рецепты и фото сохранятся на вашем Диске и появятся на других телефонах с этим аккаунтом. " +
            "Приложение видит только свою папку, остальные файлы ему недоступны."
    state.isRunning -> "Синхронизация…"
    state.error != null -> state.error
    state.lastSyncAt != null -> {
        val time = SimpleDateFormat("d MMMM, HH:mm", Locale("ru")).format(Date(state.lastSyncAt))
        "Последняя синхронизация: $time"
    }
    else -> "Ещё не синхронизировалось"
}
