package app.noxis.desktop

import androidx.compose.runtime.Composable

class PlayerHolder {
    val player = Player()
}

@Composable
fun rememberPlayer(): PlayerHolder = androidx.compose.runtime.remember { PlayerHolder() }
