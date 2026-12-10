package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import kotlin.math.abs

/**
 * Independent numerical checkers for the calculus steps, registered with [StepVerifier] once:
 * - `integral;v;a;b`: ∫ₐᵇ before = after, by tanh-sinh quadrature (double precision, relative tolerance 1e-8);
 * - `area;v;a;b`: ∫ₐᵇ |before| = after, splitting at the sign changes found on a 4,000-point grid;
 * - `same_on;v;a;b`: before = after at 401 points of [a, b] (|x| = −x on [−1, 0]);
 * - `limit;v;point;side`: see [LimitCheck];
 * - `sign;n;n0`: the relation `after` holds for the integers n0 … n0 + 400 and for n = 10³ … 10⁹ (sequences);
 * - `seqsum;n;from;to`: Σ before(n) for n = from … to equals after (exact for up to 5,000 terms).
 * None of them reuses the computation that produced the step.
 */
internal object CalculusCheckers {
    private val registered by lazy {
        StepVerifier.registerChecker("integral") { integral(it) }
        StepVerifier.registerChecker("area") { area(it) }
        StepVerifier.registerChecker("same_on") { sameOn(it) }
        StepVerifier.registerChecker("limit") { LimitCheck.check(it) }
        StepVerifier.registerChecker("sign") { SequenceChecks.sign(it) }
        StepVerifier.registerChecker("seqsum") { SequenceChecks.sum(it) }
        true
    }

    fun ensure() {
        check(registered)
    }

    fun params(step: Step): List<String> = (step.transform as Transform.Recompute).operation.split(';')

    fun expr(s: Statement): Expr? = (s as? Statement.Expression)?.expr

    fun parse(text: String): Expr = MathEngine.expression(text)

    private fun integral(step: Step): String? {
        val p = params(step)
        if (p.size != 4) return "integral needs v, a, b"
        val f = expr(step.before) ?: return "integral needs an expression"
        val value = expr(step.after) ?: return "integral needs a value"
        val a = Evaluator.evalOrNull(parse(p[2]))?.toDouble() ?: return "bad lower bound"
        val b = Evaluator.evalOrNull(parse(p[3]))?.toDouble() ?: return "bad upper bound"
        val claimed = Evaluator.evalOrNull(value)?.toDouble() ?: return "value is not a number"
        val g = Evaluator.compile(f, p[1])
        val numeric = (if (a <= b) Quadrature.integrate(g, a, b) else Quadrature.integrate(g, b, a)?.let { -it })
            ?: return "integrand not finite on the interval"
        return if (abs(numeric - claimed) <= 1e-8 * maxOf(1.0, abs(claimed))) null else "integral is $numeric, not $claimed"
    }

    private fun sameOn(step: Step): String? {
        val p = params(step)
        if (p.size != 4) return "same_on needs v, a, b"
        val f = Evaluator.compile(expr(step.before) ?: return "needs an expression", p[1])
        val g = Evaluator.compile(expr(step.after) ?: return "needs an expression", p[1])
        val a = Evaluator.evalOrNull(parse(p[2]))?.toDouble() ?: return "bad lower bound"
        val b = Evaluator.evalOrNull(parse(p[3]))?.toDouble() ?: return "bad upper bound"
        for (i in 0..400) {
            val x = a + (b - a) * i / 400
            val y = f(x)
            val z = g(x)
            if (!y.isFinite() || !z.isFinite()) return "not defined at $x"
            if (abs(y - z) > 1e-9 * maxOf(1.0, abs(y))) return "differ at $x: $y and $z"
        }
        return null
    }

    private fun area(step: Step): String? {
        val p = params(step)
        if (p.size != 4) return "area needs v, a, b"
        val f = expr(step.before) ?: return "area needs an expression"
        val value = expr(step.after) ?: return "area needs a value"
        val a = Evaluator.evalOrNull(parse(p[2]))?.toDouble() ?: return "bad lower bound"
        val b = Evaluator.evalOrNull(parse(p[3]))?.toDouble() ?: return "bad upper bound"
        val claimed = Evaluator.evalOrNull(value)?.toDouble() ?: return "value is not a number"
        val g = Evaluator.compile(f, p[1])
        val cuts = arrayListOf(a)
        val n = 4000
        for (i in 1..n) {
            val x0 = a + (b - a) * (i - 1) / n
            val x1 = a + (b - a) * i / n
            val y0 = g(x0)
            val y1 = g(x1)
            if (y1 == 0.0 && i < n) {
                cuts += x1
            } else if (y0 != 0.0 && y1 != 0.0 && (y0 < 0) != (y1 < 0)) {
                var lo = x0
                var hi = x1
                repeat(80) {
                    val m = (lo + hi) / 2
                    if ((g(m) < 0) == (g(lo) < 0)) lo = m else hi = m
                }
                cuts += (lo + hi) / 2
            }
        }
        cuts += b
        var total = 0.0
        for (i in 0 until cuts.size - 1) total += abs(Quadrature.integrate(g, cuts[i], cuts[i + 1]) ?: return "integrand not finite")
        return if (abs(total - claimed) <= 1e-8 * maxOf(1.0, abs(claimed))) null else "area is $total, not $claimed"
    }
}
