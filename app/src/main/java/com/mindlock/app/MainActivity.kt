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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext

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
    var minutes by remember { mutableIntStateOf(30) }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("MINDLOCK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Время для концентрации", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(18.dp))
                Text("Продолжительность", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 30, 60, 120).forEach { m ->
                        FilterChip(selected = minutes == m, onClick = { minutes = m },
                            label = { Text(if (m < 60) "$m мин" else "${m/60} ч") })
                    }
                }
                Spacer(Modifier.height(10.dp))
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
                    SessionStore.start(context, minutes, selected)
                    TimerService.start(context)
                }, enabled = selected.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("НАЧАТЬ ФОКУС-СЕССИЮ") }
                Spacer(Modifier.height(8.dp))
                Text("Для блокировки включи службу MindLock в настройках специальных возможностей Android.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
