package com.ahmadmol.enmath.characterization

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.database.sqlite.SQLiteDatabase
import com.ahmadmol.enmath.core.data.FocusClock
import com.ahmadmol.enmath.core.data.LocalDemoRepository
import com.ahmadmol.enmath.core.data.LocalLearner
import com.ahmadmol.enmath.core.data.StudentCatalog
import com.ahmadmol.enmath.core.data.StudentScope
import com.ahmadmol.enmath.core.localgems.LocalGemsCoordinator
import com.ahmadmol.enmath.core.localgems.LocalGemsUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import org.robolectric.RuntimeEnvironment
import java.io.File

/**
 * S00 shared helpers for the legacy-v1 storage fixtures.
 *
 * Fixtures live in app/src/test/resources/fixtures/legacy-v1/<scenario>/ with the exact on-device
 * layout (shared_prefs/<name>.xml and databases/enmath_local_gems_v1.db). They are produced by
 * [LegacyV1FixtureGenerator] and are read-only for every other test.
 * E01 will move them to core/testing/fixtures/legacy-v1/.
 */
internal object LegacyV1 {
    const val ROOT = "fixtures/legacy-v1"
    const val MULTI_PROFILE = "multi-profile"
    const val LEGACY_DEMO = "legacy-demo-account"
    const val GEMS_DB = "enmath_local_gems_v1.db"

    /** 2026-01-01T00:00:00Z. Fixed wall clock for every injectable clock. */
    const val FIXED_WALL = 1_767_225_600_000L
    const val FIXED_ELAPSED = 3_600_000L
    const val ZONE = "Asia/Damascus"

    const val STUDENT_A = "Test Student A"
    const val STUDENT_B = "Test Student B"
    const val GUEST = "Test Guest"
    const val STUDENT_BAC = "Test Student Bac"
    const val LEGACY_NAME = "Test Student Legacy"
    const val LEGACY_EMAIL = "legacy.student@example.test"

    const val BAC_LESSON = "limits-practice"
    const val BAC_PRACTICE_COMMAND = "s00-bac-practice-1"
    const val BAC_PRACTICE_SECONDS = 300
    const val FILE_URI = "content://com.example.s00.fake.documents/document/test-worksheet-a.pdf"

    const val A_ATTEMPT = "s00-a-g9-attempt-1"
    const val A_DRAFT = "s00-a-g9-draft-2"
    const val B_DRAFT = "s00-b-g9-draft-1"
    const val A_GOAL = "s00-a-goal-1"
    const val GUEST_GOAL = "s00-guest-goal-1"
    const val BAC_GOAL = "s00-bac-goal-1"
    const val A_FOCUS_DONE = "00000000-0000-4000-8000-00000000a001"
    const val A_FOCUS_RUNNING = "00000000-0000-4000-8000-00000000a002"
    const val BAC_FOCUS_PAUSED = "00000000-0000-4000-8000-00000000b001"

    /** Robolectric application with the debug flag set, i.e. the debug-build storage path. */
    fun app(): Application = RuntimeEnvironment.getApplication().also {
        it.applicationInfo.flags = it.applicationInfo.flags or ApplicationInfo.FLAG_DEBUGGABLE
    }

    fun prefs(context: Context): (String) -> SharedPreferences =
        { name -> context.getSharedPreferences(name, Context.MODE_PRIVATE) }

    fun fixtureDir(scenario: String): File {
        val url = requireNotNull(LegacyV1::class.java.classLoader!!.getResource("$ROOT/$scenario")) {
            "Missing fixture $ROOT/$scenario; regenerate with ENMATH_REGEN_FIXTURES=true"
        }
        return File(url.toURI())
    }

    /** Copies a scenario into a fresh app data dir. Must run before any getSharedPreferences call. */
    fun install(context: Context, scenario: String) {
        val source = fixtureDir(scenario)
        val prefsDir = File(context.dataDir, "shared_prefs").apply { mkdirs() }
        File(source, "shared_prefs").listFiles().orEmpty().forEach { it.copyTo(File(prefsDir, it.name), overwrite = true) }
        File(source, "databases").listFiles().orEmpty().forEach {
            val target = context.getDatabasePath(it.name)
            target.parentFile!!.mkdirs()
            it.copyTo(target, overwrite = true)
        }
    }

    fun prefsFiles(scenario: String): List<File> =
        File(fixtureDir(scenario), "shared_prefs").listFiles().orEmpty().sortedBy { it.name }

    /** Searches upwards from the Gradle working dir (app/) for a repository file. */
    fun repoFile(relative: String): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            listOf(File(dir, relative), File(dir, relative.removePrefix("app/"))).firstOrNull { it.exists() }?.let { return it }
            dir = dir.parentFile
        }
        error("Cannot locate $relative from ${System.getProperty("user.dir")}")
    }

    /**
     * Robolectric without includeAndroidResources has no app assets, so SQLiteLocalGems.onCreate
     * cannot open local_gems/schema.sql. Create the same schema (same file, same split logic) at
     * version 1 so SQLiteOpenHelper skips onCreate. Only used when the file does not exist yet.
     */
    fun ensureGemsSchema(context: Context) {
        val file = context.getDatabasePath(GEMS_DB)
        if (file.exists()) return
        file.parentFile!!.mkdirs()
        val sql = repoFile("app/src/main/assets/local_gems/schema.sql").readText()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            sql.split(';').map(String::trim).filter(String::isNotEmpty).forEach(db::execSQL)
            db.version = 1
        }
    }

    fun repository(context: Context) = LocalDemoRepository(context)

    fun profile(repo: LocalDemoRepository, name: String): LocalLearner =
        repo.state.value.localProfiles.single { it.name == name }

    fun select(repo: LocalDemoRepository, name: String): StudentScope {
        repo.selectLocalProfile(profile(repo, name).id)
        return requireNotNull(StudentCatalog.scope(repo.state.value))
    }

    fun awaitUi(g: LocalGemsCoordinator, predicate: (LocalGemsUiState) -> Boolean): LocalGemsUiState =
        runBlocking { withTimeout(10_000) { g.ui.first(predicate) } }

    fun awaitTrue(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "Timed out waiting for $what" }
            Thread.sleep(10)
        }
    }

    /** Order-insensitive structural JSON value for lossless comparisons. */
    fun canonical(value: Any?): Any? = when (value) {
        is JSONObject -> value.keys().asSequence().toList().sorted().associateWith { canonical(value.get(it)) }
        is JSONArray -> (0 until value.length()).map { canonical(value.get(it)) }
        JSONObject.NULL -> null
        is Number -> value.toString().toBigDecimal().stripTrailingZeros()
        else -> value
    }
    fun canonical(raw: String): Any? = canonical(JSONObject(raw))
}

class FixedFocusClock(var wall: Long = LegacyV1.FIXED_WALL, var elapsed: Long = LegacyV1.FIXED_ELAPSED) : FocusClock {
    override fun wallNow() = wall
    override fun elapsedRealtime() = elapsed
    fun advance(ms: Long) { wall += ms; elapsed += ms }
}
