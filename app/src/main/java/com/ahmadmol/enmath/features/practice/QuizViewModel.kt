package com.ahmadmol.enmath.features.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.ahmadmol.enmath.core.data.LearningRules
import com.ahmadmol.enmath.core.model.Question

class QuizViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val commandId: String = saved.get<String>("learning-command-id")
        ?: java.util.UUID.randomUUID().toString().also { saved["learning-command-id"] = it }
    val index = saved.getStateFlow("index", 0)
    val answers = saved.getStateFlow("answers", hashMapOf<String, String>())
    val checked = saved.getStateFlow("checked", false)
    val hint = saved.getStateFlow("hint", false)
    /** The answer each question had when it was verified for the first time: the score counts this one. */
    val firstAnswers = saved.getStateFlow("first-answers", hashMapOf<String, String>())
    /** Questions whose reference answer was shown; they can never count as correct the first time. */
    val revealed = saved.getStateFlow("revealed", arrayListOf<String>())
    private val start: Long =
        saved.get<Long>("start") ?: System.currentTimeMillis().also { saved["start"] = it }

    /** Bind new answers to their actual local account; old restored answers have no reward provenance. */
    fun gemsOwner(current: String?): String? {
        if (!saved.contains("local-gems-owner"))
            saved["local-gems-owner"] = if (answers.value.isEmpty()) current.orEmpty() else ""
        return saved.get<String>("local-gems-owner")?.takeIf { it.isNotBlank() }
    }

    fun answer(id: String, value: String) {
        if (checked.value || saved.get<Boolean>("finished") == true) return
        saved["answers"] = HashMap(answers.value).apply { put(id, value) }
        saved["checked"] = false
    }

    fun check() {
        if (checked.value || answers.value.values.none { it.isNotBlank() }) return
        saved["checked"] = true
    }

    fun check(q: Question) {
        val value = answers.value[q.id]
        if (value.isNullOrBlank() || checked.value) return
        if (q.id !in firstAnswers.value) saved["first-answers"] = HashMap(firstAnswers.value).apply { put(q.id, value) }
        check()
    }

    fun reveal(id: String) {
        if (id !in revealed.value) saved["revealed"] = ArrayList(revealed.value + id)
    }

    fun correctFirstTime(q: Question) = q.id !in revealed.value &&
        LearningRules.correct(q, firstAnswers.value[q.id] ?: answers.value[q.id].orEmpty())

    /**
     * The answers that are saved and scored: the first verified answer of each question, so retrying until right
     * (or after revealing the answer) still teaches but never turns into a correct first attempt.
     */
    fun scoredAnswers(questions: List<Question>): Map<String, String> = questions.associate { q ->
        val first = firstAnswers.value[q.id] ?: answers.value[q.id].orEmpty()
        q.id to if (q.id in revealed.value && LearningRules.correct(q, first)) "" else first
    }

    fun hint() {
        saved["hint"] = !hint.value
    }

    fun retry() {
        saved["checked"] = false
    }

    fun next() {
        saved["index"] = index.value + 1
        saved["checked"] = false
        saved["hint"] = false
    }

    /** Reject a second tap from the previous composition before it can skip a question. */
    fun next(expectedIndex: Int, requireChecked: Boolean = true) {
        if (index.value != expectedIndex || (requireChecked && !checked.value)) return
        next()
    }

    fun claimFinish(questionIds: List<String>, requireChecked: Boolean = true): Boolean {
        if (saved.get<Boolean>("finished") == true) return false
        if (questionIds.isEmpty() || index.value != questionIds.lastIndex || (requireChecked && !checked.value)) return false
        if (questionIds.any { answers.value[it].isNullOrBlank() }) return false
        saved["finished"] = true
        return true
    }

    fun releaseFinish() { saved["finished"] = false }

    fun correct(q: Question) = LearningRules.correct(q, answers.value[q.id].orEmpty())

    fun seconds() = ((System.currentTimeMillis() - start) / 1000).toInt()
}
