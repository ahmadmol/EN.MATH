package com.ahmadmol.enmath.core.data.db

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// ARCHITECTURE_PLAN section 4.1. Every per-profile table cascades from `profile`, so deleting a profile
// row removes all of its data in the same transaction (AC-E02-05).

private const val CASCADE = ForeignKey.CASCADE

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val stage: String,
    val displayName: String,
    val companionId: String?,
    val isGuest: Boolean,
    val createdAt: Long,
    val epoch: Long,
    val legacySource: String?,
    val legacyWalletKey: String?
)

/** Single row (id = 0): the active profile and the persisted epoch counter (ARCHITECTURE_PLAN 3.2). */
@Entity(tableName = "session_state")
data class SessionStateEntity(@PrimaryKey val id: Int = 0, val activeProfileId: String?, val epoch: Long)

@Entity(
    tableName = "learning_event",
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)],
    indices = [Index(value = ["profileId", "commandId"], unique = true)]
)
data class LearningEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val type: String,
    val payload: String,
    val contentVersion: String,
    val occurredAt: Long,
    val commandId: String
)

@Entity(
    tableName = "item_response",
    foreignKeys = [
        ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE),
        ForeignKey(LearningEventEntity::class, ["id"], ["eventId"], onDelete = CASCADE)
    ],
    indices = [Index("profileId"), Index("eventId")]
)
data class ItemResponseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val eventId: Long,
    val itemId: String,
    val templateId: String?,
    val seed: Long?,
    val response: String,
    val verdict: String?,
    val misconceptionId: String?,
    val hintsUsed: Int,
    val independent: Boolean,
    val ms: Long?
)

@Entity(
    tableName = "skill_state",
    primaryKeys = ["profileId", "skillId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class SkillStateEntity(
    val profileId: String,
    val skillId: String,
    val theta: Double,
    val masteryLevel: Int,
    val fsrsStability: Double?,
    val fsrsDifficulty: Double?,
    val dueAt: Long?,
    val lastReviewedAt: Long?
)

@Entity(
    tableName = "session_draft",
    primaryKeys = ["profileId", "sessionId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class SessionDraftEntity(
    val profileId: String,
    val sessionId: String,
    val stationId: String,
    val cursor: Int,
    val answersJson: String,
    val updatedAt: Long
)

@Entity(
    tableName = "mistake",
    foreignKeys = [
        ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE),
        ForeignKey(LearningEventEntity::class, ["id"], ["eventId"], onDelete = CASCADE)
    ],
    indices = [Index("profileId"), Index("eventId")]
)
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val eventId: Long?,
    val itemId: String,
    val skillId: String,
    val misconceptionId: String?,
    val createdAt: Long,
    val fixedAt: Long?
)

@Entity(
    tableName = "xp_event",
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)],
    indices = [Index(value = ["profileId", "sourceEventId"], unique = true)]
)
data class XpEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val sourceEventId: Long,
    val amount: Int,
    val reason: String,
    val occurredAt: Long
)

@Entity(
    tableName = "streak_day",
    primaryKeys = ["profileId", "day"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class StreakDayEntity(val profileId: String, val day: String, val minutes: Int, val protectedByGems: Boolean)

@Entity(
    tableName = "quest_progress",
    primaryKeys = ["profileId", "questId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class QuestProgressEntity(val profileId: String, val questId: String, val progress: Int, val target: Int, val completedAt: Long?)

@Entity(
    tableName = "achievement",
    primaryKeys = ["profileId", "achievementId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class AchievementEntity(val profileId: String, val achievementId: String, val unlockedAt: Long)

@Entity(
    tableName = "planner_task",
    primaryKeys = ["profileId", "taskId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class PlannerTaskEntity(
    val profileId: String,
    val taskId: String,
    val title: String,
    val period: String,
    val start: Long,
    val mode: String,
    val target: Int,
    val minutes: Int,
    val done: Int,
    val spent: Int,
    val closed: Boolean,
    val json: String
)

@Entity(
    tableName = "focus_session",
    primaryKeys = ["profileId", "sessionId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class FocusSessionEntity(
    val profileId: String,
    val sessionId: String,
    val status: String,
    val plannedFocusMs: Long,
    val accumulatedFocusMs: Long,
    val createdAt: Long,
    val finishedAt: Long?,
    val json: String
)

@Entity(
    tableName = "solver_history",
    primaryKeys = ["profileId", "id"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class SolverHistoryEntity(
    val profileId: String,
    val id: String,
    val expression: String,
    val type: String,
    val savedAt: Long,
    val bookmarked: Boolean
)

/** Files the student opened through SAF. Deleting a profile releases each persisted URI grant. */
@Entity(
    tableName = "saved_file",
    primaryKeys = ["profileId", "fileId"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class SavedFileEntity(val profileId: String, val fileId: String, val uri: String, val name: String, val mime: String, val json: String)

/** Filled now, sent never (no backend before D-014). */
@Entity(
    tableName = "outbox",
    foreignKeys = [ForeignKey(LearningEventEntity::class, ["id"], ["eventId"], onDelete = CASCADE)]
)
data class OutboxEntity(@PrimaryKey val eventId: Long, val status: String)

/**
 * Verbatim copy of every legacy document the importer read (E02 step 4). Nothing the typed tables do not
 * model is lost, and a later importer version can re-derive rows from here without the source files.
 */
@Entity(
    tableName = "legacy_document",
    primaryKeys = ["profileId", "sourceKey"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = CASCADE)]
)
data class LegacyDocumentEntity(
    val profileId: String,
    /** SharedPreferences file name + "/" + key, e.g. `enmath_plan_v1_<uuid>_G9/plan`. */
    val sourceKey: String,
    val family: String,
    val schemaVersion: Int,
    val json: String,
    val sha256: String,
    /** NEWER_READ_ONLY when written by a newer version, CORRUPT_PRESERVED when unreadable, else IMPORTED. */
    val status: String
)

/** One row per import unit (a profile, or the device settings). Status DONE + the same hash = skip next time. */
@Entity(tableName = "migration_journal")
data class MigrationJournalEntity(
    @PrimaryKey val unit: String,
    val profileId: String?,
    val sourceHash: String,
    val status: String,
    val importerVersion: Int,
    val updatedAt: Long,
    val message: String?
)

/**
 * Pre-profile data whose owner is not proven (old demo e-mail accounts, unscoped guest progress). Kept
 * untouched at the source; nothing is imported until the student decides (ARCHITECTURE_PLAN 4.2 point 5).
 */
@Entity(tableName = "legacy_quarantine")
data class LegacyQuarantineEntity(
    @PrimaryKey val source: String,
    val reason: String,
    /** Ownership proven by the stored record + its storage key; the student may still decline. */
    val canConfirm: Boolean,
    @ColumnInfo(defaultValue = "PENDING") val decision: String,
    val claimedBy: String?,
    val sha256: String,
    val discoveredAt: Long
)

/** A profile the student deleted. The importer never re-creates it from legacy files. */
@Entity(tableName = "deleted_profile")
data class DeletedProfileEntity(@PrimaryKey val profileId: String, val deletedAt: Long)
