package com.ahmadmol.enmath.core.math.steps

import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.sets.RealSet

/**
 * What a step transforms. [text] is the Arabic display (Arabic joiners «أو» and «،»); [text] with a language uses
 * the joiners and words of that language. The mathematics is the same in both.
 */
sealed interface Statement {
    fun text(): String

    /** The statement for [lang]: joiners and words in that language, the same mathematics. */
    fun text(lang: Lang): String = text()

    data class Expression(val expr: Expr) : Statement {
        override fun text() = ExprPrinter.unicode(expr)
    }

    /**
     * `lhs op rhs`. [asWritten] is a display hint only: the sums are printed in the order the step built them (the
     * book's order, `(4 − 2x)(2 + 2x)`), not in the textbook order of the printer. The mathematics, and what the
     * verifier checks, are the same.
     */
    data class Relation(val lhs: Expr, val op: RelOp, val rhs: Expr, val asWritten: Boolean = false) : Statement {
        val difference: Expr get() = com.ahmadmol.enmath.core.math.expr.Simplifier.sub(lhs, rhs)
        override fun text() = if (asWritten) {
            ExprPrinter.unicodeAsWritten(lhs) + " " + op.symbol + " " + ExprPrinter.unicodeAsWritten(rhs)
        } else {
            ExprPrinter.unicode(lhs) + " " + op.symbol + " " + ExprPrinter.unicode(rhs)
        }
    }

    /** `A or B or …` (after the zero-product rule). */
    data class AnyOf(val relations: List<Relation>) : Statement {
        override fun text() = text(Lang.AR)
        override fun text(lang: Lang) = relations.joinToString(Joiners.or(lang)) { it.text() }
    }

    /**
     * All at once: a system of equations, or conditions of a domain. Two bounds of one expression are written as a
     * double inequality, as in the textbook: `−4 < x + 1 < 4`.
     */
    data class AllOf(val relations: List<Relation>) : Statement {
        override fun text() = text(Lang.AR)
        override fun text(lang: Lang) = Joiners.chain(relations) ?: relations.joinToString(Joiners.and(lang)) { it.text() }
    }

    /**
     * A set of values of [variable]. Only the answer ([SetRole.SOLUTIONS]) is written `S = …`; a domain is
     * `D = …`, forbidden values `x ≠ a`, roots of an auxiliary unknown `t₁ = 1 ، t₂ = 2`, the result of one case
     * `x = a أو x = b` (or «مستحيلة»). The verifier checks every role the same way.
     */
    data class Solutions(val variable: String, val set: RealSet, val role: SetRole = SetRole.SOLUTIONS) : Statement {
        override fun text() = text(Lang.AR)
        override fun text(lang: Lang): String {
            val v = variable
            val values = (set as? RealSet.Finite)?.values
            return when (role) {
                SetRole.SOLUTIONS -> "S = " + set.text()
                SetRole.DOMAIN -> "D = " + set.text()
                SetRole.FORBIDDEN -> when {
                    values != null -> values.joinToString(Joiners.and(lang)) { "$v ≠ " + ExprPrinter.unicode(it) }
                    set == RealSet.Empty -> "$v ∈ ℝ"
                    else -> "$v ∉ " + set.text()
                }
                SetRole.VALUES -> when {
                    values == null -> if (set == RealSet.Empty) Joiners.impossible(lang) else "$v ∈ " + set.text()
                    values.size == 1 -> "$v = " + ExprPrinter.unicode(values[0])
                    else -> values.withIndex().joinToString(Joiners.and(lang)) { (i, x) ->
                        v + Joiners.subscript(i + 1) + " = " + ExprPrinter.unicode(x)
                    }
                }
                SetRole.BRANCH -> when {
                    values != null -> values.joinToString(Joiners.or(lang)) { "$v = " + ExprPrinter.unicode(it) }
                    set == RealSet.Empty -> Joiners.impossible(lang)
                    set == RealSet.All -> Joiners.always(lang, v)
                    else -> "$v ∈ " + set.text()
                }
            }
        }
    }

    /** Solutions of a system: each map is one solution (`x = 1, y = 2`); empty list = no solution. */
    data class Points(val variables: List<String>, val points: List<Map<String, Expr>>, val infinite: Boolean = false) : Statement {
        /** The solutions as tuples, `(1, 2)`; `∞` for infinitely many, empty for none. */
        fun tuples(lang: Lang = Lang.AR): String = if (infinite) {
            "∞"
        } else {
            points.joinToString(Joiners.and(lang)) { p -> variables.joinToString(", ", "(", ")") { ExprPrinter.unicode(p.getValue(it)) } }
        }

        override fun text() = text(Lang.AR)
        override fun text(lang: Lang) = when {
            // Not "∞": the set of solutions is not a number (review round 2, mn-04).
            infinite -> if (lang == Lang.AR) "للجملة عدد غير منتهٍ من الحلول" else "infinitely many solutions"
            points.isEmpty() -> "S = ∅"
            else -> "S = {" + tuples(lang) + "}"
        }
    }

    /**
     * A table shown as one step (جدول الإشارات): the [variable], the [points] in increasing order, then the rows,
     * the result row last. Each row has a label and its cells: interval signs (`+`, `−`) alternating with the marks
     * under the points (empty, `0`, or `‖` for a forbidden value), so a row has `2 · points + 1` cells.
     */
    data class Table(val variable: String, val points: List<Expr>, val rows: List<Row>) : Statement {
        data class Row(val label: Expr, val cells: List<String>)

        override fun text(): String {
            val head = (listOf(variable, "−∞") + points.map { ExprPrinter.unicode(it) } + "+∞").joinToString("  ")
            val lines = rows.map { r -> ExprPrinter.unicode(r.label) + " : " + r.cells.joinToString("  ") { it.ifEmpty { "|" } } }
            return (listOf(head) + lines).joinToString("\n")
        }
    }
}

/** What a [Statement.Solutions] stands for; only [SOLUTIONS] is the answer and is written with `S`. */
enum class SetRole {
    /** The solution set of the problem: `S = …`. */
    SOLUTIONS,

    /** مجموعة التعريف: `D = …`. */
    DOMAIN,

    /** The forbidden values (القيم الممنوعة): `x ≠ a ، x ≠ b`. */
    FORBIDDEN,

    /** Roots of an auxiliary unknown (`t = eˣ`): `t₁ = 1 ، t₂ = 2`. */
    VALUES,

    /** The result of one case of a split: `x = a أو x = b`, or «مستحيلة» when it has no solution. */
    BRANCH
}

/** Words and joiners of statements in each language. */
internal object Joiners {
    fun or(lang: Lang) = if (lang == Lang.AR) " أو " else " or "
    fun and(lang: Lang) = if (lang == Lang.AR) " ، " else ", "
    fun impossible(lang: Lang) = if (lang == Lang.AR) "مستحيلة" else "no solution"
    fun always(lang: Lang, v: String) = if (lang == Lang.AR) "محققة أيًّا كان $v" else "true for every $v"
    fun subscript(n: Int) = n.toString().map { "₀₁₂₃₄₅₆₇₈₉"[it - '0'] }.joinToString("")

    /** `a < M` and `M < b` (in any order, any way round) as `a < M < b`; null when the relations are not two such bounds. */
    fun chain(rs: List<Statement.Relation>): String? {
        if (rs.size != 2) return null
        data class B(val middle: Expr, val bound: Expr, val strict: Boolean, val lower: Boolean)
        fun read(r: Statement.Relation): B? {
            val strict = r.op == RelOp.LT || r.op == RelOp.GT
            val less = r.op == RelOp.LT || r.op == RelOp.LE
            if (r.op !in setOf(RelOp.LT, RelOp.LE, RelOp.GT, RelOp.GE)) return null
            val lv = r.lhs.variables().isNotEmpty()
            val rv = r.rhs.variables().isNotEmpty()
            return when {
                lv && !rv -> B(r.lhs, r.rhs, strict, lower = !less)
                rv && !lv -> B(r.rhs, r.lhs, strict, lower = less)
                else -> null
            }
        }
        val a = read(rs[0]) ?: return null
        val b = read(rs[1]) ?: return null
        if (a.middle != b.middle || a.lower == b.lower) return null
        val lo = if (a.lower) a else b
        val hi = if (a.lower) b else a
        val op = { x: B -> if (x.strict) " < " else " ≤ " }
        return ExprPrinter.unicode(lo.bound) + op(lo) + ExprPrinter.unicode(lo.middle) + op(hi) + ExprPrinter.unicode(hi.bound)
    }
}

/**
 * How a step changes its statement, so that [com.ahmadmol.enmath.core.math.verify.StepVerifier] can check it
 * without trusting the solver. A step with no transform must be a [Rewrite] (each side equivalent).
 */
sealed interface Transform {
    /** Same statement written differently: every side is equivalent. */
    data object Rewrite : Transform

    /** Add [term] to both sides. */
    data class AddBoth(val term: Expr) : Transform

    /** Multiply both sides by a non-zero constant (flips an inequality when negative). */
    data class MultiplyBoth(val factor: Expr) : Transform

    /** Apply an injective function (ln, exp, a power with odd exponent, …) to both sides, on the stated domain. */
    data class ApplyBoth(val function: String) : Transform

    /** `A·B = 0` → `A = 0 or B = 0`. */
    data object ZeroProduct : Transform

    /** Introduce `name = definition` (t = x², t = e^x); the step's after-statement is in the new variable. */
    data class Substitute(val name: String, val definition: Expr) : Transform

    /** Final answer of the problem; verified by substitution or by sampling (inequalities). */
    data object Conclude : Transform

    /** Rule-specific step that the verifier checks by recomputation (derivative rules, limits, primitives). */
    data class Recompute(val operation: String) : Transform
}

/**
 * One step: `(ruleId, before, after, explanationKey)` from the E03 script. [explanation] is a key with arguments,
 * rendered in Arabic or English from `messages_*.properties`.
 */
data class Step(
    val ruleId: String,
    val before: Statement,
    val after: Statement,
    val explanation: Message,
    val transform: Transform = Transform.Rewrite
)

/** Result of a solver or calculus operation. A solver never returns a step that failed verification. */
sealed interface Outcome<out T> {
    data class Solved<T>(val value: T, val steps: List<Step>, val method: String) : Outcome<T>

    /** Out of the declared scope or failed verification. [reason] is shown; [log] is internal only. */
    data class Unsupported(val reason: Message, val log: String = "") : Outcome<Nothing>
}
