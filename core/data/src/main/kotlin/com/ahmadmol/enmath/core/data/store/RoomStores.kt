package com.ahmadmol.enmath.core.data.store

import androidx.room3.withWriteTransaction
import com.ahmadmol.enmath.core.common.Clock
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.db.FocusSessionEntity
import com.ahmadmol.enmath.core.data.db.LearningEventEntity
import com.ahmadmol.enmath.core.data.db.OutboxEntity
import com.ahmadmol.enmath.core.data.db.PlannerTaskEntity
import com.ahmadmol.enmath.core.data.db.ProfileEntity
import com.ahmadmol.enmath.core.data.db.SessionDraftEntity
import com.ahmadmol.enmath.core.data.db.SessionStateEntity
import com.ahmadmol.enmath.core.data.db.SkillStateEntity
import com.ahmadmol.enmath.core.data.db.SolverHistoryEntity
import com.ahmadmol.enmath.core.data.store.EventEnvelope.model
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.store.AppendResult
import com.ahmadmol.enmath.core.model.store.FocusRepository
import com.ahmadmol.enmath.core.model.store.FocusSession
import com.ahmadmol.enmath.core.model.store.ItemResponse
import com.ahmadmol.enmath.core.model.store.LearningEvent
import com.ahmadmol.enmath.core.model.store.LearningEventStore
import com.ahmadmol.enmath.core.model.store.MistakeRecord
import com.ahmadmol.enmath.core.model.store.MistakeRepository
import com.ahmadmol.enmath.core.model.store.PlannerRepository
import com.ahmadmol.enmath.core.model.store.PlannerTask
import com.ahmadmol.enmath.core.model.store.Profile
import com.ahmadmol.enmath.core.model.store.ProfileId
import com.ahmadmol.enmath.core.model.store.ProfileRepository
import com.ahmadmol.enmath.core.model.store.ProfileScope
import com.ahmadmol.enmath.core.model.store.SessionDraft
import com.ahmadmol.enmath.core.model.store.SessionDraftRepository
import com.ahmadmol.enmath.core.model.store.SkillState
import com.ahmadmol.enmath.core.model.store.SkillStateRepository
import com.ahmadmol.enmath.core.model.store.SolverEntry
import com.ahmadmol.enmath.core.model.store.SolverHistoryRepository
import com.ahmadmol.enmath.core.model.store.StaleScopeException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Shared plumbing: every call hops to [io]; every write re-checks the scope inside its transaction. */
internal abstract class RoomStore(protected val db: EnMathDatabase, private val io: CoroutineDispatcher) {
    protected suspend fun <T> read(block: suspend () -> T): T = withContext(io) { block() }

    protected suspend fun <T> write(scope: ProfileScope, block: suspend (String) -> T): T = withContext(io) {
        db.withWriteTransaction {
            requireCurrent(db, scope)
            block(scope.profileId.value)
        }
    }
}

/** Throws [StaleScopeException] unless [scope] is the active profile at the current persisted epoch. */
internal suspend fun requireCurrent(db: EnMathDatabase, scope: ProfileScope) {
    val session = db.profiles().session()
    val profile = db.profiles().byId(scope.profileId.value)
    if (session?.activeProfileId != scope.profileId.value ||
        session.epoch != scope.epoch ||
        profile == null ||
        profile.stage != scope.stage.name
    ) {
        throw StaleScopeException(scope)
    }
}

internal fun ProfileEntity.model() = Profile(
    ProfileId(id), StudyStage.valueOf(stage), displayName, companionId, isGuest, createdAt, epoch, legacySource, legacyWalletKey
)

internal class RoomProfileRepository(db: EnMathDatabase, io: CoroutineDispatcher, private val clock: Clock) :
    RoomStore(db, io),
    ProfileRepository {
    private val dispatcher = io

    override fun observeProfiles(): Flow<List<Profile>> = db.profiles().observeAll().map { rows ->
        rows.map { it.model() }
    }.flowOn(dispatcher)

    override suspend fun profiles(): List<Profile> = read { db.profiles().all().map { it.model() } }

    override suspend fun create(displayName: String, stage: StudyStage, isGuest: Boolean): ProfileScope = withContext(dispatcher) {
        db.withWriteTransaction {
            val existingGuest = if (isGuest) db.profiles().all().firstOrNull { it.isGuest && it.stage == stage.name } else null
            val id = existingGuest?.id ?: ProfileId.random().value
            if (existingGuest == null) {
                val name = displayName.trim().ifBlank { if (isGuest) "Guest" else "Local student" }
                db.profiles().upsert(ProfileEntity(id, stage.name, name, null, isGuest, clock.nowMillis(), 0, null, null))
            }
            switchTo(id)
        }
    }

    override suspend fun activate(id: ProfileId): ProfileScope = withContext(dispatcher) {
        db.withWriteTransaction {
            requireNotNull(db.profiles().byId(id.value)) { "Unknown profile" }
            switchTo(id.value)
        }
    }

    override suspend fun deactivate() = withContext(dispatcher) {
        db.withWriteTransaction {
            val epoch = (db.profiles().session()?.epoch ?: 0) + 1
            db.profiles().setSession(SessionStateEntity(activeProfileId = null, epoch = epoch))
        }
    }

    override suspend fun activeScope(): ProfileScope? = read {
        val session = db.profiles().session() ?: return@read null
        val id = session.activeProfileId ?: return@read null
        val profile = db.profiles().byId(id) ?: return@read null
        ProfileScope(ProfileId(id), StudyStage.valueOf(profile.stage), session.epoch)
    }

    override suspend fun isCurrent(scope: ProfileScope): Boolean = read { runCatching { requireCurrent(db, scope) }.isSuccess }

    override suspend fun setCompanion(scope: ProfileScope, companionId: String) {
        write(scope) { id -> db.profiles().setCompanion(id, companionId) }
    }

    /** Must run inside a write transaction: bumps the persisted epoch and records it on the profile. */
    private suspend fun switchTo(id: String): ProfileScope {
        val epoch = (db.profiles().session()?.epoch ?: 0) + 1
        db.profiles().setSession(SessionStateEntity(activeProfileId = id, epoch = epoch))
        db.profiles().setEpoch(id, epoch)
        val profile = requireNotNull(db.profiles().byId(id))
        return ProfileScope(ProfileId(id), StudyStage.valueOf(profile.stage), epoch)
    }
}

internal class RoomLearningEventStore(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    LearningEventStore {
    override suspend fun append(
        scope: ProfileScope,
        event: LearningEvent,
        responses: List<ItemResponse>,
        mistakes: List<MistakeRecord>
    ): AppendResult = write(scope) { id -> appendUnchecked(db, id, event, responses, mistakes) }

    override suspend fun events(scope: ProfileScope): List<LearningEvent> = read {
        db.events().events(scope.profileId.value).map { it.model() }
    }

    override suspend fun responses(scope: ProfileScope): List<ItemResponse> = read {
        db.events().responses(scope.profileId.value).map { it.model() }
    }

    override suspend fun rebuildProjections(scope: ProfileScope) {
        write(scope) { id -> rebuildUnchecked(db, id) }
    }

    companion object {
        /** Caller holds a write transaction and has checked ownership (repository or importer). */
        suspend fun appendUnchecked(
            db: EnMathDatabase,
            profileId: String,
            event: LearningEvent,
            responses: List<ItemResponse>,
            mistakes: List<MistakeRecord>
        ): AppendResult {
            db.events().byCommand(profileId, event.commandId)?.let { old ->
                val same = old.type == event.type &&
                    old.contentVersion == event.contentVersion &&
                    EventEnvelope.decode(old.payload).data == event.payloadJson
                return if (same) AppendResult.DUPLICATE else AppendResult.CONFLICT
            }
            val eventId = db.events().insert(
                LearningEventEntity(
                    profileId = profileId,
                    type = event.type,
                    payload = EventEnvelope.encode(event.payloadJson, responses, mistakes),
                    contentVersion = event.contentVersion,
                    occurredAt = event.occurredAt,
                    commandId = event.commandId
                )
            )
            db.events().insertResponses(responses.map { EventEnvelope.responseRow(profileId, eventId, it) })
            db.events().insertMistakes(mistakes.map { EventEnvelope.mistakeRow(profileId, eventId, it) })
            db.events().enqueue(OutboxEntity(eventId, "PENDING"))
            return AppendResult.APPENDED
        }

        suspend fun rebuildUnchecked(db: EnMathDatabase, profileId: String) {
            db.events().clearResponses(profileId)
            db.events().clearEventMistakes(profileId)
            db.events().events(profileId).forEach { e ->
                val decoded = EventEnvelope.decode(e.payload)
                db.events().insertResponses(decoded.responses.map { EventEnvelope.responseRow(profileId, e.id, it) })
                db.events().insertMistakes(decoded.mistakes.map { EventEnvelope.mistakeRow(profileId, e.id, it) })
            }
        }

        fun LearningEventEntity.model() = LearningEvent(commandId, type, EventEnvelope.decode(payload).data, contentVersion, occurredAt)
    }
}

internal class RoomSkillStateRepository(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    SkillStateRepository {
    override suspend fun all(scope: ProfileScope) = read {
        db.state().skills(scope.profileId.value).map {
            SkillState(it.skillId, it.theta, it.masteryLevel, it.fsrsStability, it.fsrsDifficulty, it.dueAt, it.lastReviewedAt)
        }
    }

    override suspend fun upsert(scope: ProfileScope, state: SkillState) = write(scope) { id ->
        db.state().upsertSkill(
            SkillStateEntity(
                id,
                state.skillId,
                state.theta,
                state.masteryLevel,
                state.fsrsStability,
                state.fsrsDifficulty,
                state.dueAt,
                state.lastReviewedAt
            )
        )
    }
}

internal class RoomSessionDraftRepository(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    SessionDraftRepository {
    override suspend fun drafts(scope: ProfileScope) = read {
        db.state().drafts(scope.profileId.value).map { SessionDraft(it.sessionId, it.stationId, it.cursor, it.answersJson, it.updatedAt) }
    }

    override suspend fun save(scope: ProfileScope, draft: SessionDraft) = write(scope) { id ->
        db.state().upsertDraft(SessionDraftEntity(id, draft.sessionId, draft.stationId, draft.cursor, draft.answersJson, draft.updatedAt))
    }

    override suspend fun discard(scope: ProfileScope, sessionId: String) = write(scope) { id -> db.state().deleteDraft(id, sessionId) }
}

internal class RoomMistakeRepository(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    MistakeRepository {
    override suspend fun open(scope: ProfileScope) = all(scope).filter { it.fixedAt == null }

    override suspend fun all(scope: ProfileScope) = read { db.events().mistakes(scope.profileId.value).map { it.model() } }

    override suspend fun markFixed(scope: ProfileScope, itemId: String, at: Long) {
        write(scope) { id -> db.events().fixMistake(id, itemId, at) }
    }
}

internal class RoomPlannerRepository(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    PlannerRepository {
    override suspend fun tasks(scope: ProfileScope) = read { db.state().tasks(scope.profileId.value).map { it.model() } }

    override suspend fun upsert(scope: ProfileScope, task: PlannerTask) = write(scope) { id -> db.state().upsertTask(task.row(id)) }

    override suspend fun remove(scope: ProfileScope, taskId: String) = write(scope) { id -> db.state().deleteTask(id, taskId) }

    companion object {
        fun PlannerTaskEntity.model() = PlannerTask(taskId, title, period, start, mode, target, minutes, done, spent, closed, json)

        fun PlannerTask.row(profileId: String) =
            PlannerTaskEntity(profileId, taskId, title, period, start, mode, target, minutes, done, spent, closed, json)
    }
}

internal class RoomFocusRepository(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    FocusRepository {
    override suspend fun sessions(scope: ProfileScope) = read {
        db.state().focus(scope.profileId.value).map {
            FocusSession(it.sessionId, it.status, it.plannedFocusMs, it.accumulatedFocusMs, it.createdAt, it.finishedAt, it.json)
        }
    }

    override suspend fun save(scope: ProfileScope, session: FocusSession) = write(scope) { id ->
        db.state().upsertFocus(
            FocusSessionEntity(
                id,
                session.sessionId,
                session.status,
                session.plannedFocusMs,
                session.accumulatedFocusMs,
                session.createdAt,
                session.finishedAt,
                session.json
            )
        )
    }
}

internal class RoomSolverHistoryRepository(db: EnMathDatabase, io: CoroutineDispatcher) :
    RoomStore(db, io),
    SolverHistoryRepository {
    override suspend fun history(scope: ProfileScope) = read {
        db.state().solver(scope.profileId.value).map { SolverEntry(it.id, it.expression, it.type, it.savedAt, it.bookmarked) }
    }

    override suspend fun add(scope: ProfileScope, entry: SolverEntry) = write(scope) { id ->
        db.state().upsertSolver(SolverHistoryEntity(id, entry.id, entry.expression, entry.type, entry.savedAt, entry.bookmarked))
    }

    override suspend fun setBookmarked(scope: ProfileScope, id: String, bookmarked: Boolean) {
        write(scope) { profile -> db.state().bookmark(profile, id, bookmarked) }
    }
}
