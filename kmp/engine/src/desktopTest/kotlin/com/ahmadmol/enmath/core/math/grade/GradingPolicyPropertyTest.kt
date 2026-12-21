package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.grade.exam.ExamGrader
import com.ahmadmol.enmath.core.math.grade.exam.ExamReport
import com.ahmadmol.enmath.core.math.grade.exam.MarkScheme
import com.ahmadmol.enmath.core.math.grade.exam.Part
import com.ahmadmol.enmath.core.math.grade.exam.PartReason
import com.ahmadmol.enmath.core.math.grade.exam.PartSpec
import com.ahmadmol.enmath.core.math.grade.exam.StepMark
import com.ahmadmol.enmath.core.math.grade.exam.Submission
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A random non-zero integer in [range]. */
private fun Random.nz(range: IntRange): Int {
    while (true) nextInt(range.first, range.last + 1).let { if (it != 0) return it }
}

/** Seeded property tests of the grading policy (GRADING_POLICY.md), 1,000 iterations each. */
class GradingPolicyPropertyTest {
    private val n = 1_000

    /**
     * A random multi-part scheme: part i is `c + Σ k·(dependency)` over some earlier parts, a Number spec built from
     * the dependencies' answers (the reference ones, or the student's own for follow-through).
     */
    private class RandomScheme(rnd: Random, size: Int, chain: Boolean = false) {
        val ids = List(size) { "p$it" }
        val deps: List<List<Int>> = List(size) { i ->
            when {
                i == 0 -> emptyList()
                chain -> listOf(i - 1)
                else -> (0 until i).filter { rnd.nextInt(3) == 0 }.take(3)
            }
        }
        val coef: List<List<Int>> = deps.map { d -> d.map { rnd.nz(-3..3) } }
        val const: List<Int> = List(size) { rnd.nextInt(-9, 10) }
        val marks: List<Double> = List(size) { listOf(0.5, 1.0, 1.5, 2.0, 3.0)[rnd.nextInt(5)] }

        val scheme = MarkScheme(
            ids.indices.map { i ->
                val template = "${const[i]}" + deps[i].indices.joinToString("") { j -> " + (${coef[i][j]})*{${ids[deps[i][j]]}}" }
                Part(ids[i], marks[i], PartSpec { d -> AnswerSpec.Number(PartSpec.fill(template, d)) }, deps[i].map { ids[it] })
            }
        )

        /** The value of part [i] from the values of its dependencies in [values]. */
        fun value(i: Int, values: List<Long>): Long = const[i] + deps[i].indices.sumOf { j -> coef[i][j] * values[deps[i][j]] }

        /** Every part [i] depends on, directly or through other parts. */
        fun ancestors(i: Int): Set<Int> = deps[i].flatMap { ancestors(it) + it }.toSet()

        /** Answers of a student who adds `errors[i]` to part i and computes everything else from their own values. */
        fun answers(errors: Map<Int, Int>): Map<String, Submission> {
            val values = ArrayList<Long>()
            for (i in ids.indices) values += value(i, values) + (errors[i] ?: 0)
            return ids.indices.associate { ids[it] to Submission("${values[it]}") }
        }
    }

    private fun assertLoss(expected: Double, r: ExamReport, context: String) {
        assertTrue(context, r.isFinal)
        assertEquals(context, expected, r.lost, 1e-9)
        assertEquals(context, r.total - expected, r.earned, 1e-9)
    }

    @Test fun oneOriginalErrorIsPenalisedExactlyOnce() {
        val rnd = Random(9101)
        repeat(n) {
            val s = RandomScheme(rnd, rnd.nextInt(3, 7))
            val e = rnd.nextInt(s.ids.size)
            val r = ExamGrader.grade(s.scheme, s.answers(mapOf(e to rnd.nz(-5..5))))
            assertLoss(s.marks[e], r, "error in ${s.ids[e]} of ${s.deps}")
            assertEquals(PartReason.INCORRECT, r.parts[e].reason)
            for (i in s.ids.indices) {
                if (i != e && e in s.ancestors(i)) {
                    assertTrue(r.parts[i].reason in setOf(PartReason.FOLLOW_THROUGH, PartReason.FULL))
                }
            }
        }
    }

    @Test fun chainsOfThreeOrFourDependentPartsCarryOneErrorWithoutASecondPenalty() {
        val rnd = Random(9102)
        repeat(n) {
            val s = RandomScheme(rnd, rnd.nextInt(3, 5), chain = true)
            val e = rnd.nextInt(s.ids.size)
            val r = ExamGrader.grade(s.scheme, s.answers(mapOf(e to rnd.nz(-5..5))))
            assertLoss(s.marks[e], r, "chain error in ${s.ids[e]}")
            // Single dependency with a non-zero coefficient: every later link differs from the reference.
            for (i in e + 1 until s.ids.size) {
                assertEquals(PartReason.FOLLOW_THROUGH, r.parts[i].reason)
                assertTrue(r.parts[i].followedThrough)
            }
        }
    }

    @Test fun errorsInTwoIndependentPartsArePenalisedTwice() {
        val rnd = Random(9103)
        var checked = 0
        repeat(n) {
            val s = RandomScheme(rnd, rnd.nextInt(4, 7))
            val pairs = s.ids.indices.flatMap { a -> s.ids.indices.filter { b -> a < b && a !in s.ancestors(b) }.map { a to it } }
            if (pairs.isEmpty()) return@repeat
            val (e1, e2) = pairs[rnd.nextInt(pairs.size)]
            val r = ExamGrader.grade(s.scheme, s.answers(mapOf(e1 to rnd.nz(-5..5), e2 to rnd.nz(-5..5))))
            assertLoss(s.marks[e1] + s.marks[e2], r, "errors in ${s.ids[e1]} and ${s.ids[e2]} of ${s.deps}")
            checked++
        }
        assertTrue("independent pairs found in $checked of $n schemes", checked > n * 9 / 10)
    }

    @Test fun aFreshErrorInADependentPartCostsThatPartToo() {
        val rnd = Random(9104)
        repeat(n) {
            val s = RandomScheme(rnd, rnd.nextInt(3, 5), chain = true)
            val e = rnd.nextInt(s.ids.size - 1)
            val later = rnd.nextInt(e + 1, s.ids.size)
            val d1 = rnd.nz(-5..5)
            val reference = s.answers(emptyMap()).getValue(s.ids[later])
            // The second error must not land back on the reference value (that answer would simply be right).
            val errors = generateSequence { mapOf(e to d1, later to rnd.nz(-5..5)) }
                .first { s.answers(it).getValue(s.ids[later]) != reference }
            val r = ExamGrader.grade(s.scheme, s.answers(errors))
            assertLoss(s.marks[e] + s.marks[later], r, "errors in ${s.ids[e]} and ${s.ids[later]}")
        }
    }

    @Test fun aRequestForClarificationNeverCostsMarks() {
        val rnd = Random(9105)
        repeat(n) {
            val s = RandomScheme(rnd, rnd.nextInt(2, 5))
            val errors = if (rnd.nextBoolean()) mapOf(rnd.nextInt(s.ids.size) to rnd.nz(-5..5)) else emptyMap()
            val plain = s.answers(errors)
            val k = rnd.nextInt(s.ids.size)
            val v = plain.getValue(s.ids[k]).answer.toLong()
            // `4v/2(2)` reads as 4v or as v: genuinely ambiguous.
            val ambiguous = plain + (s.ids[k] to Submission("${4 * v}/2(2)"))
            val r = ExamGrader.grade(s.scheme, ambiguous)
            val reference = ExamGrader.grade(s.scheme, plain)
            assertEquals(PartReason.CLARIFY, r.parts[k].reason)
            assertFalse(r.isFinal)
            // Nothing is lost on the ambiguous part or on parts that wait for it.
            assertTrue(r.lost <= reference.lost + 1e-9)
            r.parts.filter { it.pending }.forEach { assertEquals(0.0, it.earned, 0.0) }
            // Once clarified, the marks are those of a student who wrote it clearly in the first place.
            val clarified = ExamGrader.grade(s.scheme, plain + (s.ids[k] to Submission("${4 * v}/(2*2)")))
            assertTrue(clarified.isFinal)
            assertEquals(reference.earned, clarified.earned, 1e-9)
        }
    }

    @Test fun formCreditOnlyForAListedFormAndAtTheSchemesFraction() {
        val rnd = Random(9106)
        repeat(n) {
            val q = rnd.nextInt(2, 12)
            val p = rnd.nz(-20..20).let { if (gcd(it, q) != 1) 1 else it }
            val k = rnd.nextInt(2, 6)
            val marks = listOf(1.0, 2.0, 4.0)[rnd.nextInt(3)]
            val fc = listOf(0.0, 0.25, 0.5, 0.75, 1.0)[rnd.nextInt(5)]
            val student = Submission("${k * p}/${k * q}")
            val free = MarkScheme(listOf(Part("a", marks, PartSpec.fixed(AnswerSpec.Number("$p/$q")))), formCredit = fc)
            val r1 = ExamGrader.grade(free, mapOf("a" to student))
            assertEquals(PartReason.FULL, r1.part("a").reason)
            val listed = MarkScheme(
                listOf(Part("a", marks, PartSpec.fixed(AnswerSpec.Number("$p/$q", forms = listOf(FormPolicy.ReducedFraction))))),
                formCredit = fc
            )
            val r2 = ExamGrader.grade(listed, mapOf("a" to student))
            assertEquals(marks * fc, r2.earned, 1e-9)
            assertEquals(marks, ExamGrader.grade(listed, mapOf("a" to Submission("$p/$q"))).earned, 1e-9)
        }
    }

    @Test fun anUnsolvedFinalAnswerEarnsNothingButKeepsItsStepMarks() {
        val rnd = Random(9107)
        repeat(n) {
            val a = rnd.nz(-9..9).let { if (it == 1) 2 else it }
            val x = rnd.nextInt(-9, 10)
            val b = rnd.nextInt(-9, 10)
            val c = a * x + b
            val stepMark = listOf(0.5, 1.0)[rnd.nextInt(2)]
            val scheme = MarkScheme(
                listOf(
                    Part(
                        "a",
                        2.0,
                        PartSpec.fixed(AnswerSpec.SolutionSet("{$x}", problem = "${a}x + ($b) = $c")),
                        steps = listOf(StepMark("ax = c − b", stepMark, PartSpec.fixed(AnswerSpec.EquivalentRelation("${a}x = ${c - b}"))))
                    )
                )
            )
            val unsolved = ExamGrader.grade(scheme, mapOf("a" to Submission("${a}x = ${c - b}")))
            assertEquals(stepMark, unsolved.earned, 1e-9)
            assertEquals(PartReason.STEPS, unsolved.part("a").reason)
            val noWork = Grader.check(AnswerSpec.SolutionSet("{$x}"), "${a}x = ${c - b}")
            assertEquals(GradeVerdict.INCORRECT, noWork.verdict)
            assertEquals(FormPolicy.Solved, noWork.unmetForm)
            assertEquals(2.0, ExamGrader.grade(scheme, mapOf("a" to Submission("x = $x"))).earned, 1e-9)
        }
    }

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) kotlin.math.abs(a) else gcd(b, a % b)
}
