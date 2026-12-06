package app.noxis.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.awt.Frame

class PlayerHolder {
    var player by mutableStateOf<Player?>(null)
        private set

    fun create(frame: Frame) {
        if (player == null) player = Player(frame)
    }
}

@Composable
fun rememberPlayer(): PlayerHolder = androidx.compose.runtime.remember { PlayerHolder() }
