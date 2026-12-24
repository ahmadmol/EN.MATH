package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.calculus.CalcText.msg
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext

/**
 * Antiderivatives (التوابع الأصلية) by the curriculum's pattern table: polynomials, xⁿ (n ≠ −1), 1/x → ln|x|,
 * u′uⁿ → uⁿ⁺¹/(n + 1), u′/u → ln|u|, u′/√u → 2√u, u′e^u → e^u, u′·sin u, u′·cos u, u′(1 + tan²u) → tan u,
 * u′/cos²u → tan u, and the affine cases (ax + b)ⁿ, e^(ax+b), sin/cos(ax + b), 1/(ax + b). Fractions with a
 * power of an affine denominator are first written in powers of it; other rational fractions are divided when the
 * numerator's degree is not smaller. Integration by parts ([PrimitiveBuilder.byParts]) covers a polynomial times
 * e^(ax+b), sin(ax+b) or cos(ax+b), and a polynomial or a power of x times ln(ax+b) or its powers. Anything else
 * (partial fractions with several factors, e^x·sin x, tan x alone) is [Outcome.Unsupported].
 *
 * The value of [of] is one antiderivative F; the steps state the family F(x) + c. Every pattern application is a
 * `Recompute("antiderivative")` step: the verifier differentiates F numerically and compares with the integrand.
 */
object Antiderivative {
    fun of(f: Expr, v: String = "x"): Outcome<Expr> {
        CalculusCheckers.ensure()
        if (f.variables().any { it != v }) return CalcText.unsupported("other_variables")
        return run {
            val b = PrimitiveBuilder(v)
            val big = b.top(Simplifier.simplify(f))
            StepVerifier.guard(Outcome.Solved(big, b.steps, "antiderivative.patterns"))
        }
    }

    /** The antiderivative G of f with G(x0) = y0: F + c with c = y0 − F(x0). */
    fun withValue(f: Expr, v: String, x0: Expr, y0: Expr): Outcome<Expr> {
        CalculusCheckers.ensure()
        if (f.variables().any { it != v } || x0.variables().isNotEmpty() || y0.variables().isNotEmpty()) {
            return CalcText.unsupported("other_variables")
        }
        return run {
            val b = PrimitiveBuilder(v)
            val canon = Simplifier.simplify(f)
            val big = b.top(canon)
            val atX0Raw = big.substitute(v, x0)
            Evaluator.evalOrNull(atX0Raw) ?: throw CalcUnsupported("point_outside_domain")
            val atX0 = LogForm.tidy(Simplifier.simplify(atX0Raw))
            val c = Expr.Var("c")
            if (ExprPrinter0.differs(atX0Raw, atX0)) {
                b.steps +=
                    CalcText.step("antiderivative.evaluate", atX0Raw, atX0, msg("antiderivative.evaluate", "x0" to x0, "value" to atX0))
            }
            val cValue = LogForm.tidy(Simplifier.simplify(Simplifier.sub(Simplifier.simplify(y0), atX0)))
            b.steps += Step(
                "antiderivative.constant",
                Statement.Relation(Shown.add(atX0, c), RelOp.EQ, Simplifier.simplify(y0)),
                Statement.Relation(c, RelOp.EQ, cValue),
                msg("antiderivative.constant", "x0" to x0, "y0" to y0, "c" to cValue)
            )
            val g = Simplifier.simplify(Simplifier.add(big, cValue))
            b.steps += CalcText.step(
                "antiderivative.with_value",
                canon,
                g,
                msg("antiderivative.with_value", "g" to g, "x0" to x0, "y0" to y0),
                Transform.Recompute("antiderivative")
            )
            StepVerifier.guard(Outcome.Solved(g, b.steps, "antiderivative.patterns"))
        }
    }

    internal inline fun <T> run(block: () -> Outcome<T>): Outcome<T> = try {
        block()
    } catch (u: CalcUnsupported) {
        CalcText.unsupported(u.key, u.detail)
    } catch (e: ArithmeticException) {
        CalcText.unsupported("antiderivative_pattern", e.message ?: "")
    }
}

internal object ExprPrinter0 {
    fun differs(a: Expr, b: Expr) =
        com.ahmadmol.enmath.core.math.expr.ExprPrinter.unicode(a) != com.ahmadmol.enmath.core.math.expr.ExprPrinter.unicode(b)
}

/** Builds an antiderivative with steps. Public entry points live in [Antiderivative] and [Integral]. */
internal class PrimitiveBuilder(private val v: String) {
    val steps = ArrayList<Step>()
    private var depth = 0
    private val x = Expr.Var(v)

    /** Antiderivative of the canonical [f], with a final step stating the family F(x) + c. */
    fun top(f: Expr): Expr {
        val before = steps.size
        val big = prim(f, top = true)
        val tidy = LogForm.tidy(big)
        val oneRule = steps.size > before && (steps.last().before as? Statement.Expression)?.expr == f
        if (oneRule && ExprPrinter0.differs(big, tidy)) {
            steps += CalcText.step("antiderivative.simplify", big, tidy, msg("antiderivative.simplify", "F" to tidy))
        }
        // The family F(x) + c is always the last line, after one rule as after several (review round 2, mn-10).
        steps +=
            CalcText.step(
                "antiderivative.result",
                f,
                tidy,
                msg("antiderivative.result", "f" to f, "F" to tidy),
                Transform.Recompute("antiderivative")
            )
        return tidy
    }

    private fun emit(rule: String, e: Expr, big: Expr, explanation: com.ahmadmol.enmath.core.math.i18n.Message) {
        if (steps.size > MAX_STEPS) throw CalcUnsupported("too_long")
        steps += CalcText.step("antiderivative.$rule", e, big, explanation, Transform.Recompute("antiderivative"))
    }

    private fun rewrite(rule: String, e: Expr, g: Expr) {
        steps += CalcText.step("antiderivative.$rule", e, g, msg("antiderivative.$rule", "g" to g))
    }

    fun prim(e: Expr, top: Boolean): Expr {
        if (++depth > 12) throw CalcUnsupported("too_long")
        try {
            if (!e.contains(v)) return Simplifier.mul(e, x)
            if (e is Expr.Add) {
                tangentSquare(e)?.let { return it }
                val p = UPoly.from(e, v)
                if (p != null) return polynomial(e, p, top)
                val parts = e.terms.map { prim(it, top = false) }
                val big = Simplifier.add(parts)
                if (top) emit("linearity", e, big, msg("antiderivative.linearity", "f" to e, "F" to big))
                return big
            }
            pattern(e)?.let { (rule, big, explanation, shown) ->
                if (shown != null) {
                    // x(x² + 1)³ = 1/2 × 2x(x² + 1)³: the constant that makes u′ appear is written out first.
                    steps += CalcText.step("antiderivative.constant_factor", e, shown.form, shown.explanation)
                    emit(rule, shown.form, big, explanation)
                } else if (top || !isTable(e)) {
                    emit(rule, e, big, explanation)
                }
                return big
            }
            val p = UPoly.from(e, v)
            if (p != null) return polynomial(e, p, top)
            rational(e)?.let { g ->
                rewrite("split_fraction", e, g)
                return prim(g, top = true)
            }
            byParts(e)?.let { return it }
            val expanded = Algebra.expand(e)
            if (expanded is Expr.Add && expanded != e) {
                rewrite("expand", e, expanded)
                return prim(expanded, top = true)
            }
            throw CalcUnsupported("antiderivative_pattern", e.toString())
        } finally {
            depth--
        }
    }

    /** The two parts of f = u·v′, with v the antiderivative of v′ that the rule uses. */
    private class Parts(val u: Expr, val dv: Expr, val v: Expr)

    /**
     * ∫ u·v′ = u·v − ∫ u′·v. The first step names u and v′, the steps of ∫ u′·v follow (they may use parts again,
     * as x²·e^x does), and the last one puts the result together; it is verified by differentiating it.
     */
    private fun byParts(e: Expr): Expr? {
        val p = parts(e) ?: return null
        val du = Simplifier.simplify(Derivative.of(p.u, v))
        val rest = Simplifier.simplify(Simplifier.mul(du, p.v))
        steps += CalcText.step(
            "antiderivative.by_parts",
            e,
            Shown.times(p.u, p.dv),
            msg("antiderivative.by_parts", "u" to p.u, "dv" to p.dv, "du" to du, "v" to p.v, "rest" to rest)
        )
        val g = prim(rest, top = true)
        val sum = Simplifier.simplify(Simplifier.sub(Simplifier.mul(p.u, p.v), g))
        val big = collectExp(sum, p.dv) ?: sum
        emit("by_parts_result", e, big, msg("antiderivative.by_parts_result", "uv" to Shown.times(p.u, p.v), "G" to g, "F" to big))
        return big
    }

    /** x²·e^x − 2x·e^x + 2e^x written as (x² − 2x + 2)·e^x, a rational factor in front; null when [exp] is not an exponential. */
    private fun collectExp(e: Expr, exp: Expr): Expr? {
        if (exp !is Expr.Pow || exp.base != Expr.E) return null
        val q = UPoly.from(Algebra.expand(Simplifier.simplify(Simplifier.div(e, exp))), v)?.takeIf { it.degree >= 1 } ?: return null
        val den = q.c.fold(BigInteger.ONE) { a, c -> a / a.gcd(c.den) * c.den }
        val num = q.c.fold(BigInteger.ZERO) { a, c -> a.gcd((c * Rational.of(den, BigInteger.ONE)).num) }
        val k = Rational.of(if (q.leading.signum < 0) -num else num, den)
        return Simplifier.mul(Expr.Num(k), UPoly.of(q.c.map { it / k }).toExpr(v), exp)
    }

    /** ln (or its power) is always u, because its derivative is simpler; otherwise the polynomial is u, because its degree falls. */
    private fun parts(e: Expr): Parts? {
        val factors = if (e is Expr.Mul) e.factors else listOf(e)
        for (g in factors) {
            val ln = if (g is Expr.Pow && ((g.exp as? Expr.Num)?.value?.toIntOrNull() ?: 0) in 2..MAX_PARTS) g.base else g
            if ((ln as? Expr.Fn)?.fn != Func.LN || UPoly.from(ln.arg, v)?.degree != 1) continue
            val dv = Simplifier.simplify(Simplifier.div(e, g))
            return Parts(g, dv, powerPrimitive(dv) ?: return null)
        }
        for (g in factors) {
            val arg = if (g is Expr.Pow && g.base == Expr.E) g.exp else (g as? Expr.Fn)?.takeIf { it.fn == Func.SIN || it.fn == Func.COS }?.arg ?: continue
            val a = UPoly.from(arg, v)?.takeIf { it.degree == 1 }?.get(1) ?: continue
            val u = Simplifier.simplify(Simplifier.div(e, g))
            if ((UPoly.from(u, v)?.degree ?: 0) !in 1..MAX_PARTS) return null
            val k = Expr.Num(a.reciprocal())
            val big = when {
                g is Expr.Pow -> Simplifier.mul(k, g)
                (g as Expr.Fn).fn == Func.SIN -> Simplifier.mul(Simplifier.neg(k), Simplifier.apply(Func.COS, listOf(arg)))
                else -> Simplifier.mul(k, Simplifier.apply(Func.SIN, listOf(arg)))
            }
            return Parts(u, g, big)
        }
        return null
    }

    /** The antiderivative without constant of a polynomial or of k·xⁿ (n ≠ −1, a fraction allowed), else null. */
    private fun powerPrimitive(e: Expr): Expr? {
        UPoly.from(e, v)?.let { p -> return UPoly.of(listOf(Rational.ZERO) + p.c.mapIndexed { i, a -> a / Rational.of(i + 1) }).toExpr(v) }
        val (k, t) = Simplifier.splitCoefficient(e)
        val n = ((t as? Expr.Pow)?.takeIf { it.base == x }?.exp as? Expr.Num)?.value ?: return null
        if (n == Rational.MINUS_ONE) return null
        val m = n + Rational.ONE
        return Simplifier.mul(Expr.Num(k / m), Simplifier.pow(x, Expr.Num(m)))
    }

    private fun isTable(e: Expr): Boolean {
        val g = if (e is Expr.Mul) Shown.mul(e.factors.filter { it.contains(v) }) else e
        return when (g) {
            is Expr.Var -> true
            is Expr.Pow -> g.base == x && g.exp is Expr.Num || g.base == Expr.E && g.exp == x
            is Expr.Fn -> (g.fn == Func.SIN || g.fn == Func.COS) && g.arg == x
            else -> false
        }
    }

    private fun polynomial(e: Expr, p: UPoly, top: Boolean): Expr {
        val expanded = p.toExpr(v)
        if (Simplifier.simplify(e) != expanded && !isAffinePower(e)) rewrite("expand", e, expanded)
        val big = UPoly.of(listOf(Rational.ZERO) + p.c.mapIndexed { i, a -> a / Rational.of(i + 1) }).toExpr(v)
        if (top ||
            p.degree > 1 ||
            e != expanded
        ) {
            emit("polynomial", expanded, big, msg("antiderivative.polynomial", "f" to expanded, "F" to big))
        }
        return big
    }

    private fun isAffinePower(e: Expr): Boolean {
        val g = if (e is Expr.Mul && e.factors.size == 2 && e.factors[0] is Expr.Num) e.factors[1] else e
        return g is Expr.Pow && g.exp is Expr.Num && UPoly.from(g.base, v)?.degree == 1
    }

    /** The integrand rewritten k × u′·g(u) to make u′ appear, with its explanation. */
    private class ConstantFactor(val form: Expr, val explanation: com.ahmadmol.enmath.core.math.i18n.Message)

    private data class Match(
        val rule: String,
        val big: Expr,
        val explanation: com.ahmadmol.enmath.core.math.i18n.Message,
        val shown: ConstantFactor? = null
    )

    private enum class Kind { POWER, EXP, SIN, COS, SEC2 }

    /** u′·g(u) patterns, the affine cases and the table of the book as special cases. */
    private fun pattern(e: Expr): Match? {
        val factors = if (e is Expr.Mul) e.factors else listOf(e)
        val candidates = ArrayList<Triple<Expr, Kind, Rational>>()
        for (phi in factors) {
            if (!phi.contains(v)) continue
            when {
                phi is Expr.Pow && phi.base == Expr.E -> candidates += Triple(phi.exp, Kind.EXP, Rational.ONE)
                phi is Expr.Pow &&
                    phi.exp is Expr.Num &&
                    phi.base is Expr.Fn &&
                    (phi.base as Expr.Fn).fn == Func.COS &&
                    (phi.exp as Expr.Num).value == Rational.of(-2) ->
                    candidates +=
                        Triple((phi.base as Expr.Fn).arg, Kind.SEC2, Rational.ONE)
                phi is Expr.Pow && phi.exp is Expr.Num -> candidates += Triple(phi.base, Kind.POWER, (phi.exp as Expr.Num).value)
                phi is Expr.Fn && phi.fn == Func.SIN -> {
                    candidates += Triple(phi.arg, Kind.SIN, Rational.ONE)
                    candidates += Triple(phi, Kind.POWER, Rational.ONE)
                }
                phi is Expr.Fn && phi.fn == Func.COS -> {
                    candidates += Triple(phi.arg, Kind.COS, Rational.ONE)
                    candidates += Triple(phi, Kind.POWER, Rational.ONE)
                }
                else -> candidates += Triple(phi, Kind.POWER, Rational.ONE)
            }
        }
        for ((u, kind, n) in candidates) {
            val phi = when (kind) {
                Kind.POWER -> Simplifier.pow(u, Expr.Num(n))
                Kind.EXP -> Simplifier.pow(Expr.E, u)
                Kind.SIN -> Simplifier.apply(Func.SIN, listOf(u))
                Kind.COS -> Simplifier.apply(Func.COS, listOf(u))
                Kind.SEC2 -> Simplifier.pow(Simplifier.apply(Func.COS, listOf(u)), Expr.num(-2))
            }
            val rest = Simplifier.simplify(Simplifier.div(e, phi))
            val du = try {
                Derivative.of(u, v)
            } catch (_: NotDifferentiableException) {
                continue
            }
            if (du == Expr.ZERO) continue
            val k = constantRatio(rest, du) ?: continue
            val affine = UPoly.from(u, v)?.degree == 1
            val big: Expr
            val rule: String
            when (kind) {
                Kind.POWER -> if (n == Rational.MINUS_ONE) {
                    big =
                        Simplifier.mul(
                            k,
                            Simplifier.apply(Func.LN, listOf(if (alwaysPositive(u)) u else Simplifier.apply(Func.ABS, listOf(u))))
                        )
                    rule = if (u == x) {
                        "table_ln"
                    } else if (affine) {
                        "affine_ln"
                    } else {
                        "u_prime_over_u"
                    }
                } else {
                    val m = n + Rational.ONE
                    big = Simplifier.mul(k, Expr.Num(m.reciprocal()), Simplifier.pow(u, Expr.Num(m)))
                    rule = when {
                        u == x -> "table_power"
                        affine -> "affine_power"
                        n == Rational.of(-1, 2) -> "u_prime_over_sqrt_u"
                        else -> "u_prime_u_n"
                    }
                }
                Kind.EXP -> {
                    big = Simplifier.mul(k, Simplifier.pow(Expr.E, u))
                    rule = if (u == x) {
                        "table_exp"
                    } else if (affine) {
                        "affine_exp"
                    } else {
                        "u_prime_exp_u"
                    }
                }
                Kind.SIN -> {
                    big = Simplifier.mul(Simplifier.neg(k), Simplifier.apply(Func.COS, listOf(u)))
                    rule = if (u == x) {
                        "table_sin"
                    } else if (affine) {
                        "affine_sin"
                    } else {
                        "u_prime_sin_u"
                    }
                }
                Kind.COS -> {
                    big = Simplifier.mul(k, Simplifier.apply(Func.SIN, listOf(u)))
                    rule = if (u == x) {
                        "table_cos"
                    } else if (affine) {
                        "affine_cos"
                    } else {
                        "u_prime_cos_u"
                    }
                }
                Kind.SEC2 -> {
                    big = Simplifier.mul(k, Simplifier.apply(Func.TAN, listOf(u)))
                    rule = "u_prime_over_cos2_u"
                }
            }
            if (rule.startsWith("u_prime_") && k != Expr.ONE) {
                // k·u′·g(u): F = k × G with G the antiderivative of u′·g(u) (x(x² + 1)³ → 1/2 × (x² + 1)⁴/4).
                val g = Shown.mul(du, phi)
                val form = Expr.Mul(listOf(k, g))
                val kText = ExprPrinter.unicode(k)
                val fText = kText + " × " + ExprPrinter.unicode(g)
                val bigG = Simplifier.simplify(Simplifier.div(big, k))
                val bigText = kText + " × " + ExprPrinter.unicode(bigG) + " = " + ExprPrinter.unicode(big)
                val shown = ConstantFactor(form, msg("antiderivative.constant_factor", "u" to u, "du" to du, "f" to e, "k" to k, "g" to g))
                return Match(
                    rule,
                    big,
                    msg("antiderivative.$rule", "u" to u, "du" to du, "n" to Expr.Num(n), "f" to fText, "F" to bigText),
                    shown
                )
            }
            if (rule in TABLE_DIRECT && k == Expr.ONE) {
                // «تابع أصلي للتابع e^x هو e^x» without repeating it for the same function.
                return Match(rule, big, msg("antiderivative.table_direct", "f" to e, "F" to big))
            }
            return Match(rule, big, msg("antiderivative.$rule", "u" to u, "du" to du, "n" to Expr.Num(n), "f" to e, "F" to big))
        }
        return null
    }

    /** A polynomial with no real root and a positive leading coefficient (x² + x + 1): ln u needs no |·|. */
    private fun alwaysPositive(u: Expr): Boolean {
        val p = UPoly.from(u, v) ?: return false
        return p.degree >= 1 && p.leading.signum > 0 && p.realRootCount() == 0
    }

    /** k + k·tan²u = k(1 + tan²u) with u affine or u′ constant multiple: (k/u′)·tan u. */
    private fun tangentSquare(e: Expr.Add): Expr? {
        if (e.terms.size != 2) return null
        val num = e.terms.firstOrNull { !it.contains(v) } ?: return null
        val other = e.terms.first { it !== num }
        val (c, t) = Simplifier.splitCoefficient(other)
        if (t !is Expr.Pow || t.exp != Expr.TWO || (t.base as? Expr.Fn)?.fn != Func.TAN) return null
        if (Simplifier.simplify(Simplifier.sub(num, Expr.Num(c))) != Expr.ZERO) return null
        val u = (t.base as Expr.Fn).arg
        val du = Derivative.of(u, v)
        if (du.contains(v) || du == Expr.ZERO) return null
        val big = Simplifier.mul(Expr.Num(c), Simplifier.div(Expr.ONE, du), Simplifier.apply(Func.TAN, listOf(u)))
        emit("u_prime_tan2", e, big, msg("antiderivative.u_prime_tan2", "u" to u, "du" to du, "F" to big))
        return big
    }

    /** k when a = k·b with k constant (symbolically, or numerically then confirmed), else null. */
    private fun constantRatio(a: Expr, b: Expr): Expr? {
        val ratio = Simplifier.simplify(Simplifier.div(a, b))
        if (!ratio.contains(v)) return ratio
        val mc = MathContext(50)
        val values = listOf("0.37", "1.3", "2.9", "-0.7", "4.6").mapNotNull { p ->
            val env = mapOf(v to BigDecimal(p))
            val bv = Evaluator.evalOrNull(b, env, mc) ?: return@mapNotNull null
            if (bv.abs() < BigDecimal("1e-20")) return@mapNotNull null
            Evaluator.evalOrNull(a, env, mc)?.divide(bv, mc)
        }
        if (values.size < 3) return null
        val first = values[0]
        if (values.any { it.subtract(first, mc).abs() > BigDecimal("1e-30").multiply(BigDecimal.ONE.max(first.abs())) }) return null
        val k = Numbers.rationalNear(first) ?: return null
        val kExpr = Expr.Num(k)
        return if (Equivalence.check(a, Simplifier.mul(kExpr, b)).isEquivalent) kExpr else null
    }

    /** N/D with a power of an affine D written in powers of D; other fractions divided when deg N ≥ deg D. */
    private fun rational(e: Expr): Expr? {
        val fr = Algebra.together(e)
        if (fr.denominator == Expr.ONE) return null
        val num = UPoly.from(fr.numerator, v) ?: return null
        val den = UPoly.from(Algebra.expand(fr.denominator), v) ?: return null
        if (den.degree < 1) return null
        // Single affine base: (αx + β)^k.
        val dFactors = if (fr.denominator is Expr.Mul) (fr.denominator as Expr.Mul).factors else listOf(fr.denominator)
        var scale = Rational.ONE
        val bases = ArrayList<Pair<Expr, Int>>()
        for (f in dFactors) {
            when {
                f is Expr.Num -> scale /= f.value
                f is Expr.Pow && f.exp is Expr.Num -> bases += f.base to ((f.exp as Expr.Num).value.toIntOrNull() ?: return null)
                else -> bases += f to 1
            }
        }
        if (bases.size == 1 && UPoly.from(bases[0].first, v)?.degree == 1) {
            val (b, k) = bases[0]
            if (num.degree < 1) return null
            val bp = UPoly.from(b, v)!!
            val alpha = bp[1]
            val beta = bp[0]
            // N(x) with x = (t − β)/α as a polynomial in t.
            val sub = UPoly.of(listOf(-beta / alpha, alpha.reciprocal()))
            var inT = UPoly.ZERO
            for (i in num.c.indices.reversed()) inT = inT * sub + UPoly.constant(num[i])
            val terms = inT.c.mapIndexedNotNull { i, ci ->
                if (ci.isZero) null else Simplifier.mul(Expr.Num(ci * scale), Simplifier.pow(b, Expr.num(i - k)))
            }
            return Shown.add(terms)
        }
        if (num.degree >= den.degree) {
            val (q, r) = num.divMod(den)
            val lead = Simplifier.div(Expr.Num(scale), Expr.ONE)
            return Shown.add(
                Simplifier.mul(lead, q.toExpr(v)),
                Simplifier.mul(lead, r.toExpr(v), Simplifier.pow(den.toExpr(v), Expr.MINUS_ONE))
            )
        }
        return null
    }

    companion object {
        const val MAX_STEPS = 40

        /** x⁴·e^x or (ln x)⁴ already repeats the rule four times. */
        const val MAX_PARTS = 4
        private val TABLE_DIRECT = setOf("table_ln", "table_exp", "table_sin", "table_cos")
    }
}

/** Exact log tidying: k₁·ln r₁ + k₂·ln r₂ with rational rᵢ, kᵢ written as one q·ln R (`ln 4 − ln 2` → `ln 2`). */
internal object LogForm {
    fun tidy(e: Expr): Expr {
        if (e !is Expr.Add) return e
        val logs = ArrayList<Pair<Rational, Rational>>()
        val others = ArrayList<Expr>()
        for (t in e.terms) {
            val (k, rest) = Simplifier.splitCoefficient(t)
            val arg = ((rest as? Expr.Fn)?.takeIf { it.fn == Func.LN }?.arg as? Expr.Num)?.value
            if (arg != null && arg.signum > 0) logs += k to arg else others += t
        }
        if (logs.size < 2) return e
        // Common rational factor q of the coefficients, so that every kᵢ/q is an integer.
        var q = logs[0].first.abs()
        for ((k, _) in logs.drop(1)) q = gcd(q, k.abs())
        var product = Rational.ONE
        for ((k, r) in logs) {
            val m = (k / q).toIntOrNull() ?: return e
            if (kotlin.math.abs(m) > 64) return e
            product *= r.pow(m)
        }
        val ln = Simplifier.apply(Func.LN, listOf(Expr.Num(product)))
        return Simplifier.add(others + Simplifier.mul(Expr.Num(q), ln))
    }

    private fun gcd(a: Rational, b: Rational): Rational {
        val n = a.num.multiply(b.den).gcd(b.num.multiply(a.den))
        return Rational.of(n, a.den.multiply(b.den))
    }
}
