package app.noxis.desktop

import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowState
import app.iptv.tv.Channel
import app.iptv.tv.Prog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainScreen(state: AppState, player: Player?, windowState: WindowState) {
    val settings = state.settings
    var themeId by remember { mutableStateOf(settings.get("theme", "teal")) }
    val scheme = Schemes.byId(themeId)
    var glass by remember { mutableStateOf(settings.getBool("glass", true)) }
    var tvos by remember { mutableStateOf(settings.getBool("tvos", true)) }
    var panel by remember { mutableStateOf<Panel>(Panel.None) }
    var sourceDialog by remember { mutableStateOf(false) }
    var sourceUrl by remember { mutableStateOf(settings.get("pl")) }
    var toast by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val saved = settings.get("pl")
        if (saved.isNotEmpty()) state.loadPlaylist(saved)
    }
    LaunchedEffect(state.status.value) {
        toast = state.status.value
        if (toast.isNotEmpty()) { delay(3500); toast = "" }
    }

    val channels by state.channels.collectAsState()
    var guide by remember { mutableStateOf<Channel?>(null) }
    var selectedChannel by remember { mutableStateOf(0) }
    var selectedProg by remember { mutableStateOf<Prog?>(null) }
    val progListState = rememberLazyListState()
    val chListState = rememberLazyListState()

    fun currentChannel(): Channel? = state.current.value ?: channels.getOrNull(selectedChannel)
    fun play(ch: Channel, start: Int = 0) {
        if (player == null) { toast = "Плеер ещё загружается"; return }
        state.select(ch); player.play(ch.url, start); panel = Panel.None
    }

    fun openArchive(ch: Channel?) {
        if (ch == null) return
        guide = ch
        panel = Panel.Archive
        selectedProg = null
        scope.launch {
            delay(if (tvos) 120L else 0L)
            val progs = state.programs(ch)
            if (progs.isNotEmpty()) progListState.scrollToItem((state.liveIndex(progs) - 3).coerceAtLeast(0))
        }
    }

    MaterialTheme(colors = darkColors(
        primary = scheme.accentColor, primaryVariant = scheme.accentColor, secondary = scheme.accentColor,
        background = scheme.deepColor, surface = scheme.panelColor,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colors.background)) {
            Box(Modifier.matchParentSize().padding(top = 64.dp,
                start = if (panel == Panel.Channels) 420.dp else 0.dp,
                end = if (panel == Panel.Archive || panel == Panel.Settings) (if (panel == Panel.Archive) 520.dp else 720.dp) else 0.dp)
                .clip(RoundedCornerShape(8.dp)).background(Color.Black)) {
                player?.let { p ->
                    val frame by p.frame.collectAsState()
                    if (frame != null) Image(frame!!, null, Modifier.fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                windowState.placement = if (windowState.placement == androidx.compose.ui.window.WindowPlacement.Fullscreen)
                                    androidx.compose.ui.window.WindowPlacement.Floating
                                else androidx.compose.ui.window.WindowPlacement.Fullscreen
                            })
                        }, contentScale = ContentScale.Crop)
                    else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Выберите канал", color = scheme.grayColor, fontSize = 16.sp)
                    }
                }
            }

            Row(Modifier.align(Alignment.TopStart).padding(12.dp).fillMaxWidth().height(52.dp)
                .background(scheme.panelColor.copy(alpha = 0.9f), RoundedCornerShape(8.dp)),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(currentChannel()?.name ?: "Noxis IPTV", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(scheme.panelColor.copy(alpha = 0.75f), RoundedCornerShape(8.dp)).padding(10.dp, 6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopButton("Пауза") { player?.pause() }
                    TopButton("Каналы") { panel = if (panel == Panel.Channels) Panel.None else Panel.Channels }
                    TopButton("Архив") { openArchive(currentChannel()) }
                    TopButton("Настройки") { panel = if (panel == Panel.Settings) Panel.None else Panel.Settings }
                    TopButton("Источник") { sourceDialog = true }
                }
            }

            AnimatedVisibility(panel == Panel.Channels, enter = slideInHorizontally { -it }, exit = slideOutHorizontally { -it },
                modifier = Modifier.align(Alignment.CenterStart)) {
                ChannelPanel(state, channels, scheme, glass, selectedChannel, chListState,
                    onSelect = { selectedChannel = it }, onPlay = { play(it) }, onArchive = { openArchive(it) })
            }
            AnimatedVisibility(panel == Panel.Archive, enter = slideInHorizontally { it }, exit = slideOutHorizontally { it },
                modifier = Modifier.align(Alignment.CenterEnd)) {
                ArchivePanel(state, guide, scheme, glass, progListState, selectedProg,
                    onSelect = { selectedProg = it },
                    onPick = { p ->
                        val c = guide ?: return@ArchivePanel
                        val n = state.now()
                        when {
                            p.s > n -> { val added = state.toggleReminder(c, p)
                                toast = if (added) "Напоминание установлено: ${p.title}" else "Напоминание снято: ${p.title}" }
                            p.s <= n && n < p.e -> play(c)
                            else -> play(c, (p.s - state.now()).coerceAtLeast(0).toInt())
                        }
                    })
            }
            AnimatedVisibility(panel == Panel.Settings, enter = slideInHorizontally { it }, exit = slideOutHorizontally { it },
                modifier = Modifier.align(Alignment.CenterEnd)) {
                SettingsPanel(scheme, themeId, glass, tvos,
                    onTheme = { themeId = it; settings.set("theme", it) },
                    onGlass = { glass = it; settings.setBool("glass", it) },
                    onTvos = { tvos = it; settings.setBool("tvos", it) },
                    onClose = { panel = Panel.None })
            }

            if (toast.isNotEmpty()) {
                Text(toast, color = Color.White, fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp)
                        .background(scheme.cardColor.copy(alpha = 0.95f), RoundedCornerShape(10.dp))
                        .border(1.dp, scheme.strokeColor, RoundedCornerShape(10.dp)).padding(12.dp))
            }
        }
    }
    if (sourceDialog) SourceDialog(sourceUrl, { sourceUrl = it }, {
        sourceDialog = false; state.loadPlaylist(sourceUrl)
    }) { sourceDialog = false }
}

private sealed class Panel { object None : Panel(); object Channels : Panel(); object Archive : Panel(); object Settings : Panel() }

@Composable
private fun TopButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xCC151D23)),
        shape = RoundedCornerShape(8.dp), modifier = Modifier.height(36.dp)) {
        Text(text, fontSize = 14.sp, color = Color.White)
    }
}

@Composable
private fun ChannelPanel(state: AppState, channels: List<Channel>, scheme: Scheme, glass: Boolean,
                         selected: Int, listState: LazyListState, onSelect: (Int) -> Unit,
                         onPlay: (Channel) -> Unit, onArchive: (Channel) -> Unit) {
    var filter by remember { mutableStateOf("") }
    val shown = remember(channels, filter) { if (filter.isBlank()) channels else channels.filter { it.name.contains(filter, true) } }
    Column(Modifier.fillMaxHeight().width(420.dp).padding(12.dp)
        .background(if (glass) scheme.panelColor.copy(alpha = 0.94f) else scheme.panelColor, RoundedCornerShape(16.dp))
        .border(1.dp, scheme.strokeColor, RoundedCornerShape(16.dp))) {
        Text("Все каналы", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
        OutlinedTextField(filter, { filter = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            placeholder = { Text("Поиск", color = scheme.grayColor) }, singleLine = true,
            colors = TextFieldDefaults.outlinedTextFieldColors(textColor = Color.White,
                focusedBorderColor = scheme.accentColor, unfocusedBorderColor = scheme.strokeColor))
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
            itemsIndexed(shown) { i, ch ->
                val hot = i == selected
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hot) (if (glass) scheme.accentColor.copy(alpha = 0.22f) else scheme.btnColor) else Color.Transparent)
                    .border(if (hot) 2.dp else 0.dp, if (hot) scheme.accentColor.copy(alpha = 0.8f) else Color.Transparent, RoundedCornerShape(12.dp))
                    .clickable { onSelect(i); onPlay(ch) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(scheme.cardColor, RoundedCornerShape(4.dp)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ch.name, color = if (hot) Color.White else scheme.subColor, fontSize = 16.sp, maxLines = 1)
                        val progs = state.programs(ch); val at = state.liveIndex(progs)
                        progs.getOrNull(at)?.let { Text(it.title, color = scheme.grayColor, fontSize = 13.sp, maxLines = 1) }
                    }
                    IconButton(onClick = { onArchive(ch) }) { Icon(Icons.Default.PlayArrow, null, tint = scheme.accentColor, modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ArchivePanel(state: AppState, ch: Channel?, scheme: Scheme, glass: Boolean,
                         listState: LazyListState, selected: Prog?, onSelect: (Prog) -> Unit, onPick: (Prog) -> Unit) {
    if (ch == null) return
    val progs = remember(ch, state.epg.value) { state.programs(ch) }
    val n = state.now()
    Column(Modifier.fillMaxHeight().width(520.dp).padding(12.dp)
        .background(if (glass) scheme.panelColor.copy(alpha = 0.96f) else scheme.panelColor, RoundedCornerShape(16.dp))
        .border(1.dp, scheme.strokeColor, RoundedCornerShape(16.dp))) {
        Text("Архив: ${ch.name}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
        Text("тип: ${ch.ctype.ifEmpty { "flussonic" }}, дней: ${if (ch.days > 0) ch.days else 7}",
            color = scheme.grayColor, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 12.dp))
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
            itemsIndexed(progs) { _, p ->
                val live = p.s <= n && n < p.e
                val future = p.s > n
                val ink = when { live -> Color.White; future -> FUTURE_COLOR; else -> ARCHIVE_COLOR }
                val stripe = when { live -> scheme.accentColor; future -> FUTURE_COLOR; else -> ARCHIVE_COLOR }
                val hot = selected === p
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hot) scheme.accentColor.copy(alpha = 0.16f) else Color.Transparent)
                    .border(if (hot) 2.dp else 0.dp, if (hot) scheme.accentColor.copy(alpha = 0.7f) else Color.Transparent, RoundedCornerShape(12.dp))
                    .clickable { onSelect(p); onPick(p) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(4.dp).height(36.dp).background(stripe, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.title, color = ink, fontSize = 16.sp, maxLines = 1)
                        val status = when { live -> " · в эфире"; future -> " · ещё не было"; else -> "" }
                        Text(dateLabel(p.s) + "  " + hm(p.s) + "–" + hm(p.e) + status,
                            color = if (future) scheme.grayColor else scheme.subColor, fontSize = 13.sp)
                    }
                    if (future && state.hasReminder(ch, p)) Text("⏰", fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsPanel(scheme: Scheme, themeId: String, glass: Boolean, tvos: Boolean,
                          onTheme: (String) -> Unit, onGlass: (Boolean) -> Unit, onTvos: (Boolean) -> Unit, onClose: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    Row(Modifier.fillMaxHeight().width(720.dp).padding(12.dp)
        .background(scheme.panelColor, RoundedCornerShape(16.dp))
        .border(1.dp, scheme.strokeColor, RoundedCornerShape(16.dp))) {
        Column(Modifier.width(200.dp).padding(8.dp)) {
            listOf("Оформление", "О программе").forEachIndexed { i, t ->
                Button(onClick = { tab = i }, modifier = Modifier.fillMaxWidth().padding(4.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = if (tab == i) scheme.btnColor else Color.Transparent)) {
                    Text(t, color = if (tab == i) scheme.accentColor else scheme.subColor, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Column(Modifier.weight(1f).padding(16.dp)) {
            if (tab == 0) {
                Text("Тема оформления", color = Color.White, fontSize = 20.sp)
                Schemes.all.forEach { s ->
                    Button(onClick = { onTheme(s.id) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = if (s.id == themeId) scheme.btnColor else scheme.cardColor)) {
                        Text(s.name, color = if (s.id == themeId) scheme.accentColor else Color.White, modifier = Modifier.fillMaxWidth())
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(glass, { onGlass(it) }); Text("Жидкое стекло", color = Color.White)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(tvos, { onTvos(it) }); Text("Анимации tvOS", color = Color.White)
                }
            } else {
                Text("Noxis IPTV Desktop", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Версия 1.0.0 — настольная версия Noxis IPTV", color = scheme.subColor, fontSize = 15.sp, modifier = Modifier.padding(top = 12.dp))
                Text("Плейлист, EPG, архив и напоминания. Плеер — libVLC.", color = scheme.grayColor, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Закрыть") }
        }
    }
}

@Composable
private fun SourceDialog(url: String, onUrl: (String) -> Unit, onSave: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(onDismissRequest = onCancel, title = { Text("Источник плейлиста") },
        text = { Column {
            Text("Ссылка http(s) или путь к локальному M3U файлу", fontSize = 13.sp)
            OutlinedTextField(url, onUrl, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true)
        } },
        confirmButton = { Button(onSave) { Text("Загрузить") } },
        dismissButton = { TextButton(onCancel) { Text("Отмена") } })
}

private val ARCHIVE_COLOR = Color(0xFF7FC8FFL)
private val FUTURE_COLOR = Color(0xFF8A9AA5L)

private fun hm(t: Long): String {
    val c = java.util.Calendar.getInstance().apply { timeInMillis = t * 1000 }
    return "%02d:%02d".format(c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE))
}

private fun dateLabel(t: Long): String {
    val c = java.util.Calendar.getInstance().apply { timeInMillis = t * 1000 }
    fun day(x: java.util.Calendar) = x.get(java.util.Calendar.YEAR) * 10000 + x.get(java.util.Calendar.DAY_OF_YEAR)
    return when (day(c)) {
        day(java.util.Calendar.getInstance()) -> "сегодня"
        day(java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }) -> "вчера"
        day(java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, 1) }) -> "завтра"
        else -> "%02d.%02d".format(c.get(java.util.Calendar.DAY_OF_MONTH), c.get(java.util.Calendar.MONTH) + 1)
    }
}
