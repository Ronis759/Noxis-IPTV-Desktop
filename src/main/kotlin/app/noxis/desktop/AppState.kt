package app.noxis.desktop

import app.iptv.tv.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/** Состояние приложения: источники, каналы, программа, выбранный канал и напоминания. */
class AppState(val settings: Settings) {
    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels: StateFlow<List<Channel>> = _channels
    private val _epg = MutableStateFlow<Epg>(Epg(emptyMap(), emptyMap(), emptyMap()))
    val epg: StateFlow<Epg> = _epg
    private val _current = MutableStateFlow<Channel?>(null)
    val current: StateFlow<Channel?> = _current
    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status
    private val _sourceNames = MutableStateFlow<List<String>>(emptyList())
    val sourceNames: StateFlow<List<String>> = _sourceNames

    @Volatile private var generation = 0

    var reminders: Set<String>
        get() = (settings.get("rem").takeIf { it.isNotEmpty() } ?: "").split("|").filter { it.isNotEmpty() }.toSet()
        private set(value) { settings.set("rem", value.joinToString("|")) }

    fun hasReminder(c: Channel, p: Prog): Boolean = c.okey + "|" + p.s in reminders

    fun toggleReminder(c: Channel, p: Prog): Boolean {
        val key = c.okey + "|" + p.s
        val set = reminders.toMutableSet()
        val had = !set.add(key)
        if (had) set.remove(key)
        reminders = set
        return !had
    }

    /** Загрузить плейлист по ссылке или из локального файла. */
    fun loadPlaylist(url: String) {
        val gen = ++generation
        _status.value = "Загрузка плейлиста…"
        try {
            val text = if (url.startsWith("http", true)) {
                Iptv.text(Iptv.http(url, true, Iptv.MAX_PLAYLIST))
            } else File(url).readText(Charsets.UTF_8)
            val pl = Iptv.parseM3u(text)
            if (gen != generation) return
            _channels.value = pl.ch
            _sourceNames.value = listOf(Iptv.hostOf(url))
            settings.set("pl", url)
            _status.value = "Каналов: ${pl.ch.size}"
            if (pl.epgUrl.isNotEmpty()) loadEpg(pl.epgUrl, pl.ch)
        } catch (e: Exception) {
            _status.value = "Ошибка: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    /** Загрузить XMLTV и сопоставить каналы. */
    fun loadEpg(url: String, chans: List<Channel> = _channels.value) {
        val gen = generation
        _status.value = "Загрузка программы…"
        try {
            val f = File(AppDirs.base, "epg.xml")
            if (url.startsWith("http", true)) Iptv.download(url, f, null, Iptv.MAX_PLAYLIST)
            else File(url).copyTo(f, true)
            val tz = Tz.parse(settings.get("tzm", "0"))
            val e = Iptv.parseEpg(f, tz, chans)
            if (gen != generation) return
            _epg.value = e
            _status.value = "Программа: ${e.map.size} каналов"
        } catch (e: Exception) {
            _status.value = "Ошибка программы: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    fun select(c: Channel) { _current.value = c; settings.setInt("last", c.idx) }

    /** Список передач канала по убыванию времени: будущие сверху, текущая в центре, архив ниже. */
    fun programs(c: Channel): List<Prog> {
        val eid = Iptv.matchEid(_epg.value, c)
        val n = System.currentTimeMillis() / 1000
        return (_epg.value.map[eid] ?: emptyList())
            .filter { it.e > it.s && it.e > n - 14 * 86400L }
            .sortedByDescending { it.s }
    }

    fun liveIndex(list: List<Prog>): Int {
        val n = System.currentTimeMillis() / 1000
        return list.indexOfFirst { it.s <= n && n < it.e }
            .takeIf { it >= 0 } ?: list.indexOfLast { it.s > n }.takeIf { it >= 0 } ?: 0
    }

    fun now() = System.currentTimeMillis() / 1000
}
