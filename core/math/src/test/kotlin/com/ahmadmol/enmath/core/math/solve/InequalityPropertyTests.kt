package com.ahmadmol.enmath.core.math.solve

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statements
import java.math.BigDecimal
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

/**
 * Seeded property tests of the inequality solvers (1,000 random problems per property): the answer set agrees with
 * the problem itself, evaluated directly at sample points that include every critical value.
 */
abstract class InequalityPropertyBase {
    protected val n = 1_000
    protected val ops = listOf("<", "<=", ">", ">=")

    protected fun nz(r: Random, lo: Int, hi: Int): Int {
        while (true) r.nextInt(lo, hi + 1).let { if (it != 0) return it }
    }

    protected fun lin(a: Int, b: Int): String = "${a}x" + if (b >= 0) " + $b" else " - ${-b}"

    protected fun answer(text: String): RealSet = when (val o = Solver.solution(text)) {
        is Outcome.Solved -> (o.value.answer as Statement.Solutions).set
        is Outcome.Unsupported -> {
            fail("$text unsupported: ${o.reason} ${o.log}")
            RealSet.Empty
        }
    }

    /** Truth of the relation at x (null where undefined), evaluated directly. */
    protected fun truth(text: String, x: BigDecimal): Boolean? {
        val rel = Statements.relation(MathEngine.parseNode(text)) as Statement.Relation
        val env = mapOf("x" to x)
        val l = Evaluator.evalOrNull(rel.lhs, env) ?: return null
        val r = Evaluator.evalOrNull(rel.rhs, env) ?: return null
        val d = l - r
        val zero = d.abs() < BigDecimal("1e-25")
        return when (rel.op) {
            RelOp.LT -> !zero && d.signum() < 0
            RelOp.LE -> zero || d.signum() < 0
            RelOp.GT -> !zero && d.signum() > 0
            RelOp.GE -> zero || d.signum() > 0
            RelOp.EQ -> zero
            else -> null
        }
    }

    protected fun agree(text: String, critical: List<Double>) {
        val set = answer(text)
        val points = ArrayList<BigDecimal>()
        for (c in critical) for (dx in listOf(0.0, 0.001, -0.001, 0.5, -0.5)) points += BigDecimal(c + dx)
        for (x in listOf(-50.0, -7.25, 0.0, 3.5, 60.0)) points += BigDecimal(x)
        for (c in critical) points += BigDecimal(c.toString())
        for (x in points) {
            val t = truth(text, x) ?: continue
            assertEquals("$text at x = $x (answer ${set.text()})", t, set.contains(x, BigDecimal("1e-20")))
        }
    }
}

class LinearInequalityPropertyTest : InequalityPropertyBase() {
    @Test fun linearInequalities() {
        val r = Random(606)
        repeat(n) {
            val a = nz(r, -9, 9)
            val c = r.nextInt(-9, 10)
            val b = r.nextInt(-20, 21)
            val d = r.nextInt(-20, 21)
            val text = "${lin(a, b)} ${ops[it % 4]} ${lin(c, d)}"
            val crit = if (a != c) listOf((d - b).toDouble() / (a - c)) else emptyList()
            agree(text, crit)
        }
    }
}

class SignTablePropertyTest : InequalityPropertyBase() {
    @Test fun productAndQuotientInequalitiesBySignTable() {
        val r = Random(707)
        repeat(n) {
            val r1 = r.nextInt(-6, 7)
            val r2 = r.nextInt(-6, 7)
            val k = nz(r, -3, 3)
            val quotient = it % 2 == 1
            val text = if (quotient) {
                "(${lin(k, -k * r1)})/(${lin(1, -r2)}) ${ops[it % 4]} 0"
            } else {
                "(${lin(k, -k * r1)})(${lin(1, -r2)}) ${ops[it % 4]} 0"
            }
            agree(text, listOf(r1.toDouble(), r2.toDouble()))
        }
    }
}

class AbsValuePropertyTest : InequalityPropertyBase() {
    @Test fun absoluteValueInequalities() {
        val r = Random(808)
        repeat(n) {
            val a = nz(r, -6, 6)
            val b = r.nextInt(-10, 11)
            val c = r.nextInt(-2, 10)
            val text = "|${lin(a, b)}| ${ops[it % 4]} $c"
            agree(text, listOf((c - b).toDouble() / a, (-c - b).toDouble() / a, -b.toDouble() / a))
        }
    }
}
