package app.noxis.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import app.iptv.tv.L
import java.util.Locale

fun main() = application {
    L.en = Locale.getDefault().language.lowercase() !in setOf("ru", "uk", "be", "kk")
    val state = AppState(Settings(AppDirs.base))
    val windowState = WindowState(width = androidx.compose.ui.unit.Dp(1280f), height = androidx.compose.ui.unit.Dp(760f))

    Window(onCloseRequest = { exitApplication() }, title = "Noxis IPTV Desktop 1.0.0", state = windowState) {
        DesktopApp(state, windowState)
    }
}
