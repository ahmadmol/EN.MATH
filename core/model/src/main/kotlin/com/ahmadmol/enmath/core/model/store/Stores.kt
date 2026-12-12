package com.ahmadmol.enmath.core.model.store

import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

// Storage contracts (E02 step 2). Implemented in :core:data. Rules for every implementation:
// - each call is `suspend` and does its I/O on Dispatchers.IO, never on the caller's thread;
// - each call takes a ProfileScope; writes with a stale scope throw StaleScopeException and change nothing;
// - reads filter by scope.profileId, so one profile never sees another's rows (R-PRD-08).

interface ProfileRepository {
    fun observeProfiles(): Flow<List<Profile>>

    suspend fun profiles(): List<Profile>

    /** Creates and activates a profile. A guest request returns the stage's existing guest if there is one. */
    suspend fun create(displayName: String, stage: StudyStage, isGuest: Boolean): ProfileScope

    /** Activates [id] and returns its new scope; every older scope becomes stale. */
    suspend fun activate(id: ProfileId): ProfileScope

    /** Signs out (no active profile); every older scope becomes stale. */
    suspend fun deactivate()

    suspend fun activeScope(): ProfileScope?

    suspend fun isCurrent(scope: ProfileScope): Boolean

    suspend fun setCompanion(scope: ProfileScope, companionId: String)
}

/** One append-only learning fact. [commandId] is unique per profile and makes retries idempotent. */
data class LearningEvent(val commandId: String, val type: String, val payloadJson: String, val contentVersion: String, val occurredAt: Long)

data class ItemResponse(
    val itemId: String,
    val templateId: String? = null,
    val seed: Long? = null,
    val response: String,
    /** CORRECT, INCORRECT, or null when the source did not record a per-item verdict. */
    val verdict: String?,
    val misconceptionId: String? = null,
    val hintsUsed: Int = 0,
    val independent: Boolean = true,
    val ms: Long? = null
)

data class MistakeRecord(
    val itemId: String,
    val skillId: String,
    val misconceptionId: String? = null,
    val createdAt: Long,
    val fixedAt: Long? = null
)

enum class AppendResult {
    APPENDED,

    /** Same command id and same payload already stored: nothing written. */
    DUPLICATE,

    /** Same command id with a different payload: nothing written (an older receipt never hides a new effect). */
    CONFLICT
}

interface LearningEventStore {
    /** Writes the event, its projections and its outbox row in one transaction. */
    suspend fun append(
        scope: ProfileScope,
        event: LearningEvent,
        responses: List<ItemResponse> = emptyList(),
        mistakes: List<MistakeRecord> = emptyList()
    ): AppendResult

    suspend fun events(scope: ProfileScope): List<LearningEvent>

    suspend fun responses(scope: ProfileScope): List<ItemResponse>

    /** Drops and recomputes item_response and mistake rows of the scope's profile from its event log. */
    suspend fun rebuildProjections(scope: ProfileScope)
}

data class SkillState(
    val skillId: String,
    val theta: Double,
    val masteryLevel: Int,
    val fsrsStability: Double?,
    val fsrsDifficulty: Double?,
    val dueAt: Long?,
    val lastReviewedAt: Long?
)

interface SkillStateRepository {
    suspend fun all(scope: ProfileScope): List<SkillState>

    suspend fun upsert(scope: ProfileScope, state: SkillState)
}

data class SessionDraft(val sessionId: String, val stationId: String, val cursor: Int, val answersJson: String, val updatedAt: Long)

interface SessionDraftRepository {
    suspend fun drafts(scope: ProfileScope): List<SessionDraft>

    suspend fun save(scope: ProfileScope, draft: SessionDraft)

    suspend fun discard(scope: ProfileScope, sessionId: String)
}

interface MistakeRepository {
    suspend fun open(scope: ProfileScope): List<MistakeRecord>

    suspend fun all(scope: ProfileScope): List<MistakeRecord>

    suspend fun markFixed(scope: ProfileScope, itemId: String, at: Long)
}

data class PlannerTask(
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
    /** Full task document as written by the planner, so fields this table does not type are kept. */
    val json: String
)

interface PlannerRepository {
    suspend fun tasks(scope: ProfileScope): List<PlannerTask>

    suspend fun upsert(scope: ProfileScope, task: PlannerTask)

    suspend fun remove(scope: ProfileScope, taskId: String)
}

data class FocusSession(
    val sessionId: String,
    val status: String,
    val plannedFocusMs: Long,
    val accumulatedFocusMs: Long,
    val createdAt: Long,
    val finishedAt: Long?,
    val json: String
)

interface FocusRepository {
    suspend fun sessions(scope: ProfileScope): List<FocusSession>

    suspend fun save(scope: ProfileScope, session: FocusSession)
}

data class SolverEntry(val id: String, val expression: String, val type: String, val savedAt: Long, val bookmarked: Boolean)

interface SolverHistoryRepository {
    suspend fun history(scope: ProfileScope): List<SolverEntry>

    suspend fun add(scope: ProfileScope, entry: SolverEntry)

    suspend fun setBookmarked(scope: ProfileScope, id: String, bookmarked: Boolean)
}

/** Device-wide settings (E02 step 1). Theme and language stay device-wide as today (S00 BACKLOG B-05). */
data class AppSettings(
    val language: Language = Language.Arabic,
    val theme: ThemeMode = ThemeMode.System,
    val fontScale: Float = 1f,
    val reducedMotion: Boolean = false,
    val sound: Boolean = true,
    val haptics: Boolean = true,
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "18:00",
    val onboarded: Boolean = false,
    val acknowledgedGuestStages: Set<StudyStage> = emptySet()
)

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun current(): AppSettings

    suspend fun update(transform: (AppSettings) -> AppSettings): AppSettings
}
