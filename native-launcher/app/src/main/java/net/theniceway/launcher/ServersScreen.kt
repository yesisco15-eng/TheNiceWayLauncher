package net.theniceway.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ServersScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var servers by remember { mutableStateOf(ServerRepository.load(context)) }
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("25565") }
    var statuses by remember { mutableStateOf<Map<String, ServerPing>>(emptyMap()) }
    var busy by remember { mutableStateOf<Set<String>>(emptySet()) }
    var message by remember { mutableStateOf("Добавь адрес сервера Minecraft Java.") }
    var showAdd by remember { mutableStateOf(false) }
    val cream = Color(0xFFF1F6E9)
    val leaf = Color(0xFF55C95B)

    Column(Modifier.fillMaxSize().background(Color(0xCC102719), RoundedCornerShape(22.dp)).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("СПИСОК СЕРВЕРОВ", color = leaf, fontSize = 12.sp)
                Text("Minecraft Java", color = cream, fontSize = 24.sp)
            }
            Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = leaf, contentColor = Color(0xFF102719))) { Text("+ ДОБАВИТЬ") }
        }
        Text(message, color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        if (servers.isEmpty()) Text("Список пуст. Добавь IP-адрес своего сервера.", color = Color.LightGray)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(servers, key = { _, s -> "${s.host}:${s.port}" }) { index, server ->
                val key = "${server.host}:${server.port}"
                val status = statuses[key]
                Surface(color = Color(0xFF1B3827), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(server.name, color = cream, fontSize = 16.sp)
                        Text(key, color = Color.LightGray, fontSize = 12.sp)
                        if (status != null) {
                            Text(if (status.online) "● Онлайн  ${status.players}  •  ${status.latencyMs} мс" else "● Нет ответа: ${status.error}", color = if (status.online) leaf else Color(0xFFFFA18E), fontSize = 11.sp)
                            if (status.online) Text(status.description, color = Color.LightGray, fontSize = 11.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                busy = busy + key
                                scope.launch {
                                    val result = withContext(Dispatchers.IO) { ServerRepository.ping(server) }
                                    statuses = statuses + (key to result)
                                    busy = busy - key
                                }
                            }, enabled = key !in busy) { Text(if (key in busy) "ПРОВЕРКА…" else "ПРОВЕРИТЬ") }
                            TextButton(onClick = {
                                servers = servers.filterIndexed { i, _ -> i != index }
                                ServerRepository.save(context, servers)
                                statuses = statuses - key
                            }) { Text("УДАЛИТЬ", color = Color(0xFFFFA18E)) }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Добавить сервер") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Адрес / IP") }, singleLine = true)
                    OutlinedTextField(value = port, onValueChange = { port = it.filter(Char::isDigit).take(5) }, label = { Text("Порт") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = port.toIntOrNull()
                    val cleanHost = host.trim()
                    if (cleanHost.isNotBlank() && !cleanHost.contains("://") && p != null && p in 1..65535) {
                        val item = SavedServer(name.trim().ifBlank { cleanHost }, cleanHost, p)
                        servers = (servers.filterNot { it.host.equals(item.host, true) && it.port == item.port } + item)
                        ServerRepository.save(context, servers)
                        name = ""; host = ""; port = "25565"; showAdd = false
                        message = "Сервер сохранён на этом устройстве."
                    } else message = "Проверь адрес и порт (1–65535)."
                }) { Text("СОХРАНИТЬ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("ОТМЕНА") } }
        )
    }
}
