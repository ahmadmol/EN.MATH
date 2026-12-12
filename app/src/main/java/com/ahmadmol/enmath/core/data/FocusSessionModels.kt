package com.ahmadmol.enmath.core.data

/**
 * Focus Session (جلسة إنجاز) — local study timer.
 *
 * Hard rules:
 * - Focus minutes never grant gems, streaks, mastery, path contracts, or practice results.
 * - Student self-report ("أنجزت هدفي") is acknowledgement only, not mastery proof.
 * - Time measurement uses a monotonic elapsed source; wall clock alone is never trusted as focus.
 *
 * Restore policy (documented + unit-tested):
 * - RUNNING segments accumulate from [FocusClock.elapsedRealtime] deltas, capped per segment.
 * - On restore, if elapsed realtime went backwards (reboot) or wall/elapsed skew exceeds
 *   [FocusTimePolicy.MAX_SKEW_MS], the session becomes PAUSED with no unverified credit.
 * - Wall-clock jumps alone never invent focus minutes.
 */
enum class FocusSessionStatus { READY, RUNNING, PAUSED, FINISHED, CANCELLED }

enum class FocusSessionPhase { FOCUS, BREAK }

enum class FocusGoalType { CURRICULUM, PERSONAL }

/** Student self-report only — never treated as lesson mastery or reward evidence. */
enum class FocusOutcome { COMPLETED, PARTIAL, NEED_MORE }

data class FocusSessionGoal(
    val title: String,
    val type: FocusGoalType,
    val lessonId: String? = null,
    val unitTitle: String? = null,
    val bookTitle: String? = null,
    /** True only when the goal points at an app-approved practice lesson (e.g. Grade9Pilot). */
    val approvedPractice: Boolean = false,
)

data class FocusSession(
    val id: String,
    val ownerId: String,
    val goal: FocusSessionGoal,
    val plannedFocusMs: Long,
    val plannedBreakMs: Long = FocusDefaults.BREAK_MS,
    val status: FocusSessionStatus = FocusSessionStatus.READY,
    val phase: FocusSessionPhase = FocusSessionPhase.FOCUS,
    val accumulatedFocusMs: Long = 0L,
    val accumulatedBreakMs: Long = 0L,
    val startedAtWall: Long? = null,
    val lastResumedWall: Long? = null,
    val lastPausedWall: Long? = null,
    val finishedAtWall: Long? = null,
    /** Monotonic anchor when the current RUNNING segment began. */
    val segmentElapsedStart: Long? = null,
    /** Last known elapsedRealtime while this document was written (reboot detection). */
    val lastElapsedRealtime: Long? = null,
    val timerCompletedNaturally: Boolean = false,
    val breakTimerCompleted: Boolean = false,
    val outcome: FocusOutcome? = null,
    val linkedPracticeCommandId: String? = null,
    val createdAtWall: Long,
    val updatedAtWall: Long,
) {
    val active get() = status == FocusSessionStatus.RUNNING || status == FocusSessionStatus.PAUSED ||
        (status == FocusSessionStatus.READY && startedAtWall != null)
}

data class FocusStore(
    val active: FocusSession? = null,
    val history: List<FocusSession> = emptyList(),
)

sealed interface FocusRead {
    data class Ready(val store: FocusStore) : FocusRead
    data object OwnerChanged : FocusRead
    data object StorageError : FocusRead
}

enum class FocusWrite {
    SAVED, ALREADY_SAVED, OWNER_CHANGED, CONFLICT, INVALID, STORAGE_ERROR
}

object FocusDefaults {
    const val FOCUS_15_MS = 15L * 60_000L
    const val FOCUS_25_MS = 25L * 60_000L
    const val FOCUS_45_MS = 45L * 60_000L
    const val BREAK_MS = 5L * 60_000L
    val durationOptions = listOf(FOCUS_15_MS, FOCUS_25_MS, FOCUS_45_MS)
}

object FocusTimePolicy {
    /** Wall vs elapsed skew beyond this forces a safe pause with no extra credit. */
    const val MAX_SKEW_MS = 120_000L
    /** Single RUNNING segment may not credit more than planned phase length + 1s grace. */
    const val SEGMENT_GRACE_MS = 1_000L
}

/** Injectable clocks so unit tests can simulate pause, reboot, and wall skew. */
interface FocusClock {
    fun wallNow(): Long
    fun elapsedRealtime(): Long
}

object SystemFocusClock : FocusClock {
    override fun wallNow() = System.currentTimeMillis()
    override fun elapsedRealtime() = android.os.SystemClock.elapsedRealtime()
}

/**
 * Pure timing helpers — no SharedPreferences / Compose. Prefer these in tests.
 *
 * Constraint note for companions: focus UI uses existing pose artwork + short Compose motion
 * (welcome / idle breathing / encourage / celebrate). No separate focus-only pose assets ship yet.
 */
object FocusSessionEngine {
    fun remainingMs(session: FocusSession, clock: FocusClock = SystemFocusClock): Long {
        val planned = if (session.phase == FocusSessionPhase.FOCUS) session.plannedFocusMs else session.plannedBreakMs
        val spent = currentAccumulated(session, clock)
        return (planned - spent).coerceAtLeast(0L)
    }

    fun progress(session: FocusSession, clock: FocusClock = SystemFocusClock): Float {
        val planned = if (session.phase == FocusSessionPhase.FOCUS) session.plannedFocusMs else session.plannedBreakMs
        if (planned <= 0L) return 0f
        return (currentAccumulated(session, clock).toFloat() / planned.toFloat()).coerceIn(0f, 1f)
    }

    fun currentAccumulated(session: FocusSession, clock: FocusClock = SystemFocusClock): Long {
        val base = if (session.phase == FocusSessionPhase.FOCUS) session.accumulatedFocusMs else session.accumulatedBreakMs
        if (session.status != FocusSessionStatus.RUNNING) return base
        val start = session.segmentElapsedStart ?: return base
        val delta = (clock.elapsedRealtime() - start).coerceAtLeast(0L)
        val planned = if (session.phase == FocusSessionPhase.FOCUS) session.plannedFocusMs else session.plannedBreakMs
        val cap = planned + FocusTimePolicy.SEGMENT_GRACE_MS
        return (base + delta.coerceAtMost(cap - base)).coerceAtMost(cap)
    }

    fun foldRunningSegment(session: FocusSession, clock: FocusClock, toStatus: FocusSessionStatus): FocusSession {
        if (session.status != FocusSessionStatus.RUNNING) {
            return session.copy(status = toStatus, updatedAtWall = clock.wallNow(),
                lastElapsedRealtime = clock.elapsedRealtime())
        }
        val spent = currentAccumulated(session, clock)
        val planned = if (session.phase == FocusSessionPhase.FOCUS) session.plannedFocusMs else session.plannedBreakMs
        val natural = spent >= planned
        return if (session.phase == FocusSessionPhase.FOCUS) {
            session.copy(
                status = toStatus,
                accumulatedFocusMs = spent,
                segmentElapsedStart = null,
                lastPausedWall = if (toStatus == FocusSessionStatus.PAUSED) clock.wallNow() else session.lastPausedWall,
                lastResumedWall = null,
                lastElapsedRealtime = clock.elapsedRealtime(),
                timerCompletedNaturally = session.timerCompletedNaturally || natural,
                updatedAtWall = clock.wallNow(),
            )
        } else {
            session.copy(
                status = toStatus,
                accumulatedBreakMs = spent,
                segmentElapsedStart = null,
                lastPausedWall = if (toStatus == FocusSessionStatus.PAUSED) clock.wallNow() else session.lastPausedWall,
                lastResumedWall = null,
                lastElapsedRealtime = clock.elapsedRealtime(),
                breakTimerCompleted = session.breakTimerCompleted || natural,
                updatedAtWall = clock.wallNow(),
            )
        }
    }

    /**
     * Reconcile a persisted RUNNING session after process death / reboot / clock change.
     * Never invents focus time when elapsed and wall disagree beyond [FocusTimePolicy.MAX_SKEW_MS].
     */
    fun restore(session: FocusSession, clock: FocusClock): FocusSession {
        if (session.status != FocusSessionStatus.RUNNING) {
            return session.copy(lastElapsedRealtime = clock.elapsedRealtime(), updatedAtWall = clock.wallNow())
        }
        val lastElapsed = session.lastElapsedRealtime
        val segmentStart = session.segmentElapsedStart
        val resumedWall = session.lastResumedWall
        val nowElapsed = clock.elapsedRealtime()
        val nowWall = clock.wallNow()
        if (lastElapsed == null || segmentStart == null || resumedWall == null) {
            return foldRunningSegment(session.copy(status = FocusSessionStatus.RUNNING), clock, FocusSessionStatus.PAUSED)
        }
        // Reboot or elapsed clock reset — discard unverified segment.
        if (nowElapsed < lastElapsed || nowElapsed < segmentStart) {
            return session.copy(
                status = FocusSessionStatus.PAUSED,
                segmentElapsedStart = null,
                lastResumedWall = null,
                lastPausedWall = nowWall,
                lastElapsedRealtime = nowElapsed,
                updatedAtWall = nowWall,
            )
        }
        val elapsedDelta = nowElapsed - segmentStart
        val wallDelta = nowWall - resumedWall
        if (wallDelta < 0L || kotlin.math.abs(wallDelta - elapsedDelta) > FocusTimePolicy.MAX_SKEW_MS) {
            return session.copy(
                status = FocusSessionStatus.PAUSED,
                segmentElapsedStart = null,
                lastResumedWall = null,
                lastPausedWall = nowWall,
                lastElapsedRealtime = nowElapsed,
                updatedAtWall = nowWall,
            )
        }
        // Trusted: fold elapsed delta into accumulation, stay RUNNING with a fresh segment anchor.
        val planned = if (session.phase == FocusSessionPhase.FOCUS) session.plannedFocusMs else session.plannedBreakMs
        val credit = elapsedDelta.coerceAtMost(planned + FocusTimePolicy.SEGMENT_GRACE_MS -
            if (session.phase == FocusSessionPhase.FOCUS) session.accumulatedFocusMs else session.accumulatedBreakMs)
            .coerceAtLeast(0L)
        val natural = (if (session.phase == FocusSessionPhase.FOCUS)
            session.accumulatedFocusMs + credit else session.accumulatedBreakMs + credit) >= planned
        val next = if (session.phase == FocusSessionPhase.FOCUS) {
            session.copy(
                accumulatedFocusMs = session.accumulatedFocusMs + credit,
                timerCompletedNaturally = session.timerCompletedNaturally || natural,
            )
        } else {
            session.copy(
                accumulatedBreakMs = session.accumulatedBreakMs + credit,
                breakTimerCompleted = session.breakTimerCompleted || natural,
            )
        }
        return if (natural) {
            next.copy(
                status = FocusSessionStatus.PAUSED,
                segmentElapsedStart = null,
                lastResumedWall = null,
                lastPausedWall = nowWall,
                lastElapsedRealtime = nowElapsed,
                updatedAtWall = nowWall,
            )
        } else {
            next.copy(
                segmentElapsedStart = nowElapsed,
                lastResumedWall = nowWall,
                lastElapsedRealtime = nowElapsed,
                updatedAtWall = nowWall,
            )
        }
    }

    fun defaultGoal(stage: com.ahmadmol.enmath.core.model.StudyStage?): FocusSessionGoal {
        if (stage == com.ahmadmol.enmath.core.model.StudyStage.G9) {
            val catalog = SourceCurricula.forStage(com.ahmadmol.enmath.core.model.StudyStage.G9)
            val research = catalog.research(Grade9Pilot.lessonId)
            val unit = research?.let { catalog.unit(it.unitId) }
            val book = unit?.let { u -> catalog.books.find { b -> b.units.any { it.id == u.id } } }
            return FocusSessionGoal(
                title = "مراجعة الكسور المختزلة",
                type = FocusGoalType.CURRICULUM,
                lessonId = Grade9Pilot.lessonId,
                unitTitle = unit?.title,
                bookTitle = book?.title,
                approvedPractice = true,
            )
        }
        return FocusSessionGoal(title = "مراجعة درس اليوم", type = FocusGoalType.PERSONAL)
    }

    fun goalFromLesson(stage: com.ahmadmol.enmath.core.model.StudyStage, lessonId: String): FocusSessionGoal? {
        val catalog = SourceCurricula.forStage(stage)
        val research = catalog.research(lessonId) ?: return null
        val unit = catalog.unit(research.unitId)
        val book = unit?.let { u -> catalog.books.find { b -> b.units.any { it.id == u.id } } }
        val approved = stage == com.ahmadmol.enmath.core.model.StudyStage.G9 && lessonId == Grade9Pilot.lessonId
        return FocusSessionGoal(
            title = if (approved) "مراجعة الكسور المختزلة" else research.title,
            type = FocusGoalType.CURRICULUM,
            lessonId = lessonId,
            unitTitle = unit?.title,
            bookTitle = book?.title,
            approvedPractice = approved,
        )
    }
}
