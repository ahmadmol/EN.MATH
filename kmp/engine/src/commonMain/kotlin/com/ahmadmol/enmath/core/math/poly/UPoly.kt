package com.ahmadmol.enmath.core.math.poly

import com.ahmadmol.enmath.core.math.expr.Algebra
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import java.math.BigInteger

/** Univariate polynomial with exact rational coefficients; `c[i]` is the coefficient of x^i. Immutable. */
class UPoly private constructor(val c: List<Rational>) {
    val degree: Int get() = if (isZero) -1 else c.size - 1
    val isZero: Boolean get() = c.isEmpty()
    val leading: Rational get() = c.lastOrNull() ?: Rational.ZERO
    operator fun get(i: Int): Rational = c.getOrElse(i) { Rational.ZERO }

    operator fun plus(o: UPoly) = of((0 until maxOf(c.size, o.c.size)).map { this[it] + o[it] })
    operator fun minus(o: UPoly) = of((0 until maxOf(c.size, o.c.size)).map { this[it] - o[it] })
    operator fun unaryMinus() = of(c.map { -it })
    operator fun times(k: Rational) = of(c.map { it * k })
    operator fun times(o: UPoly): UPoly {
        if (isZero || o.isZero) return ZERO
        val out = MutableList(c.size + o.c.size - 1) { Rational.ZERO }
        for (i in c.indices) for (j in o.c.indices) out[i + j] = out[i + j] + c[i] * o.c[j]
        return of(out)
    }

    fun pow(n: Int): UPoly {
        require(n >= 0)
        var r = ONE
        repeat(n) { r *= this }
        return r
    }

    /** Euclidean division: (quotient, remainder). */
    fun divMod(d: UPoly): Pair<UPoly, UPoly> {
        require(!d.isZero) { "Division by the zero polynomial" }
        var r = this
        val q = MutableList(maxOf(degree - d.degree + 1, 0)) { Rational.ZERO }
        while (!r.isZero && r.degree >= d.degree) {
            val k = r.degree - d.degree
            val f = r.leading / d.leading
            q[k] = f
            r -= monomial(f, k) * d
        }
        return of(q) to r
    }

    fun gcd(o: UPoly): UPoly {
        var a = this
        var b = o
        while (!b.isZero) {
            val r = a.divMod(b).second
            a = b
            b = r
        }
        return if (a.isZero) a else a * a.leading.reciprocal()
    }

    fun derivative(): UPoly = of((1 until c.size).map { c[it] * Rational.of(it) })

    fun eval(x: Rational): Rational = c.foldRight(Rational.ZERO) { a, acc -> acc * x + a }

    fun evalDouble(x: Double): Double = c.foldRight(0.0) { a, acc -> acc * x + a.toDouble() }

    fun monic(): UPoly = if (isZero) this else this * leading.reciprocal()

    /** Polynomial with integer coefficients and the same roots (scaled by the lcm of the denominators). */
    fun primitiveIntegers(): List<BigInteger> {
        val l = c.fold(BigInteger.ONE) { acc, r -> IntegerMath.lcm(acc, r.den) }
        val ints = c.map { (it * Rational.of(l)).num }
        val g =
            ints.filter { it.signum() != 0 }.fold(BigInteger.ZERO) { acc, v -> acc.gcd(v) }.takeIf { it.signum() != 0 } ?: BigInteger.ONE
        return ints.map { it / g }
    }

    /** Distinct rational roots, ascending (rational root theorem). */
    fun rationalRoots(): List<Rational> {
        if (degree <= 0) return emptyList()
        val roots = sortedSetOf<Rational>()
        var p = this
        // Root 0
        if (p[0].isZero) {
            roots += Rational.ZERO
            while (!p.isZero && p[0].isZero) p = of(p.c.drop(1))
        }
        if (p.degree <= 0) return roots.toList()
        val ints = p.primitiveIntegers()
        val a0 = ints.first()
        val an = ints.last()
        val ps = IntegerMath.divisors(a0) ?: return roots.toList()
        val qs = IntegerMath.divisors(an) ?: return roots.toList()
        for (pp in ps) {
            for (qq in qs) {
                for (sign in listOf(1, -1)) {
                    val r = Rational.of(pp * BigInteger.valueOf(sign.toLong()), qq)
                    if (p.eval(r).isZero) roots += r
                }
            }
        }
        return roots.toList()
    }

    /** Multiplicity of [root]. */
    fun multiplicity(root: Rational): Int {
        var p = this
        var m = 0
        val lin = of(listOf(-root, Rational.ONE))
        while (!p.isZero && p.eval(root).isZero) {
            p = p.divMod(lin).first
            m++
        }
        return m
    }

    /**
     * Factorisation over ℚ as far as school algebra goes: leading coefficient × Π (x − r)^m for the rational roots
     * × the remaining factor (no rational roots; irreducible when its degree is 2 or 3).
     */
    data class Factorisation(val constant: Rational, val linear: List<Pair<Rational, Int>>, val rest: UPoly)

    fun factor(): Factorisation {
        if (isZero) return Factorisation(Rational.ZERO, emptyList(), ONE)
        var p = this.monic()
        val lin = ArrayList<Pair<Rational, Int>>()
        for (r in rationalRoots()) {
            val m = p.multiplicity(r)
            if (m > 0) {
                lin += r to m
                p = p.divMod(of(listOf(-r, Rational.ONE)).pow(m)).first
            }
        }
        return Factorisation(leading, lin, p)
    }

    /** Number of distinct real roots, exactly, by Sturm's theorem. */
    fun realRootCount(): Int {
        if (degree <= 0) return 0
        val seq = arrayListOf(this, derivative())
        while (!seq.last().isZero) {
            val r = seq[seq.size - 2].divMod(seq.last()).second
            if (r.isZero) break
            seq += -r
        }
        fun signChanges(signs: List<Int>): Int = signs.filter { it != 0 }.zipWithNext().count { (a, b) -> a != b }
        val atMinusInf = seq.map { p -> if (p.isZero) 0 else p.leading.signum * if (p.degree % 2 == 0) 1 else -1 }
        val atPlusInf = seq.map { p -> if (p.isZero) 0 else p.leading.signum }
        return signChanges(atMinusInf) - signChanges(atPlusInf)
    }

    fun toExpr(variable: String): Expr = Simplifier.add(
        c.mapIndexed { i, a ->
            Simplifier.mul(listOf(Expr.Num(a), Simplifier.pow(Expr.Var(variable), Expr.num(i))))
        }
    )

    override fun equals(other: Any?) = other is UPoly && c == other.c
    override fun hashCode() = c.hashCode()
    override fun toString() = if (isZero) {
        "0"
    } else {
        c.withIndex().reversed().filter {
            !it.value.isZero
        }.joinToString(" + ") { "${it.value}x^${it.index}" }
    }

    companion object {
        val ZERO = UPoly(emptyList())
        val ONE = UPoly(listOf(Rational.ONE))
        val X = UPoly(listOf(Rational.ZERO, Rational.ONE))

        fun of(coeffs: List<Rational>): UPoly {
            var n = coeffs.size
            while (n > 0 && coeffs[n - 1].isZero) n--
            return UPoly(coeffs.subList(0, n).toList())
        }

        fun of(vararg ints: Long): UPoly = of(ints.map { Rational.of(it) })

        fun constant(r: Rational) = of(listOf(r))

        fun monomial(k: Rational, degree: Int): UPoly = of(List(degree) { Rational.ZERO } + k)

        /** The polynomial in [variable], or null when [e] is not a polynomial with rational coefficients. */
        fun from(e: Expr, variable: String): UPoly? {
            if (e.variables().any { it != variable }) return null
            return Algebra.rationalCoefficients(e, variable)?.let(::of)
        }
    }
}
