package app.noxis.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.WindowState
import java.awt.Frame
import javax.swing.SwingUtilities

/** Создаёт плеер после появления окна и рисует главный экран. */
@Composable
fun DesktopApp(state: AppState, windowState: WindowState) {
    val holder = rememberPlayer()
    LaunchedEffect(Unit) {
        SwingUtilities.invokeLater {
            val f = Frame.getFrames().firstOrNull { it.isShowing }
            if (f != null) holder.create(f)
        }
    }
    holder.player?.let { MainScreen(state, it, windowState) }
}
