package com.ahmadmol.enmath.core.math.expr

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Const
import com.ahmadmol.enmath.core.math.expr.Expr.Fn
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.expr.Expr.Var
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigInteger

/**
 * Canonical form (ARCHITECTURE_PLAN §6.1 `simplify`):
 * - sums and products are flat and sorted; numbers are folded; like terms and equal bases are combined;
 * - a number times a sum is distributed (`2(x+1)` → `2x + 2`), as in common CAS practice;
 * - radicals are reduced and rationalised (`√12` → `2√3`, `1/√2` → `√2/2`, `√2·√6` → `2√3`);
 * - exact values: special angles, `ln e`, `e^(ln x)`, powers of ten in `log`, factorials, `C(n, k)`.
 * Canonical forms may extend the domain (`x/x` → `1`); domain-sensitive callers evaluate the raw tree.
 */
object Simplifier {
    private const val MAX_POWER_BITS = 20_000

    fun simplify(e: Expr): Expr = when (e) {
        is Num, is Var, is Const -> e
        is Add -> add(e.terms.map(::simplify))
        is Mul -> mul(e.factors.map(::simplify))
        is Pow -> pow(simplify(e.base), simplify(e.exp))
        is Fn -> apply(e.fn, e.args.map(::simplify))
    }

    // ---- canonical constructors (arguments must already be canonical) ----

    fun neg(e: Expr): Expr = mul(listOf(Expr.MINUS_ONE, e))
    fun sub(a: Expr, b: Expr): Expr = add(listOf(a, neg(b)))
    fun div(a: Expr, b: Expr): Expr = mul(listOf(a, pow(b, Expr.MINUS_ONE)))
    fun add(vararg t: Expr): Expr = add(t.toList())
    fun mul(vararg f: Expr): Expr = mul(f.toList())

    fun add(terms: List<Expr>): Expr {
        var c = Rational.ZERO
        val groups = LinkedHashMap<Expr, Rational>()
        fun take(t: Expr) {
            when (t) {
                is Add -> t.terms.forEach(::take)
                is Num -> c += t.value
                else -> {
                    val (coef, rest) = splitCoefficient(t)
                    groups[rest] = (groups[rest] ?: Rational.ZERO) + coef
                }
            }
        }
        terms.forEach(::take)
        val out = ArrayList<Expr>(groups.size + 1)
        for ((rest, coef) in groups) if (!coef.isZero) out += withCoefficient(coef, rest)
        if (!c.isZero) out += Num(c)
        return when (out.size) {
            0 -> Expr.ZERO
            1 -> out[0]
            else -> Add(out.sortedWith(ExprOrder))
        }
    }

    /** `3x²` → (3, x²); `x` → (1, x). */
    fun splitCoefficient(t: Expr): Pair<Rational, Expr> {
        if (t is Mul && t.factors.first() is Num) {
            val rest = t.factors.drop(1)
            return (t.factors.first() as Num).value to (if (rest.size == 1) rest[0] else Mul(rest))
        }
        if (t is Num) return t.value to Expr.ONE
        return Rational.ONE to t
    }

    private fun withCoefficient(c: Rational, rest: Expr): Expr = when {
        c.isOne -> rest
        rest is Num -> Num(c * rest.value)
        rest is Mul -> Mul(listOf(Num(c)) + rest.factors)
        else -> Mul(listOf(Num(c), rest))
    }

    fun mul(factors: List<Expr>): Expr {
        var c = Rational.ONE
        val bases = LinkedHashMap<Expr, MutableList<Expr>>()
        var zero = false
        fun take(f: Expr) {
            when (f) {
                is Mul -> f.factors.forEach(::take)
                is Num -> if (f.value.isZero) zero = true else c *= f.value
                is Pow -> bases.getOrPut(f.base) { ArrayList() } += f.exp
                else -> bases.getOrPut(f) { ArrayList() } += Expr.ONE
            }
        }
        factors.forEach(::take)
        if (zero) return Expr.ZERO
        val rest = ArrayList<Expr>()
        fun collect(p: Expr) {
            when (p) {
                is Num -> c *= p.value
                is Mul -> p.factors.forEach(::collect)
                else -> rest += p
            }
        }
        for ((base, exps) in bases) {
            val e = if (exps.size == 1) exps[0] else add(exps)
            collect(pow(base, e))
        }
        mergeNumericRadicals(rest)?.let { merged ->
            rest.clear()
            merged.forEach(::collect)
        }
        if (c.isZero) return Expr.ZERO
        if (rest.isEmpty()) return Num(c)
        rest.sortWith(ExprOrder)
        if (rest.size == 1 && rest[0] is Add && !c.isOne) {
            return add((rest[0] as Add).terms.map { mul(listOf(Num(c), it)) })
        }
        return if (c.isOne) {
            if (rest.size == 1) rest[0] else Mul(rest)
        } else {
            Mul(listOf(Num(c)) + rest)
        }
    }

    /** √a·√b → √(ab) for numeric radicands with the same exponent; null when nothing merges. */
    private fun mergeNumericRadicals(rest: List<Expr>): List<Expr>? {
        val byExp = LinkedHashMap<Rational, MutableList<Rational>>()
        val others = ArrayList<Expr>()
        for (f in rest) {
            val ex = (f as? Pow)?.exp as? Num
            val b = (f as? Pow)?.base as? Num
            if (ex != null && b != null && !ex.value.isInteger) byExp.getOrPut(ex.value) { ArrayList() } += b.value else others += f
        }
        if (byExp.values.none { it.size > 1 }) return null
        val out = ArrayList<Expr>(others)
        for ((ex, bs) in byExp) {
            if (bs.size == 1) {
                out += Pow(Num(bs[0]), Num(ex))
            } else {
                val prod = bs.fold(Rational.ONE) { a, b -> a * b }
                out += numberPower(prod, ex) ?: Pow(Num(prod), Num(ex))
            }
        }
        return out
    }

    fun pow(b: Expr, e: Expr): Expr {
        if (e is Num) {
            val q = e.value
            if (q.isZero) return Expr.ONE
            if (q.isOne) return b
            when (b) {
                is Num -> return numberPower(b.value, q) ?: Pow(b, e)
                is Pow -> {
                    if (q.isInteger) return pow(b.base, mul(listOf(b.exp, e)))
                    val inner = (b.exp as? Num)?.value
                    if (inner != null) {
                        if (inner.isInteger) {
                            val n = inner.num
                            val product = Num(inner * q)
                            return if (!n.testBit(0) &&
                                !isNonNegative(b.base)
                            ) {
                                pow(apply(Func.ABS, listOf(b.base)), product)
                            } else {
                                pow(b.base, product)
                            }
                        }
                        if (isNonNegative(b.base)) return pow(b.base, Num(inner * q))
                    }
                    return Pow(b, e)
                }
                is Mul -> {
                    if (q.isInteger) return mul(b.factors.map { pow(it, e) })
                    val positive = b.factors.filter(::isNonNegative)
                    if (positive.isNotEmpty()) {
                        val others = b.factors.filterNot(::isNonNegative)
                        val rest = when (others.size) {
                            0 -> null
                            1 -> others[0]
                            else -> Mul(others)
                        }
                        return mul(positive.map { pow(it, e) } + listOfNotNull(rest?.let { Pow(it, e) }))
                    }
                    return Pow(b, e)
                }
                is Fn -> if (b.fn == Func.ABS && q.isInteger && !q.num.testBit(0)) return pow(b.arg, e)
                else -> Unit
            }
            return Pow(b, e)
        }
        if (b == Expr.E && e is Fn && e.fn == Func.LN) return e.arg
        if (b == Expr.ONE) return Expr.ONE
        return Pow(b, e)
    }

    /** Exact r^q for rationals; null when not real (even root of a negative), undefined (0^-1) or too large. */
    fun numberPower(r: Rational, q: Rational): Expr? {
        if (r.isZero) return if (q.signum > 0) Expr.ZERO else null
        if (r.isOne) return Expr.ONE
        if (q.isInteger) {
            val k = q.num
            val bits = maxOf(r.num.bitLength(), r.den.bitLength()).toLong()
            if (k.abs() > BigInteger.valueOf(Rational.MAX_EXPONENT.toLong()) || bits * k.abs().toLong() > MAX_POWER_BITS) return null
            return Num(r.pow(k.toInt()))
        }
        val p = q.num
        val d = q.den
        if (d.bitLength() > 16) return null
        var sign = 1
        var abs = r
        if (r.signum < 0) {
            if (!d.testBit(0)) return null
            if (p.testBit(0)) sign = -1
            abs = -r
        }
        val top = integerPower(abs.num, p, d) ?: return null
        val bottom = integerPower(abs.den, p.negate(), d) ?: return null
        return combineRadicals(listOf(top, bottom), Rational.of(sign.toLong()))
    }

    /**
     * Multiplies coefficient × radical forms produced by [integerPower] without calling [mul] (which would call
     * back into [numberPower]). Radicals with the same exponent are merged once: √2 · √3/3 → √6/3.
     */
    private fun combineRadicals(parts: List<Expr>, sign: Rational): Expr? {
        var coef = sign
        val rads = LinkedHashMap<Rational, MutableList<BigInteger>>()
        fun take(e: Expr) {
            when (e) {
                is Num -> coef *= e.value
                is Mul -> e.factors.forEach(::take)
                is Pow -> rads.getOrPut((e.exp as Num).value) { ArrayList() } += (e.base as Num).value.num
                else -> error("unexpected radical part $e")
            }
        }
        parts.forEach(::take)
        val radicals = ArrayList<Expr>()
        for ((ex, bases) in rads) {
            if (bases.size == 1) {
                radicals += Pow(Num(Rational.of(bases[0])), Num(ex))
                continue
            }
            val merged = integerPower(bases.fold(BigInteger.ONE) { a, b -> a * b }, ex.num, ex.den) ?: return null
            when (merged) {
                is Num -> coef *= merged.value
                is Mul -> merged.factors.forEach { if (it is Num) coef *= it.value else radicals += it }
                else -> radicals += merged
            }
        }
        if (radicals.isEmpty()) return Num(coef)
        radicals.sortWith(ExprOrder)
        val body = if (radicals.size == 1) radicals[0] else Mul(radicals)
        return when {
            coef.isOne -> body
            body is Mul -> Mul(listOf(Num(coef)) + body.factors)
            else -> Mul(listOf(Num(coef), body))
        }
    }

    /** n^(p/d) for n ≥ 1 as coefficient × reduced radical with exponent in (0, 1). */
    private fun integerPower(n: BigInteger, p: BigInteger, d: BigInteger): Expr? {
        if (n == BigInteger.ONE) return Expr.ONE
        val k = p.divide(d).let { if (p.signum() < 0 && p.mod(d).signum() != 0) it - BigInteger.ONE else it }
        val rr = p - k * d
        if (k.abs().toLong() * n.bitLength() > MAX_POWER_BITS || rr.toLong() * n.bitLength() > MAX_POWER_BITS) return null
        var coef = Rational.of(n).pow(k.toInt())
        if (rr.signum() == 0) return Num(coef)
        val dd = d.toInt()
        val (out, inside) = IntegerMath.extractPower(n.pow(rr.toInt()), dd)
        coef *= Rational.of(out)
        if (inside == BigInteger.ONE) return Num(coef)
        // inside^(1/dd) may be a lower root: 4^(1/6) = 2^(1/3).
        var base = inside
        var deg = dd
        for (g in (2..deg).reversed()) {
            if (deg % g != 0) continue
            val root = IntegerMath.exactRoot(base, g) ?: continue
            base = root
            deg /= g
            break
        }
        val radical: Expr = if (deg == 1) Num(Rational.of(base)) else Pow(Num(Rational.of(base)), Num(Rational.of(1L, deg.toLong())))
        if (radical is Num) return Num(coef * radical.value)
        return if (coef.isOne) radical else Mul(listOf(Num(coef), radical))
    }

    /** True when the expression is ≥ 0 wherever it is defined (used to drop |·| safely). */
    fun isNonNegative(e: Expr): Boolean = when (e) {
        is Num -> e.value.signum >= 0
        is Const -> true
        is Pow ->
            e.base == Expr.E ||
                isNonNegative(e.base) ||
                (e.exp as? Num)?.value?.let { it.isInteger && !it.num.testBit(0) } == true
        is Fn -> e.fn == Func.ABS || e.fn == Func.FACT
        is Mul -> e.factors.all(::isNonNegative)
        is Add -> e.terms.all(::isNonNegative)
        is Var -> false
    }

    fun apply(f: Func, args: List<Expr>): Expr {
        val a = args[0]
        return when (f) {
            Func.ABS -> absOf(a)
            Func.EXP -> pow(Expr.E, a)
            Func.LN -> when {
                a == Expr.ONE -> Expr.ZERO
                a == Expr.E -> Expr.ONE
                a is Pow && a.base == Expr.E -> a.exp
                else -> Fn(f, args)
            }
            Func.LOG -> (a as? Num)?.value?.let(::log10Exact)?.let { Num(Rational.of(it.toLong())) } ?: Fn(f, args)
            Func.SIN, Func.COS, Func.TAN, Func.COT -> trig(f, a)
            Func.ASIN, Func.ACOS, Func.ATAN -> inverseTrig(f, a) ?: Fn(f, args)
            Func.FACT -> (a as? Num)?.value?.toIntOrNull()?.takeIf { it in 0..170 }?.let { Num(Rational.of(IntegerMath.factorial(it))) }
                ?: Fn(f, args)
            Func.NCR, Func.NPR -> {
                val n = (args[0] as? Num)?.value?.toIntOrNull()
                val k = (args[1] as? Num)?.value?.toIntOrNull()
                if (n != null && k != null && n in 0..1000 && k >= 0) {
                    val c = IntegerMath.binomial(n, k)
                    Num(Rational.of(if (f == Func.NCR) c else c * IntegerMath.factorial(minOf(k, n))))
                } else {
                    Fn(f, args)
                }
            }
            Func.LOG_BASE -> div(apply(Func.LN, listOf(args[1])), apply(Func.LN, listOf(args[0])))
        }
    }

    private fun log10Exact(r: Rational): Int? {
        fun tenPower(n: BigInteger): Int? {
            var x = n
            var k = 0
            while (x > BigInteger.ONE && x.mod(BigInteger.TEN).signum() == 0) {
                x /= BigInteger.TEN
                k++
            }
            return if (x == BigInteger.ONE) k else null
        }
        if (r.signum <= 0) return null
        return if (r.isInteger) {
            tenPower(r.num)
        } else if (r.num == BigInteger.ONE) {
            tenPower(r.den)?.let { -it }
        } else {
            null
        }
    }

    private fun absOf(a: Expr): Expr = when {
        a is Num -> Num(a.value.abs())
        isNonNegative(a) -> a
        a is Mul -> mul(a.factors.map(::absOf))
        a is Pow && a.exp is Num && (a.exp as Num).value.isInteger -> pow(absOf(a.base), a.exp)
        else -> Fn(Func.ABS, listOf(a))
    }

    // ---- trigonometry: exact values at multiples of π/6 and π/4 ----

    /** k when e = k·π with k rational, else null. */
    fun piMultiple(e: Expr): Rational? = when {
        e == Expr.ZERO -> Rational.ZERO
        e == Expr.PI -> Rational.ONE
        e is Mul && e.factors.size == 2 && e.factors[0] is Num && e.factors[1] == Expr.PI -> (e.factors[0] as Num).value
        else -> null
    }

    private val sqrt2Over2: Expr by lazy { mul(listOf(Expr.HALF, Pow(Expr.TWO, Expr.HALF))) }
    private val sqrt3Over2: Expr by lazy { mul(listOf(Expr.HALF, Pow(Num(Rational.of(3)), Expr.HALF))) }

    private fun sinPi(kIn: Rational): Expr? {
        val two = Rational.TWO
        var k = kIn - two * Rational.of((kIn / two).floor()) // k in [0, 2)
        if (k >= Rational.ONE) return sinPi(k - Rational.ONE)?.let(::neg)
        if (k > Rational.HALF) k = Rational.ONE - k
        return when (k) {
            Rational.ZERO -> Expr.ZERO
            Rational.of(1, 6) -> Expr.HALF
            Rational.of(1, 4) -> sqrt2Over2
            Rational.of(1, 3) -> sqrt3Over2
            Rational.HALF -> Expr.ONE
            else -> null
        }
    }

    private fun trig(f: Func, a: Expr): Expr {
        val k = piMultiple(a)
        if (k != null) {
            val s = sinPi(k)
            val c = sinPi(k + Rational.HALF)
            when (f) {
                Func.SIN -> s?.let { return it }
                Func.COS -> c?.let { return it }
                Func.TAN -> if (s != null && c != null && c != Expr.ZERO) return div(s, c)
                Func.COT -> if (s != null && c != null && s != Expr.ZERO) return div(c, s)
                else -> Unit
            }
        }
        // Odd/even symmetry so that sin(-x) + sin(x) cancels.
        val (coef, _) = splitCoefficient(a)
        if (coef.signum < 0) {
            val positive = neg(a)
            return if (f == Func.COS) Fn(f, listOf(positive)) else neg(Fn(f, listOf(positive)))
        }
        return Fn(f, listOf(a))
    }

    private val inverseTable: Map<Expr, Rational> by lazy {
        mapOf(
            Expr.ZERO to Rational.ZERO,
            Expr.HALF to Rational.of(1, 6),
            sqrt2Over2 to Rational.of(1, 4),
            sqrt3Over2 to Rational.of(1, 3),
            Expr.ONE to Rational.HALF
        )
    }
    private val atanTable: Map<Expr, Rational> by lazy {
        mapOf(
            Expr.ZERO to Rational.ZERO,
            mul(listOf(Num(Rational.of(1, 3)), Pow(Num(Rational.of(3)), Expr.HALF))) to Rational.of(1, 6),
            Expr.ONE to Rational.of(1, 4),
            Pow(Num(Rational.of(3)), Expr.HALF) to Rational.of(1, 3)
        )
    }

    private fun piTimes(k: Rational): Expr = mul(listOf(Num(k), Expr.PI))

    private fun inverseTrig(f: Func, a: Expr): Expr? {
        val (coef, _) = splitCoefficient(a)
        val negative = coef.signum < 0
        val v = if (negative) neg(a) else a
        val k = (if (f == Func.ATAN) atanTable else inverseTable)[v] ?: return null
        return when (f) {
            Func.ASIN, Func.ATAN -> piTimes(if (negative) -k else k)
            Func.ACOS -> piTimes(Rational.HALF - (if (negative) -k else k))
            else -> null
        }
    }
}
