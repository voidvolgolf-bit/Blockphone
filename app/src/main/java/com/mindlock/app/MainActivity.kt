package com.mindlock.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LaunchApp(val label: String, val packageName: String)
private val Ink = Color(0xFF0B1220)
private val Panel = Color(0xFF151F30)
private val Mint = Color(0xFF55E0B5)
private val Muted = Color(0xFF9BAAC0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MindLockHome() } }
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
            .filter { it.packageName != context.packageName }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var hours by remember { mutableStateOf("0") }; var minutes by remember { mutableStateOf("30") }; var seconds by remember { mutableStateOf("0") }
    var delayHours by remember { mutableStateOf("0") }; var delayMinutes by remember { mutableStateOf("0") }; var delaySeconds by remember { mutableStateOf("0") }
    var showStarted by remember { mutableStateOf(false) }
    val totalSeconds = (hours.toLongOrNull() ?: 0L) * 3600L + (minutes.toLongOrNull() ?: 0L) * 60L + (seconds.toLongOrNull() ?: 0L)
    val delayTotal = (delayHours.toLongOrNull() ?: 0L) * 3600L + (delayMinutes.toLongOrNull() ?: 0L) * 60L + (delaySeconds.toLongOrNull() ?: 0L)
    val validDuration = totalSeconds in 1L..604800L && delayTotal in 0L..604800L
    val scheduled = delayTotal > 0L
    MaterialTheme(colorScheme = darkColorScheme(primary = Mint, onPrimary = Ink, secondary = Color(0xFF9B8CFF),
        background = Ink, surface = Panel, onSurface = Color(0xFFEAF1FA), onSurfaceVariant = Muted)) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(Panel, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                        Text("◈", color = Mint, style = MaterialTheme.typography.headlineMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("MINDLOCK", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("FOCUS • CONTROL • FREEDOM", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("Верни себе фокус.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Выбери приложения и настрой время цифровой паузы.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(18.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item { ConfigCard("01  /  ДЛИТЕЛЬНОСТЬ", "Как долго держать приложения заблокированными?") {
                        TimeFields(hours, { hours = it }, minutes, { minutes = it }, seconds, { seconds = it })
                    } }
                    item { ConfigCard("02  /  ОТСРОЧКА", "Можно запланировать начало на более позднее время.") {
                        TimeFields(delayHours, { delayHours = it }, delayMinutes, { delayMinutes = it }, delaySeconds, { delaySeconds = it })
                    } }
                    item { ConfigCard("03  /  ПРИЛОЖЕНИЯ", "${selected.size} выбрано для блокировки") {
                        Column { apps.forEach { app ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = app.packageName in selected, onCheckedChange = {
                                    selected = if (it) selected + app.packageName else selected - app.packageName
                                })
                                Text(app.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            }
                        } }
                    } }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("НАСТРОИТЬ СЛУЖБУ ДОСТУПНОСТИ") }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    SessionStore.start(context, totalSeconds, delayTotal, selected)
                    TimerService.start(context); showStarted = true
                }, enabled = selected.isNotEmpty() && validDuration,
                    modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
                    Text(if (scheduled) "ЗАПЛАНИРОВАТЬ СЕАНС" else "НАЧАТЬ ФОКУС-СЕССИЮ", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (showStarted) AlertDialog(onDismissRequest = { showStarted = false },
            title = { Text(if (scheduled) "Сеанс запланирован" else "Фокус включён") },
            text = { Text(if (scheduled) "Блокировка начнётся через ${formatDuration(delayTotal)} и продлится ${formatDuration(totalSeconds)}."
                else "Выбранные приложения заблокированы на ${formatDuration(totalSeconds)}.") },
            confirmButton = { TextButton(onClick = { showStarted = false }) { Text("ПОНЯТНО") } })
    }
}

@Composable
private fun ConfigCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Mint, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp)); Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp)); content()
        }
    }
}

@Composable
private fun TimeFields(h: String, setH: (String) -> Unit, m: String, setM: (String) -> Unit, s: String, setS: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        DurationField("Часы", h, setH, Modifier.weight(1f)); DurationField("Мин", m, setM, Modifier.weight(1f)); DurationField("Сек", s, setS, Modifier.weight(1f))
    }
}
@Composable
private fun DurationField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(value = value, onValueChange = { input -> if (input.length <= 6 && input.all(Char::isDigit)) onValueChange(input) },
        label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier, shape = RoundedCornerShape(12.dp))
}
private fun formatDuration(total: Long): String {
    val h = total / 3600; val m = (total % 3600) / 60; val s = total % 60
    return buildString { if (h > 0) append("${h} ч "); if (m > 0 || h > 0) append("${m} мин "); append("${s} сек") }.trim()
}
