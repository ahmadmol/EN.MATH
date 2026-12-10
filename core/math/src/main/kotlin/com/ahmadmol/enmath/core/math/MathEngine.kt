package com.ahmadmol.enmath.core.math

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.equivalence.EquivalenceResult
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprBuilder
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseOptions
import com.ahmadmol.enmath.core.math.parse.ParseResult

/**
 * Entry point of `:core:math` (E03). Pure Kotlin, no Android, no external libraries (AC-E03-05).
 * Feature code calls this facade; the packages behind it (`parse`, `expr`, `equivalence`, `solve`, `calculus`,
 * `graph`, `grade`, `render`, `speak`) stay internal details where possible.
 */
object MathEngine {
    private val parser = MathParser(ParseOptions())

    fun parse(text: String): ParseResult = parser.parse(text)

    fun parseNode(text: String): Node = parser.parseOrThrow(text)

    /** Raw expression that keeps the input's domain; throws on a parse error or a non-expression. */
    fun expression(text: String): Expr = ExprBuilder.build(parser.parseOrThrow(text))

    fun simplify(text: String): Expr = Simplifier.simplify(expression(text))

    fun equivalent(a: String, b: String, domain: Map<String, VarRange> = emptyMap()): EquivalenceResult =
        Equivalence.check(expression(a), expression(b), domain)
}
