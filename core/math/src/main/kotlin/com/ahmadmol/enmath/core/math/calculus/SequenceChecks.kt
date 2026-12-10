package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import java.math.BigDecimal
import java.math.MathContext

/** Checkers of the sequence steps (`sign;n;n0` and `seqsum;n;from;to`), by evaluation at integers. */
internal object SequenceChecks {
    private val MC = MathContext(60)
    private val TOL = BigDecimal("1e-30")

    /** The relation `after` holds for n = n0 … n0 + 400 and n = 10³ … 10⁶. */
    fun sign(step: Step): String? {
        val p = CalculusCheckers.params(step)
        if (p.size != 3) return "sign needs n and n0"
        val n = p[1]
        val from = p[2].toIntOrNull() ?: return "bad first index"
        val r = step.after as? Statement.Relation ?: return "sign needs a relation"
        // Every n0 … n0 + 400 must be evaluated; the large n are skipped when they overflow (2ⁿ at n = 10⁶).
        for (k in (from..from + 400).map { BigDecimal(it) } + (3..6).map { BigDecimal.ONE.scaleByPowerOfTen(it) }) {
            val small = k <= BigDecimal(from + 400)
            val l = Evaluator.evalOrNull(r.lhs, mapOf(n to k), MC)
            val rr = Evaluator.evalOrNull(r.rhs, mapOf(n to k), MC)
            if (l == null || rr == null) {
                if (small) return "undefined at $n = $k" else continue
            }
            val y = l.subtract(rr, MC)
            // Zero only up to the 60-digit evaluation error, relative to the two sides.
            val zero = y.signum() == 0 || y.abs() <= BigDecimal("1e-45").multiply(l.abs().add(rr.abs()))
            val ok = when (r.op) {
                RelOp.GT -> !zero && y.signum() > 0
                RelOp.LT -> !zero && y.signum() < 0
                RelOp.EQ -> zero
                RelOp.GE -> zero || y.signum() > 0
                RelOp.LE -> zero || y.signum() < 0
                else -> false
            }
            if (!ok) return "relation fails at $n = $k"
        }
        return null
    }

    /** Σ before(k) for k = from … to equals after; when `to` depends on n, for the first 16 values of n. */
    fun sum(step: Step): String? {
        val p = CalculusCheckers.params(step)
        if (p.size != 4) return "seqsum needs n, from, to"
        val n = p[1]
        val from = p[2].toIntOrNull() ?: return "bad first index"
        val to = CalculusCheckers.parse(p[3])
        val u = CalculusCheckers.expr(step.before) ?: return "seqsum needs the general term"
        val s = CalculusCheckers.expr(step.after) ?: return "seqsum needs the sum"
        val cases: List<Pair<Int, Map<String, BigDecimal>>> = if (to.contains(n)) {
            (0..40).mapNotNull { m ->
                val env = mapOf(n to BigDecimal(m))
                val last = Evaluator.evalOrNull(to, env, MC)?.toInt() ?: return@mapNotNull null
                if (last < from) null else last to env
            }.take(16)
        } else {
            val last = Evaluator.evalOrNull(to, emptyMap(), MC)?.toInt() ?: return "bad last index"
            listOf(last to emptyMap())
        }
        if (cases.isEmpty()) return "no index to check"
        for ((last, env) in cases) {
            if (last - from > 5000) return "too many terms to check"
            var total = BigDecimal.ZERO
            for (k in from..last) {
                total =
                    total.add(Evaluator.evalOrNull(u, mapOf(n to BigDecimal(k)), MC) ?: return "term $k undefined", MC)
            }
            val claimed = Evaluator.evalOrNull(s, env, MC) ?: return "sum undefined"
            if (total.subtract(claimed, MC).abs() >
                TOL.multiply(BigDecimal.ONE.max(total.abs()))
            ) {
                return "sum to $last is $total, not $claimed"
            }
        }
        return null
    }
}
