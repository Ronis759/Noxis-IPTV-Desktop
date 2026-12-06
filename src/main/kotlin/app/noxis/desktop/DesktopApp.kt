package app.noxis.desktop

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.WindowState

/** Плеер на FFmpeg создаётся сразу: внешний VLC не нужен. */
@Composable
fun DesktopApp(state: AppState, windowState: WindowState) {
    val holder = rememberPlayer()
    MainScreen(state, holder.player, windowState)
}
