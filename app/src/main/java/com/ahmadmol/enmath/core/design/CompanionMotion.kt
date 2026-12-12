package com.ahmadmol.enmath.core.design

/**
 * Process-local companion motion gates. Does not touch student documents.
 * Welcome plays once per owner while the process lives; celebration plays only
 * when practice finish marks a pending attempt id.
 */
object CompanionSessionMotion {
    private val welcomedOwners = mutableSetOf<String>()
    @Volatile private var pendingCelebrationId: String? = null

    fun consumeWelcome(ownerId: String?): Boolean {
        if (ownerId.isNullOrBlank()) return false
        return synchronized(welcomedOwners) { welcomedOwners.add(ownerId) }
    }

    fun markCelebration(attemptId: String) {
        if (attemptId.isNotBlank()) pendingCelebrationId = attemptId
    }

    fun takeCelebration(attemptId: String): Boolean {
        if (attemptId.isBlank()) return false
        if (pendingCelebrationId != attemptId) return false
        pendingCelebrationId = null
        return true
    }
}
