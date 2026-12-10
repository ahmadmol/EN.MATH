package com.ahmadmol.enmath.core.math.algebra

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.Expr.Add
import com.ahmadmol.enmath.core.math.expr.Expr.Mul
import com.ahmadmol.enmath.core.math.expr.Expr.Num
import com.ahmadmol.enmath.core.math.expr.Expr.Pow
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.number.IntegerMath
import com.ahmadmol.enmath.core.math.number.Rational
import com.ahmadmol.enmath.core.math.render.splitSign
import java.math.BigInteger

/**
 * Factoring by the Grade 9 methods, in this order: a common bracket, a difference of squares of brackets, then on
 * the expanded polynomial: the common factor, the difference of squares (with a radical when the second square is
 * not a perfect square: x² − 3), the perfect square trinomial, two numbers with a given sum and product, splitting
 * the middle term, and grouping. Each factor found is factored again until nothing applies.
 */
internal object Factoring {
    private class Part(val expr: Expr, val ruleId: String, val message: Message)

    /** Factors [p] fully, logging each step as `wrap(part)`. Null when no method applies to any factor. */
    fun factor(p: Expr, log: StepLog, wrap: (Expr) -> Expr): Expr? {
        val factors = ArrayList(factorsOf(p))
        var changed = false
        var guard = 0
        while (guard++ < 40) {
            var progressed = false
            for (i in factors.indices) {
                val q = factors[i]
                if (q !is Add) continue
                val context = { part: Expr -> wrap(productOf(factors.subList(0, i) + part + factors.subList(i + 1, factors.size))) }
                val parts = attempt(q) ?: continue
                parts.forEach { log.rewrite(context(it.expr), it.ruleId, it.message) }
                val result = parts.last().expr
                val replaced = factors.subList(0, i) + factorsOf(result) + factors.subList(i + 1, factors.size)
                factors.clear()
                factors += replaced
                progressed = true
                changed = true
                break
            }
            if (!progressed) break
        }
        if (!changed) return null
        combinePowers(factors)?.let { combined ->
            log.rewrite(wrap(productOf(combined)), "algebra.factor.power", Message("algebra.factor.power"))
            factors.clear()
            factors += combined
        }
        return productOf(factors)
    }

    /** Equal bracket factors written as a power: (x − 1)(x − 1) → (x − 1)². */
    private fun combinePowers(factors: List<Expr>): List<Expr>? {
        val out = ArrayList<Expr>()
        val counts = LinkedHashMap<Expr, Pair<Expr, Int>>()
        for (f in factors) {
            if (f !is Add) continue
            val key = Simplifier.simplify(f)
            counts[key] = (counts[key]?.first ?: f) to ((counts[key]?.second ?: 0) + 1)
        }
        if (counts.values.none { it.second > 1 }) return null
        val done = HashSet<Expr>()
        for (f in factors) {
            if (f !is Add) {
                out += f
                continue
            }
            val key = Simplifier.simplify(f)
            if (!done.add(key)) continue
            val (shown, n) = counts.getValue(key)
            out += if (n == 1) shown else Pow(shown, Num(Rational.of(n.toLong())))
        }
        return out
    }

    /** Coefficients first, then monomials, then brackets; −1 shows as a leading minus. */
    fun productOf(factors: List<Expr>): Expr {
        val flat = factors.flatMap {
            if (it is Mul &&
                it.factors.none { f -> f is Pow && f.exp == Expr.MINUS_ONE }
            ) {
                factorsOf(it)
            } else {
                listOf(it)
            }
        }
        var coef = Rational.ONE
        val rest = ArrayList<Expr>()
        for (f in flat) {
            val v = Lit.value(f)
            if (v != null) coef *= v else rest += f
        }
        val monos = rest.filter { it !is Add && !(it is Pow && it.base is Add) }
        val brackets = rest.filter { it is Add || it is Pow && it.base is Add }
        val mono = if (monos.isEmpty()) null else Monomial.of(Mul(monos + Num(coef)))
        val head: List<Expr> = when {
            mono != null -> listOf(mono.toExpr()).let { if (it[0] == Expr.ONE && brackets.isNotEmpty()) emptyList() else it }
            coef == Rational.ONE && brackets.isNotEmpty() -> emptyList()
            else -> listOf(Lit.of(coef))
        }
        val all = ArrayList<Expr>()
        for (h in head) {
            if (h == Expr.MINUS_ONE && brackets.isNotEmpty()) {
                all += Expr.MINUS_ONE
            } else if (h is Mul) {
                all += h.factors
            } else {
                all += h
            }
        }
        all += brackets
        return when (all.size) {
            0 -> Expr.ONE
            1 -> all[0]
            else -> Mul(all)
        }
    }

    // ------------------------------------------------------------------ one level of factoring of a sum

    private fun attempt(q: Add): List<Part>? {
        commonBracket(q)?.let { return it }
        bracketSquares(q)?.let { return it }
        val engine = Engine()
        val expandedSteps = try {
            engine.run(q)
        } catch (_: TooLongException) {
            return null
        }
        if (expandedSteps.isNotEmpty() && expandedSteps.any { it.ruleId != Rule.ORDER.id }) {
            val expanded = expandedSteps.last().after
            if (expanded !is Add) return null
            val rest = expandedMethods(expanded) ?: return null
            return expandedSteps.map { Part(it.after, it.ruleId, it.message) } + rest
        }
        return expandedMethods(q)
    }

    private fun expandedMethods(q: Add): List<Part>? {
        val monos = q.terms.map { Monomial.of(it) ?: return null }
        if (monos.any { m -> m.powers.any { (b, k) -> b is Num || !k.isInteger || k.signum < 0 } }) return null
        // 9 − x² = (3 − x)(3 + x) and −x² + 4 = (2 − x)(2 + x), without taking out −1 first
        if (q.terms.size == 2 && trivialContent(monos)) differenceOfSquares(q)?.let { return it }
        commonFactor(q, monos)?.let { return it }
        return when (q.terms.size) {
            2 -> differenceOfSquares(q)
            3 -> perfectSquare(q) ?: trinomial(q, monos)
            4 -> grouping(q.terms)
            else -> null
        }
    }

    // ---- common bracket: (x + 1)(x − 2) + 3(x + 1) → (x + 1)[(x − 2) + 3]

    private fun bracketList(t: Expr): List<Expr> = factorsOf(t).flatMap { f ->
        val n = (f as? Pow)?.exp?.let { (it as? Num)?.value?.toIntOrNull() }
        if (f is Pow && f.base is Add && n != null && n in 2..12) List(n) { f.base } else listOf(f)
    }

    private fun commonBracket(q: Add): List<Part>? {
        val lists = q.terms.map { t ->
            val (neg, body) = splitSign(t)
            neg to bracketList(body).toMutableList()
        }
        if (lists.none { (_, fs) -> fs.any { it is Add } }) return null
        val common = ArrayList<Expr>()
        val first = lists[0].second.filter { it is Add }
        for (c in first) {
            val key = Simplifier.simplify(c)
            if (lists.all { (_, fs) -> fs.any { it is Add && Simplifier.simplify(it) == key } }) {
                common += c
                for ((_, fs) in lists) fs.removeAt(fs.indexOfFirst { it is Add && Simplifier.simplify(it) == key })
            }
        }
        if (common.isEmpty()) return null
        val rests = lists.map { (neg, fs) ->
            val body: Expr = when {
                fs.isEmpty() -> Expr.ONE
                fs.size == 1 && fs[0] is Add -> Mul(listOf(Expr.ONE, fs[0]))
                fs.size == 1 -> fs[0]
                else -> Mul(fs)
            }
            if (!neg) {
                body
            } else if (body is Mul && body.factors[0] == Expr.ONE) {
                Mul(listOf(Expr.MINUS_ONE) + body.factors.drop(1))
            } else {
                negate(body)
            }
        }
        val inner = Add(rests)
        val shown = Mul(common + inner)
        val parts = arrayListOf(
            Part(
                shown,
                "algebra.factor.common_bracket",
                Message(
                    "algebra.factor.common_bracket",
                    mapOf(
                        "f" to text(productOf(common))
                    )
                )
            )
        )
        val steps = try {
            Engine().run(inner)
        } catch (_: TooLongException) {
            return null
        }
        steps.forEach { parts += Part(Mul(common + it.after), it.ruleId, it.message) }
        val simplified = steps.lastOrNull()?.after ?: inner
        if (simplified == Expr.ZERO) return null
        parts += Part(productOf(common + factorsOf(simplified)), "algebra.factor.tidy", Message("algebra.factor.tidy"))
        return parts
    }

    // ---- A² − B² with brackets: (x + 1)² − 4 → (x + 1 − 2)(x + 1 + 2)

    /** The base A when t = A² (a square of a bracket, a perfect-square monomial or number). */
    private fun squareRoot(t: Expr): Expr? {
        if (t is Pow) {
            val n = (t.exp as? Num)?.value
            if (n == Rational.TWO) return t.base
            if (n != null && n.isInteger && n.signum > 0 && !n.num.testBit(0)) return Pow(t.base, Num(n / Rational.TWO))
        }
        val m = Monomial.of(t) ?: return null
        if (m.coef.signum <= 0) return null
        val a = Lit.exactSqrt(m.coef.num) ?: return null
        val b = Lit.exactSqrt(m.coef.den) ?: return null
        val half = LinkedHashMap<Expr, Rational>()
        for ((base, k) in m.powers) {
            if (base is Num || !k.isInteger || k.num.testBit(0)) return null
            half[base] = k / Rational.TWO
        }
        return Monomial(Rational.of(a, b), half).toExpr()
    }

    private fun bracketSquares(q: Add): List<Part>? {
        if (q.terms.size != 2) return null
        val (n0, b0) = splitSign(q.terms[0])
        val (n1, b1) = splitSign(q.terms[1])
        if (n0 == n1) return null
        val (plus, minus) = if (!n0) b0 to b1 else b1 to b0
        if (!(plus is Pow && plus.base is Add) && !(minus is Pow && minus.base is Add)) return null
        val a = squareRoot(plus) ?: return null
        val b = squareRoot(minus) ?: return null
        val parts = ArrayList<Part>()
        val shown = Add(listOf(Pow(a, Expr.TWO), Mul(listOf(Expr.MINUS_ONE, Pow(b, Expr.TWO)))))
        if (text(shown) != text(q)) parts += Part(shown, "algebra.factor.as_squares", Message("algebra.factor.as_squares"))
        val minusBracket = Add(termsOf(a) + (if (b is Add) Mul(listOf(Expr.MINUS_ONE, b)) else negate(b)))
        val plusBracket = Add(termsOf(a) + (if (b is Add) Mul(listOf(Expr.ONE, b)) else b))
        parts += Part(
            Mul(listOf(minusBracket, plusBracket)),
            "algebra.factor.difference_of_squares",
            Message("algebra.factor.difference_of_squares")
        )
        // Simplify both brackets side by side.
        val s1 = runOrNull(minusBracket) ?: return null
        val s2 = runOrNull(plusBracket) ?: return null
        val n = maxOf(s1.size, s2.size)
        for (k in 0 until n) {
            val left = if (k < s1.size) s1[k].after else s1.lastOrNull()?.after ?: minusBracket
            val right = if (k < s2.size) s2[k].after else s2.lastOrNull()?.after ?: plusBracket
            val m = listOfNotNull(s1.getOrNull(k)?.message, s2.getOrNull(k)?.message).distinct()
            parts +=
                Part(
                    Mul(listOf(left, right)),
                    "algebra.factor.simplify_brackets",
                    if (m.size ==
                        1
                    ) {
                        m[0]
                    } else {
                        Message("algebra.factor.simplify_brackets")
                    }
                )
        }
        val l = s1.lastOrNull()?.after ?: minusBracket
        val r = s2.lastOrNull()?.after ?: plusBracket
        if (l == Expr.ZERO || r == Expr.ZERO) return null
        parts += Part(productOf(factorsOf(l) + factorsOf(r)), "algebra.factor.tidy", Message("algebra.factor.tidy"))
        return parts
    }

    private fun runOrNull(e: Expr): List<EngineStep>? = try {
        Engine().run(e)
    } catch (_: TooLongException) {
        null
    }

    // ---- common factor: 6x² + 9x → 3x(2x + 3)

    private fun trivialContent(monos: List<Monomial>): Boolean {
        if (!monos.all { it.coef.isInteger }) return false
        val content = monos.fold(BigInteger.ZERO) { g, m -> g.gcd(m.coef.num) }
        val shared = monos[0].powers.keys.any { v -> monos.all { (it.powers[v] ?: Rational.ZERO).signum > 0 } }
        return content == BigInteger.ONE && !shared
    }

    private fun commonFactor(q: Add, monos: List<Monomial>): List<Part>? {
        val integral = monos.all { it.coef.isInteger }
        var content = if (integral) monos.fold(BigInteger.ZERO) { g, m -> g.gcd(m.coef.num) } else BigInteger.ONE
        if (content.signum() == 0) content = BigInteger.ONE
        val vars = monos[0].powers.keys.filter { v -> monos.all { (it.powers[v] ?: Rational.ZERO).signum > 0 } }
        val gp = LinkedHashMap<Expr, Rational>()
        for (v in vars) gp[v] = monos.minOf { it.powers.getValue(v) }
        val leadingNegative = monos[0].coef.signum < 0
        val degree = monos.maxOf { m -> m.powers.values.fold(Rational.ZERO) { a, b -> a + b } }
        val negative = leadingNegative && (content > BigInteger.ONE || gp.isNotEmpty() || degree >= Rational.TWO)
        if (content == BigInteger.ONE && gp.isEmpty() && !negative) return null
        val g = Rational.of(if (negative) content.negate() else content)
        val gExpr = Monomial(g, gp).toExpr()
        val quotients = monos.map { m ->
            val powers = LinkedHashMap(m.powers)
            for ((v, k) in gp) powers[v] = powers.getValue(v) - k
            Monomial(m.coef / g, powers).toExpr()
        }
        val result = Mul(factorsOf(gExpr) + Add(quotients))
        return listOf(Part(result, "algebra.factor.common", Message("algebra.factor.common", mapOf("f" to text(gExpr)))))
    }

    // ---- a² − b² = (a − b)(a + b)

    private fun differenceOfSquares(q: Add): List<Part>? {
        val (n0, b0) = splitSign(q.terms[0])
        val (n1, b1) = splitSign(q.terms[1])
        if (n0 == n1) return null
        val (plus, minus) = if (!n0) b0 to b1 else b1 to b0
        var a = squareRoot(plus)
        var b = squareRoot(minus)
        // x² − 3 = (x − √3)(x + √3): a radical when the other square has a variable.
        if (a != null && b == null && a.variables().isNotEmpty()) b = radicalOf(minus)
        if (b != null && a == null && b.variables().isNotEmpty()) a = radicalOf(plus)
        if (a == null || b == null) return null
        val parts = ArrayList<Part>()
        val shown = Add(listOf(Pow(a, Expr.TWO), Mul(listOf(Expr.MINUS_ONE, Pow(b, Expr.TWO)))))
        if (text(shown) != text(q)) parts += Part(shown, "algebra.factor.as_squares", Message("algebra.factor.as_squares"))
        parts += Part(
            Mul(listOf(Add(listOf(a, negate(b))), Add(listOf(a, b)))),
            "algebra.factor.difference_of_squares",
            Message("algebra.factor.difference_of_squares")
        )
        return parts
    }

    private fun radicalOf(t: Expr): Expr? {
        val v = Lit.value(t) ?: return null
        if (!v.isInteger || v.signum <= 0) return null
        if (Lit.exactSqrt(v.num) != null) return null
        val s = Lit.squarePart(v.num)
        return if (s == BigInteger.ONE) Lit.sqrt(v.num) else Mul(listOf(Lit.int(s), Lit.sqrt(v.num / (s * s))))
    }

    // ---- a² ± 2ab + b² = (a ± b)²

    private fun perfectSquare(q: Add): List<Part>? {
        val t = q.terms
        for (i in 0..2) {
            for (j in 0..2) {
                if (i == j) continue
                val k = 3 - i - j
                if (i > j) continue
                if (splitSign(t[i]).first || splitSign(t[j]).first) continue
                val a = squareRoot(t[i]) ?: continue
                val b = squareRoot(t[j]) ?: continue
                val twoAB = Simplifier.simplify(Mul(listOf(Expr.TWO, a, b)))
                val middle = Simplifier.simplify(t[k])
                val sign = when (middle) {
                    twoAB -> false
                    Simplifier.simplify(Simplifier.neg(twoAB)) -> true
                    else -> continue
                }
                val shownMiddle = Mul(listOf(Expr.TWO, a, b))
                val shown =
                    Add(listOf(Pow(a, Expr.TWO), if (sign) Mul(listOf(Expr.MINUS_ONE, shownMiddle)) else shownMiddle, Pow(b, Expr.TWO)))
                val parts = ArrayList<Part>()
                if (text(shown) != text(q)) parts += Part(shown, "algebra.factor.show_square", Message("algebra.factor.show_square"))
                val base = Add(listOf(a, if (sign) negate(b) else b))
                val rule = if (sign) "algebra.factor.square_difference" else "algebra.factor.square_sum"
                parts += Part(Pow(base, Expr.TWO), rule, Message(rule))
                return parts
            }
        }
        return null
    }

    // ---- x² + bx + c = (x + p)(x + q) with p + q = b, pq = c; ax² + bx + c by splitting the middle term

    private fun trinomial(q: Add, monos: List<Monomial>): List<Part>? {
        val vars = monos.flatMap { it.powers.keys }.distinct()
        if (vars.size != 1) return null
        val v = vars[0]
        val degs = monos.map { it.powers[v] ?: Rational.ZERO }
        val k = degs.minOf { if (it.isZero) Rational.of(Long.MAX_VALUE) else it }
        if (!k.isInteger || degs.sorted() != listOf(Rational.ZERO, k, k * Rational.TWO)) return null
        if (monos.any { !it.coef.isInteger }) return null
        fun coef(d: Rational) = monos[degs.indexOf(d)].coef.num
        val a = coef(k * Rational.TWO)
        val b = coef(k)
        val c = coef(Rational.ZERO)
        val m: Expr = if (k.isOne) v else Pow(v, Num(k))
        val pair = sumProduct(b, a * c) ?: return null
        val (p, r) = pair
        if (a == BigInteger.ONE) {
            val ordered = listOf(p, r).sortedByDescending { it }
            val result = Mul(ordered.map { Add(listOf(m, Lit.int(it))) })
            return listOf(
                Part(
                    result,
                    "algebra.factor.sum_product",
                    Message(
                        "algebra.factor.sum_product",
                        mapOf(
                            "sum" to b.toString().minusSign(),
                            "product" to c.toString().minusSign(),
                            "p" to p.toString().minusSign(),
                            "q" to r.toString().minusSign()
                        )
                    )
                )
            )
        }
        for ((x, y) in listOf(p to r, r to p)) {
            val split = listOf(
                Monomial(Rational.of(a), mapOf(v to k * Rational.TWO)).toExpr(),
                Monomial(Rational.of(x), mapOf(v to k)).toExpr(),
                Monomial(Rational.of(y), mapOf(v to k)).toExpr(),
                Lit.int(c)
            )
            val grouped = grouping(split, pairings = listOf(listOf(0, 1, 2, 3))) ?: continue
            val first = Part(
                Add(split),
                "algebra.factor.split_middle",
                Message(
                    "algebra.factor.split_middle",
                    mapOf(
                        "ac" to (a * c).toString().minusSign(),
                        "b" to b.toString().minusSign(),
                        "p" to x.toString().minusSign(),
                        "q" to y.toString().minusSign()
                    )
                )
            )
            return listOf(first) + grouped
        }
        return null
    }

    private fun String.minusSign() = replace('-', '−')

    /** Integers p, q with p + q = s and pq = prod. */
    private fun sumProduct(s: BigInteger, prod: BigInteger): Pair<BigInteger, BigInteger>? {
        if (prod.signum() == 0) return null
        val divisors = IntegerMath.divisors(prod.abs()) ?: return null
        for (d in divisors) {
            for (p in listOf(d, d.negate())) {
                val r = prod / p
                if (p * r == prod && p + r == s) return p to r
            }
        }
        return null
    }

    // ---- grouping: ax + ay + bx + by → a(x + y) + b(x + y) → (x + y)(a + b)

    private fun grouping(
        terms: List<Expr>,
        pairings: List<List<Int>> = listOf(listOf(0, 1, 2, 3), listOf(0, 2, 1, 3), listOf(0, 3, 1, 2))
    ): List<Part>? {
        if (terms.size != 4) return null
        val monos = terms.map { Monomial.of(it) ?: return null }
        for (order in pairings) {
            val (g1, b1) = pairFactor(monos[order[0]], monos[order[1]]) ?: continue
            val (g2, b2) = pairFactor(monos[order[2]], monos[order[3]]) ?: continue
            if (Simplifier.simplify(b1) != Simplifier.simplify(b2)) continue
            val parts = ArrayList<Part>()
            if (order !=
                listOf(0, 1, 2, 3)
            ) {
                parts += Part(Add(order.map { terms[it] }), "algebra.factor.reorder", Message("algebra.factor.reorder"))
            }
            val left = groupTerm(g1, b1)
            val right = groupTerm(g2, b2)
            parts += Part(Add(listOf(left, right)), "algebra.factor.grouping", Message("algebra.factor.grouping"))
            parts += Part(
                Mul(listOf(b1, Add(listOf(g1, g2)))),
                "algebra.factor.common_bracket",
                Message("algebra.factor.common_bracket", mapOf("f" to text(b1)))
            )
            return parts
        }
        return null
    }

    private fun groupTerm(g: Expr, b: Expr): Expr = when (g) {
        Expr.ONE -> Mul(listOf(Expr.ONE, b))
        Expr.MINUS_ONE -> Mul(listOf(Expr.MINUS_ONE, b))
        else -> {
            val (neg, body) = splitSign(g)
            val prod = Mul(factorsOf(body) + b)
            if (neg) negate(prod) else prod
        }
    }

    /** Common factor of two terms (with the sign of the first) and the bracket left. */
    private fun pairFactor(x: Monomial, y: Monomial): Pair<Expr, Expr>? {
        if (!x.coef.isInteger || !y.coef.isInteger) return null
        var content = x.coef.num.gcd(y.coef.num)
        if (content.signum() == 0) return null
        if (x.coef.signum < 0) content = content.negate()
        val gp = LinkedHashMap<Expr, Rational>()
        for ((v, k) in x.powers) {
            val other = y.powers[v] ?: continue
            gp[v] = minOf(k, other)
        }
        val g = Rational.of(content)
        fun quotient(m: Monomial): Expr {
            val powers = LinkedHashMap(m.powers)
            for ((v, k) in gp) powers[v] = powers.getValue(v) - k
            return Monomial(m.coef / g, powers).toExpr()
        }
        return Monomial(g, gp).toExpr() to Add(listOf(quotient(x), quotient(y)))
    }
}
