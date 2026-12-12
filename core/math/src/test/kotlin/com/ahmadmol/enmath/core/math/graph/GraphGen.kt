package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseResult
import kotlin.math.abs
import kotlin.random.Random

/** Random functions for the graph property tests, with an independent Double evaluation. */
internal object GraphGen {
    private val parser = MathParser()

    fun parse(text: String): Expr = (parser.parse(text) as ParseResult.Ok).let { ExprBuilder.build(it.node) }

    fun poly(r: Random, degree: Int): Pair<String, (Double) -> Double> {
        val c = IntArray(degree + 1) { r.nextInt(-5, 6) }
        if (c[degree] == 0) c[degree] = if (r.nextBoolean()) 1 else -1
        val text = c.indices.reversed().filter { c[it] != 0 || it == 0 }.joinToString(" + ") { k -> "(${c[k]})x^$k" }
        return text to { x -> c.indices.sumOf { k -> c[k] * Math.pow(x, k.toDouble()) } }
    }

    /** Random P/Q with Q = Π(x − rᵢ), rᵢ halves in [−9, 9], P not vanishing at the poles; null to draw again. */
    fun rational(r: Random, maxNumDegree: Int = 3): Triple<String, (Double) -> Double, List<Double>>? {
        val poles = List(r.nextInt(1, 3)) { r.nextInt(-18, 19) / 2.0 }.distinct()
        val (p, pf) = poly(r, r.nextInt(0, maxNumDegree + 1))
        if (poles.any { abs(pf(it)) < 1e-9 }) return null
        val q = poles.joinToString(" ") { "(x − (${it.toBigDecimal().toPlainString()}))" }
        val f = { x: Double -> pf(x) / poles.fold(1.0) { acc, a -> acc * (x - a) } }
        return Triple("($p)/($q)", f, poles)
    }
}
