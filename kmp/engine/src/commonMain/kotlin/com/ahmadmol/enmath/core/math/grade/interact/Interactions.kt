package com.ahmadmol.enmath.core.math.grade.interact

import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.FormContext
import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.math.grade.Forms
import com.ahmadmol.enmath.core.math.grade.GradeResult
import com.ahmadmol.enmath.core.math.grade.GradeVerdict
import com.ahmadmol.enmath.core.math.grade.Grader
import com.ahmadmol.enmath.core.math.grade.ItemResult
import com.ahmadmol.enmath.core.math.grade.Reading
import com.ahmadmol.enmath.core.math.grade.SetCompare
import com.ahmadmol.enmath.core.math.grade.SetRelation
import com.ahmadmol.enmath.core.math.grade.StudentInput
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import java.math.BigInteger
import kotlin.math.abs

/** Overall verdict from per-item verdicts: all right → CORRECT (or CORRECT_BUT_FORM), some right → PARTIAL. */
internal fun combine(items: List<ItemResult>, partialKey: String): GradeResult {
    val score = if (items.isEmpty()) 0.0 else items.sumOf { if (it.verdict.accepted) 1.0 else 0.0 } / items.size
    val form = items.firstOrNull { it.verdict == GradeVerdict.CORRECT_BUT_FORM }
    return when {
        items.isNotEmpty() &&
            items.all {
                it.verdict == GradeVerdict.CORRECT
            } -> GradeResult(GradeVerdict.CORRECT, Message("grade.correct"), items = items)
        items.isNotEmpty() &&
            items.all {
                it.verdict.accepted
            } -> GradeResult(GradeVerdict.CORRECT_BUT_FORM, form!!.feedback, items = items)
        score > 0 -> GradeResult(GradeVerdict.PARTIAL, Message(partialKey), score = score, items = items)
        else -> GradeResult(GradeVerdict.INCORRECT, Message("grade.incorrect.plain"), items = items)
    }
}

/**
 * `fill_blanks` and `table_fill` (§6.1 #4, #17): every cell graded by its own spec (equivalence per cell).
 * An unreadable or ambiguous cell makes the whole answer UNREADABLE / CLARIFY so the student fixes it first.
 */
class Cells(val specs: List<AnswerSpec>) {
    fun check(answers: List<String>): GradeResult {
        val results = specs.mapIndexed { i, s ->
            val a = answers.getOrNull(i)
            if (a.isNullOrBlank()) GradeResult(GradeVerdict.INCORRECT, Message("grade.cells.empty")) else Grader.check(s, a)
        }
        val items = results.mapIndexed { i, r -> ItemResult(i, r.verdict, r.feedback, r.misconception) }
        results.firstOrNull {
            it.verdict == GradeVerdict.UNREADABLE || it.verdict == GradeVerdict.CLARIFY
        }?.let { return it.copy(items = items) }
        return combine(items, "grade.cells.partial")
    }

    companion object {
        /** A table of values of [function] at [inputs]: each cell expects the exact value f(xᵢ). */
        fun table(function: String, inputs: List<String>, variable: String = "x", forms: List<FormPolicy> = emptyList()): Cells {
            val f = StudentInput.exprOrNull(StudentInput.trusted(function)) ?: throw IllegalArgumentException("Bad function $function")
            return Cells(
                inputs.map { x ->
                    val v = Simplifier.simplify(f.substitute(variable, StudentInput.exprOrNull(StudentInput.trusted(x))!!))
                    AnswerSpec.Number(ExprPrinter.ascii(v), forms = forms)
                }
            )
        }
    }
}

private fun valueOf(text: String): BigDecimal =
    Evaluator.eval(StudentInput.exprOrNull(StudentInput.trusted(text)) ?: throw IllegalArgumentException("Not a number: $text"))

/** `number_line` (§6.1 #8): a point placed within [tolerance] of the expected value. */
class NumberLinePoint(val expected: String, val tolerance: Double) {
    fun check(position: Double): GradeResult {
        val e = valueOf(expected).toDouble()
        return if (abs(position - e) <= tolerance) {
            GradeResult(GradeVerdict.CORRECT, Message("grade.correct"))
        } else if (abs(position + e) <= tolerance && abs(e) > tolerance) {
            GradeResult(GradeVerdict.INCORRECT, MisconceptionId.SIGN.hint(), misconception = MisconceptionId.SIGN)
        } else {
            GradeResult(GradeVerdict.INCORRECT, Message("grade.placement.off"))
        }
    }
}

/** An interval drawn on a number line; a null end is infinite. */
data class DrawnInterval(val low: Double?, val lowClosed: Boolean, val high: Double?, val highClosed: Boolean)

/**
 * `number_line` for sets: drawn intervals and dots are snapped to the expected endpoints within [tolerance], then
 * compared exactly. Right pieces with a wrong bracket (open/closed dot) are PARTIAL.
 */
class NumberLineSet(val expected: String, val tolerance: Double, val variable: String = "x") {
    private val set: RealSet =
        StudentInput.set(StudentInput.trusted(expected), variable) ?: throw IllegalArgumentException("Not a set: $expected")

    private fun ends(): List<Expr> = when (val s = set) {
        is RealSet.Finite -> s.values
        is RealSet.Union ->
            s.points +
                s.intervals.flatMap { listOfNotNull((it.low as? Bound.Finite)?.value, (it.high as? Bound.Finite)?.value) }
        else -> emptyList()
    }

    private fun snap(x: Double): Expr =
        ends().firstOrNull { abs(Evaluator.eval(it).toDouble() - x) <= tolerance } ?: Expr.Num(Rational.of(BigDecimal(x.toString())))

    fun check(drawn: List<DrawnInterval>, dots: List<Double> = emptyList()): GradeResult {
        val intervals = drawn.map {
            Interval(
                it.low?.let { l -> Bound.Finite(snap(l), it.lowClosed) } ?: Bound.NegInf,
                it.high?.let { h -> Bound.Finite(snap(h), it.highClosed) } ?: Bound.PosInf
            )
        }
        val points = dots.map(::snap)
        val student: RealSet = when {
            intervals.isEmpty() && points.isEmpty() -> RealSet.Empty
            intervals.isEmpty() -> RealSet.Finite(points)
            else -> RealSet.Union(intervals, points)
        }
        return when (SetCompare.compare(student, set)) {
            SetRelation.EQUAL -> GradeResult(GradeVerdict.CORRECT, Message("grade.correct"))
            SetRelation.ENDPOINTS_ONLY -> GradeResult(GradeVerdict.PARTIAL, Message("grade.set.endpoints"), score = 0.5)
            else -> GradeResult(GradeVerdict.INCORRECT, Message("grade.placement.off"), interpretation = student.text())
        }
    }
}

/** `plot_points` (§6.1 #9): every expected point plotted within [tolerance] on each axis, in any order. */
class PlotPoints(val expected: List<String>, val tolerance: Double) {
    private val targets: List<Pair<Double, Double>> = expected.map { t ->
        val n = StudentInput.trusted(t) as? com.ahmadmol.enmath.core.math.ast.TupleNode ?: throw IllegalArgumentException("Not a point: $t")
        require(n.items.size == 2) { "Not a point: $t" }
        val (x, y) = n.items.map { Evaluator.eval(StudentInput.exprOrNull(it)!!).toDouble() }
        x to y
    }

    private fun near(a: Pair<Double, Double>, b: Pair<Double, Double>) =
        abs(a.first - b.first) <= tolerance && abs(a.second - b.second) <= tolerance

    fun check(points: List<Pair<Double, Double>>): GradeResult {
        val used = BooleanArray(targets.size)
        var swapped = false
        val items = points.mapIndexed { i, p ->
            val j = targets.indices.firstOrNull { !used[it] && near(p, targets[it]) }
            if (j != null) {
                used[j] = true
                ItemResult(i, GradeVerdict.CORRECT, Message("grade.correct"))
            } else {
                val swap = targets.any { near(p.second to p.first, it) && !near(p, it) }
                if (swap) swapped = true
                ItemResult(
                    i,
                    GradeVerdict.INCORRECT,
                    if (swap) MisconceptionId.COORDINATE_SWAP.hint() else Message("grade.placement.off"),
                    if (swap) MisconceptionId.COORDINATE_SWAP else null
                )
            }
        }
        val hits = used.count { it }
        val score = hits.toDouble() / maxOf(targets.size, points.size)
        val r = when {
            hits == targets.size && points.size == targets.size -> GradeResult(
                GradeVerdict.CORRECT,
                Message("grade.correct"),
                items = items
            )
            hits > 0 -> GradeResult(GradeVerdict.PARTIAL, Message("grade.placement.partial"), score = score, items = items)
            else -> GradeResult(GradeVerdict.INCORRECT, Message("grade.placement.off"), items = items)
        }
        return if (swapped && r.verdict != GradeVerdict.CORRECT) {
            r.copy(misconception = MisconceptionId.COORDINATE_SWAP, feedback = MisconceptionId.COORDINATE_SWAP.hint())
        } else {
            r
        }
    }
}

/** `graph_manipulate` (§6.1 #10): the parameters of the drawn line or curve within [tolerance] of the expected ones. */
class GraphManipulate(val expected: Map<String, String>, val tolerance: Double) {
    private val targets = expected.mapValues { valueOf(it.value).toDouble() }

    fun check(params: Map<String, Double>): GradeResult {
        val items = targets.entries.mapIndexed { i, (k, v) ->
            val ok = params[k]?.let { abs(it - v) <= tolerance } == true
            ItemResult(
                i,
                if (ok) GradeVerdict.CORRECT else GradeVerdict.INCORRECT,
                Message(
                    if (ok) "grade.correct" else "grade.graph.parameter",
                    mapOf(
                        "name" to k
                    )
                )
            )
        }
        return combine(items, "grade.graph.partial")
    }
}

/**
 * `fraction_model` (§6.1 #11): [shaded] of [parts] equal parts must represent [expected]. With [requireReduced] a
 * model of an equivalent non-reduced fraction is CORRECT_BUT_FORM.
 */
class FractionModel(val expected: String, val requireReduced: Boolean = false) {
    private val target: Rational =
        (Simplifier.simplify(StudentInput.exprOrNull(StudentInput.trusted(expected))!!) as? Expr.Num)?.value
            ?: throw IllegalArgumentException("Not a fraction: $expected")

    fun check(shaded: Int, parts: Int): GradeResult {
        require(parts > 0 && shaded in 0..parts)
        val v = Rational.of(shaded.toLong(), parts.toLong())
        return when {
            v == target && requireReduced && BigInteger.valueOf(shaded.toLong()).gcd(BigInteger.valueOf(parts.toLong())) > BigInteger.ONE ->
                GradeResult(GradeVerdict.CORRECT_BUT_FORM, FormPolicy.ReducedFraction.message(), unmetForm = FormPolicy.ReducedFraction)
            v == target -> GradeResult(GradeVerdict.CORRECT, Message("grade.correct"))
            shaded > 0 && Rational.of(parts.toLong(), shaded.toLong()) == target ->
                GradeResult(GradeVerdict.INCORRECT, MisconceptionId.RECIPROCAL.hint(), misconception = MisconceptionId.RECIPROCAL)
            Rational.of(
                (parts - shaded).toLong(),
                parts.toLong()
            ) == target -> GradeResult(GradeVerdict.INCORRECT, Message("grade.fraction.complement"))
            else -> GradeResult(GradeVerdict.INCORRECT, Message("grade.fraction.wrong", mapOf("value" to "$shaded/$parts")))
        }
    }
}

enum class BalanceOp { ADD, SUBTRACT, MULTIPLY, DIVIDE }

/** One move on the balance: the operation done to both sides and the equation the student says results. */
data class BalanceMove(val op: BalanceOp, val operand: String, val result: String)

/**
 * `balance` (§6.1 #12): after each operation on both sides, the new equation must be exactly the old one with the
 * operation applied (checked by [StepVerifier] with AddBoth / MultiplyBoth: no multiplying by 0 or by an expression
 * in the unknown). CORRECT when the last equation isolates the unknown with the right solution.
 */
class Balance(val start: String, val variable: String = "x") {
    fun check(moves: List<BalanceMove>): GradeResult {
        var prev =
            StudentInput.statement(StudentInput.trusted(start)) as? Statement.Relation
                ?: throw IllegalArgumentException("Not an equation: $start")
        val first = prev
        val items = ArrayList<ItemResult>()
        var lastNode: com.ahmadmol.enmath.core.math.ast.Node? = null
        for ((i, m) in moves.withIndex()) {
            val n = (i + 1).toString()
            val k = when (val r = StudentInput.read(m.operand)) {
                is Reading.Bad -> return r.result.copy(items = items)
                is Reading.Ok -> StudentInput.exprOrNull(r.node)
                    ?: return GradeResult(GradeVerdict.UNREADABLE, Message("grade.expect.expression"), items = items)
            }
            val read = when (val r = StudentInput.read(m.result)) {
                is Reading.Bad -> return r.result.copy(items = items)
                is Reading.Ok -> r
            }
            val next = StudentInput.statement(read.node) as? Statement.Relation
                ?: return GradeResult(GradeVerdict.INCORRECT, Message("grade.expect.relation"), items = items)
            val kc = Simplifier.simplify(k)
            if ((m.op == BalanceOp.DIVIDE || m.op == BalanceOp.MULTIPLY) && kc == Expr.ZERO) {
                val msg = Message("grade.balance.zero")
                return GradeResult(GradeVerdict.INCORRECT, msg, items = items + ItemResult(i, GradeVerdict.INCORRECT, msg))
            }
            if ((m.op == BalanceOp.DIVIDE || m.op == BalanceOp.MULTIPLY) && kc.variables().isNotEmpty()) {
                val msg = Message("grade.balance.variable_factor")
                return GradeResult(GradeVerdict.INCORRECT, msg, items = items + ItemResult(i, GradeVerdict.INCORRECT, msg))
            }
            val transform = when (m.op) {
                BalanceOp.ADD -> Transform.AddBoth(kc)
                BalanceOp.SUBTRACT -> Transform.AddBoth(Simplifier.neg(kc))
                BalanceOp.MULTIPLY -> Transform.MultiplyBoth(kc)
                BalanceOp.DIVIDE -> Transform.MultiplyBoth(Simplifier.div(Expr.ONE, kc))
            }
            val problem = StepVerifier.verify(Step("grade.balance", prev, next, Message("grade.check"), transform))
            if (problem != null) {
                val msg = Message("grade.balance.invalid", mapOf("move" to n))
                return GradeResult(GradeVerdict.INCORRECT, msg, items = items + ItemResult(i, GradeVerdict.INCORRECT, msg))
            }
            items += ItemResult(i, GradeVerdict.CORRECT, Message("grade.steps.valid"))
            prev = next
            lastNode = read.node
        }
        val solved = lastNode != null && Forms.meets(FormPolicy.Solved, lastNode, FormContext(variable = variable))
        val set = lastNode?.let { StudentInput.set(it, variable) }
        return if (solved && set != null && Grader.concludes(first, variable, set)) {
            GradeResult(GradeVerdict.CORRECT, Message("grade.correct"), items = items)
        } else {
            GradeResult(GradeVerdict.PARTIAL, Message("grade.balance.unfinished"), score = 0.5, items = items)
        }
    }
}

/** `match_pairs` (§6.1 #6): exact pairs; one item per left element. */
class MatchPairs(val correct: Map<String, String>) {
    fun check(pairs: Map<String, String>): GradeResult = exact(correct, pairs, "grade.match.partial")
}

/** `categorize` (§6.1 #7): each item in its category; exact matching. */
class Categorize(val correct: Map<String, String>) {
    fun check(assignment: Map<String, String>): GradeResult = exact(correct, assignment, "grade.categorize.partial")
}

private fun exact(correct: Map<String, String>, given: Map<String, String>, partialKey: String): GradeResult {
    val items = correct.entries.mapIndexed { i, (k, v) ->
        val ok = given[k] == v
        ItemResult(
            i,
            if (ok) GradeVerdict.CORRECT else GradeVerdict.INCORRECT,
            Message(
                if (ok) "grade.correct" else "grade.match.item",
                mapOf(
                    "item" to k
                )
            )
        )
    }
    return combine(items, partialKey)
}
