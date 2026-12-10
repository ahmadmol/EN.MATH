package com.ahmadmol.enmath.core.math.expr

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.number.BigMath
import com.ahmadmol.enmath.core.math.number.IntegerMath
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong

/** The expression has no real value at this point (division by zero, ln of a negative, even root, …). */
class UndefinedException(message: String) : ArithmeticException(message)

/**
 * Real evaluation of raw or canonical expressions.
 * - [eval]: BigDecimal with the given precision (default 40 digits), for equivalence, verification and display.
 * - [evalDouble] / [compile]: Double, for graphing; NaN means undefined.
 * Powers with a rational exponent p/q accept negative bases when q is odd (real cube roots), as in the curriculum.
 */
object Evaluator {
    val MC40 = MathContext(40, RoundingMode.HALF_EVEN)
    private val TEN = BigDecimal.TEN

    fun eval(e: Expr, env: Map<String, BigDecimal> = emptyMap(), mc: MathContext = MC40): BigDecimal = when (e) {
        is Expr.Num -> e.value.toBigDecimal(mc)
        is Expr.Var -> env[e.name]?.round(mc) ?: throw IllegalArgumentException("No value for ${e.name}")
        is Expr.Const -> if (e.kind == Expr.ConstKind.PI) BigMath.pi(mc) else BigMath.e(mc)
        is Expr.Add -> e.terms.fold(BigDecimal.ZERO) { acc, t -> acc.add(eval(t, env, mc), mc) }
        is Expr.Mul -> e.factors.fold(BigDecimal.ONE) { acc, f -> acc.multiply(eval(f, env, mc), mc) }
        is Expr.Pow -> power(e, env, mc)
        is Expr.Fn -> function(e, env, mc)
    }

    fun evalOrNull(e: Expr, env: Map<String, BigDecimal> = emptyMap(), mc: MathContext = MC40): BigDecimal? = try {
        eval(e, env, mc)
    } catch (_: ArithmeticException) {
        null
    } catch (_: IllegalArgumentException) {
        // A symbol with no value (`{a, 2}`, `{2i, −2i}` in a student's set): not a number, so no value (review 3, B1).
        null
    }

    private fun power(e: Expr.Pow, env: Map<String, BigDecimal>, mc: MathContext): BigDecimal {
        val g = MathContext(mc.precision + 10, RoundingMode.HALF_EVEN)
        val ex = e.exp
        if (ex is Expr.Num) {
            val b = eval(e.base, env, g)
            return wrap { BigMath.rationalPow(b, ex.value.num, ex.value.den, mc) }
        }
        if (e.base == Expr.E) return wrap { BigMath.exp(eval(ex, env, g), mc) }
        val b = eval(e.base, env, g)
        val y = eval(ex, env, g)
        if (b.signum() > 0) return wrap { BigMath.exp(y.multiply(BigMath.ln(b, g), g), mc) }
        val yi = y.stripTrailingZeros()
        if (yi.scale() <= 0 && yi.abs() < BigDecimal(10_000)) return wrap { BigMath.pow(b, yi, mc) }
        throw UndefinedException("non-integer power of a non-positive base")
    }

    private fun function(e: Expr.Fn, env: Map<String, BigDecimal>, mc: MathContext): BigDecimal {
        val g = MathContext(mc.precision + 10, RoundingMode.HALF_EVEN)
        val x = eval(e.args[0], env, g)
        return wrap {
            when (e.fn) {
                Func.SIN -> BigMath.sin(x, mc)
                Func.COS -> BigMath.cos(x, mc)
                Func.TAN -> BigMath.tan(x, mc)
                Func.COT -> {
                    val s = BigMath.sin(x, g)
                    if (s.abs() < BigDecimal.ONE.movePointLeft(mc.precision - 4)) throw UndefinedException("cot undefined")
                    BigMath.cos(x, g).divide(s, mc)
                }
                Func.ASIN -> BigMath.asin(x, mc)
                Func.ACOS -> BigMath.acos(x, mc)
                Func.ATAN -> BigMath.atan(x, mc)
                Func.LN -> BigMath.ln(x, mc)
                Func.LOG -> BigMath.ln(x, g).divide(BigMath.ln(TEN, g), mc)
                Func.EXP -> BigMath.exp(x, mc)
                Func.ABS -> x.abs(mc)
                Func.FACT -> BigDecimal(IntegerMath.factorial(exactInt(x)))
                Func.NCR, Func.NPR -> {
                    val n = exactInt(x)
                    val k = exactInt(eval(e.args[1], env, g))
                    val c = IntegerMath.binomial(n, k)
                    BigDecimal(if (e.fn == Func.NCR) c else c * IntegerMath.factorial(minOf(k, n).coerceAtLeast(0)))
                }
                Func.LOG_BASE -> {
                    val v = eval(e.args[1], env, g)
                    val lb = BigMath.ln(x, g)
                    if (lb.signum() == 0) throw UndefinedException("log base 1")
                    BigMath.ln(v, g).divide(lb, mc)
                }
            }
        }
    }

    private fun exactInt(x: BigDecimal): Int {
        val s = x.stripTrailingZeros()
        if (s.scale() > 0 || s.signum() < 0 || s > BigDecimal(1000)) throw UndefinedException("needs a natural number")
        return s.toInt()
    }

    private inline fun wrap(block: () -> BigDecimal): BigDecimal = try {
        block()
    } catch (e: UndefinedException) {
        throw e
    } catch (e: ArithmeticException) {
        throw UndefinedException(e.message ?: "undefined")
    } catch (e: IllegalArgumentException) {
        throw UndefinedException(e.message ?: "undefined")
    }

    // ---- Double ----

    fun evalDouble(e: Expr, env: Map<String, Double> = emptyMap()): Double = when (e) {
        is Expr.Num -> e.value.toDouble()
        is Expr.Var -> env[e.name] ?: Double.NaN
        is Expr.Const -> if (e.kind == Expr.ConstKind.PI) Math.PI else Math.E
        is Expr.Add -> e.terms.sumOf { evalDouble(it, env) }
        is Expr.Mul -> e.factors.fold(1.0) { acc, f -> acc * evalDouble(f, env) }
        is Expr.Pow -> {
            val ex = e.exp
            if (ex is Expr.Num) {
                powRational(evalDouble(e.base, env), ex.value.num.toDouble(), ex.value.den.toDouble(), ex.value.den.testBit(0))
            } else {
                powReal(evalDouble(e.base, env), evalDouble(ex, env))
            }
        }
        is Expr.Fn -> fnDouble(e.fn, evalDouble(e.args[0], env), e.args.getOrNull(1)?.let { evalDouble(it, env) })
    }

    /** A Double function of one variable, built once for fast sampling (graphs). */
    fun compile(e: Expr, variable: String): (Double) -> Double = when (e) {
        is Expr.Num -> e.value.toDouble().let { c -> { _: Double -> c } }
        is Expr.Var -> if (e.name == variable) { x: Double -> x } else { _: Double -> Double.NaN }
        is Expr.Const -> (if (e.kind == Expr.ConstKind.PI) Math.PI else Math.E).let { c -> { _: Double -> c } }
        is Expr.Add -> e.terms.map { compile(it, variable) }.toTypedArray().let { fs ->
            { x: Double ->
                var s = 0.0
                for (f in fs) s += f(x)
                s
            }
        }
        is Expr.Mul -> e.factors.map { compile(it, variable) }.toTypedArray().let { fs ->
            { x: Double ->
                var p = 1.0
                for (f in fs) p *= f(x)
                p
            }
        }
        is Expr.Pow -> {
            val b = compile(e.base, variable)
            val ex = e.exp
            if (ex is Expr.Num) {
                val p = ex.value.num.toDouble()
                val q = ex.value.den.toDouble()
                val odd = ex.value.den.testBit(0)
                if (q == 1.0 && p == 2.0) {
                    { x: Double -> b(x).let { it * it } }
                } else {
                    { x: Double -> powRational(b(x), p, q, odd) }
                }
            } else if (e.base == Expr.E) {
                val y = compile(ex, variable)
                ({ x: Double -> kotlin.math.exp(y(x)) })
            } else {
                val y = compile(ex, variable)
                ({ x: Double -> powReal(b(x), y(x)) })
            }
        }
        is Expr.Fn -> {
            val a = compile(e.args[0], variable)
            val second = e.args.getOrNull(1)?.let { compile(it, variable) }
            val fn = e.fn
            { x: Double -> fnDouble(fn, a(x), second?.invoke(x)) }
        }
    }

    private fun powRational(b: Double, p: Double, q: Double, oddDen: Boolean): Double {
        if (b.isNaN()) return Double.NaN
        if (q == 1.0) {
            if (b == 0.0 && p < 0) return Double.NaN
            return b.pow(p)
        }
        if (b < 0) {
            if (!oddDen) return Double.NaN
            val r = (-b).pow(p / q)
            return if (p.roundToLong() % 2L != 0L) -r else r
        }
        if (b == 0.0 && p < 0) return Double.NaN
        return b.pow(p / q)
    }

    private fun powReal(b: Double, y: Double): Double {
        if (b.isNaN() || y.isNaN()) return Double.NaN
        if (b > 0) return b.pow(y)
        if (y == floor(y)) return if (b == 0.0 && y < 0) Double.NaN else b.pow(y)
        return Double.NaN
    }

    private fun fnDouble(fn: Func, x: Double, y: Double?): Double = when (fn) {
        Func.SIN -> kotlin.math.sin(x)
        Func.COS -> kotlin.math.cos(x)
        Func.TAN -> if (abs(kotlin.math.cos(x)) < 1e-12) Double.NaN else kotlin.math.tan(x)
        Func.COT -> if (abs(kotlin.math.sin(x)) < 1e-12) Double.NaN else kotlin.math.cos(x) / kotlin.math.sin(x)
        Func.ASIN -> if (abs(x) > 1) Double.NaN else kotlin.math.asin(x)
        Func.ACOS -> if (abs(x) > 1) Double.NaN else kotlin.math.acos(x)
        Func.ATAN -> kotlin.math.atan(x)
        Func.LN -> if (x <= 0) Double.NaN else kotlin.math.ln(x)
        Func.LOG -> if (x <= 0) Double.NaN else kotlin.math.log10(x)
        Func.EXP -> kotlin.math.exp(x)
        Func.ABS -> abs(x)
        Func.FACT -> if (x < 0 || x != floor(x) || x > 170) Double.NaN else (2..x.toInt()).fold(1.0) { a, i -> a * i }
        Func.NCR, Func.NPR -> {
            val k = y ?: Double.NaN
            if (x < 0 || x != floor(x) || k != floor(k) || x > 1000) {
                Double.NaN
            } else {
                val c = IntegerMath.binomial(x.toInt(), k.toInt()).toDouble()
                if (fn == Func.NCR) c else c * (2..minOf(k.toInt(), x.toInt())).fold(1.0) { a, i -> a * i }
            }
        }
        Func.LOG_BASE -> if (x <= 0 || x == 1.0 || (y ?: -1.0) <= 0) Double.NaN else kotlin.math.ln(y!!) / kotlin.math.ln(x)
    }
}
