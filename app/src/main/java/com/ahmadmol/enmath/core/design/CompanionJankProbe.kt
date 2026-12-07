package com.ahmadmol.enmath.core.design

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

/**
 * Draw-listener frame sampler for scroll QA.
 *   adb shell am broadcast -a com.ahmadmol.enmath.JANK_RESET
 *   adb shell am broadcast -a com.ahmadmol.enmath.JANK_REPORT --es label after
 * Watch: adb logcat -s ENMATH_JANK
 */
/**
 * The probe registers an exported broadcast receiver so that `adb shell am broadcast` can drive it.
 * It must never be active in the shipped release package (S00 urgent fix): only debuggable builds
 * and the separate `.benchmark` application id may enable it.
 */
fun jankProbeEnabledFor(packageName: String, applicationFlags: Int): Boolean =
    (applicationFlags and ApplicationInfo.FLAG_DEBUGGABLE) != 0 || packageName.endsWith(".benchmark")

object CompanionJankProbe {
    const val TAG = "ENMATH_JANK"
    const val ACTION_RESET = "com.ahmadmol.enmath.JANK_RESET"
    const val ACTION_REPORT = "com.ahmadmol.enmath.JANK_REPORT"
    private val main = Handler(Looper.getMainLooper())
    private val durations = ArrayList<Double>(2048)
    @Volatile private var lastDrawMs = 0L
    @Volatile private var sampling = false
    private var receiver: BroadcastReceiver? = null
    private var drawListener: ViewTreeObserver.OnDrawListener? = null
    private var decor: View? = null

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else main.post(block)
    }

    fun attach(activity: Activity) {
        if (!jankProbeEnabledFor(activity.packageName, activity.applicationInfo.flags)) return
        if (receiver == null) {
            val rx = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    when (intent?.action) {
                        ACTION_RESET -> reset()
                        ACTION_REPORT -> report(intent.getStringExtra("label") ?: "sample")
                    }
                }
            }
            val filter = IntentFilter().apply {
                addAction(ACTION_RESET)
                addAction(ACTION_REPORT)
            }
            ContextCompat.registerReceiver(
                activity.applicationContext, rx, filter, ContextCompat.RECEIVER_EXPORTED,
            )
            receiver = rx
        }
        onMain {
            decor = activity.window.decorView
            val listener = ViewTreeObserver.OnDrawListener {
                if (!sampling) return@OnDrawListener
                val now = SystemClock.elapsedRealtime()
                val previous = lastDrawMs
                lastDrawMs = now
                if (previous > 0L) {
                    val ms = (now - previous).toDouble()
                    if (ms in 0.1..5_000.0) {
                        synchronized(durations) {
                            durations.add(ms)
                            if (durations.size == 1 || durations.size % 30 == 0) {
                                Log.i(TAG, "sampled=${durations.size} last_ms=${"%.2f".format(ms)}")
                            }
                        }
                    }
                }
            }
            drawListener?.let { old -> runCatching { decor?.viewTreeObserver?.removeOnDrawListener(old) } }
            drawListener = listener
            decor?.viewTreeObserver?.addOnDrawListener(listener)
            sampling = false
            lastDrawMs = 0L
            Log.i(TAG, "attached")
        }
    }

    private val pulse = object : Runnable {
        override fun run() {
            if (!sampling) return
            decor?.invalidate()
            main.postDelayed(this, 8L)
        }
    }

    fun reset() = onMain {
        synchronized(durations) { durations.clear() }
        lastDrawMs = 0L
        sampling = true
        // Pulse only while an explicit QA sample is open; never during normal use.
        main.removeCallbacks(pulse)
        main.post(pulse)
        Log.i(TAG, "reset")
    }

    fun report(label: String): String {
        var msg = "label=$label frames=0"
        val run = {
            sampling = false
            main.removeCallbacks(pulse)
            val snapshot: List<Double>
            synchronized(durations) { snapshot = durations.toList() }
            msg = if (snapshot.isEmpty()) {
                "label=$label frames=0"
            } else {
                val sorted = snapshot.sorted()
                fun pct(p: Double): Double {
                    val i = ((sorted.size - 1) * p).roundToInt().coerceIn(0, sorted.lastIndex)
                    return sorted[i]
                }
                val j = snapshot.count { it > 16.67 * 1.5 }
                val vs = snapshot.count { it > 50.0 }
                "label=$label frames=${snapshot.size} janky=$j janky_pct=${"%.1f".format(100.0 * j / snapshot.size)} " +
                    "p50=${"%.2f".format(pct(0.5))} p90=${"%.2f".format(pct(0.9))} p95=${"%.2f".format(pct(0.95))} " +
                    "very_slow=$vs max=${"%.2f".format(sorted.last())}"
            }
            Log.i(TAG, msg)
        }
        if (Looper.myLooper() == Looper.getMainLooper()) run() else {
            val lock = Object()
            main.post { synchronized(lock) { run(); lock.notifyAll() } }
            synchronized(lock) { lock.wait(2_000) }
        }
        return msg
    }
}
