package com.ahmadmol.enmath.core.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile ORDER BY createdAt, id")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profile ORDER BY createdAt, id")
    suspend fun all(): List<ProfileEntity>

    @Query("SELECT * FROM profile WHERE id = :id")
    suspend fun byId(id: String): ProfileEntity?

    @Upsert
    suspend fun upsert(profile: ProfileEntity)

    @Query("UPDATE profile SET epoch = :epoch WHERE id = :id")
    suspend fun setEpoch(id: String, epoch: Long): Int

    @Query("UPDATE profile SET companionId = :companionId WHERE id = :id")
    suspend fun setCompanion(id: String, companionId: String): Int

    @Query("DELETE FROM profile WHERE id = :id")
    suspend fun delete(id: String): Int

    @Query("SELECT * FROM session_state WHERE id = 0")
    suspend fun session(): SessionStateEntity?

    @Upsert
    suspend fun setSession(state: SessionStateEntity)
}

@Dao
interface EventDao {
    @Insert
    suspend fun insert(event: LearningEventEntity): Long

    @Query("SELECT * FROM learning_event WHERE profileId = :profileId AND commandId = :commandId")
    suspend fun byCommand(profileId: String, commandId: String): LearningEventEntity?

    @Query("SELECT * FROM learning_event WHERE profileId = :profileId ORDER BY occurredAt, id")
    suspend fun events(profileId: String): List<LearningEventEntity>

    @Insert
    suspend fun insertResponses(rows: List<ItemResponseEntity>)

    @Query("SELECT * FROM item_response WHERE profileId = :profileId ORDER BY id")
    suspend fun responses(profileId: String): List<ItemResponseEntity>

    @Query("DELETE FROM item_response WHERE profileId = :profileId")
    suspend fun clearResponses(profileId: String)

    @Insert
    suspend fun insertMistakes(rows: List<MistakeEntity>)

    @Query("SELECT * FROM mistake WHERE profileId = :profileId ORDER BY createdAt, id")
    suspend fun mistakes(profileId: String): List<MistakeEntity>

    @Query("UPDATE mistake SET fixedAt = :at WHERE profileId = :profileId AND itemId = :itemId AND fixedAt IS NULL")
    suspend fun fixMistake(profileId: String, itemId: String, at: Long): Int

    @Query("DELETE FROM mistake WHERE profileId = :profileId AND eventId IS NOT NULL")
    suspend fun clearEventMistakes(profileId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueue(row: OutboxEntity)

    @Query("SELECT COUNT(*) FROM outbox o JOIN learning_event e ON e.id = o.eventId WHERE e.profileId = :profileId")
    suspend fun outboxCount(profileId: String): Int
}

@Dao
interface StateDao {
    @Query("SELECT * FROM skill_state WHERE profileId = :profileId ORDER BY skillId")
    suspend fun skills(profileId: String): List<SkillStateEntity>

    @Upsert
    suspend fun upsertSkill(row: SkillStateEntity)

    @Query("SELECT * FROM session_draft WHERE profileId = :profileId ORDER BY updatedAt, sessionId")
    suspend fun drafts(profileId: String): List<SessionDraftEntity>

    @Upsert
    suspend fun upsertDraft(row: SessionDraftEntity)

    @Query("DELETE FROM session_draft WHERE profileId = :profileId AND sessionId = :sessionId")
    suspend fun deleteDraft(profileId: String, sessionId: String)

    @Query("SELECT * FROM planner_task WHERE profileId = :profileId ORDER BY start, taskId")
    suspend fun tasks(profileId: String): List<PlannerTaskEntity>

    @Upsert
    suspend fun upsertTask(row: PlannerTaskEntity)

    @Query("DELETE FROM planner_task WHERE profileId = :profileId AND taskId = :taskId")
    suspend fun deleteTask(profileId: String, taskId: String)

    @Query("SELECT * FROM focus_session WHERE profileId = :profileId ORDER BY createdAt, sessionId")
    suspend fun focus(profileId: String): List<FocusSessionEntity>

    @Upsert
    suspend fun upsertFocus(row: FocusSessionEntity)

    @Query("SELECT * FROM solver_history WHERE profileId = :profileId ORDER BY savedAt DESC, id")
    suspend fun solver(profileId: String): List<SolverHistoryEntity>

    @Upsert
    suspend fun upsertSolver(row: SolverHistoryEntity)

    @Query("UPDATE solver_history SET bookmarked = :bookmarked WHERE profileId = :profileId AND id = :id")
    suspend fun bookmark(profileId: String, id: String, bookmarked: Boolean): Int

    @Query("SELECT * FROM saved_file WHERE profileId = :profileId ORDER BY fileId")
    suspend fun files(profileId: String): List<SavedFileEntity>

    @Upsert
    suspend fun upsertFile(row: SavedFileEntity)

    @Query("SELECT * FROM xp_event WHERE profileId = :profileId ORDER BY id")
    suspend fun xp(profileId: String): List<XpEventEntity>

    @Query("SELECT * FROM streak_day WHERE profileId = :profileId ORDER BY day")
    suspend fun streak(profileId: String): List<StreakDayEntity>

    @Query("SELECT * FROM quest_progress WHERE profileId = :profileId ORDER BY questId")
    suspend fun quests(profileId: String): List<QuestProgressEntity>

    @Query("SELECT * FROM achievement WHERE profileId = :profileId ORDER BY achievementId")
    suspend fun achievements(profileId: String): List<AchievementEntity>
}

@Dao
interface MigrationDao {
    @Query("SELECT * FROM migration_journal WHERE unit = :unit")
    suspend fun journal(unit: String): MigrationJournalEntity?

    @Query("SELECT * FROM migration_journal ORDER BY unit")
    suspend fun journals(): List<MigrationJournalEntity>

    @Upsert
    suspend fun setJournal(row: MigrationJournalEntity)

    @Query("SELECT * FROM legacy_document WHERE profileId = :profileId ORDER BY sourceKey")
    suspend fun documents(profileId: String): List<LegacyDocumentEntity>

    @Upsert
    suspend fun upsertDocument(row: LegacyDocumentEntity)

    @Query("SELECT * FROM legacy_quarantine ORDER BY source")
    suspend fun quarantine(): List<LegacyQuarantineEntity>

    @Query("SELECT * FROM legacy_quarantine WHERE source = :source")
    suspend fun quarantined(source: String): LegacyQuarantineEntity?

    @Upsert
    suspend fun upsertQuarantine(row: LegacyQuarantineEntity)

    @Query("SELECT * FROM deleted_profile WHERE profileId = :profileId")
    suspend fun deleted(profileId: String): DeletedProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markDeleted(row: DeletedProfileEntity)

    /** Rows the importer owns for one profile; cleared and rewritten in the same transaction on refresh. */
    @Query("DELETE FROM learning_event WHERE profileId = :profileId")
    suspend fun clearEvents(profileId: String)

    @Query("DELETE FROM mistake WHERE profileId = :profileId")
    suspend fun clearMistakes(profileId: String)

    @Query("DELETE FROM session_draft WHERE profileId = :profileId")
    suspend fun clearDrafts(profileId: String)

    @Query("DELETE FROM planner_task WHERE profileId = :profileId")
    suspend fun clearTasks(profileId: String)

    @Query("DELETE FROM focus_session WHERE profileId = :profileId")
    suspend fun clearFocus(profileId: String)

    @Query("DELETE FROM solver_history WHERE profileId = :profileId")
    suspend fun clearSolver(profileId: String)

    @Query("DELETE FROM saved_file WHERE profileId = :profileId")
    suspend fun clearFiles(profileId: String)

    @Query("DELETE FROM legacy_document WHERE profileId = :profileId")
    suspend fun clearDocuments(profileId: String)
}
