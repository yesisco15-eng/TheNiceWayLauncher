package net.theniceway.launcher

import android.text.format.Formatter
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

@Composable
fun InstalledModsScreen(gameVersion: String) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<InstalledMod?>(null) }
    val mods = remember(gameVersion, refresh) { LocalContentRepository.installedMods(context, gameVersion) }
    val cream = Color(0xFFF1F6E9)
    val leaf = Color(0xFF55C95B)

    Column(Modifier.fillMaxSize().background(Color(0xCC102719), RoundedCornerShape(22.dp)).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("УСТАНОВЛЕННЫЕ МОДЫ", color = leaf, fontSize = 12.sp)
                Text("Minecraft $gameVersion", color = cream, fontSize = 23.sp)
            }
            TextButton(onClick = { refresh++ }) { Text("ОБНОВИТЬ") }
        }
        Text("Файлы в папке лаунчера: ${LocalContentRepository.modsDirectory(context, gameVersion).name}/", color = Color.LightGray, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        if (mods.isEmpty()) {
            Text("Пока нет скачанных JAR-модов для этой версии.", color = Color.LightGray)
        } else {
            Text("Найдено файлов: ${mods.size}", color = leaf, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mods, key = { it.name }) { mod ->
                    Surface(color = Color(0xFF1B3827), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(mod.name, color = cream, fontSize = 13.sp)
                                Text(Formatter.formatFileSize(context, mod.size), color = Color.LightGray, fontSize = 11.sp)
                            }
                            TextButton(onClick = { selected = mod }) { Text("УДАЛИТЬ", color = Color(0xFFFFA18E)) }
                        }
                    }
                }
            }
        }
    }
    selected?.let { mod ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("Удалить мод?") },
            text = { Text("Файл ${mod.name} будет удалён из папки лаунчера. Это не затронет другие версии Minecraft.") },
            confirmButton = {
                TextButton(onClick = {
                    LocalContentRepository.removeMod(context, gameVersion, mod.name)
                    selected = null
                    refresh++
                }) { Text("УДАЛИТЬ") }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("ОТМЕНА") } }
        )
    }
}
