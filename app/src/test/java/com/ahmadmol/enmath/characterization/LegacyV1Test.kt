package com.ahmadmol.enmath.characterization

import android.app.Application
import android.content.SharedPreferences
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.localgems.SQLiteLocalGems
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Base for S00 characterization tests: each test gets a fresh Robolectric data dir with one scenario installed. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
abstract class LegacyV1Test {
    protected lateinit var app: Application
    protected val clock = FixedFocusClock()

    protected fun load(scenario: String = LegacyV1.MULTI_PROFILE): LocalDemoRepository {
        app = LegacyV1.app()
        LegacyV1.install(app, scenario)
        return LegacyV1.repository(app)
    }

    protected val prefs: (String) -> SharedPreferences get() = LegacyV1.prefs(app)
    protected fun raw(file: String, key: String): String = requireNotNull(prefs(file).getString(key, null)) { "$file/$key" }
    protected fun focus(repo: LocalDemoRepository) = FocusSessionRepository(prefs, { repo.state.value }, clock)
    protected fun gems() = SQLiteLocalGems(app)

    protected fun g9(repo: LocalDemoRepository, scope: StudentScope) = (repo.grade9Study.read(scope) as G9StudyRead.Ready).data
    protected fun nature(repo: LocalDemoRepository, scope: StudentScope) = (repo.naturePractice.read(scope) as NatureRead.Ready).data
    protected fun plan(repo: LocalDemoRepository, scope: StudentScope) = (repo.planner.read(scope) as PlanRead.Ready).plan
    protected fun focusStore(repo: LocalDemoRepository, scope: StudentScope) = (focus(repo).read(scope) as FocusRead.Ready).store
    protected fun workspace(repo: LocalDemoRepository, scope: StudentScope) = (repo.sourceWorkspace.read(scope) as SourceWorkspaceRead.Ready).workspace
    protected fun modern(repo: LocalDemoRepository, scope: StudentScope) = (repo.studentExperience.read(scope) as ModernRead.Ready).data

    /** Fixture clock positioned at the moment the generator last wrote Student A's RUNNING focus session. */
    protected fun atFixtureFocusTime() { clock.wall = 1_767_227_160_000L; clock.elapsed = 5_160_000L }
}
