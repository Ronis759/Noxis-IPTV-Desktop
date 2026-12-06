package app.noxis.desktop

import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery
import uk.co.caprica.vlcj.player.component.EmbeddedMediaPlayerComponent
import java.awt.Canvas
import java.awt.Color
import java.awt.Frame
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

/** Плеер на libVLC: встроенное видео и полноэкранный режим. */
class Player(private val frame: Frame) {
    val component: EmbeddedMediaPlayerComponent
    val canvas: Canvas

    init {
        NativeDiscovery().discover()
        component = EmbeddedMediaPlayerComponent()
        canvas = component.videoSurfaceComponent() as Canvas
        canvas.background = Color.BLACK
        canvas.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) { if (e.clickCount == 2) toggleFullscreen() }
        })
    }

    fun play(url: String, startTime: Int = 0) {
        val opts = if (startTime > 0) arrayOf(":start-time=$startTime") else emptyArray()
        component.mediaPlayer().media().play(url, *opts)
    }

    fun stop() { component.mediaPlayer().controls().stop() }
    fun pause() { component.mediaPlayer().controls().pause() }
    fun setVolume(v: Int) { component.mediaPlayer().audio().setVolume(v.coerceIn(0, 200)) }
    fun volume(): Int = component.mediaPlayer().audio().volume()
    fun seek(ms: Long) { component.mediaPlayer().controls().setTime(ms) }
    fun time(): Long = component.mediaPlayer().status().time()
    fun length(): Long = component.mediaPlayer().status().length()
    fun isPlaying(): Boolean = component.mediaPlayer().status().isPlaying

    fun toggleFullscreen() {
        fullscreen = !fullscreen
        frame.extendedState = if (fullscreen) Frame.MAXIMIZED_BOTH else Frame.NORMAL
    }

    @Volatile private var fullscreen = false

    fun dispose() { component.release() }
}
