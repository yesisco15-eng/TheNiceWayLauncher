package net.theniceway.launcher

import android.content.Context
import java.io.File

data class InstalledMod(val file: File) {
    val name: String get() = file.name
    val size: Long get() = file.length()
}

object LocalContentRepository {
    fun modsDirectory(context: Context, gameVersion: String): File =
        File(context.getExternalFilesDir(null), "minecraft/$gameVersion/mods")

    fun installedMods(context: Context, gameVersion: String): List<InstalledMod> {
        val dir = modsDirectory(context, gameVersion)
        if (!dir.exists()) return emptyList()
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.equals("jar", ignoreCase = true) }
            ?.sortedBy { it.name.lowercase() }
            ?.map { InstalledMod(it) }
            ?: emptyList()
    }

    fun removeMod(context: Context, gameVersion: String, name: String): Boolean {
        val dir = modsDirectory(context, gameVersion).canonicalFile
        val target = File(dir, name).canonicalFile
        require(target.parentFile == dir) { "Недопустимое имя файла." }
        require(target.extension.equals("jar", ignoreCase = true)) { "Можно удалять только JAR-моды." }
        return target.isFile && target.delete()
    }
}
