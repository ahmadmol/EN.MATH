package com.ahmadmol.enmath.core.data

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.model.Copy
import com.ahmadmol.enmath.core.model.Question
import com.ahmadmol.enmath.core.model.QuestionKind
import com.ahmadmol.enmath.core.model.StudyStage

/** One engine verdict with its bilingual feedback. Only [GradeVerdict.CORRECT] counts as a correct mark. */
data class EngineCheck(val verdict: GradeVerdict, val feedback: Copy) {
    val correct get() = verdict == GradeVerdict.CORRECT
}

/**
 * The single adapter between the app's question models and the `:core:math` grader. A spec is only used when the
 * engine reads the reference answer itself as CORRECT; anything else keeps its previous (choice, boolean, teacher
 * review) behaviour.
 */
object EngineGrading {
    private const val MAX_INPUT = 512
    private val cache = object : LinkedHashMap<Pair<Any, String>, EngineCheck>(256, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<Any, String>, EngineCheck>?) = size > 512
    }
    private val specs = HashMap<String, AnswerSpec?>()

    /** Arabic-Indic digits, the Arabic decimal separator and a lone decimal comma (`0,5`) read as plain numbers. */
    fun normalizeStudent(text: String): String {
        val digits = buildString(text.length) {
            text.trim().forEach { c ->
                append(when (c) {
                    in '٠'..'٩' -> '0' + (c - '٠')
                    in '۰'..'۹' -> '0' + (c - '۰')
                    '٫' -> '.'
                    '−' -> '-'
                    '⁄', '∕' -> '/'
                    else -> c
                })
            }
        }
        return if (Regex("[+-]?[0-9]+[,،][0-9]+").matches(digits)) digits.replace('،', '.').replace(',', '.') else digits
    }

    fun grade(spec: AnswerSpec, student: String, stage: StudyStage? = null): EngineCheck {
        val text = normalizeStudent(student)
        if (text.isBlank() || text.length > MAX_INPUT) return EngineCheck(GradeVerdict.INCORRECT,
            Copy("Write an answer first.", "اكتب إجابة أولًا."))
        val key = (spec to (stage?.name ?: "")) to text
        synchronized(cache) { cache[key]?.let { return it } }
        val result = try {
            val r = MathEngine.grade(spec, text, stage)
            EngineCheck(r.verdict, Copy(r.feedback.text(Lang.EN), r.feedback.text(Lang.AR)))
        } catch (_: RuntimeException) {
            EngineCheck(GradeVerdict.UNDECIDED, Copy("This answer could not be checked automatically.", "تعذّر التحقق الآلي من هذه الإجابة."))
        } catch (_: StackOverflowError) {
            EngineCheck(GradeVerdict.UNDECIDED, Copy("This answer could not be checked automatically.", "تعذّر التحقق الآلي من هذه الإجابة."))
        }
        synchronized(cache) { cache[key] = result }
        return result
    }

    /** A spec the engine can actually use: valid, and the reference answer grades as CORRECT. */
    private fun usable(spec: AnswerSpec, reference: String, stage: StudyStage?): AnswerSpec? = runCatching {
        spec.takeIf { Grader.validate(it).isEmpty() && grade(it, reference, stage).correct }
    }.getOrNull()

    private fun cached(id: String, build: () -> AnswerSpec?): AnswerSpec? = synchronized(specs) {
        if (specs.containsKey(id)) specs[id] else build().also { specs[id] = it }
    }

    /** Units and degree marks are not part of the value: `70°`, `64 سم³`, `36π سم³`. */
    internal fun stripUnits(answer: String): String = answer.trim()
        .replace(Regex("\\s*(سم³|سم²|سم|م³|م²|cm³|cm²|cm|درجة)$"), "")
        .removeSuffix("°").trim()
        .replace("²", "^2").replace("³", "^3")

    /**
     * Builds a spec from a short reference answer: a number, an expression, a relation (`x≤5`), a point `(2,2)`, a
     * pair of values (`-2 و3`) or `x=4 وy=1`. Null when the answer is words or the engine cannot read it.
     */
    fun specFor(answer: String, prompt: String = "", stage: StudyStage? = null): AnswerSpec? {
        val value = stripUnits(normalizeStudent(answer))
        if (value.isBlank()) return null
        val reduced = (prompt.contains("مختزل") || prompt.contains("اختزل")) && '/' in value
        val factor = prompt.contains("حلّل") || prompt.contains("حلل")
        val expand = prompt.contains("انشر")
        val parts = value.split(Regex("\\s*(?:و|أو|ثم|،)\\s*")).map(String::trim).filter(String::isNotBlank)
        if (parts.any { part -> part.any { it in 'ء'..'ي' } }) return null // words stay with the teacher
        val candidates = buildList {
            if (parts.size >= 2) {
                val assignments = parts.map { it.split('=') }
                if (assignments.all { it.size == 2 && it[0].trim().matches(Regex("[a-z]")) }) {
                    add(AnswerSpec.Point("(" + assignments.joinToString(", ") { it[1].trim() } + ")",
                        variables = assignments.map { it[0].trim() }) to value)
                } else {
                    add(AnswerSpec.Values(parts, ordered = value.contains("ثم")) to parts.joinToString(", "))
                    if (!value.contains("ثم")) add(AnswerSpec.SolutionSet("{" + parts.joinToString(", ") + "}") to value)
                }
            } else {
                if (value.startsWith("(") && value.contains(',')) add(AnswerSpec.Point(value) to value)
                if (Regex(".*[<>≤≥].*").matches(value)) add(AnswerSpec.SolutionSet(value) to value)
                add(AnswerSpec.Number(value, forms = if (reduced) listOf(FormPolicy.ReducedFraction) else emptyList()) to value)
                val forms = when { factor -> listOf(FormPolicy.Factored); expand -> listOf(FormPolicy.Expanded); else -> emptyList() }
                add(AnswerSpec.Expression(value, forms = forms) to value)
            }
        }
        return candidates.firstNotNullOfOrNull { (spec, reference) -> usable(spec, reference, stage) }
    }

    /** G9 draft bank: numeric, fraction, expression and equation answers with a known value. */
    fun draftSpec(q: DraftExercise): AnswerSpec? = when (q.interaction) {
        DraftInteraction.SHORT_INPUT, DraftInteraction.FILL_BLANK -> cached("draft:${q.id}:${q.answer}:${q.prompt}") { specFor(q.answer, q.prompt, StudyStage.G9) }
        else -> null
    }

    fun draft(q: DraftExercise, response: String): EngineCheck? =
        draftSpec(q)?.let { grade(it, stripUnits(normalizeStudent(response)).replace(Regex("\\s*ثم\\s*"), ", "), StudyStage.G9) }

    /** Reduced-fractions pilot: an equal but unreduced fraction is CORRECT_BUT_FORM with a form message. */
    fun pilotSpec(q: G9FractionQuestion): AnswerSpec =
        AnswerSpec.Number(q.answer, forms = listOf(FormPolicy.ReducedFraction), problem = "${q.numerator}/${q.denominator}")

    fun pilot(q: G9FractionQuestion, response: String): EngineCheck = grade(pilotSpec(q), response, StudyStage.G9)

    /** Nature-of-numbers Q02 (0.375 as a reduced fraction). */
    val natureFractionSpec: AnswerSpec = AnswerSpec.Number("3/8", forms = listOf(FormPolicy.ReducedFraction), problem = "0.375")

    /** BAC demo numeric and expression answers. Choice and true/false keep exact option matching. */
    fun bacSpec(q: Question): AnswerSpec? = when (q.kind) {
        QuestionKind.Choice, QuestionKind.TrueFalse -> null
        else -> cached("bac:${q.id}:${q.answer}") {
            val answer = q.answer.trim()
            if (Regex(".*\\+\\s*[cC]$").matches(answer) && q.expression.trim().startsWith("∫")) {
                val integrand = q.expression.trim().removePrefix("∫").trim().removeSuffix("dx").trim()
                usable(AnswerSpec.Antiderivative(integrand), answer, StudyStage.BAC)
            } else specFor(answer, stage = StudyStage.BAC)
        }
    }

    fun bac(q: Question, response: String): EngineCheck? = bacSpec(q)?.let { grade(it, response, StudyStage.BAC) }

    /** Stable per-question order so the correct option is not always first; grading still compares option text. */
    fun shuffledOptions(questionId: String, options: List<String>): List<String> =
        options.shuffled(java.util.Random(questionId.fold(17L) { h, c -> h * 31 + c.code }))
}
