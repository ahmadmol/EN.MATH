package com.ahmadmol.enmath.core.model.store

import com.ahmadmol.enmath.core.model.StudyStage
import java.util.UUID

/** Stable learner identifier (UUID). Never derived from a name or e-mail (ARCHITECTURE_PLAN section 10). */
@JvmInline
value class ProfileId(val value: String) {
    init {
        require(UUID.fromString(value).toString() == value.lowercase()) { "ProfileId must be a UUID" }
    }

    override fun toString(): String = value

    companion object {
        fun random(): ProfileId = ProfileId(UUID.randomUUID().toString())
    }
}

/**
 * The single identity model (E02 step 6, AC-E02-04). A guest is a profile with [isGuest]; there is at most
 * one guest per stage. [stage] never changes after creation. [legacySource] names the pre-W1 storage file a
 * profile was imported from, if any; [legacyWalletKey] keeps that account's existing gems owner key.
 */
data class Profile(
    val id: ProfileId,
    val stage: StudyStage,
    val displayName: String,
    val companionId: String?,
    val isGuest: Boolean,
    val createdAt: Long,
    val epoch: Long,
    val legacySource: String? = null,
    val legacyWalletKey: String? = null
) {
    /** Owner key of this profile's gems account in the existing SQLite ledger (unchanged by E02). */
    val gemsOwner: String? get() = if (isGuest) null else legacyWalletKey ?: id.value
}

/**
 * Student scope (ARCHITECTURE_PLAN section 3.2). Every repository call takes one. [epoch] is persisted and
 * increases on every profile switch or sign-out, so a write that was started for a previous activation is
 * rejected even after process death (replaces `generation = System.nanoTime()`, defect A9).
 */
data class ProfileScope(val profileId: ProfileId, val stage: StudyStage, val epoch: Long)

/** A write carried a scope that is no longer the active one; nothing was written. */
class StaleScopeException(scope: ProfileScope) : IllegalStateException("Stale profile scope: $scope")

/** Stored data was written by a newer app version. It can be read and exported but not changed. */
class NewerDataReadOnlyException(what: String, found: Int, supported: Int) :
    IllegalStateException("$what has version $found; this app reads up to $supported. Opened read-only.")
