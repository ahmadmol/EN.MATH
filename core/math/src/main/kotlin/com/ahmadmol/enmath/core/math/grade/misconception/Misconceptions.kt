package com.ahmadmol.enmath.core.math.grade.misconception

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.equivalence.Method
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.grade.SetCompare
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statements
import com.ahmadmol.enmath.core.model.StudyStage

/**
 * Identifier of a common error. Content may refer to these codes (`feedback: {"MISC-SIGN": …}`) and may register
 * its own detectors with new codes. The default hint is `grade.misc.<code>` in the `grade` bundle.
 */
@JvmInline
value class MisconceptionId(val code: String) {
    val hintKey: String get() = "grade.misc." + code.removePrefix("MISC-").lowercase().replace('-', '_')

    fun hint(): Message = Message(hintKey)

    override fun toString() = code

    companion object {
        val SIGN = MisconceptionId("MISC-SIGN")
        val SQUARE_OF_SUM = MisconceptionId("MISC-SQUARE-SUM")
        val ROOT_OF_SUM = MisconceptionId("MISC-ROOT-SUM")
        val POWER_OF_SUM = MisconceptionId("MISC-POWER-SUM")
        val CANCEL_TERMS = MisconceptionId("MISC-CANCEL-TERMS")
        val INEQUALITY_FLIP = MisconceptionId("MISC-INEQ-FLIP")
        val PLUS_MINUS = MisconceptionId("MISC-PLUS-MINUS")
        val DISCRIMINANT_SIGN = MisconceptionId("MISC-DISCRIMINANT")
        val QUADRATIC_FORMULA_SIGN = MisconceptionId("MISC-QF-SIGN")

        /**
         * Wrong denominator in the quadratic formula (owner-approved 2026-12-10): the whole numerator over `a`, or only
         * `√Δ` over `2a`. Detected on solution-set answers to `ax² + bx + c = 0` with `b ≠ 0`
         * ([QuadraticFormula.DENOMINATOR]); hint `grade.misc.qf_denom`.
         */
        val QUADRATIC_FORMULA_DENOMINATOR = MisconceptionId("MISC-QF-DENOM")
        val RECIPROCAL = MisconceptionId("MISC-RECIPROCAL")
        val FRACTION_ADD_ACROSS = MisconceptionId("MISC-FRAC-ADD")
        val ROUNDING = MisconceptionId("MISC-ROUNDING")

        /**
         * Swapped coordinates, `(y, x)` for `(x, y)` (owner-approved 2026-12-10). Detected by the point grader (any
         * notation, with its tolerance, two coordinates that differ) and by `plot_points`; hint `grade.misc.coord_swap`.
         */
        val COORDINATE_SWAP = MisconceptionId("MISC-COORD-SWAP")
    }
}

/**
 * Everything a detector may look at. Detectors apply a wrong rule to the [problem] (or to the expected answer) and
 * ask whether the student's answer equals the result, and differs from the right answer.
 */
class DetectionContext(
    /** The question's expression or relation, when the content gives it. */
    val problem: Node?,
    /** The reference answer as written in content. */
    val expectedNode: Node?,
    /** Reference answer as an expression (expression and number answers). */
    val expected: Expr?,
    /** Reference answer as a set (solution-set answers). */
    val expectedSet: RealSet?,
    val student: Node,
    val studentExpr: Expr?,
    val studentSet: RealSet?,
    val variable: String = "x",
    val domain: Map<String, VarRange> = emptyMap(),
    /** True when the question itself accepts an approximation (a tolerance or decimal places). */
    val approximationAllowed: Boolean = false,
    /** The student's study stage, when known: hints naming a method outside that stage's curriculum are replaced. */
    val stage: StudyStage? = null
) {
    /** True when the student's expression equals [candidate], and [candidate] is not the right answer. */
    fun studentIs(candidate: Expr): Boolean {
        val s = studentExpr ?: return false
        val r = Equivalence.check(s, candidate, domain)
        if (!r.isEquivalent || r.method == Method.NONE) return false
        val e = expected ?: return true
        return !Equivalence.check(candidate, e, domain).isEquivalent
    }

    /** True when the student's set equals [candidate], and [candidate] is not the right set. */
    fun studentIsSet(candidate: RealSet): Boolean {
        val s = studentSet ?: return false
        if (!SetCompare.equal(s, candidate)) return false
        val e = expectedSet ?: return true
        return !SetCompare.equal(candidate, e)
    }

    /** The problem when it is a single relation (`−2x > 4`, `x² − 5x + 6 = 0`). */
    val problemRelation: Statement.Relation? by lazy {
        (problem as? RelationNode)?.let { runCatching { Statements.relation(it) as? Statement.Relation }.getOrNull() }
    }

    /** The problem as a polynomial L − R in [variable], when it is a polynomial relation. */
    val problemPoly: UPoly? by lazy {
        problemRelation?.let { runCatching { UPoly.from(Simplifier.simplify(it.difference), variable) }.getOrNull() }
    }

    /** The problem when it is an expression (simplify, expand, compute…). */
    val problemExpressionNode: Node? get() = problem?.takeIf { it !is RelationNode && runCatching { ExprBuilder.build(it) }.isSuccess }
}

/** A pluggable detector of one common error. */
interface MisconceptionDetector {
    val id: MisconceptionId

    /** Message shown to the student; defaults to the id's hint in the `grade` bundle. */
    val hint: Message get() = id.hint()

    /**
     * The hint for this answer: [hint] unless the detector words it after what it saw (rule STAGE-HINTS: no hint names
     * a method outside the curriculum of [DetectionContext.stage]).
     */
    fun hintFor(ctx: DetectionContext): Message = hint

    fun detect(ctx: DetectionContext): Boolean
}

/**
 * Registry of detectors, tried in order (specific rules before the generic sign error). Feature code or content
 * packs may [register] more; the first detector that recognises the answer wins.
 */
object Misconceptions {
    private val detectors = ArrayList<MisconceptionDetector>(Detectors.DEFAULT)

    fun all(): List<MisconceptionDetector> = synchronized(detectors) { detectors.toList() }

    fun register(detector: MisconceptionDetector, first: Boolean = false) {
        synchronized(detectors) { if (first) detectors.add(0, detector) else detectors.add(detector) }
    }

    fun unregister(id: MisconceptionId) {
        synchronized(detectors) { detectors.removeAll { it.id == id } }
    }

    /** First detector that recognises the student's answer, or null. A failing detector is skipped. */
    fun detect(ctx: DetectionContext): MisconceptionDetector? = all().firstOrNull { d ->
        try {
            d.detect(ctx)
        } catch (_: RuntimeException) {
            false
        }
    }
}
