package com.ahmadmol.enmath.core.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room3.Room
import com.ahmadmol.enmath.core.common.Clock
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.legacy.AndroidLegacySource
import com.ahmadmol.enmath.core.data.legacy.LegacyImporter
import com.ahmadmol.enmath.core.data.legacy.LegacySource
import com.ahmadmol.enmath.core.data.store.DataStoreSettings
import com.ahmadmol.enmath.core.data.store.LegacyProfileEraser
import com.ahmadmol.enmath.core.data.store.ProfileDataPorter
import com.ahmadmol.enmath.core.data.store.RoomFocusRepository
import com.ahmadmol.enmath.core.data.store.RoomLearningEventStore
import com.ahmadmol.enmath.core.data.store.RoomMistakeRepository
import com.ahmadmol.enmath.core.data.store.RoomPlannerRepository
import com.ahmadmol.enmath.core.data.store.RoomProfileRepository
import com.ahmadmol.enmath.core.data.store.RoomSessionDraftRepository
import com.ahmadmol.enmath.core.data.store.RoomSkillStateRepository
import com.ahmadmol.enmath.core.data.store.RoomSolverHistoryRepository
import com.ahmadmol.enmath.core.data.store.UriPermissions
import com.ahmadmol.enmath.core.localgems.GemsLedger
import com.ahmadmol.enmath.core.localgems.SQLiteLocalGems
import com.ahmadmol.enmath.core.model.store.FocusRepository
import com.ahmadmol.enmath.core.model.store.LearningEventStore
import com.ahmadmol.enmath.core.model.store.MistakeRepository
import com.ahmadmol.enmath.core.model.store.PlannerRepository
import com.ahmadmol.enmath.core.model.store.ProfileRepository
import com.ahmadmol.enmath.core.model.store.SessionDraftRepository
import com.ahmadmol.enmath.core.model.store.SettingsRepository
import com.ahmadmol.enmath.core.model.store.SkillStateRepository
import com.ahmadmol.enmath.core.model.store.SolverHistoryRepository
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Result of opening local storage. A file from a newer app version is never migrated down or rebuilt. */
sealed interface DataOpenResult {
    class Ready(val graph: DataGraph) : DataOpenResult

    /** `enmath.db` was written by a newer version: nothing is opened for writing; the file stays as it is. */
    data class NewerReadOnly(val foundVersion: Int, val supportedVersion: Int) : DataOpenResult
}

/**
 * Composition of the E02 data layer: Room, DataStore, repositories, gems ledger, importer and porter.
 * One per process (DataStore allows a single instance per file). Build it off the main thread.
 */
class DataGraph internal constructor(
    internal val database: EnMathDatabase,
    val settings: SettingsRepository,
    val gems: GemsLedger,
    legacySource: LegacySource,
    uriPermissions: UriPermissions,
    legacyEraser: LegacyProfileEraser,
    clock: Clock,
    io: CoroutineDispatcher,
    importerCheckpoint: (String) -> Unit = {}
) {
    val profiles: ProfileRepository = RoomProfileRepository(database, io, clock)
    val events: LearningEventStore = RoomLearningEventStore(database, io)
    val skills: SkillStateRepository = RoomSkillStateRepository(database, io)
    val drafts: SessionDraftRepository = RoomSessionDraftRepository(database, io)
    val mistakes: MistakeRepository = RoomMistakeRepository(database, io)
    val planner: PlannerRepository = RoomPlannerRepository(database, io)
    val focus: FocusRepository = RoomFocusRepository(database, io)
    val solver: SolverHistoryRepository = RoomSolverHistoryRepository(database, io)
    val importer = LegacyImporter(database, legacySource, settings, clock, io, importerCheckpoint)
    val porter = ProfileDataPorter(database, gems, uriPermissions, legacyEraser, clock, io)

    /** Closes the database (tests, or a process that is shutting the graph down). */
    fun close() = database.close()

    companion object {
        /**
         * Opens `enmath.db` (creating it on first run), the settings DataStore and the gems ledger.
         * Reads one file header first, so call it from a background thread.
         */
        fun open(
            context: Context,
            legacyEraser: LegacyProfileEraser,
            clock: Clock = Clock.System,
            io: CoroutineDispatcher = Dispatchers.IO
        ): DataOpenResult {
            val app = context.applicationContext
            val found = diskVersion(app.getDatabasePath(EnMathDatabase.NAME))
            if (found > EnMathDatabase.VERSION) return DataOpenResult.NewerReadOnly(found, EnMathDatabase.VERSION)
            val database = Room.databaseBuilder(app, EnMathDatabase::class.java, EnMathDatabase.NAME)
                .setQueryCoroutineContext(io)
                .build()
            val settings = DataStoreSettings(
                PreferenceDataStoreFactory.create(scope = CoroutineScope(io + SupervisorJob())) {
                    app.preferencesDataStoreFile(SETTINGS_FILE)
                },
                io
            )
            val uris = UriPermissions { uri ->
                val parsed = android.net.Uri.parse(uri)
                val granted = app.contentResolver.persistedUriPermissions.filter { it.uri == parsed }
                granted.forEach { p ->
                    val flags = (if (p.isReadPermission) android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
                        (if (p.isWritePermission) android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
                    app.contentResolver.releasePersistableUriPermission(parsed, flags)
                }
            }
            return DataOpenResult.Ready(
                DataGraph(database, settings, SQLiteLocalGems(app), AndroidLegacySource(app), uris, legacyEraser, clock, io)
            )
        }

        const val SETTINGS_FILE = "enmath_settings"

        /** `PRAGMA user_version` of an existing database file, read-only; 0 when absent. */
        internal fun diskVersion(file: File): Int {
            if (!file.exists()) return 0
            return SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { it.version }
        }
    }
}
