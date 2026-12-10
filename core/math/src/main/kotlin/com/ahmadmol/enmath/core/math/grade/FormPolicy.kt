package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOp
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.NotAnExpressionException
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.poly.UPoly
import com.ahmadmol.enmath.core.math.sets.RealSet
import java.math.BigInteger

/**
 * Requested form of an answer (EDUCATIONAL_STRATEGY §6.3). Declared by the question, judged on the faithful syntax
 * tree by [Forms], after the value has been found correct.
 */
sealed class FormPolicy(val id: String) {
    data object AnyEquivalent : FormPolicy("any_equivalent")

    /** A single fraction in lowest terms with a positive denominator (`3/4`, `−2/5`, `7`); `2/4`, `0.75`, `6/8` are not. */
    data object ReducedFraction : FormPolicy("reduced_fraction")

    /** No square (cube) factor left under a root, no perfect power, like radicals combined: `2√3`, not `√12`. */
    data object SimplifiedRadical : FormPolicy("simplified_radical")

    /** No radical in a denominator: `√2/2`, not `1/√2`. */
    data object RationalizedDenominator : FormPolicy("rationalized_denominator")

    /** A product of irreducible factors over ℚ: `(x − 3)(x + 3)`, `2(x + 2)`; not `x² − 9` or `x(x² − 4)`. */
    data object Factored : FormPolicy("factored")

    /** No product or power of a bracketed sum left, like terms collected. */
    data object Expanded : FormPolicy("expanded")

    /** A decimal with exactly [places] digits after the point. */
    data class Decimal(val places: Int) : FormPolicy("decimal($places)")

    /** An integer written without a fraction or a decimal point. */
    data object IntegerForm : FormPolicy("integer")

    /** No decimal numbers: exact values (`1/3`, `√2`), not `0.33` or `1.41`. */
    data object Exact : FormPolicy("exact")

    /** A solution set written as intervals (and unions): `]1, 3]`, not `1 < x ≤ 3`. */
    data object IntervalNotation : FormPolicy("interval")

    /** A solution set written as a set: `S = {−1, 2}`, not `x = −1 or x = 2`. */
    data object SetNotation : FormPolicy("set")

    /** The variable is isolated (`x > 2`, `x = 3`, or a set); `2x > 4` is not finished. */
    data object Solved : FormPolicy("solved")

    /**
     * An antiderivative written with an arbitrary constant (`F + c`) when the question asks for all of them
     * ([AnswerSpec.Antiderivative.constantRequired]).
     */
    data object ArbitraryConstant : FormPolicy("constant")

    /**
     * Not a criterion content lists: the reason reported when the answer is the question copied back (rule
     * FORM-NOT-RESTATEMENT). The given expression is not "a correct answer in a different form" of a transformation
     * task, so it earns nothing.
     */
    data object NotRestatement : FormPolicy("not_restatement")

    /** Message key telling the student which form is asked for (`decimal_one` for one decimal place, mn-21). */
    val messageKey: String get() = "grade.form." + if (this is Decimal) (if (places == 1) "decimal_one" else "decimal") else id

    fun message(): Message = Message(messageKey, if (this is Decimal) mapOf("n" to places.toString()) else emptyMap())

    override fun toString() = id

    companion object {
        // Lazy: the objects below extend this class, so an eager list would be read while they are being created.
        private val SIMPLE by lazy {
            listOf(
                AnyEquivalent, ReducedFraction, SimplifiedRadical, RationalizedDenominator, Factored, Expanded,
                IntegerForm, Exact, IntervalNotation, SetNotation, Solved, ArbitraryConstant
            ).associateBy { it.id }
        }

        /** Reads a policy id as written in content: `reduced_fraction`, `decimal(2)`, … */
        fun parse(id: String): FormPolicy {
            val t = id.trim()
            SIMPLE[t]?.let { return it }
            Regex("decimal\\((\\d+)\\)").matchEntire(t)?.let { return Decimal(it.groupValues[1].toInt()) }
            throw IllegalArgumentException("Unknown form policy: $id")
        }
    }
}

/** What a form check may need to know about the expected answer. */
data class FormContext(val expectedSet: RealSet? = null, val variable: String = "x")

/** Form checks on the student's syntax tree. Each returns true when the form is met. */
object Forms {
    fun meets(policy: FormPolicy, node: Node, ctx: FormContext = FormContext()): Boolean = try {
        when (policy) {
            FormPolicy.AnyEquivalent -> true
            FormPolicy.ReducedFraction -> reducedFraction(node)
            FormPolicy.SimplifiedRadical -> simplifiedRadical(node)
            FormPolicy.RationalizedDenominator -> rationalized(node)
            FormPolicy.Factored -> factored(node)
            FormPolicy.Expanded -> expanded(node)
            is FormPolicy.Decimal -> decimal(node, policy.places)
            FormPolicy.IntegerForm -> Nodes.unsign(node).second.let { Nodes.isIntegerLiteral(it) }
            FormPolicy.Exact -> !Nodes.hasDecimal(node)
            FormPolicy.IntervalNotation -> intervalNotation(node, ctx)
            FormPolicy.SetNotation -> setish(setBody(node))
            FormPolicy.Solved -> solved(node, ctx.variable)
            FormPolicy.ArbitraryConstant -> Nodes.walk(node).any { it is VarNode && it.name in AnswerSpec.Antiderivative.CONSTANTS }
            FormPolicy.NotRestatement -> true
        }
    } catch (_: NotAnExpressionException) {
        false
    } catch (_: ArithmeticException) {
        false
    }

    /** First policy of [policies] that [node] does not meet, or null. */
    fun firstUnmet(policies: List<FormPolicy>, node: Node, ctx: FormContext = FormContext()): FormPolicy? =
        policies.firstOrNull { !meets(it, node, ctx) }

    // ---- fractions ----

    private fun reducedFraction(node: Node): Boolean {
        if (Nodes.hasDecimal(node)) return false
        val a = Nodes.unsign(node).second
        if (a is NumberNode) return true
        val divisions = Nodes.walk(node).filterIsInstance<BinaryNode>().filter { it.op == BinOp.DIV }.toList()
        if (!divisions.all(::fractionReduced)) return false
        val value = ExprBuilder.build(node)
        if (value.variables().isEmpty()) {
            // A number must be written as one fraction n/d, without a fraction inside a fraction.
            if (a !is BinaryNode || a.op != BinOp.DIV) return false
            val n = Nodes.unsign(a.left).second
            val d = Nodes.unsign(a.right).second
            return Nodes.isIntegerLiteral(n) && Nodes.isIntegerLiteral(d)
        }
        return true
    }

    private fun fractionReduced(d: BinaryNode): Boolean {
        val (_, num) = Nodes.unsign(d.left)
        val (denNeg, den) = Nodes.unsign(d.right)
        if (num is NumberNode && den is NumberNode && !num.isDecimal && !den.isDecimal) {
            if (denNeg) return false
            val n = num.value.num
            val m = den.value.num
            return m > BigInteger.ONE && n.gcd(m) == BigInteger.ONE
        }
        val l = Simplifier.simplify(ExprBuilder.build(d.left))
        val r = Simplifier.simplify(ExprBuilder.build(d.right))
        if (r is Expr.Num && r.value.isOne) return false
        val vars = l.variables() + r.variables()
        if (vars.size != 1) return true
        val v = vars.first()
        val pl = UPoly.from(l, v) ?: return true
        val pr = UPoly.from(r, v) ?: return true
        if (pl.isZero || pr.isZero) return true
        if (pl.gcd(pr).degree > 0) return false
        return integerContent(pl.c + pr.c) == BigInteger.ONE
    }

    /** gcd of integer coefficients, or 1 when a coefficient is not an integer. */
    private fun integerContent(cs: List<Rational>): BigInteger {
        if (cs.any { !it.isInteger }) return BigInteger.ONE
        return cs.filter { !it.isZero }.fold(BigInteger.ZERO) { g, c -> g.gcd(c.num) }.let { if (it.signum() == 0) BigInteger.ONE else it }
    }

    // ---- radicals ----

    private fun simplifiedRadical(node: Node): Boolean {
        for (r in Nodes.walk(node).filterIsInstance<RootNode>()) {
            val k = r.index ?: 2
            if (Nodes.walk(r.radicand).any { it is RootNode }) return false
            val rad = Simplifier.simplify(ExprBuilder.build(r.radicand))
            if (rad is Expr.Num) {
                val v = rad.value
                if (!v.isInteger) return false
                val n = v.num.abs()
                if (n <= BigInteger.ONE) return false
                if (IntegerMath.extractPower(n, k).first != BigInteger.ONE) return false
            } else {
                val (coef, rest) = Simplifier.splitCoefficient(rad)
                if (!coef.isInteger) return false
                if (coef.num.abs() > BigInteger.ONE && IntegerMath.extractPower(coef.num.abs(), k).first != BigInteger.ONE) return false
                val fs = if (rest is Expr.Mul) rest.factors else listOf(rest)
                if (fs.any { f ->
                        f is Expr.Pow && f.base is Expr.Var && ((f.exp as? Expr.Num)?.value?.let { it >= Rational.of(k) } == true)
                    }
                ) {
                    return false
                }
            }
        }
        return combined(node)
    }

    /** Like terms are combined: the student's sum has no more terms than the canonical form. */
    private fun combined(node: Node): Boolean {
        val written = Nodes.terms(Nodes.strip(node)).size
        val canonical = Simplifier.simplify(ExprBuilder.build(node)).let { if (it is Expr.Add) it.terms.size else 1 }
        return written <= canonical
    }

    private fun containsRadical(n: Node): Boolean = Nodes.walk(n).any {
        it is RootNode ||
            it is BinaryNode &&
            it.op == BinOp.POW &&
            Nodes.strip(it.right).let { e -> e is NumberNode && e.isDecimal || e is BinaryNode && e.op == BinOp.DIV }
    }

    private fun rationalized(node: Node): Boolean {
        for (x in Nodes.walk(node)) {
            if (x is BinaryNode && x.op == BinOp.DIV && containsRadical(x.right)) return false
            if (x is BinaryNode && x.op == BinOp.POW && containsRadical(x.left)) {
                val e = Simplifier.simplify(ExprBuilder.build(x.right))
                if (e is Expr.Num && e.value.signum < 0) return false
            }
            if (x is RootNode) {
                val rad = Simplifier.simplify(ExprBuilder.build(x.radicand))
                if (rad is Expr.Num && !rad.value.isInteger) return false
            }
        }
        return true
    }

    // ---- factored / expanded ----

    private fun factored(node: Node): Boolean {
        val a = Nodes.unsign(node).second
        val parts = if (a is BinaryNode && a.op == BinOp.DIV) Nodes.factors(a.left) + Nodes.factors(a.right) else Nodes.factors(a)
        for (f in parts) {
            var base = Nodes.strip(f)
            if (base is BinaryNode && base.op == BinOp.POW && Nodes.isIntegerLiteral(Nodes.strip(base.right))) base = Nodes.strip(base.left)
            base = Nodes.unsign(base).second
            if (Nodes.terms(base).size < 2) continue
            if (!irreducible(Simplifier.simplify(ExprBuilder.build(base)))) return false
        }
        return true
    }

    /** True when [e] (a sum) cannot be factored further over ℚ at school level. */
    private fun irreducible(e: Expr): Boolean {
        val terms = if (e is Expr.Add) e.terms else return true
        val coefs = terms.map { Simplifier.splitCoefficient(it).first }
        if (integerContent(coefs) > BigInteger.ONE) return false
        val vars = e.variables().sorted()
        val p: UPoly = when (vars.size) {
            1 -> UPoly.from(e, vars[0]) ?: return true
            2 -> {
                // Homogeneous in two variables: set the second to 1 (a² − b² → a² − 1).
                val degs = terms.map { t ->
                    Algebra.coefficients(t, vars[0])?.size?.minus(1) to
                        Algebra.coefficients(t, vars[1])?.size?.minus(1)
                }
                if (degs.any { it.first == null || it.second == null }) return true
                val total = degs.map { it.first!! + it.second!! }.toSet()
                if (total.size != 1) return true
                UPoly.from(Simplifier.simplify(e.substitute(vars[1], Expr.ONE)), vars[0]) ?: return true
            }
            else -> return true
        }
        if (p.degree <= 1) return true
        return p.rationalRoots().isEmpty()
    }

    private fun expanded(node: Node): Boolean {
        for (x in Nodes.walk(node)) {
            when {
                x is BinaryNode && x.op == BinOp.MUL && (Nodes.isSumGroup(x.left) || Nodes.isSumGroup(x.right)) -> return false
                x is BinaryNode &&
                    x.op == BinOp.POW &&
                    Nodes.isSumGroup(
                        x.left
                    ) &&
                    Nodes.isIntegerLiteral(Nodes.strip(x.right)) -> return false
                x is BinaryNode && (x.op == BinOp.SUB || x.op == BinOp.ADD) && Nodes.isSumGroup(x.right) -> return false
                x is NegNode && Nodes.isSumGroup(x.operand) -> return false
            }
        }
        val written = Nodes.terms(Nodes.strip(node)).size
        val canonical = Algebra.expand(ExprBuilder.build(node)).let { if (it is Expr.Add) it.terms.size else 1 }
        return written <= canonical
    }

    // ---- numbers ----

    private fun decimal(node: Node, places: Int): Boolean {
        val a = Nodes.unsign(node).second as? NumberNode ?: return false
        return Nodes.places(a) == places
    }

    // ---- sets ----

    /** `S = X` and `x ∈ X` → X. */
    internal fun setBody(node: Node): Node {
        if (node is RelationNode && node.ops.size == 1) {
            val l = node.operands[0]
            if (node.ops[0] == RelOp.IN) return node.operands[1]
            if (node.ops[0] == RelOp.EQ && l is VarNode && l.name == "S") return node.operands[1]
        }
        return node
    }

    internal fun setish(n: Node): Boolean = when (n) {
        is SetNode, is IntervalNode -> true
        is ConstNode -> n.constant == MathConst.REALS || n.constant == MathConst.EMPTY_SET
        is SetOpNode -> setish(n.left) && setish(n.right)
        // ℝ − {1} (also typed ℝ \ {1}); R typed for ℝ.
        is BinaryNode -> n.op == BinOp.SUB && setish(n.left) && setish(n.right)
        is VarNode -> n.name == "R"
        is GroupNode -> n.open == '(' && setish(n.inner)
        else -> false
    }

    private fun intervalNotation(node: Node, ctx: FormContext): Boolean {
        val b = setBody(node)
        if (!setish(b)) return false
        val expectsIntervals = ctx.expectedSet is RealSet.Union || ctx.expectedSet == RealSet.All
        if (!expectsIntervals) return true
        // ℝ − {1} is set notation, not intervals.
        if (Nodes.walk(b).any { it is BinaryNode && it.op == BinOp.SUB && setish(it) }) return false
        return Nodes.walk(b).any {
            it is IntervalNode ||
                it is ConstNode &&
                it.constant == MathConst.REALS ||
                it is VarNode &&
                it.name == "R"
        }
    }

    private fun solved(node: Node, v: String): Boolean {
        val b = setBody(node)
        if (setish(b)) return true
        fun isVar(n: Node) = (n as? VarNode)?.name == v
        fun free(n: Node) = Nodes.walk(n).none { isVar(it) }
        fun solvedRelation(n: Node): Boolean {
            if (n !is RelationNode) return free(n)
            if (n.ops.size == 1) {
                val (l, r) = n.operands
                return isVar(l) && free(r) || isVar(r) && free(l)
            }
            return n.ops.size == 2 && isVar(n.operands[1]) && free(n.operands[0]) && free(n.operands[2])
        }
        return when (b) {
            is TupleNode -> !b.parenthesised && b.items.all(::solvedRelation)
            is SystemNode -> b.items.all(::solvedRelation)
            is SetOpNode -> b.op == SetOp.UNION && setish(b)
            else -> solvedRelation(b)
        }
    }
}
