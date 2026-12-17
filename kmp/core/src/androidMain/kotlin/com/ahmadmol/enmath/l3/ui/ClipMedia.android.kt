package com.ahmadmol.enmath.l3.ui

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.graphics.ImageDecoder
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.findViewTreeLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer

internal actual val clipsSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

internal actual suspend fun decodeClip(bytes: ByteArray, loop: Boolean): ClipMedia? {
    if (!clipsSupported) return null
    // ImageDecoder decodes the first frame here, off the main thread: the clip can replace a body at once
    val d = withContext(Dispatchers.Default) { decode(bytes) } ?: return null
    return AndroidClip(d, loop)
}

/** The app's context, for reading clips from the APK (set by the first figure, see [appVisible]). */
@Volatile private var appContext: Context? = null

internal actual suspend fun decodeClipAsset(path: String, loop: Boolean): ClipMedia? {
    if (!clipsSupported) return null
    val ctx = appContext ?: return null
    // the clip is stored uncompressed in the APK: the decoder reads it in place, no copy of its bytes in memory
    val d = withContext(Dispatchers.Default) {
        runCatching { ImageDecoder.decodeDrawable(ImageDecoder.createSource(ctx.assets, path)) as? AnimatedImageDrawable }.getOrNull()
    } ?: return null
    return AndroidClip(d, loop)
}

/** Memory pressure: the cached clip bytes go (decoders are only held by figures that play). */
private object TrimWatch : ComponentCallbacks2 {
    @Volatile var on = false
    override fun onTrimMemory(level: Int) { if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) ClipStore.trim() }   // also UI_HIDDEN, BACKGROUND, COMPLETE
    override fun onConfigurationChanged(newConfig: Configuration) {}
    @Deprecated("Deprecated in Java") override fun onLowMemory() { ClipStore.trim() }
}

@RequiresApi(Build.VERSION_CODES.P)
private fun decode(bytes: ByteArray): AnimatedImageDrawable? =
    runCatching { ImageDecoder.decodeDrawable(ImageDecoder.createSource(ByteBuffer.wrap(bytes))) as? AnimatedImageDrawable }.getOrNull()

@RequiresApi(Build.VERSION_CODES.P)
private class AndroidClip(private val d: AnimatedImageDrawable, loop: Boolean) : ClipMedia() {
    private val frame = mutableIntStateOf(0)
    override val tick: State<Int> get() = frame
    override val width = d.intrinsicWidth
    override val height = d.intrinsicHeight
    private val main = Handler(Looper.getMainLooper())
    private var want = false
    private var live = false
    private var released = false
    private var ownStops = 0   // stop() posts onAnimationEnd: a pause of ours is not the clip's end

    // a Drawable keeps its callback weakly: this field holds it
    private val cb = object : Drawable.Callback {
        override fun invalidateDrawable(who: Drawable) { frame.intValue++ }
        override fun scheduleDrawable(who: Drawable, what: Runnable, `when`: Long) { main.postAtTime(what, who, `when`) }
        override fun unscheduleDrawable(who: Drawable, what: Runnable) { main.removeCallbacks(what, who) }
    }
    private val end = object : Animatable2.AnimationCallback() {
        override fun onAnimationEnd(drawable: Drawable?) {
            if (ownStops > 0) { ownStops--; return }
            if (!released && want) { want = false; ended() }
        }
    }

    init {
        d.repeatCount = if (loop) AnimatedImageDrawable.REPEAT_INFINITE else 0
        d.callback = cb
        d.registerAnimationCallback(end)
    }

    override fun draw(scope: DrawScope, x: Float, y: Float, w: Float, h: Float) {
        if (released) return
        frame.intValue // redraw on every frame
        d.setBounds(x.toInt(), y.toInt(), (x + w).toInt(), (y + h).toInt())
        scope.drawIntoCanvas { d.draw(it.nativeCanvas) }
    }

    override fun play() { want = true; if (live) d.start() }

    override fun setLive(live: Boolean) {
        this.live = live
        if (released) return
        if (live && want && !d.isRunning) d.start() else if (!live && d.isRunning) { ownStops++; d.stop() }
    }

    override fun release() {
        if (released) return
        released = true; want = false
        // never clearAnimationCallbacks(): an end already posted by the platform iterates that list (NPE, seen on the
        // phone); the callback stays registered and does nothing once released
        if (d.isRunning) { ownStops++; d.stop() }
        d.callback = null
        main.removeCallbacksAndMessages(null)
    }
}

/** false from ON_STOP to ON_START of the activity (the app in the background, the screen off). */
@Composable
internal actual fun appVisible(): State<Boolean> {
    val view = LocalView.current
    val state = remember { mutableStateOf(true) }
    remember(view) {
        val app = view.context.applicationContext
        appContext = app
        if (!TrimWatch.on) { TrimWatch.on = true; app.registerComponentCallbacks(TrimWatch) }
        0
    }
    DisposableEffect(view) {
        val lc = view.findViewTreeLifecycleOwner()?.lifecycle
        val obs = LifecycleEventObserver { _, _ -> state.value = lc?.currentState?.isAtLeast(Lifecycle.State.STARTED) != false }
        lc?.addObserver(obs)
        onDispose { lc?.removeObserver(obs) }
    }
    return state
}

