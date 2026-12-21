package com.ahmadmol.enmath.core.math.expr

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.number.Rational

/**
 * Algebraic expression. Subtraction is `a + (-1)·b`, division is `a · b^(-1)`, roots are rational powers and
 * `exp(x)` is `e^x`. A tree built by [Expr.of] keeps every subexpression of the input, so it keeps the input's
 * domain (`x/x` is undefined at 0). [Simplifier.simplify] returns the canonical form, which may extend the domain;
 * equivalence and verification therefore evaluate the raw trees.
 */
sealed class Expr : Comparable<Expr> {
    data class Num(val value: Rational) : Expr()
    data class Var(val name: String) : Expr()
    data class Const(val kind: ConstKind) : Expr()
    data class Add(val terms: List<Expr>) : Expr()
    data class Mul(val factors: List<Expr>) : Expr()
    data class Pow(val base: Expr, val exp: Expr) : Expr()
    data class Fn(val fn: Func, val args: List<Expr>) : Expr() {
        val arg: Expr get() = args[0]
    }

    enum class ConstKind { PI, E }

    override fun compareTo(other: Expr): Int = ExprOrder.compare(this, other)

    override fun toString(): String = ExprPrinter.ascii(this)

    /** Variables that occur in this expression. */
    fun variables(): Set<String> = mutableSetOf<String>().also { collectVars(this, it) }

    fun contains(name: String): Boolean = when (this) {
        is Var -> this.name == name
        is Num, is Const -> false
        is Add -> terms.any { it.contains(name) }
        is Mul -> factors.any { it.contains(name) }
        is Pow -> base.contains(name) || exp.contains(name)
        is Fn -> args.any { it.contains(name) }
    }

    /** Replaces every occurrence of variable [name] by [value] without simplifying. */
    fun substitute(name: String, value: Expr): Expr = when (this) {
        is Var -> if (this.name == name) value else this
        is Num, is Const -> this
        is Add -> Add(terms.map { it.substitute(name, value) })
        is Mul -> Mul(factors.map { it.substitute(name, value) })
        is Pow -> Pow(base.substitute(name, value), exp.substitute(name, value))
        is Fn -> Fn(fn, args.map { it.substitute(name, value) })
    }

    fun substitute(values: Map<String, Expr>): Expr = values.entries.fold(this) { e, (k, v) -> e.substitute(k, v) }

    /** Node count, used to bound work and to prefer the simpler of two equivalent forms. */
    fun size(): Int = when (this) {
        is Num, is Var, is Const -> 1
        is Add -> 1 + terms.sumOf { it.size() }
        is Mul -> 1 + factors.sumOf { it.size() }
        is Pow -> 1 + base.size() + exp.size()
        is Fn -> 1 + args.sumOf { it.size() }
    }

    companion object {
        val ZERO = Num(Rational.ZERO)
        val ONE = Num(Rational.ONE)
        val TWO = Num(Rational.TWO)
        val MINUS_ONE = Num(Rational.MINUS_ONE)
        val HALF = Num(Rational.HALF)
        val PI = Const(ConstKind.PI)
        val E = Const(ConstKind.E)

        fun num(n: Int) = Num(Rational.of(n))
        fun num(n: Long, d: Long) = Num(Rational.of(n, d))
        fun v(name: String) = Var(name)

        private fun collectVars(e: Expr, out: MutableSet<String>) {
            when (e) {
                is Var -> out += e.name
                is Num, is Const -> Unit
                is Add -> e.terms.forEach { collectVars(it, out) }
                is Mul -> e.factors.forEach { collectVars(it, out) }
                is Pow -> {
                    collectVars(e.base, out)
                    collectVars(e.exp, out)
                }
                is Fn -> e.args.forEach { collectVars(it, out) }
            }
        }
    }
}

/** Raw (unsimplified) builders. They flatten nothing and keep every subexpression. */
object Raw {
    fun add(vararg t: Expr): Expr = if (t.size == 1) t[0] else Expr.Add(t.toList())
    fun mul(vararg f: Expr): Expr = if (f.size == 1) f[0] else Expr.Mul(f.toList())
    fun neg(e: Expr): Expr = Expr.Mul(listOf(Expr.MINUS_ONE, e))
    fun sub(a: Expr, b: Expr): Expr = Expr.Add(listOf(a, neg(b)))
    fun div(a: Expr, b: Expr): Expr = Expr.Mul(listOf(a, Expr.Pow(b, Expr.MINUS_ONE)))
    fun pow(b: Expr, e: Expr): Expr = Expr.Pow(b, e)
    fun sqrt(e: Expr): Expr = Expr.Pow(e, Expr.HALF)
    fun fn(f: Func, vararg a: Expr): Expr = Expr.Fn(f, a.toList())
}

/** Total order used to sort the children of sums and products into canonical form. */
object ExprOrder : Comparator<Expr> {
    private fun rank(e: Expr) = when (e) {
        is Expr.Num -> 0
        is Expr.Const -> 1
        is Expr.Var -> 2
        is Expr.Pow -> 3
        is Expr.Mul -> 4
        is Expr.Add -> 5
        is Expr.Fn -> 6
    }

    override fun compare(a: Expr, b: Expr): Int {
        val ra = rank(a)
        val rb = rank(b)
        if (ra != rb) return ra.compareTo(rb)
        return when (a) {
            is Expr.Num -> a.value.compareTo((b as Expr.Num).value)
            is Expr.Const -> a.kind.compareTo((b as Expr.Const).kind)
            is Expr.Var -> a.name.compareTo((b as Expr.Var).name)
            is Expr.Pow -> {
                b as Expr.Pow
                compare(a.base, b.base).takeIf { it != 0 } ?: compare(a.exp, b.exp)
            }
            is Expr.Mul -> list(a.factors, (b as Expr.Mul).factors)
            is Expr.Add -> list(a.terms, (b as Expr.Add).terms)
            is Expr.Fn -> {
                b as Expr.Fn
                a.fn.compareTo(b.fn).takeIf { it != 0 } ?: list(a.args, b.args)
            }
        }
    }

    private fun list(a: List<Expr>, b: List<Expr>): Int {
        for (i in 0 until minOf(a.size, b.size)) {
            val c = compare(a[i], b[i])
            if (c != 0) return c
        }
        return a.size.compareTo(b.size)
    }
}
