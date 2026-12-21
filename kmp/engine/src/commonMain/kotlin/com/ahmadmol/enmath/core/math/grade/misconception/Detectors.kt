package com.ahmadmol.enmath.core.math.grade.misconception

import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.Span
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.grade.Nodes
import com.ahmadmol.enmath.core.math.grade.SetCompare
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.model.StudyStage
import java.math.BigDecimal
import java.math.RoundingMode

/** Builds syntax nodes for wrong-rule variants; every new node carries the span of the rewritten site. */
internal class NodeBuilder(private val span: Span) {
    fun num(k: Int): Node = if (k < 0) NegNode(num(-k), span) else NumberNode(k.toString(), Rational.of(k), false, span)

    fun g(n: Node): Node = if (n is GroupNode || n is NumberNode || n is VarNode) n else GroupNode(n, '(', span)

    fun bin(op: BinOp, a: Node, b: Node): Node = BinaryNode(op, g(a), g(b), span)

    fun sum(ts: List<Pair<Boolean, Node>>): Node {
        if (ts.isEmpty()) return num(0)
        val (n0, t0) = ts.first()
        var acc: Node = if (n0) NegNode(g(t0), span) else g(t0)
        for ((neg, t) in ts.drop(1)) acc = BinaryNode(if (neg) BinOp.SUB else BinOp.ADD, acc, g(t), span)
        return acc
    }

    fun root(radicand: Node, index: Int?): Node = RootNode(g(radicand), index, span)
}

/** A wrong rule applied to the problem's expression (or to the expected answer when no problem is given). */
internal abstract class RewriteDetector(override val id: MisconceptionId) : MisconceptionDetector {
    /** Wrong results of applying the rule at [n]; empty when the rule does not apply there. */
    abstract fun rewrite(n: Node): List<Node>

    override fun detect(ctx: DetectionContext): Boolean {
        if (ctx.studentExpr == null) return false
        val source = ctx.problemExpressionNode ?: ctx.expectedNode ?: return false
        return Nodes.variants(source) { n -> rewrite(n) }.any { v ->
            val e = runCatching { ExprBuilder.build(v) }.getOrNull()
            e != null && ctx.studentIs(e)
        }
    }
}

private fun literal(n: Node): Rational? = (Nodes.strip(n) as? NumberNode)?.takeIf { !it.isDecimal }?.value

internal object SquareOfSum : RewriteDetector(MisconceptionId.SQUARE_OF_SUM) {
    override fun rewrite(n: Node): List<Node> {
        if (n !is BinaryNode || n.op != BinOp.POW || !Nodes.isSumGroup(n.left) || literal(n.right) != Rational.TWO) return emptyList()
        val b = NodeBuilder(n.span)
        val ts = Nodes.terms((n.left as GroupNode).inner)
        val keep = b.sum(ts.map { (neg, t) -> neg to b.bin(BinOp.POW, t, b.num(2)) })
        val plus = b.sum(ts.map { (_, t) -> false to b.bin(BinOp.POW, t, b.num(2)) })
        return listOf(keep, plus).distinct()
    }
}

internal object PowerOfSum : RewriteDetector(MisconceptionId.POWER_OF_SUM) {
    override fun rewrite(n: Node): List<Node> {
        if (n !is BinaryNode || n.op != BinOp.POW || !Nodes.isSumGroup(n.left)) return emptyList()
        val k = literal(n.right)?.toIntOrNull() ?: return emptyList()
        if (k < 3) return emptyList()
        val b = NodeBuilder(n.span)
        val ts = Nodes.terms((n.left as GroupNode).inner)
        return listOf(b.sum(ts.map { (neg, t) -> neg to b.bin(BinOp.POW, t, b.num(k)) }))
    }
}

internal object RootOfSum : RewriteDetector(MisconceptionId.ROOT_OF_SUM) {
    override fun rewrite(n: Node): List<Node> {
        if (n !is RootNode) return emptyList()
        val ts = Nodes.terms(Nodes.strip(n.radicand))
        if (ts.size < 2) return emptyList()
        val b = NodeBuilder(n.span)
        val roots = b.sum(ts.map { (neg, t) -> neg to b.root(t, n.index) })
        // √(a² + b²) → a + b
        val bases = b.sum(
            ts.map { (neg, t) ->
                val s = Nodes.strip(t)
                val base = if (n.index == null && s is BinaryNode && s.op == BinOp.POW && literal(s.right) == Rational.TWO) s.left else null
                neg to (base ?: b.root(t, n.index))
            }
        )
        return listOf(roots, bases).distinct()
    }
}

internal object FractionAddAcross : RewriteDetector(MisconceptionId.FRACTION_ADD_ACROSS) {
    override fun rewrite(n: Node): List<Node> {
        if (n !is BinaryNode || (n.op != BinOp.ADD && n.op != BinOp.SUB)) return emptyList()
        val ts = Nodes.terms(n).map { (neg, t) -> neg to Nodes.strip(t) }
        if (ts.size < 2 || ts.any { (_, t) -> t !is BinaryNode || t.op != BinOp.DIV }) return emptyList()
        val b = NodeBuilder(n.span)
        val num = b.sum(ts.map { (neg, t) -> neg to (t as BinaryNode).left })
        val den = b.sum(ts.map { (_, t) -> false to (t as BinaryNode).right })
        return listOf(b.bin(BinOp.DIV, num, den))
    }
}

internal object CancelTerms : RewriteDetector(MisconceptionId.CANCEL_TERMS) {
    private fun key(p: Pair<Boolean, Node>): Pair<Boolean, Expr>? =
        runCatching { p.first to Simplifier.simplify(ExprBuilder.build(p.second)) }.getOrNull()

    override fun rewrite(n: Node): List<Node> {
        if (n !is BinaryNode || n.op != BinOp.DIV) return emptyList()
        val nt = Nodes.terms(Nodes.strip(n.left))
        val dt = Nodes.terms(Nodes.strip(n.right))
        if (nt.size < 2 && dt.size < 2) return emptyList()
        val b = NodeBuilder(n.span)
        val out = ArrayList<Node>()
        // Cancelling a term that appears above and below: (x + 3)/(x + 5) → 3/5.
        for ((i, a) in nt.withIndex()) {
            val ka = key(a) ?: continue
            for ((j, d) in dt.withIndex()) {
                if (key(d) != ka) continue
                val numRest = nt.filterIndexed { k, _ -> k != i }
                val denRest = dt.filterIndexed { k, _ -> k != j }
                val num = if (numRest.isEmpty()) b.num(1) else b.sum(numRest)
                val den = if (denRest.isEmpty()) b.num(1) else b.sum(denRest)
                out += b.bin(BinOp.DIV, num, den)
            }
        }
        // Dividing only one term of the numerator: (2x + 4)/2 → x + 4.
        if (dt.size == 1 && nt.size >= 2) {
            val (dNeg, d) = dt[0]
            for (i in nt.indices) {
                out += b.sum(nt.mapIndexed { k, (neg, t) -> if (k == i) (neg != dNeg) to b.bin(BinOp.DIV, t, d) else neg to t })
            }
        }
        return out
    }
}

internal object Reciprocal : MisconceptionDetector {
    override val id = MisconceptionId.RECIPROCAL

    private fun rewrite(n: Node): List<Node> {
        if (n !is BinaryNode || n.op != BinOp.DIV) return emptyList()
        val r = Nodes.strip(n.right)
        if (r !is BinaryNode || r.op != BinOp.DIV) return emptyList()
        val b = NodeBuilder(n.span)
        val out = arrayListOf(b.bin(BinOp.MUL, n.left, r))
        val l = Nodes.strip(n.left)
        if (l is BinaryNode && l.op == BinOp.DIV) out += b.bin(BinOp.MUL, b.bin(BinOp.DIV, l.right, l.left), r)
        return out
    }

    private fun invertible(e: Expr): Boolean {
        val s = Simplifier.simplify(e)
        return s != Expr.ZERO && s != Expr.ONE && s != Expr.MINUS_ONE
    }

    override fun detect(ctx: DetectionContext): Boolean {
        val e = ctx.expected
        if (ctx.studentExpr != null) {
            if (e != null && invertible(e) && ctx.studentIs(Simplifier.div(Expr.ONE, Simplifier.simplify(e)))) return true
            val source = ctx.problemExpressionNode ?: return false
            return Nodes.variants(source, f = ::rewrite).any { v ->
                runCatching { ExprBuilder.build(v) }.getOrNull()?.let(ctx::studentIs) ==
                    true
            }
        }
        val values = ctx.expectedSet?.let(SetCompare::finiteValues) ?: return false
        if (values.isEmpty() || !values.all(::invertible)) return false
        return ctx.studentIsSet(RealSet.Finite(values.map { Simplifier.div(Expr.ONE, it) }))
    }
}

internal object Sign : MisconceptionDetector {
    override val id = MisconceptionId.SIGN

    /**
     * The default hint speaks of a minus sign before brackets; it is shown only when the problem has one. Otherwise
     * the hint asks to check the sign of each term or value (`−2x < −4` answered `x > −2`).
     */
    override fun hintFor(ctx: DetectionContext): Message {
        val source = ctx.problem ?: return Message("grade.misc.sign_plain")
        return if (Nodes.walk(source).any { rewrite(it).isNotEmpty() }) hint else Message("grade.misc.sign_plain")
    }

    /** `a − (b + c)` → `a − b + c`: the minus applied to the first term only. */
    private fun rewrite(n: Node): List<Node> {
        val b = NodeBuilder(n.span)
        fun firstOnly(inner: Node): List<Pair<Boolean, Node>> =
            Nodes.terms(inner).mapIndexed { i, (neg, t) -> if (i == 0) !neg to t else neg to t }
        return when {
            n is BinaryNode && n.op == BinOp.SUB && Nodes.isSumGroup(n.right) ->
                listOf(b.sum(listOf(false to n.left) + firstOnly((n.right as GroupNode).inner)))
            n is NegNode && Nodes.isSumGroup(n.operand) -> listOf(b.sum(firstOnly((n.operand as GroupNode).inner)))
            else -> emptyList()
        }
    }

    override fun detect(ctx: DetectionContext): Boolean {
        val e = ctx.expected
        if (ctx.studentExpr != null && e != null) {
            val c = Simplifier.simplify(e)
            val candidates = ArrayList<Expr>()
            candidates += Simplifier.neg(c)
            if (c is Expr.Add) {
                for (i in c.terms.indices) candidates += Simplifier.add(c.terms.mapIndexed { k, t -> if (k == i) Simplifier.neg(t) else t })
            }
            if (candidates.any(ctx::studentIs)) return true
            val source = ctx.problemExpressionNode ?: return false
            return Nodes.variants(source, f = ::rewrite).any { v ->
                runCatching { ExprBuilder.build(v) }.getOrNull()?.let(ctx::studentIs) ==
                    true
            }
        }
        val set = ctx.expectedSet ?: return false
        val values = SetCompare.finiteValues(set)
        if (values != null && values.isNotEmpty()) {
            if (ctx.studentIsSet(RealSet.Finite(values.map(Simplifier::neg)))) return true
            for (i in values.indices) {
                if (ctx.studentIsSet(RealSet.Finite(values.mapIndexed { k, v -> if (k == i) Simplifier.neg(v) else v }))) return true
            }
            return false
        }
        // Same direction, opposite boundary: x > 2 instead of x > −2.
        if (set is RealSet.Union && set.points.isEmpty()) {
            fun negate(b: Bound) = if (b is Bound.Finite) Bound.Finite(Simplifier.neg(b.value), b.closed) else b
            val mirrored = RealSet.Union(set.intervals.map { Interval(negate(it.low), negate(it.high)) })
            if (set.intervals.size == 1 && (set.intervals[0].low == Bound.NegInf || set.intervals[0].high == Bound.PosInf)) {
                return ctx.studentIsSet(mirrored)
            }
        }
        return false
    }
}

internal object InequalityFlip : MisconceptionDetector {
    override val id = MisconceptionId.INEQUALITY_FLIP

    private fun negativeCoefficient(side: Expr, v: String): Boolean {
        val c = Algebra.coefficients(Simplifier.simplify(side), v) ?: return false
        if (c.size != 2) return false
        val k = Evaluator.evalOrNull(c[1]) ?: return false
        return k.signum() < 0
    }

    override fun detect(ctx: DetectionContext): Boolean {
        val rel = ctx.problemRelation ?: return false
        if (rel.op !in setOf(RelOp.LT, RelOp.LE, RelOp.GT, RelOp.GE)) return false
        if (!negativeCoefficient(rel.lhs, ctx.variable) && !negativeCoefficient(rel.rhs, ctx.variable)) return false
        val set = ctx.expectedSet as? RealSet.Union ?: return false
        if (set.intervals.size != 1 || set.points.isNotEmpty()) return false
        val iv = set.intervals[0]
        val flipped = when {
            iv.low == Bound.NegInf && iv.high is Bound.Finite -> Interval(iv.high, Bound.PosInf)
            iv.high == Bound.PosInf && iv.low is Bound.Finite -> Interval(Bound.NegInf, iv.low)
            else -> return false
        }
        return ctx.studentIsSet(RealSet.Union(listOf(flipped)))
    }
}

internal object PlusMinus : MisconceptionDetector {
    override val id = MisconceptionId.PLUS_MINUS

    override fun detect(ctx: DetectionContext): Boolean {
        val exp = ctx.expectedSet?.let(SetCompare::finiteValues) ?: return false
        val st = ctx.studentSet?.let(SetCompare::finiteValues) ?: return false
        if (exp.size != 2 || st.size != 1) return false
        if (exp.none { SetCompare.equal(RealSet.Finite(listOf(it)), RealSet.Finite(st)) }) return false
        val opposite = Simplifier.simplify(Simplifier.add(exp[0], exp[1])) == Expr.ZERO
        return opposite || squareEqualsConstant(ctx)
    }

    /** `(…)² = k`: one side a square, the other free of the unknown (x − 1 = ±2 is where ± is forgotten). */
    private fun squareEqualsConstant(ctx: DetectionContext): Boolean {
        val rel = ctx.problem as? RelationNode ?: return false
        if (rel.ops != listOf(RelOp.EQ)) return false
        fun square(n: Node) = Nodes.strip(n).let { it is BinaryNode && it.op == BinOp.POW && literal(it.right) == Rational.TWO }
        fun free(n: Node) = Nodes.walk(n).none { it is VarNode && it.name == ctx.variable }
        val (l, r) = rel.operands
        return square(l) && free(r) || square(r) && free(l)
    }
}

/** Wrong quadratic formulas applied to `ax² + bx + c = 0`. */
internal class QuadraticFormula(
    override val id: MisconceptionId,
    /** Hint for a Grade 9 student, who solves by factoring and the zero-product property (rule STAGE-HINTS). */
    private val g9Hint: String,
    private val wrong: (Rational, Rational, Rational) -> List<List<Expr>>
) : MisconceptionDetector {
    override fun hintFor(ctx: DetectionContext): Message = if (ctx.stage == StudyStage.G9) Message(g9Hint) else hint

    override fun detect(ctx: DetectionContext): Boolean {
        val p = ctx.problemPoly ?: return false
        // With b = 0 (x² = k) the formula is not what students use; other detectors explain those answers.
        if (p.degree != 2 || p[1].isZero || ctx.studentSet == null) return false
        return wrong(p[2], p[1], p[0]).any { roots -> roots.isNotEmpty() && ctx.studentIsSet(RealSet.Finite(roots.distinct())) }
    }

    companion object {
        private fun sqrt(r: Rational): Expr? = if (r.signum < 0) null else Simplifier.pow(Expr.Num(r), Expr.HALF)

        /** (top ± √d)/den as exact values. */
        fun roots(top: Rational, d: Rational, den: Rational): List<Expr> {
            val s = sqrt(d) ?: return emptyList()
            val t = Expr.Num(top)
            val q = Expr.Num(den)
            return listOf(Simplifier.div(Simplifier.sub(t, s), q), Simplifier.div(Simplifier.add(t, s), q))
        }

        private val FOUR = Rational.of(4)

        val DISCRIMINANT = QuadraticFormula(MisconceptionId.DISCRIMINANT_SIGN, "grade.misc.check_roots_g9") { a, b, c ->
            if ((a * c).isZero) emptyList() else listOf(roots(-b, b * b + FOUR * a * c, Rational.TWO * a))
        }
        val SIGN_OF_B = QuadraticFormula(MisconceptionId.QUADRATIC_FORMULA_SIGN, "grade.misc.qf_sign_g9") { a, b, c ->
            if (b.isZero) emptyList() else listOf(roots(b, b * b - FOUR * a * c, Rational.TWO * a))
        }
        val DENOMINATOR = QuadraticFormula(MisconceptionId.QUADRATIC_FORMULA_DENOMINATOR, "grade.misc.check_roots_g9") { a, b, c ->
            val d = b * b - FOUR * a * c
            val partial = sqrt(d)?.let { s ->
                val q = Simplifier.div(s, Expr.Num(Rational.TWO * a))
                listOf(Simplifier.sub(Expr.Num(-b), q), Simplifier.add(Expr.Num(-b), q))
            } ?: emptyList()
            listOf(roots(-b, d, a), partial)
        }
    }
}

internal object Rounding : MisconceptionDetector {
    override val id = MisconceptionId.ROUNDING

    private fun maxPlaces(n: Node): Int = Nodes.walk(n).filterIsInstance<NumberNode>().maxOfOrNull { Nodes.places(it) } ?: 0

    /** The student's value is the exact value rounded, or cut, to the number of decimals they typed. */
    private fun close(s: Expr, e: Expr, places: Int): Boolean {
        if (s.variables().isNotEmpty() || e.variables().isNotEmpty()) return false
        if (Equivalence.check(s, e).isEquivalent) return false
        val sv = Evaluator.evalOrNull(s) ?: return false
        val ev = Evaluator.evalOrNull(e) ?: return false
        return listOf(RoundingMode.HALF_UP, RoundingMode.DOWN).any { ev.setScale(places, it).compareTo(sv) == 0 }
    }

    override fun detect(ctx: DetectionContext): Boolean {
        if (ctx.approximationAllowed || !Nodes.hasDecimal(ctx.student)) return false
        val places = maxPlaces(ctx.student)
        val s = ctx.studentExpr
        val e = ctx.expected
        if (s != null && e != null) return close(s, e, places)
        val sv = ctx.studentSet?.let(SetCompare::finiteValues) ?: return false
        val ev = ctx.expectedSet?.let(SetCompare::finiteValues) ?: return false
        if (sv.size != ev.size || sv.isEmpty()) return false
        val sortedS = sv.sortedBy { Evaluator.evalOrNull(it) ?: BigDecimal.ZERO }
        val sortedE = ev.sortedBy { Evaluator.evalOrNull(it) ?: BigDecimal.ZERO }
        return sortedS.zip(sortedE).all { (a, b) -> close(a, b, places) }
    }
}

internal object Detectors {
    val DEFAULT: List<MisconceptionDetector> by lazy {
        listOf(
            Rounding,
            InequalityFlip,
            PlusMinus,
            QuadraticFormula.DISCRIMINANT,
            QuadraticFormula.SIGN_OF_B,
            QuadraticFormula.DENOMINATOR,
            SquareOfSum,
            PowerOfSum,
            RootOfSum,
            FractionAddAcross,
            CancelTerms,
            Reciprocal,
            Sign
        )
    }
}
