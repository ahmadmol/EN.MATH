package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.oracle.Gen
import com.ahmadmol.enmath.core.math.oracle.SolveFamilies
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.SetRole
import com.ahmadmol.enmath.core.math.steps.Statement
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Review round 2, MJ-06: the engine's own printed solution, graded against its own answer, is always CORRECT, in both
 * languages and in the other notations a student copies from it (the set alone, a point alone, `(x, y) = (…)`).
 */
class GradeSelfConsistencyTest {
    @Test fun theEnginesOwnSolutionAlwaysGradesCorrect() {
        val random = Random(20261210)
        val failures = ArrayList<String>()
        val kinds = HashMap<String, Int>()
        var graded = 0
        var tries = 0
        while (graded < 1200 && tries < 6000) {
            tries++
            val family = SolveFamilies.all[tries % SolveFamilies.all.size]
            val problem = family.make(Gen(random)).input.app
            val solved = runCatching { MathEngine.solve(problem) }.getOrNull() as? Outcome.Solved ?: continue
            val cases: List<Pair<AnswerSpec, String>> = when (val answer = solved.value.answer) {
                is Statement.Solutions -> {
                    if (answer.role != SetRole.SOLUTIONS) continue
                    val spec = AnswerSpec.SolutionSet(answer.set.text(), answer.variable, problem = problem)
                    listOf(answer.text(Lang.AR), answer.text(Lang.EN), answer.set.text()).map { spec to it }
                }
                is Statement.Points -> {
                    if (answer.infinite || answer.points.size != 1) continue
                    val tuple = answer.tuples()
                    val spec = AnswerSpec.Point(tuple, variables = answer.variables)
                    val named = answer.variables.joinToString(", ", "(", ")") + " = " + tuple
                    listOf(answer.text(Lang.AR), answer.text(Lang.EN), tuple, named).map { spec to it }
                }
                else -> continue
            }
            graded++
            kinds.merge(family.name, 1, Int::plus)
            for ((spec, text) in cases) {
                val r = Grader.check(spec, text)
                if (r.verdict == GradeVerdict.CORRECT) continue
                failures += "$problem → [$text] against ${spec.expectedText}: ${r.verdict} ${r.feedback}"
            }
        }
        assertTrue("only $graded solved problems in $tries tries", graded >= 1000)
        assertTrue("families covered: $kinds", kinds.size >= 8)
        assertTrue(failures.take(20).joinToString("\n"), failures.isEmpty())
    }
}
