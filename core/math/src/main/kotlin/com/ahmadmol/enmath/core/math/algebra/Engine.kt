package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.render.isDenominator
import com.ahmadmol.enmath.core.math.render.splitSign
import java.math.BigInteger

/**
 * Rules of the step engine. Within one bracket level the rule with the lower ordinal goes first; rules of the same
 * [group] found at that level are applied together in one step (`2 × 3 + 4²` → `6 + 16`).
 */
internal enum class Rule(val id: String, val key: String, val group: String) {
    REDUCE("algebra.reduce", "algebra.arith.reduce_many", "reduce"),
    ROOT_EXACT("algebra.root.exact", "algebra.radical.exact", "compute"),
    ROOT_SPLIT("algebra.root.split", "algebra.radical.split", "root_split"),
    ROOT_EXTRACT("algebra.root.extract", "algebra.radical.extract", "root_extract"),
    ROOT_QUOTIENT("algebra.root.quotient", "algebra.radical.quotient", "root_quotient"),
    ABS("algebra.abs", "algebra.arith.abs", "compute"),
    POWER_ZERO("algebra.power.zero", "algebra.power.zero", "compute"),
    POWER_SAME_BASE("algebra.power.same_base", "algebra.power.product", "power_same_base"),
    POWER_NEGATIVE("algebra.power.negative", "algebra.power.negative", "power_negative"),
    POWER("algebra.power.compute", "algebra.arith.power", "compute"),
    ROOT_POWER("algebra.root.power", "algebra.radical.square", "compute"),
    POWER_OF_POWER("algebra.power.power", "algebra.power.power", "compute"),
    POWER_OF_PRODUCT("algebra.power.of_product", "algebra.power.of_product", "compute"),
    POWER_OF_QUOTIENT("algebra.power.of_quotient", "algebra.power.of_quotient", "compute"),
    RECIPROCAL("algebra.reciprocal", "algebra.arith.reciprocal", "reciprocal"),
    ROOT_PRODUCT("algebra.root.product", "algebra.radical.product", "root_product"),
    MUL("algebra.multiply", "algebra.arith.product", "compute"),
    MONOMIAL("algebra.monomial", "algebra.monomial", "compute"),
    DIVIDE_BY_ONE("algebra.divide_one", "algebra.arith.divide_one", "compute"),
    RATIONALIZE("algebra.rationalize", "algebra.rationalize.radical", "rationalize"),
    REDUCE_SUM("algebra.reduce_sum", "algebra.arith.reduce_sum", "reduce_sum"),
    SUM("algebra.sum", "algebra.arith.sum", "sum"),
    COMMON_DENOMINATOR("algebra.common_denominator", "algebra.arith.common_denominator", "common_denominator"),
    PLUS_BRACKET("algebra.bracket.plus", "algebra.expand.plus_bracket", "plus_bracket"),
    NEGATE("algebra.bracket.minus", "algebra.expand.negate", "negate"),
    SQUARE_SUM("algebra.identity.square_sum", "algebra.expand.square_sum", "square_sum"),
    SQUARE_DIFFERENCE("algebra.identity.square_difference", "algebra.expand.square_difference", "square_difference"),
    DIFFERENCE_OF_SQUARES("algebra.identity.difference_of_squares", "algebra.expand.difference_of_squares", "difference_of_squares"),
    AS_SQUARE("algebra.expand.as_square", "algebra.expand.as_square", "as_square"),
    POWER_AS_PRODUCT("algebra.power.as_product", "algebra.expand.power_as_product", "power_as_product"),
    DOUBLE_DISTRIBUTE("algebra.distribute.double", "algebra.expand.double", "double"),
    DISTRIBUTE("algebra.distribute", "algebra.expand.distribute", "distribute"),
    COLLECT("algebra.collect", "algebra.collect", "collect"),
    ORDER("algebra.order", "algebra.order", "order")
}

/** One engine iteration: the whole expression after the step, and how to explain it. */
internal data class EngineStep(val after: Expr, val ruleId: String, val message: Message)

private val CUBE_EXP = Num(Rational.of(1, 3))

internal class Engine(
    /** Distribute over numeric denominators too (`(x + 1)/2` → `x/2 + 1/2`): the expand operation. */
    private val expandFractions: Boolean = false
) {
    private data class Hit(val rule: Rule, val result: Expr, val message: Message = Message(rule.key))

    private data class Redex(val path: List<Int>, val level: Int, val hit: Hit)

    /** Steps from [start] to the form where no rule applies. Throws [UndefinedException] or [TooLongException]. */
    fun run(start: Expr, maxIterations: Int = 160): List<EngineStep> {
        val out = ArrayList<EngineStep>()
        var cur = Paths.flatten(start)
        repeat(maxIterations) {
            val next = next(cur) ?: return out
            cur = Paths.flatten(next.after)
            out += next.copy(after = cur)
        }
        throw TooLongException()
    }

    fun next(e: Expr): EngineStep? {
        val found = ArrayList<Redex>()
        collect(e, emptyList(), 0, null, found)
        if (found.isEmpty()) return null
        val best = found.maxWith(compareBy<Redex> { it.level }.thenByDescending { it.hit.rule.ordinal })
        val group = found.filter { it.level == best.level && it.hit.rule.group == best.hit.rule.group }
        var cur = e
        for (r in group.sortedWith(PATH_ORDER).reversed()) cur = Paths.replace(cur, r.path, r.hit.result)
        val rules = group.map { it.hit.rule }.distinct()
        val messages = group.map { it.hit.message }.distinct()
        val message = when {
            messages.size == 1 -> messages[0]
            messages.map { it.key }.distinct().size == 1 && MathText.has(messages[0].key + "_many", Lang.EN) -> Message(
                messages[0].key + "_many"
            )
            rules.size == 1 -> Message(rules[0].key)
            else -> Message("algebra.${best.hit.rule.group}")
        }
        val ruleId = if (rules.size == 1) rules[0].id else "algebra.${best.hit.rule.group}"
        return EngineStep(cur, ruleId, message)
    }

    private fun inc(parent: Expr, child: Expr): Int = when {
        child is Add && (parent is Mul || parent is Pow || parent is Expr.Fn) -> 1
        child is Mul && parent is Pow && !Lit.isLiteral(child) -> 1
        else -> 0
    }

    private fun collect(e: Expr, path: List<Int>, level: Int, parent: Expr?, out: MutableList<Redex>) {
        pre(e, parent)?.let {
            out += Redex(path, level, it)
            return
        }
        if (Lit.isSurd(e)) {
            power(e as Pow, parent)?.let { out += Redex(path, level, it) }
            return
        }
        if (Lit.isLiteral(e)) return
        val before = out.size
        Paths.children(e).forEachIndexed { i, c -> collect(c, path + i, level + inc(e, c), e, out) }
        if (out.size == before) post(e, path, parent)?.let { out += Redex(path, level, it) }
    }

    // ---------------------------------------------------------------- rules checked before the children

    private fun pre(e: Expr, parent: Expr?): Hit? {
        Lit.parts(e)?.let { (_, d) -> if (d.signum() == 0) throw UndefinedException("division by zero") }
        if (Lit.isLiteral(e)) return if (Lit.isReduced(e)) null else reduce(e)
        if (e is Add && e.terms.size >= 2 && e.terms.all(Lit::isLiteral)) return addLiterals(e, inBrackets(e, parent))
        if (e is Mul) sameBase(e)?.let { return it }
        if (e is Mul && e.factors.size >= 2 && e.factors.all { Lit.isLiteral(it) || isIntegerDenominator(it) }) return multiplyLiterals(e)
        if (e is Pow && e.exp == Lit.HALF_EXP && e.base is Mul) {
            val fs = (e.base as Mul).factors
            val s = (fs.getOrNull(0) as? Num)?.value
            val b = (fs.getOrNull(1) as? Num)?.value
            if (fs.size == 2 && s != null && b != null && s.isInteger && b.isInteger && s > Rational.ONE && b > Rational.ONE) {
                val root = Lit.exactSqrt(s.num)
                if (root != null) return Hit(Rule.ROOT_EXTRACT, Mul(listOf(Lit.int(root), Lit.sqrt(b.num))))
            }
        }
        if (e is Pow && e.exp == CUBE_EXP && e.base is Mul) {
            // ∛(a³ × b) = a∛b (a may be negative: ∛(−8 × 2) = −2∛2).
            val fs = (e.base as Mul).factors
            val s = (fs.getOrNull(0) as? Num)?.value
            val b = (fs.getOrNull(1) as? Num)?.value
            if (fs.size == 2 && s != null && b != null && s.isInteger && b.isInteger && s.num.abs() > BigInteger.ONE && b > Rational.ONE) {
                val root = IntegerMath.exactRoot(s.num.abs(), 3)
                if (root != null) {
                    val a = if (s.signum < 0) root.negate() else root
                    return Hit(
                        Rule.ROOT_EXTRACT,
                        Mul(listOf(Lit.int(a), Pow(Lit.int(b.num), CUBE_EXP))),
                        Message("algebra.radical.extract_cube")
                    )
                }
            }
        }
        if (e is Mul && e.factors.size == 2 && e.factors[0] == Expr.ONE && e.factors[1] is Add) return Hit(Rule.PLUS_BRACKET, e.factors[1])
        return null
    }

    /** A sum written between brackets: a factor of a product (not a numerator) or the base of a power. */
    private fun inBrackets(e: Expr, parent: Expr?): Boolean {
        if (parent is Mul) return parent.factors.none(::isDenominator)
        if (parent !is Pow || parent.base !== e) return false
        return (parent.exp as? Num)?.value?.let { it.signum > 0 } == true
    }

    /**
     * `2³ × 2⁻⁵ → 2⁻²`, `3⁶ ÷ 3⁴ → 3²`: powers of the same number are merged with the laws aᵐ × aⁿ = aᵐ⁺ⁿ and
     * aᵐ/aⁿ = aᵐ⁻ⁿ before they are computed.
     */
    private fun sameBase(e: Mul): Hit? {
        fun split(f: Expr): Pair<BigInteger, Rational>? {
            val b = (f as? Pow)?.base
            val k = (f as? Pow)?.exp as? Num
            if (b is Num && b.value.isInteger && !b.value.isZero && k != null && k.value.isInteger) return b.value.num to k.value
            if (f is Pow && f.exp == Expr.MINUS_ONE && b is Pow) return split(b)?.let { (base, n) -> base to -n }
            return null
        }
        val parts = e.factors.map(::split)
        val byBase = parts.indices.filter { parts[it] != null }.groupBy { parts[it]!!.first }
        val idx = byBase.values.firstOrNull { it.size >= 2 } ?: return null
        val total = idx.fold(Rational.ZERO) { acc, i -> acc + parts[i]!!.second }
        val merged = Pow(Lit.int(parts[idx[0]]!!.first), Num(total))
        val out = e.factors.indices.mapNotNull { i ->
            when {
                i == idx[0] -> merged
                i in idx -> null
                else -> e.factors[i]
            }
        }
        val quotient = idx.any { isDenominator(e.factors[it]) }
        return Hit(
            Rule.POWER_SAME_BASE,
            out.singleOrNull() ?: Mul(out),
            Message(if (quotient) "algebra.power.quotient" else "algebra.power.product")
        )
    }

    private fun isIntegerDenominator(f: Expr): Boolean =
        f is Pow && f.exp == Expr.MINUS_ONE && (f.base as? Num)?.value?.let { it.isInteger && !it.isZero } == true

    private fun reduce(e: Expr): Hit {
        if (e is Mul && e.factors[0] == Expr.MINUS_ONE && Lit.parts(e.factors[1]) != null && Lit.value(e.factors[1])!!.signum <= 0) {
            // −(−5) → 5, −0 → 0
            return Hit(Rule.NEGATE, Lit.of(Lit.value(e)!!), Message("algebra.expand.negate"))
        }
        if (e is Mul && e.factors[0] == Expr.MINUS_ONE && Lit.parts(e.factors[1]) != null) {
            val inner = reduce(e.factors[1])
            return inner.copy(result = Mul(listOf(Expr.MINUS_ONE, inner.result)))
        }
        val (n, d) = Lit.parts(e)!!
        val g = n.gcd(d)
        val reduced = Lit.fraction(n / g, d / g)
        val message = when {
            g > BigInteger.ONE -> Message("algebra.arith.reduce", mapOf("g" to g.toString()))
            d == BigInteger.ONE -> Message("algebra.arith.divide_one")
            else -> Message("algebra.arith.sign")
        }
        return Hit(Rule.REDUCE, reduced, message)
    }

    private fun addLiterals(e: Add, bracketed: Boolean = false): Hit {
        val parts = e.terms.map { Lit.parts(it)!! }
        val dens = parts.map { it.second.abs() }.distinct()
        val sameDen = dens.size == 1 && parts.all { it.second.signum() > 0 }
        if (sameDen) {
            val sum = parts.fold(BigInteger.ZERO) { a, p -> a + p.first }
            val d = dens[0]
            val key = when {
                d != BigInteger.ONE -> "algebra.arith.add_numerators"
                bracketed -> "algebra.arith.brackets"
                else -> "algebra.arith.sum"
            }
            return Hit(Rule.SUM, Lit.fraction(sum, d), Message(key))
        }
        val unreduced = e.terms.withIndex().filter { !Lit.isReduced(it.value) }
        if (unreduced.isNotEmpty()) {
            val message = if (unreduced.size == 1) reduce(unreduced[0].value).message else Message(Rule.REDUCE.key)
            return Hit(Rule.REDUCE, Add(e.terms.map { if (Lit.isReduced(it)) it else reduce(it).result }), message)
        }
        val lcd = dens.fold(BigInteger.ONE) { a, b -> IntegerMath.lcm(a, b) }
        val terms = parts.map { (n, d) ->
            val k = lcd / d
            Mul(listOf(Lit.int(n * k), Pow(Lit.int(lcd), Expr.MINUS_ONE)))
        }
        return Hit(Rule.COMMON_DENOMINATOR, Add(terms), Message("algebra.arith.common_denominator", mapOf("d" to lcd.toString())))
    }

    private fun multiplyLiterals(e: Mul): Hit {
        var n = BigInteger.ONE
        var d = BigInteger.ONE
        var fractions = false
        for (f in e.factors) {
            if (isIntegerDenominator(f)) {
                d *= ((f as Pow).base as Num).value.num
                fractions = true
                continue
            }
            val (a, b) = Lit.parts(f)!!
            n *= a
            d *= b
            if (b != BigInteger.ONE) fractions = true
        }
        if (d.signum() < 0) {
            n = n.negate()
            d = d.negate()
        }
        val result = if (d == BigInteger.ONE) Lit.int(n) else Mul(listOf(Lit.int(n), Pow(Lit.int(d), Expr.MINUS_ONE)))
        return Hit(Rule.MUL, result, Message(if (fractions) "algebra.arith.fraction_product" else "algebra.arith.product"))
    }

    // ---------------------------------------------------------------- rules on innermost nodes

    private fun post(e: Expr, path: List<Int>, parent: Expr?): Hit? = when (e) {
        is Pow -> power(e, parent)
        is Mul -> product(e, parent)
        is Add -> sum(e, path)
        is Expr.Fn -> if (e.fn == Func.ABS && Lit.isLiteral(e.arg)) {
            Hit(Rule.ABS, Lit.of(Lit.value(e.arg)!!.abs()))
        } else {
            throw OutOfScopeException("algebra.unsupported.functions")
        }
        else -> null
    }

    private fun power(e: Pow, parent: Expr?): Hit? {
        val q = (e.exp as? Num)?.value ?: return null
        val b = e.base
        if (Lit.isLiteral(b)) return literalPower(e, b, q, parent)
        if (Lit.isSurd(b) && q.isInteger && q.signum > 0) {
            val (n, root) = ((b as Pow).base as Num).value to (b.exp as Num).value
            val total = root * q
            val whole = total.floor()
            val rest = total - Rational.of(whole)
            val coef = n.pow(whole.toInt())
            val result = if (rest.isZero) {
                Lit.of(coef)
            } else {
                Mul(listOf(Lit.of(coef), Pow(Num(n), Num(rest)))).let {
                    if (coef.isOne) Pow(Num(n), Num(rest)) else it
                }
            }
            return Hit(Rule.ROOT_POWER, result)
        }
        if (!q.isInteger) return null
        if (q.isZero) return Hit(Rule.POWER_ZERO, Expr.ONE)
        if (q.signum < 0) {
            if (parent is Mul) return null
            val positive = if (q == Rational.MINUS_ONE) b else Pow(b, Num(-q))
            return Hit(Rule.POWER_NEGATIVE, Mul(listOf(Expr.ONE, Pow(positive, Expr.MINUS_ONE))))
        }
        if (b is Pow) {
            val m = (b.exp as? Num)?.value
            if (m != null && m.isInteger) {
                val k = m * q
                return Hit(Rule.POWER_OF_POWER, if (k.isOne) b.base else Pow(b.base, Num(k)))
            }
            return null
        }
        if (b is Mul && !containsSum(b)) {
            val m = Monomial.of(e) ?: return Hit(Rule.POWER_OF_PRODUCT, Mul(b.factors.map { Pow(it, e.exp) }))
            return Hit(if (b.factors.any(::isDenominator)) Rule.POWER_OF_QUOTIENT else Rule.POWER_OF_PRODUCT, m.toExpr())
        }
        if (b is Add && !hasVariableDenominator(b)) {
            val n = q.num.toInt()
            if (n == 2 && b.terms.size == 2) return squareIdentity(b)
            if (n == 2) return Hit(Rule.POWER_AS_PRODUCT, Mul(listOf(b, b)))
            if (n in 3..12) return Hit(Rule.POWER_AS_PRODUCT, Mul(listOf(Pow(b, Num(Rational.of(n - 1L))), b)))
        }
        return null
    }

    private fun literalPower(e: Pow, b: Expr, q: Rational, parent: Expr?): Hit? {
        val v = Lit.value(b)!!
        if (q.isInteger) {
            if (q.isZero) {
                if (v.isZero) throw UndefinedException("0^0")
                return Hit(Rule.POWER_ZERO, Expr.ONE)
            }
            if (q.signum < 0) {
                if (v.isZero) throw UndefinedException("division by zero")
                if (q == Rational.MINUS_ONE && parent is Mul) return null
                if (!v.isInteger) {
                    return Hit(
                        Rule.POWER_NEGATIVE,
                        Pow(Lit.fraction(v.den, v.num), Num(-q)),
                        Message("algebra.power.negative_fraction")
                    )
                }
                if (q ==
                    Rational.MINUS_ONE
                ) {
                    return if (parent is Mul) null else Hit(Rule.POWER_NEGATIVE, Lit.fraction(BigInteger.ONE, v.num))
                }
                return Hit(Rule.POWER_NEGATIVE, Mul(listOf(Expr.ONE, Pow(Pow(b, Num(-q)), Expr.MINUS_ONE))))
            }
            val k = q.num.toInt()
            val bits = maxOf(v.num.bitLength(), v.den.bitLength()).toLong()
            if (q.num.bitLength() > 16 || bits * k > 20_000) throw TooLongException()
            return Hit(Rule.POWER, Lit.of(v.pow(k)))
        }
        if (q == Rational.HALF) {
            if (v.signum < 0) throw UndefinedException("square root of a negative number")
            val p = Lit.exactSqrt(v.num)
            val r = Lit.exactSqrt(v.den)
            if (p != null && r != null) return Hit(Rule.ROOT_EXACT, Lit.fraction(p, r))
            if (!v.isInteger) {
                val top: Expr = p?.let { Lit.int(it) } ?: Lit.sqrt(v.num)
                return Hit(Rule.ROOT_QUOTIENT, Mul(listOf(top, Pow(Lit.sqrt(v.den), Expr.MINUS_ONE))))
            }
            val a = Lit.squarePart(v.num)
            if (a > BigInteger.ONE) {
                val inner = Mul(listOf(Lit.int(a * a), Lit.int(v.num / (a * a))))
                return Hit(Rule.ROOT_SPLIT, Pow(inner, Lit.HALF_EXP))
            }
            return null
        }
        if (q == Rational.of(1, 3)) {
            val p = IntegerMath.exactRoot(v.num.abs(), 3)
            val r = IntegerMath.exactRoot(v.den, 3)
            if (p != null && r != null) {
                return Hit(Rule.ROOT_EXACT, Lit.fraction(if (v.signum < 0) p.negate() else p, r), Message("algebra.radical.exact_cube"))
            }
            // ∛16 = ∛(8 × 2): a factor that is a perfect cube, taken out at the next step.
            val a = if (v.isInteger) IntegerMath.extractPower(v.num.abs(), 3).first else BigInteger.ONE
            if (a > BigInteger.ONE) {
                val cube = a.pow(3)
                val inner = Mul(listOf(Lit.int(if (v.signum < 0) cube.negate() else cube), Lit.int(v.num.abs() / cube)))
                return Hit(Rule.ROOT_SPLIT, Pow(inner, CUBE_EXP), Message("algebra.radical.split_cube"))
            }
            return null
        }
        return null
    }

    private fun squareIdentity(b: Add): Hit {
        val a = b.terms[0]
        val (neg, c) = splitSign(b.terms[1])
        val middle = Mul(listOf(Expr.TWO) + displayFactor(a) + displayFactor(c))
        return if (neg) {
            Hit(Rule.SQUARE_DIFFERENCE, Add(listOf(Pow(a, Expr.TWO), Mul(listOf(Expr.MINUS_ONE, middle)), Pow(c, Expr.TWO))))
        } else {
            Hit(Rule.SQUARE_SUM, Add(listOf(Pow(a, Expr.TWO), middle, Pow(c, Expr.TWO))))
        }
    }

    /** A term used as a factor of `2ab`: kept whole (so `2 × 2x × 3` shows each part). */
    private fun displayFactor(t: Expr): List<Expr> = listOf(t)

    private fun same(a: Expr, b: Expr): Boolean = a == b || Simplifier.simplify(a) == Simplifier.simplify(b)

    private fun product(e: Mul, parent: Expr?): Hit? {
        val fs = e.factors
        // ÷ 1
        val one = fs.indexOfFirst { it is Pow && it.exp == Expr.MINUS_ONE && it.base == Expr.ONE }
        if (one >= 0) {
            val rest = fs.filterIndexed { i, _ -> i != one }
            return Hit(Rule.DIVIDE_BY_ONE, if (rest.size == 1) rest[0] else Mul(rest))
        }
        // ÷ (−k) → −(… ÷ k)
        val negDen = fs.indexOfFirst {
            it is Pow && it.exp == Expr.MINUS_ONE && (it.base as? Num)?.value?.let { v -> v.signum < 0 } == true
        }
        if (negDen >= 0 && fs.size >= 2) {
            val k = -((fs[negDen] as Pow).base as Num).value
            val rest = fs.mapIndexedNotNull { i, f ->
                if (i != negDen) {
                    f
                } else if (k.isOne) {
                    null
                } else {
                    Pow(Num(k), Expr.MINUS_ONE)
                }
            }
            return Hit(Rule.REDUCE, negate(if (rest.size == 1) rest[0] else Mul(rest)), Message("algebra.arith.sign"))
        }
        // ÷ a fraction → × its reciprocal
        val fracDen = fs.indexOfFirst {
            it is Pow &&
                it.exp == Expr.MINUS_ONE &&
                Lit.isLiteral(it.base) &&
                Lit.value(it.base)?.isInteger == false
        }
        if (fracDen >= 0) {
            val v = Lit.value((fs[fracDen] as Pow).base)!!
            val recip = Lit.fraction(v.den, v.num)
            return Hit(Rule.RECIPROCAL, Mul(fs.mapIndexed { i, f -> if (i == fracDen) recip else f }))
        }
        // √a × √b
        val roots = fs.withIndex().filter { (_, f) -> Lit.isSurd(f) && (f as Pow).exp == Lit.HALF_EXP }
        if (roots.size >= 2) {
            val (i, a) = roots[0]
            val (j, b) = roots[1]
            val na = ((a as Pow).base as Num).value
            val nb = ((b as Pow).base as Num).value
            val merged = if (na == nb) Num(na) else Pow(Num(na * nb), Lit.HALF_EXP)
            val key = if (na == nb) "algebra.radical.square" else "algebra.radical.product"
            val out = fs.withIndex().filter { it.index != j }.map { if (it.index == i) merged else it.value }
            return Hit(Rule.ROOT_PRODUCT, if (out.size == 1) out[0] else Mul(out), Message(key))
        }
        rationalize(e)?.let { return it }
        reduceCoefficient(fs)?.let { return it }
        if (fs.any { isDenominator(it) && (it as Pow).base.variables().isNotEmpty() && containsSum(it.base) }) return null
        val sums = fs.withIndex().filter { it.value is Add }
        if (sums.isNotEmpty()) return expand(e, sums.map { it.index }, parent)
        if (fs.any { it is Pow && it.base is Add }) return null
        val m = Monomial.of(e) ?: return null
        val r = m.toExpr()
        if (r == e) return null
        return Hit(Rule.MONOMIAL, r, monomialMessage(e, r))
    }

    /** `6√3/3 → 2√3`, `3(√5 + √2)/3 → √5 + √2`: an integer coefficient and an integer denominator with a common divisor. */
    private fun reduceCoefficient(fs: List<Expr>): Hit? {
        val nums = fs.withIndex().filter { (_, f) -> f is Num && f.value.isInteger }
        val dens = fs.withIndex().filter { (_, f) -> isIntegerDenominator(f) }
        if (nums.size != 1 || dens.size != 1 || fs.size < 3) return null
        if (fs.any { it is Num && !it.value.isInteger }) return null
        val n = (nums[0].value as Num).value.num
        val d = (((dens[0].value as Pow).base) as Num).value.num
        val g = n.gcd(d)
        if (g <= BigInteger.ONE) return null
        val out = ArrayList<Expr>()
        fs.forEachIndexed { i, f ->
            when (i) {
                nums[0].index -> if (n / g != BigInteger.ONE) out += Lit.int(n / g)
                dens[0].index -> if (d / g != BigInteger.ONE) out += Pow(Lit.int(d / g), Expr.MINUS_ONE)
                else -> out += f
            }
        }
        val result = if (out.size == 1) out[0] else Mul(out)
        return Hit(Rule.REDUCE, result, Message("algebra.arith.reduce", mapOf("g" to g.toString())))
    }

    private fun monomialMessage(e: Mul, r: Expr): Message {
        // (factor, in the denominator)
        val flat = ArrayList<Pair<Expr, Boolean>>()
        for (f in factorsOf(e)) {
            if (isDenominator(f)) factorsOf((f as Pow).base).forEach { flat += it to true } else flat += f to false
        }
        var literals = 0
        var denominatorLiteral = false
        val bases = HashMap<Expr, MutableList<Boolean>>()
        flat.forEachIndexed { i, (f, den) ->
            if (Lit.isLiteral(f)) {
                if (!(i == 0 && f == Expr.MINUS_ONE)) literals++
                if (den || !Lit.value(f)!!.isInteger) denominatorLiteral = true
                return@forEachIndexed
            }
            val base = when {
                f is Expr.Var || f is Expr.Const -> f
                f is Pow && (f.base is Expr.Var || f.base is Expr.Const) -> f.base
                else -> null
            } ?: return@forEachIndexed
            val negative = den || (f as? Pow)?.exp?.let { (it as? Num)?.value?.signum == -1 } == true
            bases.getOrPut(base) { ArrayList() } += negative
        }
        val merged = bases.values.any { it.size >= 2 }
        val quotient = bases.values.any { it.size >= 2 && it.any { n -> n } }
        // x/x = 1, x²y/x² = y: a base whose powers cancel out is simplified, not "exponents subtracted to 0".
        val cancelled = bases.entries.any { (b, signs) -> signs.size >= 2 && signs.any { it } && b is Expr.Var && !r.contains(b.name) }
        return when {
            cancelled && literals < 2 -> Message("algebra.power.cancel")
            merged && literals >= 2 -> Message("algebra.monomial")
            merged -> Message(if (quotient) "algebra.power.quotient" else "algebra.power.product")
            literals >= 2 -> Message(if (denominatorLiteral) "algebra.arith.simplify_fraction" else "algebra.arith.multiply_numbers")
            else -> Message("algebra.order_factors")
        }
    }

    /** a/√b → a√b/(√b·√b); a/(p + q√b) → a(p − q√b)/((p + q√b)(p − q√b)). */
    private fun rationalize(e: Mul): Hit? {
        val idx = e.factors.indexOfFirst { isDenominator(it) && (it as Pow).base.variables().isEmpty() && hasRadical(it.base) }
        if (idx < 0) return null
        val d = (e.factors[idx] as Pow).base
        val others = e.factors.filterIndexed { i, _ -> i != idx }
        val numer = others.filterNot { isDenominator(it) }.filterNot { it == Expr.ONE }
        val dens = others.filter { isDenominator(it) }
        val surds = factorsOf(d).filter { Lit.isSurd(it) }
        if (d !is Add && surds.size == 1 && factorsOf(d).all { Lit.isLiteral(it) || Lit.isSurd(it) }) {
            val r = surds[0]
            if ((r as Pow).exp != Lit.HALF_EXP) return null
            val newDen = Pow(Mul(factorsOf(d) + r), Expr.MINUS_ONE)
            return Hit(Rule.RATIONALIZE, Mul(numer + r + newDen + dens), Message("algebra.rationalize.radical", mapOf("r" to text(r))))
        }
        if (d is Add && d.terms.size == 2) {
            val conj = Add(listOf(d.terms[0], negate(d.terms[1])))
            val newDen = Pow(Mul(listOf(d, conj)), Expr.MINUS_ONE)
            return Hit(
                Rule.RATIONALIZE,
                Mul(numer + conj + newDen + dens),
                Message("algebra.rationalize.conjugate", mapOf("c" to text(conj)))
            )
        }
        return null
    }

    private fun hasRadical(e: Expr): Boolean = when (e) {
        is Pow -> Lit.isSurd(e) || hasRadical(e.base)
        is Add -> e.terms.any(::hasRadical)
        is Mul -> e.factors.any(::hasRadical)
        else -> false
    }

    private fun expand(e: Mul, sumIdx: List<Int>, parent: Expr?): Hit? {
        val fs = e.factors
        if (fs.size == 2 && fs[0] == Expr.MINUS_ONE && fs[1] is Add) {
            return Hit(Rule.NEGATE, Add((fs[1] as Add).terms.map(::negate)))
        }
        // (a + b)(a − b) = a² − b²
        for (x in sumIdx.indices) {
            for (y in x + 1 until sumIdx.size) {
                val a = fs[sumIdx[x]] as Add
                val b = fs[sumIdx[y]] as Add
                differenceOfSquares(a, b)?.let { result ->
                    val out = fs.withIndex().filter { it.index != sumIdx[y] }.map { if (it.index == sumIdx[x]) result else it.value }
                    return Hit(Rule.DIFFERENCE_OF_SQUARES, if (out.size == 1) out[0] else Mul(out))
                }
            }
        }
        // (x + 2)(x + 2) = (x + 2)², then the identity
        for (x in sumIdx.indices) {
            for (y in x + 1 until sumIdx.size) {
                val a = fs[sumIdx[x]] as Add
                if (a.terms.size == 2 && a == fs[sumIdx[y]]) {
                    val out = fs.withIndex().filter { it.index != sumIdx[y] }.map {
                        if (it.index ==
                            sumIdx[x]
                        ) {
                            Pow(a, Expr.TWO)
                        } else {
                            it.value
                        }
                    }
                    return Hit(Rule.AS_SQUARE, if (out.size == 1) out[0] else Mul(out))
                }
            }
        }
        if (sumIdx.size >= 2) {
            val a = fs[sumIdx[0]] as Add
            val b = fs[sumIdx[1]] as Add
            val terms = ArrayList<Expr>()
            for (x in a.terms) for (y in b.terms) terms += signedProduct(listOf(x, y))
            val out = fs.withIndex().filter { it.index != sumIdx[1] }.map { if (it.index == sumIdx[0]) Add(terms) else it.value }
            return Hit(Rule.DOUBLE_DISTRIBUTE, if (out.size == 1) out[0] else Mul(out))
        }
        val i = sumIdx[0]
        val sum = fs[i] as Add
        val before = fs.subList(0, i).filterNot(::isDenominator)
        val after = fs.subList(i + 1, fs.size).filterNot(::isDenominator)
        val dens = fs.filter(::isDenominator)
        val intoSum = expandFractions || parent is Add
        if (before.isEmpty() && after.isEmpty()) {
            reduceSum(e, sum, dens)?.let { return it }
            if (dens.isEmpty() || !intoSum) return null
            return Hit(
                Rule.DISTRIBUTE,
                Add(
                    sum.terms.map {
                        signedProduct(listOf(it) + dens)
                    }
                ),
                Message("algebra.expand.distribute_fraction")
            )
        }
        val keep = if (intoSum) emptyList() else dens
        val spread = if (intoSum) dens else emptyList()
        val terms = sum.terms.map { signedProduct(before + it + after + spread) }
        val multiplier = signedProduct(before + after)
        val result = if (keep.isEmpty()) Add(terms) else Mul(listOf(Add(terms)) + keep)
        return Hit(Rule.DISTRIBUTE, result, Message("algebra.expand.distribute", mapOf("k" to text(multiplier))))
    }

    /** (6 + 3√2)/3 → 2 + √2 when every coefficient and the denominator share a factor. */
    private fun reduceSum(e: Mul, sum: Add, dens: List<Expr>): Hit? {
        if (dens.size != 1 || !isIntegerDenominator(dens[0])) return null
        if (e.factors.size != 2) return null
        val q = ((dens[0] as Pow).base as Num).value.num
        val monos = sum.terms.map { Monomial.of(it) ?: return null }
        if (monos.any { !it.coef.isInteger }) return null
        val g = monos.fold(q.abs()) { acc, m -> acc.gcd(m.coef.num) }
        if (g <= BigInteger.ONE) return null
        val k = Rational.of(g)
        val terms = monos.map { Monomial(it.coef / k, it.powers).toExpr() }
        val rest = q / g
        val top = Add(terms)
        val result = if (rest == BigInteger.ONE) top else Mul(listOf(top, Pow(Lit.int(rest), Expr.MINUS_ONE)))
        return Hit(Rule.REDUCE_SUM, result, Message("algebra.arith.reduce_sum", mapOf("g" to g.toString())))
    }

    private fun differenceOfSquares(a: Add, b: Add): Expr? {
        if (a.terms.size != 2 || b.terms.size != 2) return null
        if (!same(a.terms[0], b.terms[0])) return null
        val (na, ba) = splitSign(a.terms[1])
        val (nb, bb) = splitSign(b.terms[1])
        if (na == nb || !same(ba, bb)) return null
        val first = a.terms[0]
        return Add(listOf(Pow(first, Expr.TWO), Mul(listOf(Expr.MINUS_ONE, Pow(ba, Expr.TWO)))))
    }

    private fun sum(e: Add, path: List<Int>): Hit? {
        val monos = e.terms.map { Monomial.of(it) }
        val groups = LinkedHashMap<Any, MutableList<Int>>()
        e.terms.forEachIndexed { i, t ->
            val m = monos[i]
            val key: Any = if (m == null) Unique(i) else (m.key ?: Constant)
            groups.getOrPut(key) { ArrayList() } += i
        }
        val root = path.isEmpty() && e.variables().isNotEmpty()
        if (groups.values.any { it.size >= 2 }) {
            val out = ArrayList<Expr>()
            for ((key, idx) in groups) {
                if (key is Unique) {
                    out += e.terms[idx[0]]
                    continue
                }
                val c = idx.fold(Rational.ZERO) { acc, i -> acc + monos[i]!!.coef }
                if (c.isZero) continue
                out += Monomial(c, monos[idx[0]]!!.powers).toExpr()
            }
            val ordered = if (root) displayOrder(out) else out
            val result = when (ordered.size) {
                0 -> Expr.ZERO
                1 -> ordered[0]
                else -> Add(ordered)
            }
            val radicalsOnly = groups.filter { it.value.size >= 2 }.keys.all { k -> k is Expr && factorsOf(k).all { Lit.isSurd(it) } }
            return Hit(Rule.COLLECT, result, Message(if (radicalsOnly) "algebra.radical.like" else "algebra.collect"))
        }
        if (root) {
            val ordered = displayOrder(e.terms)
            if (ordered != e.terms) return Hit(Rule.ORDER, Add(ordered))
        }
        return null
    }

    private data class Unique(val i: Int)

    private object Constant

    private companion object {
        val PATH_ORDER = Comparator<Redex> { a, b ->
            val n = minOf(a.path.size, b.path.size)
            for (i in 0 until n) {
                val c = a.path[i].compareTo(b.path[i])
                if (c != 0) return@Comparator c
            }
            a.path.size.compareTo(b.path.size)
        }
    }
}

/** The work would exceed the bounds of a step-by-step solution. */
internal class TooLongException : RuntimeException("too many steps")

/** Input outside the declared scope; [key] is the message shown. */
internal class OutOfScopeException(val key: String) : RuntimeException(key)
