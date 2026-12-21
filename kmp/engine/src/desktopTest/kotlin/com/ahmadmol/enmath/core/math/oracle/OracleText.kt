package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigInteger
import kotlin.random.Random

/**
 * A generated input written twice, side by side: [app] in the app's syntax (what the engine parses) and [py] in SymPy
 * syntax (what the oracle reads). Both are built by string templates from the same random numbers, never through the
 * engine's parser, so the oracle reads the problem independently of the engine.
 */
internal data class Dual(val app: String, val py: String) {
    fun paren() = Dual("($app)", "($py)")

    companion object {
        val X = Dual("x", "x")
        fun num(q: Rational) = Dual(q.toString(), q.py())
        fun num(k: Int) = num(Rational.of(k))

        /** `x^k` (k ≥ 2), `x`, or 1. */
        fun xp(k: Int, v: String = "x") = when (k) {
            0 -> Dual("1", "1")
            1 -> Dual(v, v)
            else -> Dual("$v^$k", "$v**$k")
        }
    }
}

internal fun Rational.py(): String = if (isInteger) toString() else "($num/$den)"

internal fun q(n: Int, d: Int = 1): Rational = Rational.of(n.toLong(), d.toLong())

/** Random numbers of the generators. */
internal class Gen(val r: Random) {
    fun int(lo: Int, hi: Int): Int = r.nextInt(lo, hi + 1)

    fun nz(lo: Int, hi: Int): Int {
        while (true) {
            val k = int(lo, hi)
            if (k != 0) return k
        }
    }

    fun chance(p: Double): Boolean = r.nextDouble() < p

    fun <T> pick(xs: List<T>): T = xs[r.nextInt(xs.size)]

    fun <T> pick(vararg xs: T): T = xs[r.nextInt(xs.size)]

    /** Mostly integers in [lo, hi], sometimes a fraction with denominator 2, 3 or 4. */
    fun rat(lo: Int, hi: Int, fractions: Double = 0.3): Rational =
        if (chance(fractions)) Rational.of(int(2 * lo, 2 * hi).toLong(), pick(2L, 3L, 4L)) else Rational.of(int(lo, hi).toLong())

    fun nzRat(lo: Int, hi: Int, fractions: Double = 0.3): Rational {
        while (true) {
            val k = rat(lo, hi, fractions)
            if (!k.isZero) return k
        }
    }
}

/** Polynomials as coefficient lists (index = degree), with exact rational arithmetic. */
internal object P {
    fun of(vararg c: Int): List<Rational> = c.map { Rational.of(it) }

    fun trim(a: List<Rational>): List<Rational> {
        var n = a.size
        while (n > 1 && a[n - 1].isZero) n--
        return a.subList(0, n)
    }

    fun add(a: List<Rational>, b: List<Rational>): List<Rational> =
        trim(List(maxOf(a.size, b.size)) { (a.getOrNull(it) ?: Rational.ZERO) + (b.getOrNull(it) ?: Rational.ZERO) })

    fun scale(a: List<Rational>, k: Rational): List<Rational> = trim(a.map { it * k })

    fun sub(a: List<Rational>, b: List<Rational>): List<Rational> = add(a, scale(b, Rational.MINUS_ONE))

    fun mul(a: List<Rational>, b: List<Rational>): List<Rational> {
        val out = MutableList(a.size + b.size - 1) { Rational.ZERO }
        for (i in a.indices) for (j in b.indices) out[i + j] = out[i + j] + a[i] * b[j]
        return trim(out)
    }

    fun pow(a: List<Rational>, n: Int): List<Rational> = (1..n).fold(of(1)) { acc, _ -> mul(acc, a) }

    /** a·x + b. */
    fun lin(a: Rational, b: Rational): List<Rational> = trim(listOf(b, a))

    /** The integer linear factor with root [r]: den·x − num. */
    fun root(r: Rational): List<Rational> = listOf(Rational.of(-r.num, BigInteger.ONE), Rational.of(r.den, BigInteger.ONE))

    fun degree(a: List<Rational>): Int = trim(a).size - 1

    fun eval(a: List<Rational>, x: Rational): Rational = a.reversed().fold(Rational.ZERO) { acc, c -> acc * x + c }
}

/** Text builders: sums of terms, polynomials and products, in both syntaxes. */
internal object T {
    /**
     * Linear combination Σ cᵢ·bodyᵢ (a null body is the constant cᵢ). A body must read as one factor after an
     * integer in the app syntax (`x`, `x^2`, `e^x`, `ln(x)`, `|…|`, `(…)`).
     */
    fun lc(terms: List<Pair<Rational, Dual?>>): Dual {
        val a = StringBuilder()
        val p = StringBuilder()
        for ((c, body) in terms) {
            if (c.isZero) continue
            val neg = c.signum < 0
            val m = c.abs()
            val (ta, tp) = if (body == null) {
                m.toString() to m.toString()
            } else {
                val one = m.num == BigInteger.ONE
                val na = if (one) body.app else "${m.num}${body.app}"
                val np = if (one) body.py else "${m.num}*${body.py}"
                if (m.den == BigInteger.ONE) na to np else "$na/${m.den}" to "$np/${m.den}"
            }
            if (a.isEmpty()) {
                if (neg) {
                    a.append("-")
                    p.append("-")
                }
            } else {
                a.append(if (neg) " - " else " + ")
                p.append(if (neg) " - " else " + ")
            }
            a.append(ta)
            p.append(tp)
        }
        return if (a.isEmpty()) Dual("0", "0") else Dual(a.toString(), p.toString())
    }

    fun lc(vararg terms: Pair<Rational, Dual?>): Dual = lc(terms.toList())

    fun poly(c: List<Rational>, v: String = "x"): Dual = lc(c.indices.reversed().map { k -> c[k] to (if (k == 0) null else Dual.xp(k, v)) })

    /** A polynomial as a factor of a product: bracketed unless it is a single power of x. */
    fun factor(c: List<Rational>, v: String = "x"): Dual {
        val t = P.trim(c)
        val single = t.count { !it.isZero } == 1 && t.last().isOne && t.size > 1
        return if (single) Dual.xp(t.size - 1, v) else poly(t, v).paren()
    }

    /** k·f₁^e₁·f₂^e₂…, the app text with implicit products (`3(x − 1)(x + 2)²`). */
    fun product(k: Rational, factors: List<Pair<List<Rational>, Int>>, v: String = "x"): Dual {
        val parts = factors.map { (f, e) ->
            val d = factor(f, v)
            if (e == 1) {
                d
            } else if (d.app.startsWith("(")) {
                Dual("${d.app}^$e", "${d.py}**$e")
            } else {
                Dual("(${d.app})^$e", "(${d.py})**$e")
            }
        }
        val bodyApp = parts.joinToString("") { it.app }
        val bodyPy = parts.joinToString("*") { it.py }
        val body = Dual(bodyApp, bodyPy)
        return when {
            parts.isEmpty() -> Dual.num(k)
            k.isOne -> body
            k == Rational.MINUS_ONE -> Dual("-$bodyApp", "-$bodyPy")
            k.isInteger -> Dual("$k$bodyApp", "$k*$bodyPy")
            else -> Dual("${k.num}$bodyApp/${k.den}", "${k.num}*$bodyPy/${k.den}")
        }
    }

    fun rel(l: Dual, op: String, r: Dual) = Dual("${l.app} $op ${r.app}", "${l.py} $op ${r.py}")

    fun frac(n: Dual, d: Dual) = Dual("(${n.app})/(${d.app})", "(${n.py})/(${d.py})")
}
