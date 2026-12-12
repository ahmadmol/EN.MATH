package com.ahmadmol.enmath.core.data.db

import androidx.room3.Database
import androidx.room3.RoomDatabase

/**
 * The E02 database (ARCHITECTURE_PLAN section 4.1). Schema files live in `core/data/schemas/` (exportSchema).
 * Every future version adds a [androidx.room3.migration.Migration] and a test; destructive fallback is never
 * configured, and a file from a newer app version is opened read-only instead (see [DataGraph]).
 */
@Database(
    version = EnMathDatabase.VERSION,
    exportSchema = true,
    entities = [
        ProfileEntity::class, SessionStateEntity::class, LearningEventEntity::class, ItemResponseEntity::class,
        SkillStateEntity::class, SessionDraftEntity::class, MistakeEntity::class, XpEventEntity::class,
        StreakDayEntity::class, QuestProgressEntity::class, AchievementEntity::class, PlannerTaskEntity::class,
        FocusSessionEntity::class, SolverHistoryEntity::class, SavedFileEntity::class, OutboxEntity::class,
        LegacyDocumentEntity::class, MigrationJournalEntity::class, LegacyQuarantineEntity::class,
        DeletedProfileEntity::class
    ]
)
abstract class EnMathDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao

    abstract fun events(): EventDao

    abstract fun state(): StateDao

    abstract fun migration(): MigrationDao

    companion object {
        const val VERSION = 1
        const val NAME = "enmath.db"
    }
}
