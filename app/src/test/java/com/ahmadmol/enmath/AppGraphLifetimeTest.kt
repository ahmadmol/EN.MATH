package com.ahmadmol.enmath

import org.robolectric.RuntimeEnvironment
import com.ahmadmol.enmath.core.data.LocalDemoRepository
import com.ahmadmol.enmath.core.di.AppGraph
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * E01 moved the repository from one per Activity (holder ViewModel) to one per process. The graph is
 * built once and reused, and a failed build (corrupt or unwritable data) is never cached.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = ENMathApplication::class)
class AppGraphLifetimeTest {
    private val app = RuntimeEnvironment.getApplication() as ENMathApplication
    private val files = mutableMapOf<String, FixturePreferences>()
    private fun local() = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }

    @Test fun theGraphIsBuiltOnceAndReusedForTheProcess() {
        var builds = 0
        app.buildGraph = { builds++; AppGraph(local()) }
        val first = app.graph()
        assertSame(first, app.graph())
        assertEquals(1, builds)
    }

    @Test fun aFailedBuildIsNotCachedAndTheNextCallTriesAgain() {
        var builds = 0
        app.buildGraph = { if (builds++ == 0) error("corrupt store") else AppGraph(local()) }
        assertTrue(runCatching { app.graph() }.isFailure)
        val recovered = app.graph()
        assertSame(recovered, app.graph())
        assertEquals(2, builds)
    }
}
