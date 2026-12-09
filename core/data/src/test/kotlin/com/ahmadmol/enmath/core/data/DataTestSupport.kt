package com.ahmadmol.enmath.core.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.Room
import com.ahmadmol.enmath.core.common.Clock
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.legacy.AndroidLegacySource
import com.ahmadmol.enmath.core.data.store.DataStoreSettings
import com.ahmadmol.enmath.core.data.store.LegacyProfileEraser
import com.ahmadmol.enmath.core.data.store.UriPermissions
import com.ahmadmol.enmath.core.localgems.GemsSchema
import com.ahmadmol.enmath.core.localgems.SQLiteLocalGems
import com.ahmadmol.enmath.core.testing.LegacyFixtures
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import org.robolectric.RuntimeEnvironment

/** Counts every hop onto the I/O dispatcher, so tests can prove a call left the caller's thread. */
class CountingDispatcher(private val delegate: CoroutineDispatcher = Dispatchers.IO) : CoroutineDispatcher() {
    val dispatches = AtomicInteger()

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        dispatches.incrementAndGet()
        delegate.dispatch(context, block)
    }
}

/** A data graph on the Robolectric app data dir; [reopen] simulates a process restart over the same files. */
class TestData(
    val context: Context = RuntimeEnvironment.getApplication(),
    val clock: Clock = Clock.fixed(1_800_000_000_000),
    val released: MutableList<String> = mutableListOf(),
    val erased: MutableList<String> = mutableListOf(),
    private val checkpoint: (String) -> Unit = {}
) {
    val io = CountingDispatcher()
    private val settingsFile = File(context.filesDir, "datastore/test_settings_${System.nanoTime()}.preferences_pb")
    private val settingsStore = PreferenceDataStoreFactory.create(scope = CoroutineScope(io + SupervisorJob())) { settingsFile }
    var graph: DataGraph = build(checkpoint)
        private set

    private fun build(checkpoint: (String) -> Unit): DataGraph {
        val db = Room.databaseBuilder(context, EnMathDatabase::class.java, EnMathDatabase.NAME).setQueryCoroutineContext(io).build()
        val gems = SQLiteLocalGems(context, { schemaSql() }, io)
        return DataGraph(
            db, DataStoreSettings(settingsStore, io), gems, AndroidLegacySource(context), UriPermissions { released += it },
            LegacyProfileEraser { erased += it }, clock, io, checkpoint
        )
    }

    fun reopen(checkpoint: (String) -> Unit = {}): DataGraph {
        graph.database.close()
        graph = build(checkpoint)
        return graph
    }

    companion object {
        fun schemaSql(): String = File(repoRoot(), "core/data/src/main/assets/local_gems/schema.sql").readText()

        fun repoRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").isFile }

        /** Copies an S00 scenario (shared_prefs + gems db) into the app data dir, byte for byte. */
        fun install(context: Context, scenario: String) {
            val source = File(LegacyFixtures.directory(), scenario)
            val prefs = File(context.applicationInfo.dataDir, "shared_prefs").apply { mkdirs() }
            File(source, "shared_prefs").listFiles().orEmpty().forEach { it.copyTo(File(prefs, it.name), overwrite = true) }
            File(source, "databases").listFiles().orEmpty().forEach { db ->
                val target = context.getDatabasePath(db.name).apply { parentFile?.mkdirs() }
                db.copyTo(target, overwrite = true)
            }
        }

        /** SHA-256 of every legacy file (prefs + gems db), to prove the importer changed nothing. */
        fun legacyDigests(context: Context): Map<String, String> {
            val prefs = File(context.applicationInfo.dataDir, "shared_prefs").listFiles().orEmpty().filter { it.name.endsWith(".xml") }
            val gems = listOf(context.getDatabasePath(GemsSchema.FILE)).filter { it.exists() }
            return (prefs + gems).associate { it.name to LegacyFixtures.sha256(it) }.toSortedMap()
        }
    }
}
