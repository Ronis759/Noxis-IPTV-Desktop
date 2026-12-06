package app.noxis.desktop

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.WindowState

/** Плеер создаётся только при первом воспроизведении: без VLC приложение всё равно открывается. */
@Composable
fun DesktopApp(state: AppState, windowState: WindowState) {
    MainScreen(state, player = null)
    //归来: плеер подключается из PlayerHolder по кнопке воспроизведения
}
