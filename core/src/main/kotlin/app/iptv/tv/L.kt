package app.iptv.tv

import java.util.Locale

/** Локализация: по умолчанию русский, English подключается отдельным словарём. */
object L {
    @Volatile var en = false

    private val RU_LIKE = setOf("ru", "uk", "be", "kk")

    fun resolveEn(pref: String?, systemLang: String?): Boolean = when (pref) {
        "en" -> true
        "ru" -> false
        else -> (systemLang ?: "ru").lowercase(Locale.ROOT) !in RU_LIKE
    }

    fun t(ru: String): String = if (en) En.map[ru] ?: ru else ru

    private val slot = Regex("\\{(\\d+)\\}")

    fun f(ru: String, vararg a: Any?): String =
        slot.replace(t(ru)) { m -> a.getOrNull(m.groupValues[1].toInt())?.toString() ?: m.value }
}
