package com.ahmadmol.enmath.core.di

import android.content.Context
import android.util.Log
import com.ahmadmol.enmath.core.data.DataGraph
import com.ahmadmol.enmath.core.data.DataOpenResult
import com.ahmadmol.enmath.core.data.LearningRepository
import com.ahmadmol.enmath.core.data.LocalDemoRepository
import com.ahmadmol.enmath.core.data.LocalProfiles
import com.ahmadmol.enmath.core.data.StudentStores
import com.ahmadmol.enmath.core.data.legacy.ImportReport
import com.ahmadmol.enmath.core.data.legacy.LegacyProfileFiles
import com.ahmadmol.enmath.core.data.store.LegacyProfileEraser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import java.io.File

/**
 * Composition root (E01, AC-E01-03). One per process, owned by [com.ahmadmol.enmath.ENMathApplication]
 * and built off the main thread the first time the UI asks for it (it reads local storage).
 *
 * [repository], [stores] and [profiles] are interfaces over the legacy local store, which stays the source
 * of truth for the current screens until each moves to Room (strangler, AD-10). The concrete store is
 * private (B-13).
 *
 * [data] is the E02 data layer. On start the [import] job mirrors the legacy files into Room in the
 * background (never on the first-frame path); it is null when `enmath.db` comes from a newer app version.
 */
class AppGraph internal constructor(
    private val local: LocalDemoRepository,
    val data: DataGraph? = null,
    val import: Deferred<Result<ImportReport>>? = null,
) {
    val repository: LearningRepository get() = local
    val stores: StudentStores get() = local
    val profiles: LocalProfiles get() = local

    companion object {
        private const val TAG = "ENMath.Data"

        /**
         * AC-E02-06 (E01 STRICTMODE.md row 4): loads every legacy SharedPreferences file into the process cache
         * here, off the main thread, so the stores' first reads inside composition (home, focus bar, avatar) and
         * after a profile switch (J08) are memory reads. Read-only: `getAll()` never writes.
         */
        internal fun warmLegacyPreferences(app: Context): Int {
            val names = File(app.applicationInfo.dataDir, "shared_prefs").list().orEmpty().filter { it.endsWith(".xml") }
            names.forEach { app.getSharedPreferences(it.removeSuffix(".xml"), Context.MODE_PRIVATE).all }
            return names.size
        }

        /**
         * Removes the legacy copy of a profile the student deleted twice-confirmed (ProfileDataPorter): its registry
         * entry and its own files, by exact name ([LegacyProfileFiles]). Never by prefix or substring: an earlier version
         * matched `id in fileName`, which would also erase any other file whose name contains the id.
         */
        internal fun legacyEraser(app: Context, profiles: LocalProfiles) = LegacyProfileEraser { id ->
            profiles.forgetLocalProfile(id)
            val dir = File(app.applicationInfo.dataDir, "shared_prefs")
            LegacyProfileFiles.names(id).filter { File(dir, "$it.xml").exists() }.forEach { app.deleteSharedPreferences(it) }
        }

        fun create(context: Context): AppGraph {
            val app = context.applicationContext
            warmLegacyPreferences(app)
            val local = LocalDemoRepository(app)
            val eraser = legacyEraser(app, local)
            val data = when (val opened = runCatching { DataGraph.open(app, eraser) }.getOrElse { Log.e(TAG, "Room unavailable", it); null }) {
                is DataOpenResult.Ready -> opened.graph
                is DataOpenResult.NewerReadOnly -> {
                    Log.w(TAG, "enmath.db v${opened.foundVersion} is newer than v${opened.supportedVersion}; left untouched")
                    null
                }
                null -> null
            }
            val import = data?.let { graph ->
                CoroutineScope(SupervisorJob() + Dispatchers.IO).async {
                    runCatching { graph.importer.run() }.onFailure { Log.e(TAG, "Legacy import failed; sources untouched", it) }
                }
            }
            return AppGraph(local, data, import)
        }
    }
}
