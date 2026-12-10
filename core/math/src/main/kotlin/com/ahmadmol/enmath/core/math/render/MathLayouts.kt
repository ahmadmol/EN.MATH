package com.ahmadmol.enmath.core.math.render

import com.ahmadmol.enmath.core.math.ast.AbsNode
import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.CallNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.DegreeNode
import com.ahmadmol.enmath.core.math.ast.FactorialNode
import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.FunctionRefNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOp
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.render.MathNode.Fenced
import com.ahmadmol.enmath.core.math.render.MathNode.Fraction
import com.ahmadmol.enmath.core.math.render.MathNode.FunctionName
import com.ahmadmol.enmath.core.math.render.MathNode.Identifier
import com.ahmadmol.enmath.core.math.render.MathNode.Operator
import com.ahmadmol.enmath.core.math.render.MathNode.Superscript

/**
 * Builds [MathNode] layout trees.
 * - [fromNode]: what the student typed, faithfully (literal numbers such as `0.50`, the brackets they used,
 *   `sin x` without brackets, `÷` drawn as a fraction bar).
 * - [fromExpr]: an expression as it stands, without reordering or folding: a step `2 × 3 + 4` stays `2 × 3 + 4`.
 *   A product with factors `b^(−1)` is drawn as a fraction; a leading rational coefficient goes to the
 *   denominator (`x/2`), as in [com.ahmadmol.enmath.core.math.expr.ExprPrinter].
 */
object MathLayouts {
    fun fromExpr(e: Expr): MathNode = ExprLayout.expr(e)

    fun fromNode(n: Node): MathNode = NodeLayout.node(n)
}

private const val MINUS = "−"

/** Display sign of a term: `(true, body)` when the term is shown as `− body`. */
internal fun splitSign(t: Expr): Pair<Boolean, Expr> {
    if (t is Expr.Num && t.value.signum < 0) return true to Expr.Num(-t.value)
    if (t is Expr.Mul && t.factors.size > 1) {
        val first = t.factors[0]
        if (first is Expr.Mul) {
            // (−4x)·d⁻¹ is shown −4x/d
            val (neg, body) = splitSign(first)
            return if (neg) true to Expr.Mul(listOf(body) + t.factors.drop(1)) else false to t
        }
        val c = (first as? Expr.Num)?.value ?: return false to t
        if (c.signum >= 0) return false to t
        val rest = t.factors.drop(1)
        if (c == Rational.MINUS_ONE) {
            val hasNumerator = rest.any { !isDenominator(it) }
            return true to if (!hasNumerator) {
                Expr.Mul(listOf(Expr.ONE) + rest)
            } else if (rest.size == 1) {
                rest[0]
            } else {
                Expr.Mul(rest)
            }
        }
        return true to Expr.Mul(listOf(Expr.Num(-c)) + rest)
    }
    return false to t
}

internal fun isDenominator(f: Expr): Boolean = f is Expr.Pow && f.exp == Expr.MINUS_ONE

private object ExprLayout {
    fun expr(e: Expr): MathNode = if (e is Expr.Add) sum(e) else signed(e)

    fun signed(e: Expr): MathNode {
        val (neg, body) = splitSign(e)
        return if (neg) row(Operator(MINUS, OperatorRole.PREFIX), term(body)) else term(body)
    }

    private fun flatTerms(e: Expr.Add): List<Expr> = e.terms.flatMap { if (it is Expr.Add) flatTerms(it) else listOf(it) }

    fun sum(e: Expr.Add): MathNode {
        val out = ArrayList<MathNode>()
        flatTerms(e).forEachIndexed { i, t ->
            val (neg, body) = splitSign(t)
            if (i == 0) {
                if (neg) out += Operator(MINUS, OperatorRole.PREFIX)
            } else {
                out += Operator(if (neg) MINUS else "+")
            }
            out += term(body)
        }
        return row(out)
    }

    fun term(e: Expr): MathNode = when (e) {
        is Expr.Num -> number(e.value)
        is Expr.Var -> Identifier(e.name)
        is Expr.Const -> Identifier(if (e.kind == Expr.ConstKind.PI) "π" else "e")
        is Expr.Pow -> power(e)
        is Expr.Fn -> function(e)
        is Expr.Mul -> product(e)
        is Expr.Add -> Fenced("(", ")", sum(e))
    }

    fun number(r: Rational): MathNode {
        val abs = r.abs()
        val body = if (abs.isInteger) {
            MathNode.Number(
                abs.num.toString()
            )
        } else {
            Fraction(MathNode.Number(abs.num.toString()), MathNode.Number(abs.den.toString()))
        }
        return if (r.signum < 0) Fenced("(", ")", row(Operator(MINUS, OperatorRole.PREFIX), body)) else body
    }

    /** Factors shown inline: nested products without a denominator or a sign are flattened. */
    private fun displayFactors(m: Expr.Mul): List<Expr> = m.factors.flatMap { f ->
        if (f is Expr.Mul && f.factors.none { isDenominator(it) || (it is Expr.Num && (it.value.signum < 0 || !it.value.isInteger)) }) {
            displayFactors(f)
        } else {
            listOf(f)
        }
    }

    /**
     * `2/3 × 9 ÷ 4` is shown `2/3 × 9/4`: when a product already holds a fraction, an integer followed by an integer
     * denominator is kept together as one fraction instead of going under one long fraction bar.
     */
    private fun pairFractions(fs: List<Expr>): List<Expr> {
        fun intDen(f: Expr?) = f is Expr.Pow && f.exp == Expr.MINUS_ONE && (f.base as? Expr.Num)?.value?.isInteger == true
        if (fs.none(::isFractionLike)) return fs
        val out = ArrayList<Expr>()
        var i = 0
        while (i < fs.size) {
            val f = fs[i]
            if (f is Expr.Num && f.value.isInteger && f.value.signum > 0 && intDen(fs.getOrNull(i + 1))) {
                out += Expr.Mul(listOf(f, fs[i + 1]))
                i += 2
            } else {
                out += f
                i++
            }
        }
        return out
    }

    fun product(m: Expr.Mul): MathNode {
        val numer = ArrayList<Expr>()
        val denom = ArrayList<Expr>()
        pairFractions(displayFactors(m)).forEachIndexed { i, f ->
            when {
                isDenominator(f) -> {
                    val b = (f as Expr.Pow).base
                    if (b is Expr.Mul &&
                        b.factors.none { isDenominator(it) || it is Expr.Num && (it.value.signum < 0 || !it.value.isInteger) }
                    ) {
                        denom += displayFactors(b)
                    } else {
                        denom += b
                    }
                }
                i == 0 && f is Expr.Num && !f.value.isInteger && f.value.signum > 0 -> {
                    numer += Expr.Num(Rational.of(f.value.num))
                    denom.add(0, Expr.Num(Rational.of(f.value.den)))
                }
                else -> numer += f
            }
        }
        if (numer.size > 1 && numer[0] == Expr.ONE) numer.removeAt(0)
        if (denom.isEmpty()) return factorRow(numer)
        return Fraction(if (numer.isEmpty()) MathNode.Number("1") else factorRow(numer), factorRow(denom))
    }

    private fun startsWithDigit(f: Expr): Boolean = when (f) {
        is Expr.Num -> true
        is Expr.Pow -> f.base is Expr.Num && !isRoot(f) && (f.base as Expr.Num).value.let { it.signum >= 0 && it.isInteger }
        is Expr.Mul -> splitSign(f).first || f.factors.any(::isDenominator) || f.factors.firstOrNull()?.let(::startsWithDigit) == true
        else -> false
    }

    private fun isFractionLike(f: Expr): Boolean = f is Expr.Num && !f.value.isInteger || f is Expr.Mul && f.factors.any(::isDenominator)

    private fun isRoot(p: Expr.Pow): Boolean =
        (p.exp as? Expr.Num)?.value?.let { it.num == java.math.BigInteger.ONE && it.den > java.math.BigInteger.ONE } == true

    fun factorRow(factors: List<Expr>): MathNode {
        val nodes = ArrayList<MathNode>()
        var prev: Expr? = null
        for (f in factors) {
            val roots = prev is Expr.Pow && isRoot(prev) && f is Expr.Pow && isRoot(f)
            if (prev != null && (roots || startsWithDigit(f) || isFractionLike(prev) || isFractionLike(f))) nodes += Operator("×")
            nodes += factor(f)
            prev = f
        }
        return row(nodes)
    }

    fun factor(f: Expr): MathNode = when {
        f is Expr.Add -> Fenced("(", ")", sum(f))
        f is Expr.Mul && splitSign(f).first -> Fenced("(", ")", signed(f))
        f is Expr.Mul -> product(f).let { if (it is MathNode.Row) Fenced("(", ")", it) else it }
        else -> term(f)
    }

    private fun atomicBase(b: Expr): Boolean = b is Expr.Var ||
        b is Expr.Const ||
        b is Expr.Num &&
        b.value.isInteger &&
        b.value.signum >= 0 ||
        b is Expr.Fn &&
        b.fn != Func.FACT &&
        b.fn != Func.EXP

    fun base(b: Expr): MathNode = if (atomicBase(b)) term(b) else Fenced("(", ")", expr(b))

    fun power(p: Expr.Pow): MathNode {
        val ex = p.exp
        if (ex is Expr.Num) {
            val q = ex.value
            if (isRoot(p) && q.den <= java.math.BigInteger.valueOf(10)) {
                return MathNode.Root(expr(p.base), if (q.den.toInt() == 2) null else MathNode.Number(q.den.toString()))
            }
            val absText = MathNode.Number(q.abs().num.toString())
            val body: MathNode = if (q.isInteger) absText else Fraction(absText, MathNode.Number(q.den.toString()))
            return Superscript(base(p.base), if (q.signum < 0) row(Operator(MINUS, OperatorRole.PREFIX), body) else body)
        }
        if (p.base == Expr.E) return Superscript(Identifier("e"), expr(ex))
        return Superscript(base(p.base), expr(ex))
    }

    private fun call(name: String, vararg args: Expr): MathNode {
        val inner = ArrayList<MathNode>()
        args.forEachIndexed { i, a ->
            if (i > 0) inner += Operator(",", OperatorRole.SEPARATOR)
            inner += expr(a)
        }
        return row(FunctionName(name), Fenced("(", ")", row(inner), FenceRole.CALL))
    }

    fun function(f: Expr.Fn): MathNode = when (f.fn) {
        Func.ABS -> MathNode.Abs(expr(f.arg))
        Func.FACT -> row(base(f.arg), Operator("!", OperatorRole.POSTFIX))
        Func.EXP -> Superscript(Identifier("e"), expr(f.arg))
        Func.LOG_BASE -> row(MathNode.Subscript(FunctionName("log"), expr(f.args[0])), Fenced("(", ")", expr(f.args[1]), FenceRole.CALL))
        Func.NCR -> call("C", f.args[0], f.args[1])
        Func.NPR -> call("P", f.args[0], f.args[1])
        else -> call(f.fn.id, f.arg)
    }
}

private object NodeLayout {
    private val CLOSE = mapOf('(' to ")", '[' to "]", '{' to "}")

    fun node(n: Node): MathNode = when (n) {
        is NumberNode -> MathNode.Number(digits(n.text))
        is VarNode -> Identifier(n.name)
        is ConstNode -> Identifier(
            when (n.constant) {
                MathConst.PI -> "π"
                MathConst.E -> "e"
                MathConst.INFINITY -> "∞"
                MathConst.REALS -> "ℝ"
                MathConst.EMPTY_SET -> "∅"
            }
        )
        is NegNode -> row(Operator(MINUS, OperatorRole.PREFIX), node(n.operand))
        is PlusNode -> row(Operator("+", OperatorRole.PREFIX), node(n.operand))
        is BinaryNode -> binary(n)
        is CallNode -> call(n, null)
        is FunctionRefNode -> row(Identifier(n.name), Fenced("(", ")", node(n.arg), FenceRole.CALL))
        is RootNode -> MathNode.Root(strip(n.radicand), n.index?.let { MathNode.Number(it.toString()) })
        is AbsNode -> MathNode.Abs(node(n.inner))
        is GroupNode -> Fenced(n.open.toString(), CLOSE[n.open] ?: ")", node(n.inner))
        is FactorialNode -> row(node(n.operand), Operator("!", OperatorRole.POSTFIX))
        is DegreeNode -> row(node(n.operand), Operator("°", OperatorRole.POSTFIX))
        is RelationNode -> {
            val out = arrayListOf(node(n.operands[0]))
            n.ops.forEachIndexed { i, op ->
                out += Operator(op.symbol, OperatorRole.RELATION)
                out += node(n.operands[i + 1])
            }
            row(out)
        }
        is IntervalNode -> Fenced(
            if (n.lowClosed) "[" else "]",
            if (n.highClosed) "]" else "[",
            row(node(n.low), Operator(",", OperatorRole.SEPARATOR), node(n.high)),
            FenceRole.INTERVAL
        )
        is SetNode -> Fenced("{", "}", list(n.elements, ","), FenceRole.SET)
        is SetOpNode -> row(node(n.left), Operator(if (n.op == SetOp.UNION) "∪" else "∩"), node(n.right))
        is TupleNode -> if (n.parenthesised) Fenced("(", ")", list(n.items, ","), FenceRole.POINT) else list(n.items, ",")
        is SystemNode -> list(n.items, ";")
    }

    private fun list(items: List<Node>, sep: String): MathNode {
        val out = ArrayList<MathNode>()
        items.forEachIndexed { i, it ->
            if (i > 0) out += Operator(sep, OperatorRole.SEPARATOR)
            out += node(it)
        }
        return if (out.isEmpty()) MathNode.Row(emptyList()) else row(out)
    }

    /** Brackets that only delimit a fraction part, a radicand or an exponent are drawn by the layout itself. */
    private fun strip(n: Node): MathNode = if (n is GroupNode && n.open == '(') node(n.inner) else node(n)

    private fun binary(n: BinaryNode): MathNode = when (n.op) {
        BinOp.ADD -> row(node(n.left), Operator("+"), node(n.right))
        BinOp.SUB -> row(node(n.left), Operator(MINUS), node(n.right))
        BinOp.MUL -> if (n.implicit) row(node(n.left), node(n.right)) else row(node(n.left), Operator("×"), node(n.right))
        BinOp.DIV -> {
            val l = n.left
            // 2/3 × 9/4 is read (2/3 × 9)/4 but written and shown as 2/3 × 9/4.
            if (l is BinaryNode && l.op == BinOp.MUL && !l.implicit && n.right is NumberNode) {
                row(node(l.left), Operator("×"), Fraction(strip(l.right), node(n.right)))
            } else {
                Fraction(strip(n.left), strip(n.right))
            }
        }
        BinOp.POW -> {
            val left = n.left
            // sin²x: the exponent is written right after the function name.
            if (left is CallNode && left.args.isNotEmpty() && n.right.span.start < left.args[0].span.start) {
                call(left, strip(n.right))
            } else {
                Superscript(node(left), strip(n.right))
            }
        }
    }

    private fun call(n: CallNode, power: MathNode?): MathNode {
        val name: MathNode = when (n.fn) {
            Func.LOG_BASE -> MathNode.Subscript(FunctionName("log"), node(n.args[0]))
            Func.NCR -> FunctionName("C")
            Func.NPR -> FunctionName("P")
            else -> FunctionName(n.fn.id)
        }
        val head = if (power != null) Superscript(name, power) else name
        val args = if (n.fn == Func.LOG_BASE) n.args.drop(1) else n.args
        val bracketed = n.span.end > n.args.last().span.end
        if (!bracketed && args.size == 1) return row(head, node(args[0]))
        return row(head, Fenced("(", ")", list(args, ","), FenceRole.CALL))
    }

    /** Arabic-Indic and Persian digits and the Arabic decimal separator are shown as 0–9 and `.` (D-007). */
    fun digits(text: String): String = buildString {
        for (c in text) {
            append(
                when (c) {
                    in '٠'..'٩' -> '0' + (c - '٠')
                    in '۰'..'۹' -> '0' + (c - '۰')
                    '٫' -> '.'
                    else -> c
                }
            )
        }
    }
}
