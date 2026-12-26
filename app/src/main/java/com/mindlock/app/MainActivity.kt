package com.mindlock.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType

data class LaunchApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MindLockHome() }
    }
}

@Composable
fun MindLockHome() {
    val context = LocalContext.current
    val pm = context.packageManager
    val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val apps = remember {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(launchIntent, PackageManager.MATCH_ALL)
            .map { LaunchApp(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var hours by remember { mutableStateOf("0") }
    var minutes by remember { mutableStateOf("30") }
    var seconds by remember { mutableStateOf("0") }
    var delayHours by remember { mutableStateOf("0") }
    var delayMinutes by remember { mutableStateOf("0") }
    var delaySeconds by remember { mutableStateOf("0") }
    var showStarted by remember { mutableStateOf(false) }
    val totalSeconds = (hours.toLongOrNull() ?: 0L) * 3600L +
        (minutes.toLongOrNull() ?: 0L) * 60L + (seconds.toLongOrNull() ?: 0L)
    val delayTotal = (delayHours.toLongOrNull() ?: 0L) * 3600L +
        (delayMinutes.toLongOrNull() ?: 0L) * 60L + (delaySeconds.toLongOrNull() ?: 0L)
    val validDuration = totalSeconds in 1L..604800L && delayTotal in 0L..604800L
    val scheduled = delayTotal > 0L

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("MINDLOCK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Время для концентрации", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(18.dp))
                Text("Продолжительность блокировки", style = MaterialTheme.typography.titleMedium)
                Text("Укажи часы, минуты и секунды (максимум 7 дней).", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    DurationField("Часы", hours, { hours = it }, Modifier.weight(1f))
                    DurationField("Минуты", minutes, { minutes = it }, Modifier.weight(1f))
                    DurationField("Секунды", seconds, { seconds = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Text("Отсрочка перед началом", style = MaterialTheme.typography.titleMedium)
                Text("Ноль — начать сразу. Иначе блокировка включится по истечении отсрочки.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    DurationField("Часы", delayHours, { delayHours = it }, Modifier.weight(1f))
                    DurationField("Минуты", delayMinutes, { delayMinutes = it }, Modifier.weight(1f))
                    DurationField("Секунды", delaySeconds, { delaySeconds = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth()) { Text("Включить службу доступности") }
                Text("Приложения для блокировки", style = MaterialTheme.typography.titleMedium)
                Text("${selected.size} выбрано", color = MaterialTheme.colorScheme.secondary)
                LazyColumn(Modifier.weight(1f)) {
                    items(apps) { app ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = app.packageName in selected, onCheckedChange = {
                                selected = if (it) selected + app.packageName else selected - app.packageName
                            })
                            Text(app.label)
                        }
                    }
                }
                Button(onClick = {
                    SessionStore.start(context, totalSeconds, delayTotal, selected)
                    TimerService.start(context)
                    showStarted = true
                }, enabled = selected.isNotEmpty() && validDuration, modifier = Modifier.fillMaxWidth()) {
                    Text(if (scheduled) "ЗАПЛАНИРОВАТЬ БЛОКИРОВКУ" else "НАЧАТЬ ФОКУС-СЕССИЮ")
                }
                Spacer(Modifier.height(8.dp))
                Text("Для блокировки включи службу MindLock в настройках специальных возможностей Android.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
        if (showStarted) {
            AlertDialog(
                onDismissRequest = { showStarted = false },
                title = { Text(if (scheduled) "Блокировка запланирована" else "Блокировка включена") },
                text = { Text(if (scheduled)
                    "Выбранные приложения начнут блокироваться через ${formatDuration(delayTotal)}. После этого блокировка продлится ${formatDuration(totalSeconds)}."
                    else "Выбранные приложения заблокированы на ${formatDuration(totalSeconds)}. MindLock продолжит отсчёт в фоне.") },
                confirmButton = { TextButton(onClick = { showStarted = false }) { Text("Понятно") } },
                icon = { Text(if (scheduled) "⏳" else "🔒") }
            )
        }
    }
}

@Composable
private fun DurationField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> if (input.length <= 6 && input.all(Char::isDigit)) onValueChange(input) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

private fun formatDuration(total: Long): String {
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return buildString {
        if (h > 0) append("${h} ч ")
        if (m > 0 || h > 0) append("${m} мин ")
        append("${s} сек")
    }.trim()
}
