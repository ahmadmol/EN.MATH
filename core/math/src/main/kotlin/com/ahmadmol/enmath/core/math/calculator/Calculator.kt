package com.ahmadmol.enmath.core.math.calculator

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
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.Span
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.BigMath
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseOptions
import com.ahmadmol.enmath.core.math.parse.ParseResult
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode

/** `Ans` (last answer) and `M` (memory) as the calculator sees them; null reads as 0, as on a school calculator. */
data class CalculatorMemory(val ans: CalcResult.Value? = null, val m: CalcResult.Value? = null)

/**
 * Scientific calculator (ARCHITECTURE_PLAN §6, owner priority). Every input is evaluated twice from the syntax tree:
 * - exactly, with the canonical constructors of [Simplifier] (fractions, radicals, π, e, special angles);
 * - numerically, in BigDecimal with 60 working digits, rounded to 34 significant digits.
 * The exact form is shown only when it is a closed form a student reads (no unevaluated functions) and it agrees with
 * the numeric value (R-PRD-03). Domain errors are found on the node that causes them and reported with its position.
 *
 * Input: everything [MathParser] reads, plus `Ans` and `M`. Angles follow [CalculatorSettings.angleUnit]; `30°` is
 * always degrees.
 */
object Calculator {
    private const val ANS_PLACEHOLDER = 'ω'
    private const val MEMORY_NAME = "M"
    private const val MAX_EXACT_SIZE = 400
    private const val MAX_FACTORIAL = 1000
    private const val MAX_LOG10 = 1000.0
    private val WORK = MathContext(60, RoundingMode.HALF_EVEN)
    private val OUT = MathContext(34, RoundingMode.HALF_EVEN)
    private val OVERFLOW_LIMIT = BigDecimal.ONE.scaleByPowerOfTen(MAX_LOG10.toInt())
    private val ZERO_EPS = BigDecimal("1e-42")
    private val VERIFY_EPS = BigDecimal("1e-30")
    private val EXP_LIMIT = BigDecimal("2302.5")
    private val parser = MathParser(ParseOptions(functionNames = emptySet()))

    fun evaluate(
        text: String,
        settings: CalculatorSettings = CalculatorSettings(),
        memory: CalculatorMemory = CalculatorMemory()
    ): CalcResult {
        val placeholder = text.indexOf(ANS_PLACEHOLDER)
        if (placeholder >= 0) {
            return error(CalcErrorCode.UNKNOWN_VARIABLE, Span(placeholder, placeholder + 1), mapOf("name" to ANS_PLACEHOLDER.toString()))
        }
        val node = when (val parsed = parser.parse(replaceAns(text))) {
            is ParseResult.Failed -> return CalcResult.Error(
                CalcErrorCode.SYNTAX,
                parsed.error.start,
                parsed.error.end,
                Message(parsed.error.code.key, parsed.error.args + ("pos" to (parsed.error.start + 1).toString())),
                parsed.error.code
            )
            is ParseResult.Ok -> parsed
        }
        return try {
            val v = Eval(settings, memory).ev(node.node)
            finish(
                v,
                settings,
                degrees = settings.angleUnit == AngleUnit.DEG && isInverseTrig(node.node),
                warnings = node.warnings.map { Message(it.first.key) },
                decimalInput = hasDecimalLiteral(node.node)
            )
        } catch (e: CalcException) {
            error(e.code, e.span, e.args)
        }
    }

    /** [a] ± [b], for M+ and M−. A missing [a] is 0. */
    internal fun combine(a: CalcResult.Value?, b: CalcResult.Value, subtract: Boolean, settings: CalculatorSettings): CalcResult {
        val va = a?.let(::fromValue) ?: V(Expr.ZERO, BigDecimal.ZERO)
        val vb = fromValue(b)
        val exact = if (va.exact != null && vb.exact != null) {
            exactOrNull { if (subtract) Simplifier.sub(va.exact, vb.exact) else Simplifier.add(va.exact, vb.exact) }
        } else {
            null
        }
        val approx = if (subtract) va.approx.subtract(vb.approx, WORK) else va.approx.add(vb.approx, WORK)
        if (approx.abs() >= OVERFLOW_LIMIT) return error(CalcErrorCode.OVERFLOW, Span(0, 0), emptyMap())
        return finish(V(exact, approx), settings, degrees = false, warnings = emptyList(), decimalInput = false)
    }

    private fun replaceAns(text: String): String {
        if (!text.contains("ans", ignoreCase = true)) return text
        val sb = StringBuilder(text)
        var i = 0
        while (i + 3 <= sb.length) {
            val word = sb.regionMatches(i, "ans", 0, 3, ignoreCase = true)
            val before = i > 0 && sb[i - 1].isLetter()
            if (word && !before) {
                sb.replace(i, i + 3, "($ANS_PLACEHOLDER)")
                i += 3
            } else {
                i++
            }
        }
        return sb.toString()
    }

    private fun isInverseTrig(n: Node): Boolean = when (n) {
        is GroupNode -> isInverseTrig(n.inner)
        is PlusNode -> isInverseTrig(n.operand)
        is CallNode -> n.fn == Func.ASIN || n.fn == Func.ACOS || n.fn == Func.ATAN
        else -> false
    }

    private fun error(code: CalcErrorCode, span: Span, args: Map<String, String>) = CalcResult.Error(
        code,
        span.start,
        span.end,
        Message(code.key, args + ("pos" to (span.start + 1).toString()))
    )

    private fun fromValue(v: CalcResult.Value): V = V(v.exact, v.exact?.let { exactOrNullDecimal(it) } ?: v.decimal)

    private fun exactOrNullDecimal(e: Expr): BigDecimal? = Evaluator.evalOrNull(e, mc = WORK)

    /**
     * Builds the displayed value. The exact form is kept only when it is a closed form (after expansion if needed)
     * and agrees with the numeric value; the decimal then comes from the exact form. When the student typed a
     * decimal number and the result is a terminating decimal, the exact text is that decimal (`1.2 + 3.45` → `4.65`).
     */
    private fun finish(
        v: V,
        settings: CalculatorSettings,
        degrees: Boolean,
        warnings: List<Message>,
        decimalInput: Boolean
    ): CalcResult.Value {
        val exact = v.exact?.let(::closedForm)?.takeIf { agrees(it, v.approx) }
        val full = exact?.let { Evaluator.evalOrNull(it, mc = WORK) } ?: v.approx
        val decimal = full.round(OUT).let { if (it.signum() == 0) BigDecimal.ZERO else it }
        val formatted = DecimalFormatter.format(decimal, settings.decimals, settings.fixed)
        val rational = (exact as? Expr.Num)?.value
        val exactText = if (decimalInput && rational != null && rational.hasTerminatingDecimal()) {
            terminatingDecimal(rational)
        } else {
            exact?.let(ExprPrinter::unicode)
        }
        return CalcResult.Value(
            exact = exact,
            decimal = decimal,
            exactText = exactText,
            decimalText = formatted.text,
            decimalIsRounded = formatted.rounded || (exact == null && decimal.compareTo(full) != 0),
            degrees = degrees,
            warnings = warnings
        )
    }

    private fun agrees(exact: Expr, approx: BigDecimal): Boolean {
        val e = Evaluator.evalOrNull(exact, mc = WORK) ?: return false
        return e.subtract(approx, WORK).abs() <= VERIFY_EPS.multiply(approx.abs().max(BigDecimal.ONE))
    }

    /** A closed form a student reads: numbers, π, e, radicals, sums and products of these; no functions left. */
    internal fun isClosedForm(e: Expr): Boolean = e.size() <= 24 && closed(e)

    /** [e] itself or its expansion (`(1 + √2)(1 − √2)` → `−1`) when that is a closed form; null otherwise. */
    private fun closedForm(e: Expr): Expr? {
        if (isClosedForm(e)) return e
        if (e.variables().isNotEmpty() || e.size() > 60) return null
        return exactOrNull { Algebra.expand(e) }?.takeIf(::isClosedForm)
    }

    private fun terminatingDecimal(r: Rational): String {
        val text = r.toBigDecimal(MathContext.UNLIMITED).stripTrailingZeros().let {
            if (it.scale() <
                0
            ) {
                it.setScale(0)
            } else {
                it
            }
        }.toPlainString()
        return if (text.startsWith("-")) "−" + text.substring(1) else text
    }

    private fun hasDecimalLiteral(n: Node): Boolean = when (n) {
        is NumberNode -> n.isDecimal
        is NegNode -> hasDecimalLiteral(n.operand)
        is PlusNode -> hasDecimalLiteral(n.operand)
        is GroupNode -> hasDecimalLiteral(n.inner)
        is BinaryNode -> hasDecimalLiteral(n.left) || hasDecimalLiteral(n.right)
        is CallNode -> n.args.any(::hasDecimalLiteral)
        is RootNode -> hasDecimalLiteral(n.radicand)
        is AbsNode -> hasDecimalLiteral(n.inner)
        is FactorialNode -> hasDecimalLiteral(n.operand)
        is DegreeNode -> hasDecimalLiteral(n.operand)
        else -> false
    }

    private fun digits(n: BigInteger) = n.abs().toString().length

    private fun closed(e: Expr): Boolean = when (e) {
        is Expr.Num -> if (e.value.isInteger) digits(e.value.num) <= 20 else digits(e.value.num) <= 12 && digits(e.value.den) <= 12
        is Expr.Const -> true
        is Expr.Pow -> {
            val ex = e.exp as? Expr.Num
            val b = e.base
            ex != null &&
                (
                    b is Expr.Const ||
                        b is Expr.Num &&
                        b.value.isInteger &&
                        b.value.signum > 0 &&
                        digits(b.value.num) <= 9 &&
                        !ex.value.isInteger &&
                        ex.value.den <= BigInteger.valueOf(6)
                    )
        }
        is Expr.Mul -> e.factors.all { it !is Expr.Add && closed(it) }
        is Expr.Add -> e.terms.all { it !is Expr.Add && closed(it) }
        is Expr.Var, is Expr.Fn -> false
    }

    private inline fun exactOrNull(block: () -> Expr): Expr? = try {
        block().takeIf { it.size() <= MAX_EXACT_SIZE }
    } catch (_: ArithmeticException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IllegalStateException) {
        null
    }

    /** A value carried up the tree: the exact canonical form (null when lost) and the numeric value. */
    private class V(val exact: Expr?, val approx: BigDecimal)

    private class CalcException(val code: CalcErrorCode, val span: Span, val args: Map<String, String> = emptyMap()) :
        RuntimeException(code.key)

    private class Eval(private val s: CalculatorSettings, private val memory: CalculatorMemory) {
        private val deg = s.angleUnit == AngleUnit.DEG

        private fun fail(code: CalcErrorCode, n: Node, vararg args: Pair<String, String>): Nothing =
            throw CalcException(code, n.span, args.toMap())

        fun ev(n: Node): V {
            val v = try {
                node(n)
            } catch (e: CalcException) {
                throw e
            } catch (_: ArithmeticException) {
                fail(CalcErrorCode.OVERFLOW, n)
            }
            if (v.approx.abs() >= OVERFLOW_LIMIT) fail(CalcErrorCode.OVERFLOW, n)
            // An exact rational is the value itself: no rounding residue travels up (cos 90° is 0, not 10⁻⁶⁰).
            return if (v.exact is Expr.Num) V(v.exact, v.exact.value.toBigDecimal(WORK)) else v
        }

        private fun node(n: Node): V = when (n) {
            is NumberNode -> V(Expr.Num(n.value), n.value.toBigDecimal(WORK))
            is VarNode -> variable(n)
            is ConstNode -> when (n.constant) {
                MathConst.PI -> V(Expr.PI, BigMath.pi(WORK))
                MathConst.E -> V(Expr.E, BigMath.e(WORK))
                else -> fail(CalcErrorCode.NOT_A_NUMBER, n)
            }
            is NegNode -> ev(n.operand).let { V(it.exact?.let { e -> exactOrNull { Simplifier.neg(e) } }, it.approx.negate()) }
            is PlusNode -> ev(n.operand)
            is GroupNode -> ev(n.inner)
            is BinaryNode -> binary(n)
            is CallNode -> call(n)
            is RootNode -> root(n, ev(n.radicand), n.index ?: 2)
            is AbsNode -> ev(n.inner).let {
                V(it.exact?.let { e -> exactOrNull { Simplifier.apply(Func.ABS, listOf(e)) } }, it.approx.abs())
            }
            is FactorialNode -> factorial(n, ev(n.operand))
            is DegreeNode -> ev(n.operand).let { if (deg) it else toRadians(it) }
            is FunctionRefNode -> fail(CalcErrorCode.UNKNOWN_VARIABLE, n, "name" to n.name)
            else -> fail(CalcErrorCode.NOT_A_NUMBER, n)
        }

        private fun variable(n: VarNode): V {
            val stored = when (n.name) {
                ANS_PLACEHOLDER.toString() -> memory.ans
                MEMORY_NAME -> memory.m
                else -> fail(CalcErrorCode.UNKNOWN_VARIABLE, n, "name" to n.name)
            } ?: return V(Expr.ZERO, BigDecimal.ZERO)
            return V(stored.exact, stored.exact?.let { Evaluator.evalOrNull(it, mc = WORK) } ?: stored.decimal)
        }

        private fun binary(n: BinaryNode): V {
            val a = ev(n.left)
            val b = ev(n.right)
            return when (n.op) {
                BinOp.ADD -> V(both(a, b) { x, y -> Simplifier.add(x, y) }, a.approx.add(b.approx, WORK))
                BinOp.SUB -> V(both(a, b) { x, y -> Simplifier.sub(x, y) }, a.approx.subtract(b.approx, WORK))
                BinOp.MUL -> V(both(a, b) { x, y -> Simplifier.mul(x, y) }, a.approx.multiply(b.approx, WORK))
                BinOp.DIV -> {
                    if (isZero(b)) fail(CalcErrorCode.DIVISION_BY_ZERO, n.right)
                    V(both(a, b) { x, y -> Simplifier.div(x, y) }, a.approx.divide(b.approx, WORK))
                }
                BinOp.POW -> power(n, a, b)
            }
        }

        private inline fun both(a: V, b: V, op: (Expr, Expr) -> Expr): Expr? =
            if (a.exact != null && b.exact != null) exactOrNull { op(a.exact, b.exact) } else null

        private fun power(n: Node, a: V, b: V): V {
            if (isZero(a)) {
                if (isZero(b)) fail(CalcErrorCode.ZERO_POWER_ZERO, n)
                if (sign(b) < 0) fail(CalcErrorCode.DIVISION_BY_ZERO, n)
                return V(Expr.ZERO, BigDecimal.ZERO)
            }
            val q = (b.exact as? Expr.Num)?.value
            val integral = q?.isInteger ?: isIntegral(b.approx)
            if (sign(a) < 0 && !integral) {
                if (q == null) fail(CalcErrorCode.NEGATIVE_BASE_POWER, n)
                if (q.den == BigInteger.TWO) fail(CalcErrorCode.SQRT_OF_NEGATIVE, n)
                if (!q.den.testBit(0)) fail(CalcErrorCode.EVEN_ROOT_OF_NEGATIVE, n, "n" to q.den.toString())
            }
            val magnitude = b.approx.toDouble() * log10Abs(a.approx)
            if (magnitude > MAX_LOG10 || magnitude < -MAX_LOG10) fail(CalcErrorCode.OVERFLOW, n)
            val approx = when {
                q != null -> BigMath.rationalPow(a.approx, q.num, q.den, WORK)
                integral -> BigMath.pow(a.approx, b.approx.setScale(0, RoundingMode.HALF_EVEN), WORK)
                else -> BigMath.pow(a.approx, b.approx, WORK)
            }
            return V(both(a, b) { x, y -> Simplifier.pow(x, y) }, approx)
        }

        private fun root(n: Node, a: V, k: Int): V {
            if (sign(a) < 0 && k % 2 == 0) {
                if (k == 2) fail(CalcErrorCode.SQRT_OF_NEGATIVE, n)
                fail(CalcErrorCode.EVEN_ROOT_OF_NEGATIVE, n, "n" to k.toString())
            }
            if (isZero(a)) return V(Expr.ZERO, BigDecimal.ZERO)
            val exact = a.exact?.let { e -> exactOrNull { Simplifier.pow(e, Expr.Num(Rational.of(1L, k.toLong()))) } }
            return V(exact, BigMath.rationalPow(a.approx, BigInteger.ONE, BigInteger.valueOf(k.toLong()), WORK))
        }

        private fun natural(n: Node, v: V, code: CalcErrorCode): Int {
            val exactInt = (v.exact as? Expr.Num)?.value
            val value = when {
                exactInt != null -> if (exactInt.isInteger) exactInt.num else fail(code, n)
                isIntegral(v.approx) -> v.approx.setScale(0, RoundingMode.HALF_EVEN).toBigIntegerExact()
                else -> fail(code, n)
            }
            if (value.signum() < 0) fail(code, n)
            if (value > BigInteger.valueOf(MAX_FACTORIAL.toLong())) fail(CalcErrorCode.OVERFLOW, n)
            return value.toInt()
        }

        private fun factorial(n: Node, a: V): V {
            val k = natural(n, a, CalcErrorCode.FACTORIAL_DOMAIN)
            val f = IntegerMath.factorial(k)
            return V(Expr.Num(Rational.of(f)), BigDecimal(f))
        }

        private fun call(n: CallNode): V {
            if (n.fn == Func.NCR || n.fn == Func.NPR) {
                val nn = natural(n.args[0], ev(n.args[0]), CalcErrorCode.COMBINATION_DOMAIN)
                val k = natural(n.args[1], ev(n.args[1]), CalcErrorCode.COMBINATION_DOMAIN)
                if (k > nn) fail(CalcErrorCode.COMBINATION_DOMAIN, n)
                val c = IntegerMath.binomial(nn, k)
                val r = if (n.fn == Func.NCR) c else c * IntegerMath.factorial(k)
                return V(Expr.Num(Rational.of(r)), BigDecimal(r))
            }
            val a = ev(n.args[0])
            return when (n.fn) {
                Func.SIN, Func.COS, Func.TAN, Func.COT -> trig(n, a)
                Func.ASIN, Func.ACOS, Func.ATAN -> inverseTrig(n, a)
                Func.LN, Func.LOG -> {
                    if (sign(a) <= 0) fail(CalcErrorCode.LOG_OF_NON_POSITIVE, n, "fn" to n.fn.id)
                    val ln = BigMath.ln(a.approx, WORK)
                    val approx = if (n.fn == Func.LN) ln else ln.divide(BigMath.ln(BigDecimal.TEN, WORK), WORK)
                    V(a.exact?.let { e -> exactOrNull { Simplifier.apply(n.fn, listOf(e)) } }, approx)
                }
                Func.EXP -> {
                    if (a.approx.abs() > EXP_LIMIT) fail(CalcErrorCode.OVERFLOW, n)
                    V(a.exact?.let { e -> exactOrNull { Simplifier.pow(Expr.E, e) } }, BigMath.exp(a.approx, WORK))
                }
                Func.ABS -> V(a.exact?.let { e -> exactOrNull { Simplifier.apply(Func.ABS, listOf(e)) } }, a.approx.abs())
                Func.FACT -> factorial(n, a)
                else -> fail(CalcErrorCode.NOT_A_NUMBER, n)
            }
        }

        private fun toRadians(a: V): V = V(
            a.exact?.let { e -> exactOrNull { Simplifier.mul(e, Expr.PI, Expr.Num(Rational.of(1L, 180L))) } },
            a.approx.multiply(BigMath.pi(WORK), WORK).divide(BigDecimal(180), WORK)
        )

        private fun trig(n: CallNode, a: V): V {
            val r = if (deg) toRadians(a) else a
            fun exactOf(f: Func): Expr? = r.exact?.let { e -> exactOrNull { Simplifier.apply(f, listOf(e)) } }
            val angle = {
                (a.exact?.let(ExprPrinter::unicode) ?: a.approx.round(MathContext(10)).stripTrailingZeros().toPlainString()) +
                    if (deg) "°" else ""
            }
            return when (n.fn) {
                Func.SIN -> V(exactOf(Func.SIN), BigMath.sin(r.approx, WORK))
                Func.COS -> V(exactOf(Func.COS), BigMath.cos(r.approx, WORK))
                Func.TAN -> {
                    val c = V(exactOf(Func.COS), BigMath.cos(r.approx, WORK))
                    if (isZero(c)) fail(CalcErrorCode.TAN_UNDEFINED, n, "angle" to angle())
                    V(exactOf(Func.TAN), BigMath.sin(r.approx, WORK).divide(c.approx, WORK))
                }
                else -> {
                    val sn = V(exactOf(Func.SIN), BigMath.sin(r.approx, WORK))
                    if (isZero(sn)) fail(CalcErrorCode.COT_UNDEFINED, n, "angle" to angle())
                    V(exactOf(Func.COT), BigMath.cos(r.approx, WORK).divide(sn.approx, WORK))
                }
            }
        }

        private fun inverseTrig(n: CallNode, a: V): V {
            var x = a.approx
            if (n.fn != Func.ATAN) {
                val exceeds = (a.exact as? Expr.Num)?.value?.let { it.abs() > Rational.ONE } ?: (x.abs() > BigDecimal.ONE.add(ZERO_EPS))
                if (exceeds) fail(CalcErrorCode.INVERSE_TRIG_DOMAIN, n, "fn" to n.fn.id)
                if (x.abs() > BigDecimal.ONE) x = BigDecimal(x.signum())
            }
            val approx = when (n.fn) {
                Func.ASIN -> BigMath.asin(x, WORK)
                Func.ACOS -> BigMath.acos(x, WORK)
                else -> BigMath.atan(x, WORK)
            }
            val exact = a.exact?.let { e -> exactOrNull { Simplifier.apply(n.fn, listOf(e)) } }
            if (!deg) return V(exact, approx)
            val toDeg = exact?.let { e -> exactOrNull { Simplifier.mul(e, Expr.num(180), Simplifier.pow(Expr.PI, Expr.MINUS_ONE)) } }
            return V(toDeg, approx.multiply(BigDecimal(180), WORK).divide(BigMath.pi(WORK), WORK))
        }

        /** Exactly zero when the exact form says so; otherwise numerically zero at 60 digits. */
        private fun isZero(v: V): Boolean {
            val e = v.exact
            if (e is Expr.Num) return e.value.isZero
            if (e != null && e !is Expr.Add) return false
            return v.approx.abs() < ZERO_EPS
        }

        private fun sign(v: V): Int {
            if (isZero(v)) return 0
            return (v.exact as? Expr.Num)?.value?.signum ?: v.approx.signum()
        }

        private fun isIntegral(x: BigDecimal): Boolean = x.subtract(x.setScale(0, RoundingMode.HALF_EVEN)).abs() < ZERO_EPS

        /** log10 |x| for any BigDecimal (no Double overflow). */
        private fun log10Abs(x: BigDecimal): Double {
            val a = x.abs()
            val exponent = a.precision() - a.scale() - 1
            val mantissa = a.movePointLeft(exponent).toDouble()
            return exponent + kotlin.math.log10(mantissa)
        }
    }
}
