package com.ahmadmol.enmath

import android.app.Application
import com.ahmadmol.enmath.core.di.AppGraph

/** Process-wide owner of the [AppGraph] (E01). Holds no other state. */
class ENMathApplication : Application() {
    @Volatile private var graph: AppGraph? = null

    /**
     * Returns the graph, building it on first use. Reads local storage, so call it from a background
     * dispatcher. A failed build (corrupt or unwritable data) is not cached: the recovery screen
     * behaves exactly as before and the next launch tries again.
     */
    fun graph(): AppGraph = graph ?: synchronized(this) { graph ?: AppGraph.create(this).also { graph = it } }
}
