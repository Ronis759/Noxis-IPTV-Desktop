package app.noxis.desktop

import java.io.File
import java.util.prefs.Preferences

/** Хранилище настроек (аналог SharedPreferences): ключ → строковое значение, файл в каталоге приложения. */
class Settings(private val dir: File) {
    private val file = File(dir, "settings.properties")
    private val data = LinkedHashMap<String, String>()
    private val prefs = Preferences.userNodeForPackage(Settings::class.java)

    init {
        dir.mkdirs()
        if (file.exists()) {
            file.readLines().forEach { line ->
                val i = line.indexOf('=')
                if (i > 0) data[line.substring(0, i)] = line.substring(i + 1)
            }
        }
    }

    fun get(key: String, def: String = ""): String = data[key] ?: def
    fun getInt(key: String, def: Int): Int = data[key]?.toIntOrNull() ?: def
    fun getBool(key: String, def: Boolean): Boolean = data[key]?.toBooleanStrictOrNull() ?: def

    fun set(key: String, value: String) { data[key] = value; save() }
    fun setInt(key: String, value: Int) = set(key, value.toString())
    fun setBool(key: String, value: Boolean) = set(key, value.toString())

    fun all(): Map<String, String> = data.toMap()

    private fun save() {
        val tmp = File(dir, "settings.tmp")
        tmp.writeText(data.map { "${it.key}=${it.value}" }.joinToString("\n"), Charsets.UTF_8)
        tmp.renameTo(file)
    }
}

object AppDirs {
    val base: File = File(System.getProperty("user.home"), ".noxis-iptv-desktop").apply { mkdirs() }
}
