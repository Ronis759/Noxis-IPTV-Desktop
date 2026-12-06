package app.noxis.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.bytedeco.javacv.FFmpegFrameGrabber
import org.bytedeco.javacv.Frame
import org.bytedeco.javacv.Java2DFrameConverter
import java.io.ByteArrayOutputStream
import java.nio.ShortBuffer
import java.util.concurrent.atomic.AtomicBoolean
import javax.imageio.ImageIO
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine

/**
 * Плеер на FFmpeg (JavaCV) без внешнего VLC. Видео — Compose ImageBitmap,
 * звук — через javax.sound.sampled (PCM short → SourceDataLine).
 */
class Player(private val onError: (String) -> Unit = {}) {
    private val _frame = MutableStateFlow<ImageBitmap?>(null)
    val frame: StateFlow<ImageBitmap?> = _frame
    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing

    private var videoGrabber: FFmpegFrameGrabber? = null
    private var audioGrabber: FFmpegFrameGrabber? = null
    private var line: SourceDataLine? = null
    private val running = AtomicBoolean(false)
    private var videoThread: Thread? = null
    private var audioThread: Thread? = null
    private var url = ""
    private var startSec = 0
    private var volume = 100
    private val converter = Java2DFrameConverter()

    fun play(url: String, startTime: Int = 0) {
        stop()
        this.url = url
        this.startSec = startTime
        running.set(true)
        _playing.value = true
        videoThread = Thread({
            try {
                val g = FFmpegFrameGrabber(url)
                if (startTime > 0) g.setOption("ss", startTime.toString())
                g.start()
                videoGrabber = g
                while (running.get()) {
                    val f = g.grab() ?: break
                    val img = converter.convert(f) ?: continue
                    _frame.value = img.toComposeBitmap()
                }
            } catch (e: Throwable) {
                if (running.get()) onError("Ошибка видео: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                try { videoGrabber?.stop(); videoGrabber?.release() } catch (_: Throwable) {}
                videoGrabber = null
            }
        }, "noxis-video").apply { isDaemon = true; start() }

        audioThread = Thread({
            try {
                val g = FFmpegFrameGrabber(url)
                if (startTime > 0) g.setOption("ss", startTime.toString())
                g.start()
                audioGrabber = g
                val ch = g.audioChannels
                val rate = g.sampleRate
                if (ch > 0 && rate > 0) {
                    val fmt = AudioFormat(rate.toFloat(), 16, ch, true, false)
                    val l = AudioSystem.getSourceDataLine(fmt)
                    l.open(fmt, rate * ch * 2 * 2)
                    l.start()
                    line = l
                    while (running.get()) {
                        val f: Frame = g.grabSamples() ?: break
                        val buf = f.samples[0] as? ShortBuffer ?: continue
                        val n = buf.remaining()
                        val bytes = ByteArray(n * 2)
                        val arr = ShortArray(n)
                        buf.get(arr)
                        for (i in 0 until n) {
                            val v = (arr[i] * (volume / 100f)).toInt().coerceIn(-32768, 32767).toShort()
                            bytes[i * 2] = v.toByte()
                            bytes[i * 2 + 1] = (v.toInt() shr 8).toByte()
                        }
                        l.write(bytes, 0, bytes.size)
                    }
                }
            } catch (_: Throwable) { /* аудио может отсутствовать */ } finally {
                try { line?.stop(); line?.close() } catch (_: Throwable) {}
                line = null
                try { audioGrabber?.stop(); audioGrabber?.release() } catch (_: Throwable) {}
                audioGrabber = null
            }
        }, "noxis-audio").apply { isDaemon = true; start() }
    }

    fun stop() {
        running.set(false)
        _playing.value = false
        videoThread?.interrupt(); videoThread = null
        audioThread?.interrupt(); audioThread = null
    }

    fun pause() { stop() }
    fun setVolume(v: Int) { volume = v.coerceIn(0, 100) }
    fun volume() = volume
    fun seek(ms: Long) { play(url, (ms / 1000).toInt()) }
    fun time() = videoGrabber?.timestamp ?: 0L
    fun length() = 0L
    fun isPlaying() = running.get()
    fun dispose() { stop() }
}

/** BufferedImage → Compose ImageBitmap через PNG + Skia. */
private fun java.awt.image.BufferedImage.toComposeBitmap(): ImageBitmap {
    val ba = ByteArrayOutputStream()
    ImageIO.write(this, "png", ba)
    return org.jetbrains.skia.Image.Companion.makeFromEncoded(ba.toByteArray()).toComposeImageBitmap()
}
