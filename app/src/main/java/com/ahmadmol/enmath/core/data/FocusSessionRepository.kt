package com.ahmadmol.enmath.core.data

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Additive per-UUID focus document. Never writes learner snapshots, planner, gems, or streaks.
 * One active (ready/running/paused unfinished) session per owner; finished sessions append to history.
 * Failed commits poison this document key until process restart.
 */
class FocusSessionRepository internal constructor(
    private val preferences: (String) -> SharedPreferences,
    private val current: () -> LearningState,
    private val clock: FocusClock = SystemFocusClock,
    private val session: StudentSession = StudentSession(current),
) {
    private val changed = MutableStateFlow(0L)
    val changes: StateFlow<Long> = changed
    private val poisoned = mutableSetOf<String>()

    private fun accepts(scope: StudentScope) =
        StudentCatalog.accepts(current(), scope) &&
            current().user?.type != com.ahmadmol.enmath.core.model.AccountType.Teacher

    private fun key(scope: StudentScope): String {
        UUID.fromString(scope.ownerId)
        return "enmath_focus_v1_${scope.ownerId}"
    }

    @Synchronized fun read(scope: StudentScope): FocusRead {
        if (!accepts(scope)) return FocusRead.OwnerChanged
        return try {
            FocusRead.Ready(loadReconciled(scope))
        } catch (_: Exception) {
            FocusRead.StorageError
        }
    }

    private fun loadRaw(scope: StudentScope): FocusStore {
        check(key(scope) !in poisoned)
        val raw = preferences(key(scope)).getString("document", null) ?: return FocusStore()
        val o = JSONObject(raw)
        require(LegacySchema.supported(o, "focus") && o.getString("owner") == scope.ownerId)
        val active = if (o.isNull("active")) null else o.optJSONObject("active")?.let { decode(it, scope.ownerId) }
        val history = o.getJSONArray("history").let { a ->
            (0 until a.length()).map { decode(a.getJSONObject(it), scope.ownerId) }
        }
        require(history.map { it.id }.distinct().size == history.size)
        require(active == null || history.none { it.id == active.id })
        require(active == null || active.status in setOf(
            FocusSessionStatus.READY, FocusSessionStatus.RUNNING, FocusSessionStatus.PAUSED
        ))
        return FocusStore(active, history)
    }

    /** Apply restore once and persist when the RUNNING document changes. */
    private fun loadReconciled(scope: StudentScope): FocusStore {
        val store = loadRaw(scope)
        val active = store.active ?: return store
        if (active.status != FocusSessionStatus.RUNNING) return store
        val restored = FocusSessionEngine.restore(active, clock)
        if (restored == active) return store
        val next = FocusStore(restored, store.history)
        if (persist(scope, next) !in setOf(FocusWrite.SAVED, FocusWrite.ALREADY_SAVED)) {
            throw IllegalStateException("focus restore persist failed")
        }
        return next
    }

    private fun decode(o: JSONObject, ownerId: String): FocusSession {
        val goal = o.getJSONObject("goal")
        val session = FocusSession(
            id = o.getString("id"),
            ownerId = o.getString("owner"),
            goal = FocusSessionGoal(
                title = goal.getString("title"),
                type = FocusGoalType.valueOf(goal.getString("type")),
                lessonId = goal.optString("lessonId").takeIf { it.isNotEmpty() },
                unitTitle = goal.optString("unitTitle").takeIf { it.isNotEmpty() },
                bookTitle = goal.optString("bookTitle").takeIf { it.isNotEmpty() },
                approvedPractice = goal.optBoolean("approvedPractice", false),
            ),
            plannedFocusMs = o.getLong("plannedFocusMs"),
            plannedBreakMs = o.getLong("plannedBreakMs"),
            status = FocusSessionStatus.valueOf(o.getString("status")),
            phase = FocusSessionPhase.valueOf(o.getString("phase")),
            accumulatedFocusMs = o.getLong("accumulatedFocusMs"),
            accumulatedBreakMs = o.getLong("accumulatedBreakMs"),
            startedAtWall = o.optLong("startedAtWall").takeIf { o.has("startedAtWall") },
            lastResumedWall = o.optLong("lastResumedWall").takeIf { o.has("lastResumedWall") },
            lastPausedWall = o.optLong("lastPausedWall").takeIf { o.has("lastPausedWall") },
            finishedAtWall = o.optLong("finishedAtWall").takeIf { o.has("finishedAtWall") },
            segmentElapsedStart = o.optLong("segmentElapsedStart").takeIf { o.has("segmentElapsedStart") },
            lastElapsedRealtime = o.optLong("lastElapsedRealtime").takeIf { o.has("lastElapsedRealtime") },
            timerCompletedNaturally = o.optBoolean("timerCompletedNaturally", false),
            breakTimerCompleted = o.optBoolean("breakTimerCompleted", false),
            outcome = o.optString("outcome").takeIf { it.isNotEmpty() }?.let(FocusOutcome::valueOf),
            linkedPracticeCommandId = o.optString("linkedPractice").takeIf { it.isNotEmpty() },
            createdAtWall = o.getLong("createdAtWall"),
            updatedAtWall = o.getLong("updatedAtWall"),
        )
        UUID.fromString(session.id)
        require(session.ownerId == ownerId)
        require(session.goal.title.isNotBlank() && session.goal.title.length <= 200)
        require(session.plannedFocusMs in FocusDefaults.durationOptions)
        require(session.plannedBreakMs in 0L..(30L * 60_000L))
        require(session.accumulatedFocusMs >= 0 && session.accumulatedBreakMs >= 0)
        return session
    }

    private fun encodeGoal(g: FocusSessionGoal) = JSONObject()
        .put("title", g.title).put("type", g.type.name)
        .put("lessonId", g.lessonId.orEmpty()).put("unitTitle", g.unitTitle.orEmpty())
        .put("bookTitle", g.bookTitle.orEmpty()).put("approvedPractice", g.approvedPractice)

    private fun encode(s: FocusSession) = JSONObject()
        .put("id", s.id).put("owner", s.ownerId).put("goal", encodeGoal(s.goal))
        .put("plannedFocusMs", s.plannedFocusMs).put("plannedBreakMs", s.plannedBreakMs)
        .put("status", s.status.name).put("phase", s.phase.name)
        .put("accumulatedFocusMs", s.accumulatedFocusMs).put("accumulatedBreakMs", s.accumulatedBreakMs)
        .put("timerCompletedNaturally", s.timerCompletedNaturally)
        .put("breakTimerCompleted", s.breakTimerCompleted)
        .put("outcome", s.outcome?.name.orEmpty())
        .put("linkedPractice", s.linkedPracticeCommandId.orEmpty())
        .put("createdAtWall", s.createdAtWall).put("updatedAtWall", s.updatedAtWall)
        .apply {
            s.startedAtWall?.let { put("startedAtWall", it) }
            s.lastResumedWall?.let { put("lastResumedWall", it) }
            s.lastPausedWall?.let { put("lastPausedWall", it) }
            s.finishedAtWall?.let { put("finishedAtWall", it) }
            s.segmentElapsedStart?.let { put("segmentElapsedStart", it) }
            s.lastElapsedRealtime?.let { put("lastElapsedRealtime", it) }
        }

    private fun persist(scope: StudentScope, store: FocusStore): FocusWrite {
        if (!accepts(scope)) return FocusWrite.OWNER_CHANGED
        val o = JSONObject().put("version", 1).put("owner", scope.ownerId)
            .put("active", store.active?.let(::encode) ?: JSONObject.NULL)
            .put("history", JSONArray().apply { store.history.forEach { put(encode(it)) } })
        val committed = session.commit(scope) { preferences(key(scope)).edit().putString("document", o.toString()) }
            ?: return FocusWrite.OWNER_CHANGED
        if (!committed) poisoned += key(scope)
        changed.value++
        return when {
            !committed -> FocusWrite.STORAGE_ERROR
            !accepts(scope) -> FocusWrite.OWNER_CHANGED
            else -> FocusWrite.SAVED
        }
    }

    private fun mutate(scope: StudentScope, transform: (FocusStore) -> FocusStore?): FocusWrite {
        if (!accepts(scope)) return FocusWrite.OWNER_CHANGED
        val old = try { loadReconciled(scope) } catch (_: Exception) { return FocusWrite.STORAGE_ERROR }
        return try {
            val next = transform(old) ?: return FocusWrite.INVALID
            if (!accepts(scope)) return FocusWrite.OWNER_CHANGED
            if (old == next) FocusWrite.ALREADY_SAVED else persist(scope, next)
        } catch (_: IllegalArgumentException) {
            FocusWrite.INVALID
        } catch (_: Exception) {
            FocusWrite.STORAGE_ERROR
        }
    }

    @Synchronized fun prepare(
        scope: StudentScope,
        goal: FocusSessionGoal,
        plannedFocusMs: Long,
        plannedBreakMs: Long = FocusDefaults.BREAK_MS,
        id: String = UUID.randomUUID().toString(),
    ): FocusWrite {
        if (plannedFocusMs !in FocusDefaults.durationOptions) return FocusWrite.INVALID
        if (goal.title.isBlank() || goal.title.length > 200) return FocusWrite.INVALID
        if (goal.lessonId != null && SourceCurricula.forStage(scope.stage).research(goal.lessonId) == null) {
            return FocusWrite.INVALID
        }
        return mutate(scope) { store ->
            if (store.active != null && store.active.status in setOf(
                    FocusSessionStatus.RUNNING, FocusSessionStatus.PAUSED
                )) return@mutate null // competing active session
            val now = clock.wallNow()
            FocusStore(
                active = FocusSession(
                    id = id,
                    ownerId = scope.ownerId,
                    goal = goal,
                    plannedFocusMs = plannedFocusMs,
                    plannedBreakMs = plannedBreakMs.coerceIn(0L, 30L * 60_000L),
                    status = FocusSessionStatus.READY,
                    createdAtWall = now,
                    updatedAtWall = now,
                    lastElapsedRealtime = clock.elapsedRealtime(),
                ),
                history = store.history,
            )
        }
    }

    @Synchronized fun start(scope: StudentScope, sessionId: String): FocusWrite = mutate(scope) { store ->
        val active = store.active ?: return@mutate null
        if (active.id != sessionId) return@mutate null
        if (active.status !in setOf(FocusSessionStatus.READY, FocusSessionStatus.PAUSED)) return@mutate null
        val nowWall = clock.wallNow()
        val nowElapsed = clock.elapsedRealtime()
        FocusStore(
            active = active.copy(
                status = FocusSessionStatus.RUNNING,
                startedAtWall = active.startedAtWall ?: nowWall,
                lastResumedWall = nowWall,
                lastPausedWall = null,
                segmentElapsedStart = nowElapsed,
                lastElapsedRealtime = nowElapsed,
                updatedAtWall = nowWall,
            ),
            history = store.history,
        )
    }

    @Synchronized fun pause(scope: StudentScope, sessionId: String): FocusWrite = mutate(scope) { store ->
        val active = store.active ?: return@mutate null
        if (active.id != sessionId || active.status != FocusSessionStatus.RUNNING) return@mutate null
        FocusStore(FocusSessionEngine.foldRunningSegment(active, clock, FocusSessionStatus.PAUSED), store.history)
    }

    @Synchronized fun resume(scope: StudentScope, sessionId: String): FocusWrite = start(scope, sessionId)

    @Synchronized fun markTimerNatural(scope: StudentScope, sessionId: String): FocusWrite = mutate(scope) { store ->
        val active = store.active ?: return@mutate null
        if (active.id != sessionId) return@mutate null
        val folded = FocusSessionEngine.foldRunningSegment(active, clock, FocusSessionStatus.PAUSED)
        FocusStore(
            folded.copy(
                timerCompletedNaturally = folded.phase == FocusSessionPhase.FOCUS || folded.timerCompletedNaturally,
                breakTimerCompleted = folded.phase == FocusSessionPhase.BREAK || folded.breakTimerCompleted,
            ),
            store.history,
        )
    }

    @Synchronized fun beginBreak(scope: StudentScope, sessionId: String): FocusWrite = mutate(scope) { store ->
        val active = store.active ?: return@mutate null
        if (active.id != sessionId) return@mutate null
        if (active.phase != FocusSessionPhase.FOCUS) return@mutate null
        if (active.plannedBreakMs <= 0L) return@mutate null
        val folded = FocusSessionEngine.foldRunningSegment(active, clock, FocusSessionStatus.PAUSED)
        val nowWall = clock.wallNow()
        val nowElapsed = clock.elapsedRealtime()
        FocusStore(
            folded.copy(
                phase = FocusSessionPhase.BREAK,
                status = FocusSessionStatus.RUNNING,
                accumulatedBreakMs = 0L,
                breakTimerCompleted = false,
                segmentElapsedStart = nowElapsed,
                lastResumedWall = nowWall,
                lastPausedWall = null,
                lastElapsedRealtime = nowElapsed,
                updatedAtWall = nowWall,
            ),
            store.history,
        )
    }

    @Synchronized fun finish(
        scope: StudentScope,
        sessionId: String,
        cancel: Boolean = false,
    ): FocusWrite = mutate(scope) { store ->
        val active = store.active
        if (active == null) {
            // Idempotent replay after a successful finish already moved the session into history.
            return@mutate if (store.history.any {
                    it.id == sessionId && it.status in setOf(
                        FocusSessionStatus.FINISHED, FocusSessionStatus.CANCELLED
                    )
                }) store else null
        }
        if (active.id != sessionId) return@mutate null
        val folded = FocusSessionEngine.foldRunningSegment(
            active, clock,
            if (cancel) FocusSessionStatus.CANCELLED else FocusSessionStatus.FINISHED,
        )
        val done = folded.copy(
            status = if (cancel) FocusSessionStatus.CANCELLED else FocusSessionStatus.FINISHED,
            finishedAtWall = clock.wallNow(),
            segmentElapsedStart = null,
            lastResumedWall = null,
            updatedAtWall = clock.wallNow(),
            lastElapsedRealtime = clock.elapsedRealtime(),
        )
        val history = (store.history.filterNot { it.id == done.id } + done).takeLast(100)
        FocusStore(active = null, history = history)
    }

    @Synchronized fun recordOutcome(
        scope: StudentScope,
        sessionId: String,
        outcome: FocusOutcome,
        linkedPracticeCommandId: String? = null,
    ): FocusWrite = mutate(scope) { store ->
        val index = store.history.indexOfFirst { it.id == sessionId }
        if (index < 0) return@mutate null
        val existing = store.history[index]
        if (existing.outcome != null) {
            // Prevent duplicate outcome saves; allow identical replay.
            return@mutate if (existing.outcome == outcome &&
                existing.linkedPracticeCommandId == linkedPracticeCommandId
            ) store else null
        }
        val updated = existing.copy(
            outcome = outcome,
            linkedPracticeCommandId = linkedPracticeCommandId,
            updatedAtWall = clock.wallNow(),
        )
        FocusStore(store.active, store.history.toMutableList().also { it[index] = updated })
    }

    @Synchronized fun clearReady(scope: StudentScope, sessionId: String): FocusWrite = mutate(scope) { store ->
        val active = store.active ?: return@mutate store
        if (active.id != sessionId || active.status != FocusSessionStatus.READY) return@mutate null
        FocusStore(null, store.history)
    }

    fun summaryMinutes(store: FocusStore): Pair<Int, Int> {
        val historyFocus = store.history
            .filter { it.status == FocusSessionStatus.FINISHED }
            .sumOf { it.accumulatedFocusMs }
        val activeFocus = store.active?.accumulatedFocusMs ?: 0L
        val tasks = store.history.count {
            it.outcome == FocusOutcome.COMPLETED || it.outcome == FocusOutcome.PARTIAL
        }
        return ((historyFocus + activeFocus) / 60_000L).toInt() to tasks
    }
}
