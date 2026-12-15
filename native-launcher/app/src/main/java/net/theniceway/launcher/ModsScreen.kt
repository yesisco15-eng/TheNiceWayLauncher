package net.theniceway.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun ModsScreen(gameVersion: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var loader by remember { mutableStateOf("Fabric") }
    var results by remember { mutableStateOf<List<ModItem>>(emptyList()) }
    var installed by remember { mutableStateOf(setOf<String>()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Каталог Modrinth. Выбери загрузчик и найди моды.") }
    val cream = Color(0xFFF1F6E9)
    val leaf = Color(0xFF55C95B)
    Column(Modifier.fillMaxSize().background(Color(0xCC102719), RoundedCornerShape(22.dp)).padding(16.dp)) {
        Text("КАТАЛОГ МОДОВ", color = leaf, fontSize = 12.sp)
        Text("Modrinth", color = cream, fontSize = 25.sp)
        Text("Minecraft " + gameVersion, color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Название мода") }, placeholder = { Text("Например, ReplayMod") })
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Fabric", "Forge", "NeoForge", "Quilt", "Любой").forEach { value ->
                FilterChip(selected = loader == value, onClick = { loader = value }, label = { Text(value, fontSize = 10.sp) })
            }
        }
        Button(onClick = {
            busy = true
            message = "Ищем моды…"
            scope.launch {
                try {
                    results = withContext(Dispatchers.IO) { ModrinthRepository.search(query, gameVersion, loader) }
                    message = "Найдено: " + results.size
                } catch (e: Exception) { message = "Ошибка каталога: " + (e.message ?: "нет соединения") }
                finally { busy = false }
            }
        }, enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = leaf, contentColor = Color(0xFF102719))) {
            Text(if (busy) "ПОИСК…" else "НАЙТИ МОДЫ")
        }
        Text(message, color = Color(0xFFB7D4B8), fontSize = 12.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results, key = { it.id }) { mod ->
                Surface(color = Color(0xFF1B3827), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(mod.title, color = cream, fontSize = 16.sp)
                        Text(mod.description, color = Color.LightGray, fontSize = 11.sp, maxLines = 3)
                        Text("Загрузок: " + mod.downloads, color = Color(0xFFB7D4B8), fontSize = 10.sp)
                        Button(onClick = {
                            busy = true
                            scope.launch {
                                try {
                                    val f = withContext(Dispatchers.IO) { ModrinthRepository.install(context, mod, gameVersion, loader) }
                                    installed = installed + mod.id
                                    message = "Установлено: " + f.name
                                } catch (e: Exception) { message = "Не удалось скачать: " + (e.message ?: "ошибка") }
                                finally { busy = false }
                            }
                        }, enabled = !busy && mod.id !in installed, colors = ButtonDefaults.buttonColors(containerColor = leaf, contentColor = Color(0xFF102719))) {
                            Text(if (mod.id in installed) "УСТАНОВЛЕН" else "СКАЧАТЬ")
                        }
                    }
                }
            }
        }
    }
}
