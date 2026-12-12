package com.ahmadmol.enmath

import android.app.Application
import android.content.pm.ApplicationInfo
import android.os.StrictMode
import com.ahmadmol.enmath.core.di.AppGraph

/** Process-wide owner of the [AppGraph] (E01). Holds no other state. */
class ENMathApplication : Application() {
    @Volatile private var graph: AppGraph? = null

    override fun onCreate() {
        super.onCreate()
        // E01: debuggable builds only (debug, w1Qa). Logs, never crashes: the current violations are
        // listed in evidence/E01/STRICTMODE.md and removing them is E02 work.
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().penaltyLog().build())
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().detectLeakedSqlLiteObjects().penaltyLog().build())
        }
    }

    /**
     * Returns the graph, building it on first use. Reads local storage, so call it from a background
     * dispatcher. A failed build (corrupt or unwritable data) is not cached: the recovery screen
     * behaves exactly as before and the next launch tries again.
     */
    fun graph(): AppGraph = graph ?: synchronized(this) { graph ?: buildGraph(this).also { graph = it } }

    /** Test seam only. Production always builds with [AppGraph.create]. */
    @androidx.annotation.VisibleForTesting
    internal var buildGraph: (ENMathApplication) -> AppGraph = { AppGraph.create(it) }
}
