package com.ahmadmol.enmath

import androidx.lifecycle.SavedStateHandle
import com.ahmadmol.enmath.core.data.*
import com.ahmadmol.enmath.core.model.*
import com.ahmadmol.enmath.features.practice.QuizViewModel
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class StationPracticeAndScoringTest {
    private val bank = OriginalDraftBank.parse(File("src/qaContent/assets/content/g9_original_draft_v1.json").readText())
    private fun student(stage: StudyStage, internal: Boolean) = LearningState(
        user = User("Fixture", "", AccountType.Student, UUID.randomUUID().toString(), stage),
        internalContentEnabled = internal, completed = emptySet(), product = ProductState())

    private fun g9Route(state: LearningState, lessonId: String): String? {
        val draft = if (StudentContentManifest.allowsInternal(state, StudyStage.G9)) bank.forLesson(lessonId).size else 0
        return g9StationRoute(lessonId, StudentContentManifest.allowsGrade9Activity(state, Grade9Pilot.lessonId),
            StudentContentManifest.allowsGrade9Activity(state, Grade9NatureLesson.LESSON_ID), draft)
    }

    @Test fun everyGrade9StationWithQuestionsIsPlayableInQaAndNoneInRelease() {
        val qa = student(StudyStage.G9, internal = true)
        val catalog = SourceCurricula.forStage(StudyStage.G9)
        val routes = catalog.researches.associate { it.id to g9Route(qa, it.id) }
        assertEquals(32, routes.size)
        assertTrue(routes.values.all { it != null })
        assertEquals("qa/practice/G9-ALG-U01-L02", routes["G9-ALG-U01-L02"])
        assertEquals("g9/player/${Grade9Pilot.lessonId}", routes[Grade9Pilot.lessonId])
        // A lesson without questions keeps "not available".
        assertNull(g9StationRoute("G9-ALG-U01-L02", true, true, OriginalDraftBank.parse(
            File("src/qaContent/assets/content/g9_original_draft_v1.json").readText()).forLesson("no-such-lesson").size))
        val release = student(StudyStage.G9, internal = false)
        assertTrue(catalog.researches.all { g9Route(release, it.id) == null })
    }

    @Test fun bacStationsOpenTheMatchingDemoPracticeOnlyInQa() {
        val qa = student(StudyStage.BAC, internal = true)
        val catalog = SourceCurricula.forStage(StudyStage.BAC)
        assertEquals("practice/limits-practice-set", BacDemoPractice.route(qa, "bac-1-u02"))
        assertEquals("practice/integrals-practice-set", BacDemoPractice.route(qa, "bac-1-u07"))
        assertNull(BacDemoPractice.route(qa, "bac-2-u04")) // complex numbers: no demo
        assertFalse(BacDemoPractice.topicByUnit.containsValue("matrices"))
        val playable = catalog.researches.count { BacDemoPractice.route(qa, it.unitId) != null }
        assertEquals(48, playable)
        assertTrue(BacDemoPractice.topicByUnit.keys.all { catalog.unit(it) != null })
        val release = student(StudyStage.BAC, internal = false)
        assertTrue(catalog.researches.all { BacDemoPractice.route(release, it.unitId) == null })
    }

    @Test fun scoreCountsTheFirstVerifiedAnswerAndRevealNeverCountsAsCorrect() {
        val questions = ProductSeed.sets.single { it.id == "limits-practice-set" }.questionIds.map { ProductSeed.question(it)!! }
        val (q1, q2) = questions.filter { it.kind == QuestionKind.Numeric }
        val vm = QuizViewModel(SavedStateHandle())
        vm.answer(q1.id, "999"); vm.check(q1)
        assertFalse(vm.correctFirstTime(q1))
        vm.retry(); vm.answer(q1.id, q1.answer); vm.check(q1)
        assertTrue(vm.correct(q1)) // retry still teaches
        assertFalse(vm.correctFirstTime(q1))
        vm.next()
        vm.answer(q2.id, q2.answer); vm.check(q2)
        assertTrue(vm.correctFirstTime(q2))
        vm.reveal(q2.id)
        assertFalse(vm.correctFirstTime(q2))
        val scored = vm.scoredAnswers(listOf(q1, q2))
        assertEquals("999", scored[q1.id])
        assertEquals(0, listOf(q1, q2).count { LearningRules.correct(it, scored[it.id].orEmpty()) })
        // Restored after process death, the first answers are still the scored ones.
        val handle = SavedStateHandle()
        val a = QuizViewModel(handle); a.answer(q1.id, q1.answer); a.check(q1)
        val restored = QuizViewModel(SavedStateHandle(handle.keys().associateWith { handle.get<Any?>(it) }))
        assertEquals(q1.answer, restored.scoredAnswers(listOf(q1))[q1.id])
    }

    @Test fun finishedQaSessionsAreLearningDaysOnce() {
        val files = mutableMapOf<String, FixturePreferences>()
        fun prefs(name: String) = files.getOrPut(name) { FixturePreferences() }.prefs
        val demo = LocalDemoRepository(false, ::prefs)
        demo.createLocalProfile("A", StudyStage.G9, false)
        val repo = ModernStudentRepository(::prefs, { demo.state.value }, { emptyMap() })
        val scope = StudentCatalog.scope(demo.state.value)!!
        val lesson = "G9-ALG-U01-L02"
        assertEquals(ModernWrite.SAVED, repo.startQa(scope, lesson, bank, now = 1_000))
        bank.forLesson(lesson).forEachIndexed { i, q ->
            val answer = when (q.interaction) {
                DraftInteraction.TRUE_FALSE -> q.booleanAnswer.toString()
                DraftInteraction.WORKED_PROBLEM -> WorkedDraftResponse.encode(listOf("a", "b", "c"))
                else -> q.answer
            }
            repo.answerQa(scope, lesson, bank, answer)
            repo.submitQa(scope, lesson, bank, now = 2_000L + i)
            if (i < 5) repo.moveQa(scope, lesson, bank, i + 1)
        }
        assertEquals(ModernWrite.SAVED, repo.finishQa(scope, lesson, bank, now = 10_000))
        val now = 20_000L
        assertEquals(ModernWrite.SAVED, repo.refreshLearningDays(scope, now))
        assertEquals(ModernWrite.ALREADY_SAVED, repo.refreshLearningDays(scope, now))
        val data = (repo.read(scope) as ModernRead.Ready).data
        assertEquals(1, data.events.size)
        assertTrue(data.events.single().id.startsWith("qa:"))
        assertEquals(3, data.results.single().independentCorrect) // choice, number and true/false; the rest await the teacher
    }
}
