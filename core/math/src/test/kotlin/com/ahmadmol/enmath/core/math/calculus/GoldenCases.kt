package com.ahmadmol.enmath.core.math.calculus

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.sequence.Monotonicity
import com.ahmadmol.enmath.core.math.sequence.SequenceKind
import com.ahmadmol.enmath.core.math.sequence.Sequences
import com.ahmadmol.enmath.core.math.steps.Outcome

/** Every golden file of the calculus area: its input columns, the call, and how the value is written. */
object GoldenCases {
    class File(
        val name: String,
        val inputs: Int,
        val call: (List<String>) -> Outcome<*>,
        val columns: (Any?, Outcome.Solved<*>) -> List<String>
    )

    private fun e(t: String) = MathEngine.expression(t)

    private fun both(x: Any?) = (x as Expr).let { listOf(ExprPrinter.unicode(it), ExprPrinter.sympy(it)) }

    private val TECHNIQUES = setOf(
        "factor", "cancel", "conjugate", "dominant_term", "dominant_quotient", "same_denominator", "factor_dominant",
        "radicals", "famous_sin", "famous_tan", "famous_exp", "famous_ln", "famous_cos", "growth", "over_zero",
        "both_sides", "as_quotient", "geometric", "squeeze"
    )

    fun limitColumns(x: Any?): List<String> = when (val v = x as LimitValue) {
        is LimitValue.Finite -> listOf(ExprPrinter.unicode(v.value), ExprPrinter.sympy(v.value))
        LimitValue.PlusInfinity -> listOf("+∞", "oo")
        LimitValue.MinusInfinity -> listOf("−∞", "-oo")
        LimitValue.DoesNotExist -> listOf("∄", "dne")
    }

    private fun techniques(o: Outcome.Solved<*>): String =
        o.steps.map { it.ruleId.substringAfter('.') }.filter { it in TECHNIQUES }.distinct().joinToString(",").ifEmpty { "-" }

    private fun kind(x: Any?): List<String> = when (val k = x as SequenceKind) {
        is SequenceKind.Arithmetic -> listOf("arithmetic", ExprPrinter.sympy(k.difference), ExprPrinter.sympy(k.generalTerm))
        is SequenceKind.Geometric -> listOf("geometric", ExprPrinter.sympy(k.ratio), ExprPrinter.sympy(k.generalTerm))
        SequenceKind.Neither -> listOf("neither", "-", "-")
    }

    private fun point(p: String) = when (p) {
        "+oo" -> LimitPoint.PlusInfinity
        "-oo" -> LimitPoint.MinusInfinity
        else -> LimitPoint.At(e(p))
    }

    val calculus = listOf(
        File("derivatives.tsv", 1, { (f) -> DerivativeSteps.of(e(f), "x") }) { v, _ -> both(v) },
        File("antiderivatives.tsv", 1, { (f) -> Antiderivative.of(e(f), "x") }) { v, _ -> both(v) },
        File("antiderivative_values.tsv", 3, { (f, x0, y0) -> Antiderivative.withValue(e(f), "x", e(x0), e(y0)) }) { v, _ -> both(v) },
        File("definite_integrals.tsv", 3, { (f, a, b) -> Integral.definite(e(f), "x", e(a), e(b)) }) { v, _ -> both(v) },
        File("areas.tsv", 3, { (f, a, b) -> Integral.area(e(f), "x", e(a), e(b)) }) { v, _ -> both(v) },
        File("limits.tsv", 3, { (f, p, s) -> Limit.of(e(f), "x", point(p), Side.valueOf(s.uppercase())) }) { v, o ->
            limitColumns(v) +
                techniques(o)
        },
        File("seq_terms.tsv", 2, { (u, k) -> Sequences.term(e(u), k.toInt()) }) { v, _ -> both(v) },
        File("seq_recursive.tsv", 4, { (f, u0, p, q) -> Sequences.recursive(e(f), "u", e(u0), p.toInt(), q.toInt()) }) { v, _ ->
            listOf((v as List<*>).joinToString(";") { ExprPrinter.sympy(it as Expr) })
        },
        File("seq_kinds.tsv", 2, { (u, p) -> Sequences.kindOf(e(u), firstIndex = p.toInt()) }) { v, _ -> kind(v) },
        File("seq_from_terms.tsv", 2, { (ts, p) -> Sequences.fromTerms(ts.split(';').map(::e), p.toInt()) }) { v, _ -> kind(v) },
        File("seq_sums.tsv", 3, { (u, from, to) -> Sequences.sum(e(u), from.toInt(), e(to)) }) { v, _ -> both(v) },
        File("seq_limits.tsv", 1, { (u) -> Sequences.limit(e(u)) }) { v, _ -> limitColumns(v) },
        File("seq_monotonicity.tsv", 2, { (u, from) ->
            Sequences.monotonicity(e(u), from.toInt())
        }) { v, _ -> listOf((v as Monotonicity).name.lowercase()) }
    )

    fun columns(f: File, input: List<String>): List<String> = when (val o = f.call(input)) {
        is Outcome.Solved -> f.columns(o.value, o)
        is Outcome.Unsupported -> listOf("UNSUPPORTED", o.reason.key)
    }
}
