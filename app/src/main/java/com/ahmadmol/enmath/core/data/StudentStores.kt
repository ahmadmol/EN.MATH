package com.ahmadmol.enmath.core.data

/**
 * Typed access to the per-student local stores (E01, AC-E01-03).
 *
 * Temporary adapter interface over [LocalDemoRepository] (strangler, AD-10): navigation and screens
 * depend on this instead of casting `LearningRepository as? LocalDemoRepository`. When the stores
 * move to :core:data (E02) each property becomes its own interface (PlannerStore, FocusStore, …).
 */
interface StudentStores {
    val planner: PlannerRepository
    val sourceWorkspace: SourceWorkspaceRepository
    val grade9Study: Grade9StudyRepository
    val naturePractice: NaturePracticeRepository
    val focusSessions: FocusSessionRepository
    val studentExperience: ModernStudentRepository
}
