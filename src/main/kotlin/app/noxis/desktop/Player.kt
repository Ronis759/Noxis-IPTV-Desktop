package app.noxis.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.bytedeco.javacv.FFmpegFrameGrabber
import org.bytedeco.javacv.Java2DFrameConverter
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Плеер на FFmpeg (JavaCV), без внешнего VLC. Кадры отдаются в Compose как ImageBitmap —
 * никакого SwingPanel, поэтому видео не перекрывает интерфейс.
 */
class Player(private val onError: (String) -> Unit = {}) {
    private val _frame = MutableStateFlow<ImageBitmap?>(null)
    val frame: StateFlow<ImageBitmap?> = _frame

    private var grabber: FFmpegFrameGrabber? = null
    private val running = AtomicBoolean(false)
    private var thread: Thread? = null
    private var url = ""
    private var startSec = 0
    private val converter = Java2DFrameConverter()

    fun play(url: String, startTime: Int = 0) {
        stop()
        this.url = url
        this.startSec = startTime
        running.set(true)
        thread = Thread({
            try {
                val g = FFmpegFrameGrabber(url)
                if (startTime > 0) g.setOption("ss", startTime.toString())
                g.start()
                grabber = g
                while (running.get()) {
                    val f = g.grab() ?: break
                    val img = converter.convert(f) ?: continue
                    _frame.value = img.toComposeBitmap()
                }
            } catch (e: Throwable) {
                if (running.get()) onError("Ошибка воспроизведения: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                try { grabber?.stop() } catch (_: Throwable) {}
                try { grabber?.release() } catch (_: Throwable) {}
                grabber = null
                running.set(false)
            }
        }, "noxis-ffmpeg").apply { isDaemon = true; start() }
    }

    fun stop() { running.set(false); thread?.interrupt(); thread = null }
    fun pause() { stop() }
    fun setVolume(v: Int) {}
    fun volume() = 100
    fun seek(ms: Long) { play(url, (ms / 1000).toInt()) }
    fun time() = 0L
    fun length() = 0L
    fun isPlaying() = running.get()
    fun toggleFullscreen() {}
    fun dispose() { stop() }
}

/** Перевод BufferedImage в Compose ImageBitmap через PNG + Skia. */
private fun java.awt.image.BufferedImage.toComposeBitmap(): ImageBitmap {
    val ba = ByteArrayOutputStream()
    ImageIO.write(this, "png", ba)
    return Image.makeFromEncoded(ba.toByteArray()).toComposeImageBitmap()
}
