package com.example.recipes.presentation.cooking

import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.recipes.ui.theme.InkDark
import com.example.recipes.ui.theme.ScriptLabel
import com.example.recipes.ui.theme.ScriptTitle
import com.example.recipes.ui.theme.Terracotta
import com.example.recipes.ui.theme.TimerDigits
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Running timers. Rings until every finished timer is turned off or extended.
 */
@Composable
fun TimerPanel(
    timers: List<CookingTimer>,
    onTogglePause: (Long) -> Unit,
    onAddMinute: (Long) -> Unit,
    onRemove: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val hasActiveTimers = timers.any { !it.isPaused }

    LaunchedEffect(hasActiveTimers) {
        while (hasActiveTimers) {
            now = SystemClock.elapsedRealtime()
            delay(250)
        }
    }

    if (timers.any { it.millisLeft(now) == 0L }) {
        AlarmSound()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 4.dp, top = 8.dp)
    ) {
        timers.forEach { timer ->
            TimerRow(
                timer = timer,
                millisLeft = timer.millisLeft(now),
                onTogglePause = { onTogglePause(timer.id) },
                onAddMinute = { onAddMinute(timer.id) },
                onRemove = { onRemove(timer.id) }
            )
        }
    }
}

@Composable
private fun TimerRow(
    timer: CookingTimer,
    millisLeft: Long,
    onTogglePause: () -> Unit,
    onAddMinute: () -> Unit,
    onRemove: () -> Unit
) {
    val isFinished = millisLeft == 0L

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Шаг ${timer.stepNumber}",
                style = MaterialTheme.typography.labelMedium,
                color = InkDark
            )
            if (isFinished) {
                Text(
                    text = "Время вышло",
                    style = ScriptTitle,
                    color = Terracotta,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }
                )
            } else {
                Text(text = formatCountdown(millisLeft), style = TimerDigits, color = InkDark)
            }
        }
        if (!isFinished) {
            IconButton(onClick = onTogglePause) {
                Icon(
                    imageVector = if (timer.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (timer.isPaused) "Продолжить таймер" else "Поставить таймер на паузу",
                    tint = InkDark
                )
            }
        }
        TextButton(onClick = onAddMinute) {
            Text(text = "+1 мин", style = ScriptLabel, color = Terracotta)
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Выключить таймер",
                tint = InkDark
            )
        }
    }
}

/**
 * Formats remaining time as "9:59" or "1:05:00", rounding up so that zero means finished.
 */
fun formatCountdown(millis: Long): String {
    val totalSeconds = (millis + 999) / 1000
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
    }
}

@Composable
private fun AlarmSound() {
    val context = LocalContext.current
    DisposableEffect(context) {
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val ringtone = RingtoneManager.getRingtone(context, alarmUri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = true
            play()
        }
        onDispose { ringtone?.stop() }
    }
}
