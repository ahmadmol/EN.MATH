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

    @Test fun graphExposesOneObjectAsRepositoryStoresAndProfiles() {
        val local = local()
        val graph = AppGraph(local)
        assertSame(local, graph.repository)
        assertSame(local, graph.stores)
        assertSame("B-13: profile operations go through an interface", local, graph.profiles)
        assertSame(local.planner, graph.stores.planner)
        assertSame(local.grade9Study, graph.stores.grade9Study)
    }

    @Test fun viewModelGetsTheGraphStores() {
        val local = local()
        val graph = AppGraph(local)
        val vm = AppViewModel(graph.repository, null, graph.stores)
        assertSame(local.sourceWorkspace, vm.stores?.sourceWorkspace)
        assertSame(local.focusSessions, vm.stores?.focusSessions)
    }

    @Test fun theConcreteStoreIsNotPublic() {
        // B-13: navigation can only reach the store through LearningRepository / StudentStores / LocalProfiles.
        assertTrue(AppGraph::class.java.declaredMethods.none { it.name == "getLocal" && java.lang.reflect.Modifier.isPublic(it.modifiers) })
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
