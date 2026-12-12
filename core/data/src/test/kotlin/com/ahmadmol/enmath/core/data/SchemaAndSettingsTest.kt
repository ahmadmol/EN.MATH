package com.ahmadmol.enmath.core.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.store.DataStoreSettings
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.ThemeMode
import com.ahmadmol.enmath.core.testing.LegacyFixtures
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.shadows.ShadowInstrumentation

/** AC-E02-01 / AC-E02-03: the exported schema is what Room builds; a newer file is not opened for writing. */
@RunWith(RobolectricTestRunner::class)
class SchemaAndSettingsTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @get:Rule val helper = MigrationTestHelper(
        ShadowInstrumentation.getInstrumentation(),
        context.getDatabasePath("migration-test.db"),
        AndroidSQLiteDriver(),
        EnMathDatabase::class
    )

    @Test fun exportedSchemaV1MatchesTheEntities() = runBlocking {
        helper.createDatabase(EnMathDatabase.VERSION).close()
        // Validates every table, column, index and foreign key against schemas/.../1.json.
        helper.runMigrationsAndValidate(EnMathDatabase.VERSION, emptyList()).close()
    }

    @Test fun aDatabaseFromANewerVersionIsLeftUntouched() {
        val file = context.getDatabasePath(EnMathDatabase.NAME).apply { parentFile!!.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use {
            it.execSQL("CREATE TABLE future(x INTEGER)")
            it.version = EnMathDatabase.VERSION + 1
        }
        val before = LegacyFixtures.sha256(file)
        val result = DataGraph.open(context, { })
        assertEquals(DataOpenResult.NewerReadOnly(EnMathDatabase.VERSION + 1, EnMathDatabase.VERSION), result)
        assertEquals(before, LegacyFixtures.sha256(file))
    }

    @Test fun settingsHaveDocumentedDefaultsAndToleratesUnknownValues() = runBlocking {
        val data = TestData(context)
        val s = data.graph.settings
        assertEquals(Language.Arabic, s.current().language)
        s.update { it.copy(theme = ThemeMode.Dark, fontScale = 1.3f, haptics = false) }
        assertEquals(ThemeMode.Dark, s.current().theme)
        assertEquals(1.3f, s.current().fontScale)
        val decoded = DataStoreSettings.decode(
            androidx.datastore.preferences.core.mutablePreferencesOf(
                DataStoreSettings.THEME to "Neon",
                DataStoreSettings.FONT_SCALE to 40f
            )
        )
        assertEquals(ThemeMode.System, decoded.theme)
        assertEquals(1f, decoded.fontScale)
        assertTrue(decoded.sound)
    }
}
