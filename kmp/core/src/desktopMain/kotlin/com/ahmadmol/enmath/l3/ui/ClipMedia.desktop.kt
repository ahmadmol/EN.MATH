package com.ahmadmol.enmath.l3.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image

/* Desktop is only the render target: the clip's frames are decoded with Skia's codec and stepped on the frame clock
   (so a test can render any moment of a clip deterministically). */
internal actual val clipsSupported: Boolean get() = true

internal actual suspend fun decodeClip(bytes: ByteArray, loop: Boolean): ClipMedia? = withContext(Dispatchers.Default) {
    runCatching {
        val codec = Codec.makeFromData(Data.makeFromBytes(bytes))
        val info = codec.imageInfo
        val frames = ArrayList<ImageBitmap>(codec.frameCount); val dur = IntArray(codec.frameCount)
        val bms = ArrayList<Bitmap>(codec.frameCount)
        for (i in 0 until codec.frameCount) {
            val fi = codec.framesInfo[i]
            val b = Bitmap(); b.allocPixels(info)
            if (fi.requiredFrame >= 0) b.installPixels(info, bms[fi.requiredFrame].readPixels(), info.minRowBytes)
            codec.readPixels(b, i)
            bms += b; frames += Image.makeFromBitmap(b).toComposeImageBitmap(); dur[i] = fi.duration.coerceAtLeast(1)
        }
        if (frames.isEmpty()) null else DesktopClip(frames, dur, loop)
    }.getOrNull()
}

private class DesktopClip(private val frames: List<ImageBitmap>, private val dur: IntArray, private val loop: Boolean) : ClipMedia() {
    private val index = mutableIntStateOf(0)
    override val tick: State<Int> get() = index
    override val width get() = frames[0].width
    override val height get() = frames[0].height
    private var want = false
    private var live = false
    private var released = false
    private var elapsed = 0L
    private val total = dur.sum()

    override fun draw(scope: DrawScope, x: Float, y: Float, w: Float, h: Float) {
        if (released) return
        val f = frames[index.intValue]
        scope.drawImage(f, IntOffset.Zero, IntSize(f.width, f.height), IntOffset(x.toInt(), y.toInt()), IntSize(w.toInt(), h.toInt()))
    }

    override fun play() { want = true; elapsed = 0; index.intValue = 0 }
    override fun setLive(live: Boolean) { this.live = live }
    override fun release() { released = true; want = false }

    @Composable
    override fun Drive() {
        LaunchedEffect(this) {
            var last = -1L
            while (!released) withFrameNanos { now ->
                if (want && live && last >= 0) {
                    elapsed += (now - last) / 1_000_000
                    var t = if (loop) elapsed % total else elapsed
                    if (!loop && elapsed >= total) { index.intValue = frames.size - 1; want = false; ended() } else {
                        var i = 0
                        while (i < dur.size - 1 && t >= dur[i]) { t -= dur[i]; i++ }
                        index.intValue = i
                    }
                }
                last = now
            }
        }
    }
}

@Composable
internal actual fun appVisible(): State<Boolean> = remember { mutableStateOf(true) }

/** The desktop renderer reads clips through ClipStore's byte cache. */
internal actual suspend fun decodeClipAsset(path: String, loop: Boolean): ClipMedia? = null
