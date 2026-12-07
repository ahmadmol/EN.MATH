package com.ahmadmol.enmath.core.data

import com.ahmadmol.enmath.core.model.AccountType
import com.ahmadmol.enmath.core.model.StudyStage

/** Availability for student activities. The source catalog remains browsable in every build. */
object StudentContentManifest {
    val publishedReferences: Set<ContentRef> = emptySet()
    private val grade9Previews by lazy { setOf(Grade9NatureLesson.ref, Grade9Pilot.ref) }

    /** Unit verification runs this against the manifest in each build variant. */
    fun validateCatalog(references: Set<ContentRef> = publishedReferences) {
        require(references.map { it.stage to it.lessonId }.distinct().size == references.size)
        require(references.all { reference ->
            SourceCurricula.forStage(reference.stage).research(reference.lessonId)?.ref == reference
        }) { "Published content does not match its catalog reference" }
    }

    fun allowsInternal(state: LearningState, stage: StudyStage): Boolean {
        val user = state.user ?: return false
        val activeStage = user.studyStage ?: StudyStage.BAC.takeIf { user.localId == null }
        val validLocalScope = user.localId == null || StudentCatalog.scope(state) != null
        return state.internalContentEnabled && state.catalogAvailable && state.storageIssue == null && validLocalScope &&
            user.type != AccountType.Teacher && activeStage == stage
    }

    fun allowsGrade9Activity(state: LearningState, id: String): Boolean {
        val reference = SourceCurricula.forStage(StudyStage.G9).research(id)?.ref ?: return false
        if (!StudentCatalog.acceptsReference(state, reference)) return false
        return reference in publishedReferences ||
            (allowsInternal(state, StudyStage.G9) && reference in grade9Previews)
    }
}
