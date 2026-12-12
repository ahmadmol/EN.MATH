package com.ahmadmol.enmath.core.data

import com.ahmadmol.enmath.core.model.StudyStage

/**
 * Profile operations of the legacy local store (E02, S00 BACKLOG B-13). The entry screens call these through
 * [com.ahmadmol.enmath.core.di.AppGraph.profiles] instead of the concrete [LocalDemoRepository], which is now
 * private to the graph. Replaced by `ProfileRepository` (Room) when the entry screens move (I01).
 */
interface LocalProfiles {
    fun createLocalProfile(name: String, stage: StudyStage, guest: Boolean): LocalLearner

    fun selectLocalProfile(id: String)

    fun importConfirmedLegacy(source: String, stage: StudyStage, name: String): LocalLearner

    fun acknowledgeGuestNotice(stage: StudyStage)

    /** Removes a deleted profile from the legacy registry. Only the two-step deletion in :core:data calls it. */
    fun forgetLocalProfile(id: String)
}
