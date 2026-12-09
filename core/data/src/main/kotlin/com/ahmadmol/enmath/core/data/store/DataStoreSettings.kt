package com.ahmadmol.enmath.core.data.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.store.AppSettings
import com.ahmadmol.enmath.core.model.store.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Preferences DataStore (E02 step 1). Unknown enum names fall back to the documented defaults. */
internal class DataStoreSettings(private val store: DataStore<Preferences>, private val io: CoroutineDispatcher) : SettingsRepository {
    override val settings: Flow<AppSettings> = store.data.map(::decode).flowOn(io)

    override suspend fun current(): AppSettings = withContext(io) { decode(store.data.first()) }

    override suspend fun update(transform: (AppSettings) -> AppSettings): AppSettings = withContext(io) {
        decode(store.edit { prefs -> encode(transform(decode(prefs)), prefs) })
    }

    internal companion object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val SOUND = booleanPreferencesKey("sound")
        val HAPTICS = booleanPreferencesKey("haptics")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_TIME = stringPreferencesKey("reminder_time")
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val GUEST_NOTICES = stringSetPreferencesKey("guest_notice_stages")

        private inline fun <reified T : Enum<T>> enumOr(name: String?, fallback: T): T =
            enumValues<T>().firstOrNull { it.name == name } ?: fallback

        fun decode(p: Preferences): AppSettings {
            val d = AppSettings()
            return AppSettings(
                language = enumOr(p[LANGUAGE], d.language),
                theme = enumOr(p[THEME], d.theme),
                fontScale = p[FONT_SCALE]?.takeIf { it in 0.5f..3f } ?: d.fontScale,
                reducedMotion = p[REDUCED_MOTION] ?: d.reducedMotion,
                sound = p[SOUND] ?: d.sound,
                haptics = p[HAPTICS] ?: d.haptics,
                reminderEnabled = p[REMINDER_ENABLED] ?: d.reminderEnabled,
                reminderTime = p[REMINDER_TIME] ?: d.reminderTime,
                onboarded = p[ONBOARDED] ?: d.onboarded,
                acknowledgedGuestStages = p[GUEST_NOTICES].orEmpty().mapNotNull { n -> StudyStage.entries.find { it.name == n } }.toSet()
            )
        }

        fun encode(s: AppSettings, p: androidx.datastore.preferences.core.MutablePreferences) {
            p[LANGUAGE] = s.language.name
            p[THEME] = s.theme.name
            p[FONT_SCALE] = s.fontScale
            p[REDUCED_MOTION] = s.reducedMotion
            p[SOUND] = s.sound
            p[HAPTICS] = s.haptics
            p[REMINDER_ENABLED] = s.reminderEnabled
            p[REMINDER_TIME] = s.reminderTime
            p[ONBOARDED] = s.onboarded
            p[GUEST_NOTICES] = s.acknowledgedGuestStages.map { it.name }.toSet()
        }
    }
}
