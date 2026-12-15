package net.theniceway.launcher

import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF174B2B)
private val Leaf = Color(0xFF55C95B)
private val Deep = Color(0xFF102719)
private val Panel = Color(0xFF1B3827)
private val Cream = Color(0xFFF1F6E9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NiceWayApp() }
    }
}

@Composable
private fun NiceWayApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("Главная") }
    var version by remember { mutableStateOf("1.20.1") }
    var showLaunchInfo by remember { mutableStateOf(false) }
    val pages = listOf("Главная", "Моды", "Мои моды", "Сборки", "Ресурспаки", "Шейдеры", "Скин-студия", "Серверы", "Настройки")
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Leaf, onPrimary = Deep, background = Deep,
            surface = Panel, onSurface = Cream, secondary = Color(0xFFA7DDA2)
        )
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF285C35), Deep)))) {
            val wide = maxWidth >= 700.dp
            Row(Modifier.fillMaxSize().padding(if (wide) 18.dp else 10.dp)) {
                if (wide) {
                    Column(
                        Modifier.width(205.dp).fillMaxHeight()
                            .background(Color(0xCC102719), RoundedCornerShape(22.dp)).padding(14.dp)
                    ) {
                        Text("THE NICE WAY", color = Leaf, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("LAUNCHER", color = Cream, fontSize = 11.sp, letterSpacing = 3.sp)
                        Spacer(Modifier.height(26.dp))
                        pages.forEach { NavItem(it, page == it) { page = it } }
                        Spacer(Modifier.weight(1f))
                        Text("СВОЙ МИР. СВОИ ПРАВИЛА.", color = Color.LightGray, fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(16.dp))
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xCC102719), RoundedCornerShape(18.dp)).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(page.uppercase(), color = Cream, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Твой Minecraft — твои правила", color = Color(0xFFB7D4B8), fontSize = 12.sp)
                        }
                        Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                            Text("  ●  Локальный профиль  ", color = Leaf, modifier = Modifier.padding(8.dp), fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    when (page) {
                        "Главная" -> HomeScreen(version, { version = it }, { page = "Сборки" }, {
                            val packages = listOf("org.angelauramc.amethyst", "org.angelauramc.amethyst.debug")
                            val launchIntent = packages.firstNotNullOfOrNull { packageName ->
                                try { context.packageManager.getLaunchIntentForPackage(packageName) } catch (_: Exception) { null }
                            }
                            if (launchIntent != null) context.startActivity(launchIntent)
                            else showLaunchInfo = true
                        })
                        "Моды" -> ModsScreen(version)
                        "Мои моды" -> InstalledModsScreen(version)
                        "Серверы" -> ServersScreen()
                        "Сборки" -> BuildsScreen(version, { version = it })
                        else -> PlaceholderScreen(page)
                    }
        if (showLaunchInfo) {
            AlertDialog(
                onDismissRequest = { showLaunchInfo = false },
                title = { Text("Игровой движок не найден") },
                text = { Text("Для запуска Minecraft Java пока используется отдельный движок Amethyst — наследник PojavLauncher. Установи Amethyst из официального проекта AngelAuraMC, открой его один раз и настрой аккаунт и версию игры. После этого кнопка ИГРАТЬ сможет открыть его. Встроенного runtime внутри The Nice Way Launcher пока нет.") },
                confirmButton = { TextButton(onClick = { showLaunchInfo = false }) { Text("ПОНЯТНО") } }
            )
        }
                    if (!wide) {
                        Spacer(Modifier.height(10.dp))
                        LazyColumn(
                            Modifier.fillMaxWidth().height(62.dp)
                                .background(Color(0xEE102719), RoundedCornerShape(16.dp)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    pages.forEach { p ->
                                        Text(p, color = if (page == p) Leaf else Cream, fontSize = 11.sp,
                                            modifier = Modifier.clickable { page = p }.padding(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .background(if (selected) Color(0xFF285C35) else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (selected) "◆" else "◇", color = Leaf)
        Spacer(Modifier.width(10.dp))
        Text(label, color = if (selected) Cream else Color(0xFFB8CBBB), fontSize = 14.sp)
    }
}

@Composable
private fun HomeScreen(version: String, onVersion: (String) -> Unit, onBuilds: () -> Unit, onPlay: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    Modifier.weight(1f).background(Brush.linearGradient(listOf(Color(0xFF3C8D43), Color(0xFF1B482B))), RoundedCornerShape(22.dp)).padding(20.dp)
                ) {
                    Text("ПРИВЕТ, ИГРОК!", color = Color(0xFFC8F4C3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Время создать\\nсвой мир.", color = Cream, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(12.dp))
                    Text("The Nice Way Launcher — независимый лаунчер Minecraft Java для Android.", color = Color(0xFFD8E9D5), fontSize = 13.sp)
                }
                Column(
                    Modifier.widthIn(min = 120.dp, max = 190.dp).background(Color(0xFF274C31), RoundedCornerShape(22.dp)).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    Text("⛏", fontSize = 48.sp)
                    Text("ТВОЙ ПЕРСОНАЖ", color = Cream, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Скин можно будет добавить позже", color = Color.LightGray, fontSize = 10.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureCard("Мой скин", "Редактор персонажа", Modifier.weight(1f), "☺")
                FeatureCard("Играть с друзьями", "Скоро", Modifier.weight(1f), "♧")
                FeatureCard("Сборки", "Управление профилями", Modifier.weight(1f), "▦", onBuilds)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Color(0xDD102719), RoundedCornerShape(22.dp)).padding(20.dp)) {
                Text("МОЯ СБОРКА", color = Leaf, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text("Minecraft Java Edition", color = Cream, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                Text("Выбери версию для будущей установки", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { expanded = true }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Cream)) {
                        Text("Версия: $version  ▾")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("1.21.4", "1.20.1", "1.19.4", "1.16.5", "1.12.2", "1.8.9").forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = { onVersion(it); expanded = false })
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Leaf, contentColor = Deep),
                    shape = RoundedCornerShape(15.dp)) {
                    Text("▶  ИГРАТЬ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text("Игровой движок подключается следующим этапом.", color = Color(0xFFFFD18A), fontSize = 11.sp)
                OutlinedButton(onClick = onBuilds, modifier = Modifier.fillMaxWidth()) { Text("ОТКРЫТЬ СБОРКИ") }
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, modifier: Modifier, glyph: String, click: () -> Unit = {}) {
    Column(modifier.background(Color(0xCC1B3827), RoundedCornerShape(18.dp)).clickable(onClick = click).padding(14.dp)) {
        Text(glyph, fontSize = 25.sp, color = Leaf)
        Spacer(Modifier.height(8.dp))
        Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(subtitle, color = Color.LightGray, fontSize = 10.sp)
    }
}

@Composable
private fun BuildsScreen(version: String, onVersion: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xCC102719), RoundedCornerShape(22.dp)).padding(20.dp)) {
        Text("МОИ СБОРКИ", color = Leaf, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Text("Профили Minecraft", color = Cream, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Здесь будут отдельные папки игры, моды и настройки для каждой сборки.", color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Новая сборка", color = Cream, fontWeight = FontWeight.Bold)
                Text("Выбрана версия: $version", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1.12.2", "1.16.5", "1.20.1").forEach { v ->
                        FilterChip(selected = version == v, onClick = { onVersion(v) }, label = { Text(v) })
                    }
                }
                Text("Создание профиля появится в следующем этапе.", color = Color(0xFFFFD18A), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(page: String) {
    Column(Modifier.fillMaxSize().background(Color(0xCC102719), RoundedCornerShape(22.dp)).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✦", color = Leaf, fontSize = 42.sp)
        Text(page, color = Cream, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Этот раздел будет реализован отдельно. Никаких фальшивых кнопок — только функции, которые действительно работают.", color = Color.LightGray, fontSize = 13.sp)
    }
}
