package net.theniceway.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class ModItem(val id: String, val title: String, val description: String, val downloads: Long)

object ModrinthRepository {
    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 20000
        c.setRequestProperty("User-Agent", "TheNiceWayLauncher/0.2.0 (Android)")
        return try { c.inputStream.bufferedReader().use { it.readText() } } finally { c.disconnect() }
    }

    fun search(query: String, gameVersion: String, loader: String): List<ModItem> {
        val facets = JSONArray().put(JSONArray().put("project_type:mod"))
        if (gameVersion.isNotBlank()) facets.put(JSONArray().put("versions:" + gameVersion))
        if (loader != "Любой") facets.put(JSONArray().put("categories:" + loader.lowercase()))
        val url = "https://api.modrinth.com/v2/search?query=" + URLEncoder.encode(query, "UTF-8") +
            "&facets=" + URLEncoder.encode(facets.toString(), "UTF-8") + "&limit=30&index=relevance"
        val hits = JSONObject(get(url)).optJSONArray("hits") ?: JSONArray()
        return (0 until hits.length()).mapNotNull { i ->
            val o = hits.optJSONObject(i) ?: return@mapNotNull null
            ModItem(o.optString("project_id"), o.optString("title"), o.optString("description"), o.optLong("downloads"))
        }
    }

    fun install(context: Context, mod: ModItem, gameVersion: String, loader: String): File {
        val versions = JSONArray().put(gameVersion)
        val loaders = JSONArray().put(loader.lowercase())
        var url = "https://api.modrinth.com/v2/project/" + mod.id + "/version?game_versions=" + URLEncoder.encode(versions.toString(), "UTF-8")
        if (loader != "Любой") url += "&loaders=" + URLEncoder.encode(loaders.toString(), "UTF-8")
        val array = JSONArray(get(url))
        if (array.length() == 0) error("Для этой версии и загрузчика нет совместимого файла.")
        var file: JSONObject? = null
        for (i in 0 until array.length()) {
            val files = array.getJSONObject(i).optJSONArray("files") ?: continue
            for (j in 0 until files.length()) {
                val candidate = files.getJSONObject(j)
                if (candidate.optBoolean("primary")) { file = candidate; break }
                if (file == null) file = candidate
            }
            if (file != null) break
        }
        val info = file ?: error("Файл мода не найден.")
        val name = info.getString("filename")
        if (!name.endsWith(".jar", true)) error("Получен файл неподдерживаемого формата.")
        val folder = File(context.getExternalFilesDir(null), "minecraft/" + gameVersion + "/mods")
        if (!folder.exists() && !folder.mkdirs()) error("Не удалось создать папку mods.")
        val target = File(folder, name)
        val c = URL(info.getString("url")).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 60000
        return try { c.inputStream.use { input -> target.outputStream().use { input.copyTo(it) } }; target } finally { c.disconnect() }
    }
}
