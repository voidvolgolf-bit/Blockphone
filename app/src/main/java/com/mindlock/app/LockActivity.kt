package com.mindlock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

class LockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PuzzleScreen(onSolved = { SessionStore.unlock(this); finish() }) }
    }
}

private val riddles = listOf(
    "Чем больше из неё берёшь, тем больше она становится. Что это?",
    "Без окон, без дверей, полна горница людей. Что это?",
    "Что принадлежит тебе, но другие используют чаще?",
    "Зимой и летом одним цветом. Что это?",
    "Чем можно поделиться, не теряя этого?"
)
private val answers = listOf(
    setOf("яма", "яму"), setOf("огурец", "арбуз"),
    setOf("имя", "твоё имя", "твое имя"), setOf("ель", "елка", "ёлка", "сосна"),
    setOf("знания", "знанием", "опыт")
)

@Composable
fun PuzzleScreen(onSolved: () -> Unit) {
    val context = LocalContext.current
    var index by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(250)
        }
    }
    val remaining = ((SessionStore.endAt(context) - now).coerceAtLeast(0) / 1000)
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text("MINDLOCK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Приложение временно заблокировано")
                Spacer(Modifier.height(22.dp))
                Text("Загадка ${index + 1} из 5", style = MaterialTheme.typography.titleMedium)
                Text(riddles[index], style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = answer, onValueChange = { answer = it; error = false },
                    label = { Text("Твой ответ") }, modifier = Modifier.fillMaxWidth())
                if (error) Text("Ответ неверный. Попробуй ещё раз.", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    val normalized = answer.trim().lowercase().replace("ё", "е")
                    val valid = answers[index].any { it.replace("ё", "е") == normalized }
                    if (valid) {
                        if (index == 4) onSolved() else { index++; answer = ""; error = false }
                    } else error = true
                }, enabled = answer.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                    Text(if (index == 4) "Завершить разблокировку" else "Ответить")
                }
                Spacer(Modifier.height(18.dp))
                Text("До конца таймера: ${remaining / 60} мин ${remaining % 60} сек",
                    color = MaterialTheme.colorScheme.secondary)
                Text("По окончании времени блокировка снимется автоматически.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
