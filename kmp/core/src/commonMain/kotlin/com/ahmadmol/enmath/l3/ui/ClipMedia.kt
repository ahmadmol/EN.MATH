package com.ahmadmol.enmath.l3.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.ahmadmol.enmath.l3.res.Res
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.TimeSource
import kotlin.coroutines.resume

/*
 * One filmed clip of a character (L3.11+): an animated WebP with alpha, 480 px wide, 24 fps, decoded frame by frame
 * by the platform (Android: ImageDecoder → AnimatedImageDrawable, API 28+; desktop: Skia's codec, for renders).
 * One ClipMedia = one playing figure; it is released when the figure leaves or its body is replaced.
 */
internal abstract class ClipMedia {
    /** Bumped on every new frame: read in a draw block so that the block redraws. */
    abstract val tick: State<Int>

    /** The clip's own pixel size (480 wide). */
    abstract val width: Int
    abstract val height: Int

    /** Draws the current frame into [w] × [h] at ([x], [y]) of the scope. */
    abstract fun draw(scope: DrawScope, x: Float, y: Float, w: Float, h: Float)

    /** Plays from the first frame (when live; otherwise as soon as it is). */
    abstract fun play()

    /** On screen and the app in front: true; otherwise the decoder stops. A finished clip stays finished. */
    abstract fun setLive(live: Boolean)

    abstract fun release()

    /** Desktop drives its frames from the composition's frame clock; Android animates by itself. */
    @Composable
    open fun Drive() {}

    /**
     * The frame on screen now, as a plain image at the clip's size (~1 MB): what the figure keeps when its decoder is
     * released (a held last frame, the pause between idle replays, the app in the background).
     */
    fun snapshot(): ImageBitmap {
        val b = ImageBitmap(width, height)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(b), Size(width.toFloat(), height.toFloat())) {
            draw(this, 0f, 0f, width.toFloat(), height.toFloat())
        }
        return b
    }

    var onEnd: (() -> Unit)? = null
    protected fun ended() { onEnd?.invoke() }

    /** Suspends until the clip (not looping) shows its last frame. */
    suspend fun awaitEnd() = suspendCancellableCoroutine { c ->
        onEnd = { onEnd = null; if (c.isActive) c.resume(Unit) }
        c.invokeOnCancellation { onEnd = null }
    }
}

/** Android 9+ and the desktop renderer can play clips; older phones get the still with the pose hit (handoff §4). */
internal expect val clipsSupported: Boolean

/** Decodes a clip up to its first frame (so it can replace a body in one step), or null if it cannot play. */
internal expect suspend fun decodeClip(bytes: ByteArray, loop: Boolean): ClipMedia?

/**
 * Android: decodes the clip straight from the APK (the clips are stored uncompressed there), so no copy of its bytes
 * is kept in memory. null where that is not possible (desktop): the clip is then read into [ClipStore]'s cache.
 */
internal expect suspend fun decodeClipAsset(path: String, loop: Boolean): ClipMedia?

/** On Android: false while the app is in the background (Lifecycle ON_STOP). */
@Composable
internal expect fun appVisible(): State<Boolean>

/**
 * Opens a clip for one playing figure. Android decodes it from the APK directly (no bytes kept); otherwise its bytes
 * are read once from the bundle (composeResources/files/clips) and kept, at most [CAP] bytes, least recently used out.
 * Memory pass (owner, L3.13): on Android the cache is no longer used (clips decode from the APK); its cap went from
 * 16 to 6 MB for the desktop renderer and the fallback, and it is emptied on memory pressure ([trim]).
 */
internal object ClipStore {
    private const val CAP = 6L shl 20
    private val bytes = LinkedHashMap<String, ByteArray>(16, 0.75f, true)
    private var total = 0L

    suspend fun open(file: String, loop: Boolean): ClipMedia? {
        val t0 = TimeSource.Monotonic.markNow()
        val path = Res.getUri("files/clips/$file").let { u -> u.indexOf("composeResources/").let { if (it >= 0) u.substring(it) else null } }
        if (path != null) {
            val a = try { decodeClipAsset(path, loop) } catch (e: CancellationException) { throw e } catch (_: Throwable) { null }
            if (a != null) { ClipDiagnostics.opened(file, t0.elapsedNow().inWholeMilliseconds, true, "apk"); return a }
        }
        val b = bytes[file] ?: try { Res.readBytes("files/clips/$file") } catch (e: CancellationException) { throw e } catch (_: Throwable) { null }
            ?.also { put(file, it) } ?: return null
        val m = try { decodeClip(b, loop) } catch (e: CancellationException) { throw e } catch (_: Throwable) { null }
        ClipDiagnostics.opened(file, t0.elapsedNow().inWholeMilliseconds, m != null, "bytes")
        return m
    }

    /** Memory pressure (onTrimMemory) or the app in the background: the cached bytes go. */
    fun trim() { bytes.clear(); total = 0 }

    private fun put(file: String, b: ByteArray) {
        bytes[file] = b; total += b.size
        val it = bytes.entries.iterator()
        while (total > CAP && it.hasNext()) { val e = it.next(); if (e.key == file) continue; total -= e.value.size; it.remove() }
    }
}

/**
 * QA counters (read by the debug build's character lab and its logcat lines): clip decoders made and released, and
 * the time from asking for a clip to its first frame being ready. [log] is null in the app (no cost).
 */
object ClipDiagnostics {
    var log: ((String) -> Unit)? = null
    var decoded = 0; private set
    var released = 0; private set
    var failed = 0; private set
    var decodeMsTotal = 0L; private set
    var decodeMsMax = 0L; private set
    val alive get() = decoded - released

    internal fun opened(file: String, ms: Long, ok: Boolean, from: String) {
        if (!ok) { failed++; log?.invoke("clip FAIL $file ${ms}ms"); return }
        decoded++; decodeMsTotal += ms; if (ms > decodeMsMax) decodeMsMax = ms
        log?.invoke("clip open $file from $from ${ms}ms alive=$alive")
    }

    internal fun closed(m: ClipMedia) { released++; log?.invoke("clip release alive=$alive") }

    fun reset() { decoded = 0; released = 0; failed = 0; decodeMsTotal = 0; decodeMsMax = 0 }
}
