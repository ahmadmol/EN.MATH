package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.AppViewModel
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.di.AppGraph
import org.junit.Assert.*
import org.junit.Test

/** E01 composition root: navigation reaches the same per-student stores it used to reach by casting. */
class AppGraphTest {
    private val files = mutableMapOf<String, FixturePreferences>()
    private fun local() = LocalDemoRepository(false) { files.getOrPut(it) { FixturePreferences() }.prefs }

    @Test fun graphExposesOneObjectAsRepositoryAndStores() {
        val graph = AppGraph(local())
        assertSame(graph.local, graph.repository)
        assertSame(graph.local, graph.stores)
        assertSame(graph.local.planner, graph.stores.planner)
        assertSame(graph.local.grade9Study, graph.stores.grade9Study)
    }

    @Test fun viewModelGetsTheGraphStores() {
        val graph = AppGraph(local())
        val vm = AppViewModel(graph.repository, null, graph.stores)
        assertSame(graph.local.sourceWorkspace, vm.stores?.sourceWorkspace)
        assertSame(graph.local.focusSessions, vm.stores?.focusSessions)
    }

    @Test fun viewModelBuiltFromARepositoryKeepsItsStores() {
        val repo = local()
        assertSame(repo.studentExperience, AppViewModel(repo).stores?.studentExperience)
    }

    @Test fun aRepositoryWithoutStoresGivesNoStores() {
        val fake = object : LearningRepository by local() {}
        assertNull(AppViewModel(fake).stores)
    }
}
