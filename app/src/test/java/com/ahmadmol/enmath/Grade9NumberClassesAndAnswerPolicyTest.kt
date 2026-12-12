package com.ahmadmol.enmath

import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.model.ContentStatus
import com.ahmadmol.enmath.core.model.ReviewStatus
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.features.student.algebraChoiceAccepted
import com.ahmadmol.enmath.features.student.defaultAlgebraRaceStages
import com.ahmadmol.enmath.features.student.defaultFractionShipBridges
import com.ahmadmol.enmath.features.student.fractionShipOptionAccepted
import com.ahmadmol.enmath.features.student.g9SavedFractionAttemptId
import com.ahmadmol.enmath.features.student.isEquivalentReducedFraction
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Grade9NumberClassesAndAnswerPolicyTest {
    @Test fun numberClassesDistinguishIntegerRationalIrrationalZeroAndNegatives() {
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("7"))
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("−2"))
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("-2"))
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("0"))
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("-0"))
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("√4"))
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("4/-2"))
        assertEquals(G9NumberKind.RATIONAL, G9AnswerPolicy.classify("0.2"))
        assertEquals(G9NumberKind.RATIONAL, G9AnswerPolicy.classify("0.20"))
        assertEquals(G9NumberKind.RATIONAL, G9AnswerPolicy.classify("2/4"))
        assertEquals(G9NumberKind.RATIONAL, G9AnswerPolicy.classify("1/2"))
        assertEquals(G9NumberKind.IRRATIONAL, G9AnswerPolicy.classify("√3"))
        assertEquals(G9NumberKind.IRRATIONAL, G9AnswerPolicy.classify("π"))
        assertNull(G9AnswerPolicy.classify("abc"))
    }

    @Test fun equivalenceAcceptsAlternateFractionWhileSimplificationRequiresLowestTerms() {
        assertTrue(G9AnswerPolicy.equivalentFractions("1/2", "2/4"))
        assertTrue(G9AnswerPolicy.equivalentFractions("١/٢", "2⁄4"))
        assertFalse(G9AnswerPolicy.equivalentFractions("1/2", "2/3"))
        assertFalse(G9AnswerPolicy.isReducedFraction("2/4"))
        assertTrue(G9AnswerPolicy.isReducedFraction("1/2"))
        assertFalse(G9AnswerPolicy.simplifiesTo("2/4", 1, 2))
        assertTrue(G9AnswerPolicy.simplifiesTo("1/2", 1, 2))
        assertTrue(G9AnswerPolicy.simplifiesTo("١/٢", 2, 4))
        assertFalse(isEquivalentReducedFraction("2 / 4", 2, 4))
        assertTrue(isEquivalentReducedFraction("1 / 2", 2, 4))

        val equivalent = draft("اكتب كسرًا مكافئًا لـ 1/2", "1/2")
        assertEquals(DraftGrade.CORRECT, OriginalDraftGrader.grade(equivalent, "2/4"))
        assertEquals(DraftGrade.CORRECT, OriginalDraftGrader.grade(equivalent, "1/2"))
        val reduced = draft("اختزل 2/4", "1/2")
        assertEquals(DraftGrade.CORRECT, OriginalDraftGrader.grade(reduced, "1/2"))
        assertEquals(DraftGrade.INCORRECT, OriginalDraftGrader.grade(reduced, "2/4"))
        assertEquals(DraftGrade.INCORRECT, OriginalDraftGrader.grade(reduced, "0.5"))
    }

    @Test fun wrongFractionExposesCorrectionAndASavedAttemptDoesNotMintGemsOrDuplicates() {
        val question = Grade9Pilot.questions.first()
        assertFalse(Grade9Pilot.correct(question, "2/4"))
        assertTrue(question.hint.ar.isNotBlank())
        assertTrue(question.correction.ar.isNotBlank())
        val fixture = Fixture()
        val before = fixture.repo.state.value
        val answers = Grade9Pilot.questions.associate { it.id to it.answer }.toMutableMap()
        answers[question.id] = "2/4"
        val draft = G9PracticeDraft(
            "player-attempt",
            answers,
            Grade9Pilot.questions.map { it.id }.toSet(),
            index = Grade9Pilot.questions.lastIndex,
            started = 1_000,
            sequence = 1
        )
        val first = fixture.study.finish(fixture.scope, draft, 12, 5_000)
        assertEquals(draft.id, g9SavedFractionAttemptId(first, draft.id))
        val saved = fixture.data().attempts.single()
        assertTrue(saved.record.correct < saved.record.total)
        assertEquals(PlanWrite.ALREADY_SAVED, fixture.study.finish(fixture.scope, draft, 12, 5_000))
        assertEquals(1, fixture.data().attempts.size)
        assertEquals(draft.id, g9SavedFractionAttemptId(PlanWrite.ALREADY_SAVED, draft.id))
        assertNull(g9SavedFractionAttemptId(PlanWrite.INVALID, "g9-attempt-1"))
        assertNull(g9SavedFractionAttemptId(PlanWrite.STORAGE_ERROR, draft.id))
        assertTrue(fixture.repo.state.value.product.pendingGemEvents.isEmpty())
        assertTrue(fixture.repo.state.value.completed.isEmpty())
        assertEquals(before.user, fixture.repo.state.value.user)
    }

    @Test fun prototypeGamesAdvanceOnlyOnTheMathematicalAnswer() {
        assertFalse(G9AnswerPolicy.prototypeRoundMayAdvance(false))
        assertTrue(G9AnswerPolicy.prototypeRoundMayAdvance(true))
        defaultAlgebraRaceStages.forEach { stage ->
            val accepted = stage.options.filter { algebraChoiceAccepted(stage, it) }
            assertEquals(stage.equation, listOf(stage.options[stage.correctIndex]), accepted)
        }
        assertFalse(algebraChoiceAccepted(defaultAlgebraRaceStages[2], "x = 4"))
        assertTrue(algebraChoiceAccepted(defaultAlgebraRaceStages[2], "x = 14"))
        defaultFractionShipBridges.forEach { bridge ->
            assertTrue(fractionShipOptionAccepted(bridge, bridge.options[bridge.correctIndex]))
            bridge.options.filterIndexed { index, _ -> index != bridge.correctIndex }.forEach { option ->
                assertFalse(bridge.sourceFraction, fractionShipOptionAccepted(bridge, option))
            }
        }
        assertFalse(fractionShipOptionAccepted(defaultFractionShipBridges[1], "4 / 6"))
    }

    @Test fun approvalMatrixAndRuntimeCatalogDoNotPublishUnreviewedStations() {
        listOf("../CONTENT_APPROVAL_MATRIX.csv", "../docs/G9_FINAL_MASTER_EXECUTION/CONTENT_APPROVAL_MATRIX.csv").forEach { path ->
            val rows = File(path).readLines().filter { it.isNotBlank() }
            assertEquals("station_id,subject,unit_order,unit_id,unit_title,lesson_order,lesson_title,source_edition,pdf_pages,activity_type,review_status,math_reviewer,rights_status,release_ready", rows.first())
            val body = rows.drop(1)
            assertEquals(32, body.size)
            body.forEach { line ->
                val columns = line.split(",")
                assertEquals(line, 14, columns.size)
                assertNotEquals(columns[0], "APPROVED", columns[10])
                assertNotEquals(columns[0], "true", columns[13])
            }
            assertEquals("PENDING_REVIEW", body.first { it.startsWith("G9-ALG-U01-L01,") }.split(",")[10])
            assertEquals("PENDING_REVIEW", body.first { it.startsWith("G9-ALG-U01-L03,") }.split(",")[10])
        }
        assertEquals(32, G9SourceCatalog.indexedLessons.size)
        assertEquals(0, G9SourceCatalog.readyLessonCount)
        listOf("G9-ALG-U01-L01", "G9-ALG-U01-L03").forEach { id ->
            assertEquals(ContentStatus.INDEX_ONLY, G9SourceCatalog.lesson(id)!!.status)
        }
        G9SourceCatalog.draftReviews.filter { it.ref.lessonId == "G9-ALG-U01-L01" || it.ref.lessonId == "G9-ALG-U01-L03" }
            .forEach { review ->
                assertEquals(ReviewStatus.PENDING, review.mathReview)
                assertEquals(ReviewStatus.PENDING, review.rightsReview)
            }
    }

    @Test fun releaseSourceSetsDoNotPackageTheDraftQuestionBank() {
        assertTrue(File("src/qaContent/assets/content/g9_original_draft_v1.json").isFile)
        assertFalse(File("src/main/assets/content/g9_original_draft_v1.json").exists())
        assertFalse(File("src/release/assets/content/g9_original_draft_v1.json").exists())
        assertFalse(File("src/main/assets/content/g9/nature_numbers_pilot.json").exists())
        assertFalse(File("src/release/assets/content/g9/nature_numbers_pilot.json").exists())
        val publication = org.json.JSONObject(File("src/qaContent/assets/content/g9_original_draft_v1.json").readText())
            .getJSONObject("importProvenance").getString("publication")
        assertEquals("DEBUG_QA_ONLY", publication)
    }

    private fun draft(prompt: String, answer: String) = DraftExercise(
        "inspection", "source", "draft", "skill", 1, DraftInteraction.SHORT_INPUT, prompt, answer,
        emptyList(), null, "شرح", "تلميح", "normalize_numeric_or_teacher_review", 1,
        "draft_needs_teacher_review", "{}"
    )

    private class Fixture {
        val files = mutableMapOf<String, FixturePreferences>()
        fun preferences(name: String) = files.getOrPut(name) { FixturePreferences() }.prefs
        val repo = LocalDemoRepository(false, ::preferences)
        init { repo.createLocalProfile("نور", StudyStage.G9, false) }
        val scope get() = StudentCatalog.scope(repo.state.value)!!
        val study get() = repo.grade9Study
        fun data() = (study.read(scope) as G9StudyRead.Ready).data
    }
}
