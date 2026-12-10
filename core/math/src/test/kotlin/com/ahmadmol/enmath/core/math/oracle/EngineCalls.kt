package com.ahmadmol.enmath.core.math.oracle

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.sets.Bound
import com.ahmadmol.enmath.core.math.sets.Interval
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.solve.Method
import com.ahmadmol.enmath.core.math.solve.Solver
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement

/** Calls of the public engine APIs, with the answers printed in SymPy syntax. */
internal object EngineCalls {
    fun py(e: Expr): String = ExprPrinter.sympy(e)

    fun e(text: String): Expr = MathEngine.expression(text)

    fun set(s: RealSet): String = when (s) {
        RealSet.Empty -> "EmptySet"
        RealSet.All -> "Reals"
        is RealSet.Finite -> "FiniteSet(" + s.values.joinToString(", ") { py(it) } + ")"
        is RealSet.Union -> "Union(" + (s.intervals.map(::interval) + s.points.map { "FiniteSet(${py(it)})" }).joinToString(", ") + ")"
    }

    private fun interval(i: Interval): String {
        fun end(b: Bound): Pair<String, Boolean> = when (b) {
            Bound.NegInf -> "-oo" to true
            Bound.PosInf -> "oo" to true
            is Bound.Finite -> py(b.value) to !b.closed
        }
        val (lo, lo0) = end(i.low)
        val (hi, hi0) = end(i.high)
        return "Interval($lo, $hi, ${if (lo0) "True" else "False"}, ${if (hi0) "True" else "False"})"
    }

    fun solve(text: String, method: Method?): Out = when (val o = Solver.solution(text, null, method)) {
        is Outcome.Unsupported -> Out.unsupported(o.reason.key, o.log)
        is Outcome.Solved -> when (val a = o.value.answer) {
            is Statement.Solutions -> Out.solved(o.method, set(a.set), domain(o.value.domain))
            is Statement.Points -> Out.solved(
                o.method,
                mapOf(
                    "vars" to a.variables,
                    "infinite" to a.infinite,
                    "points" to a.points.map { p -> a.variables.map { py(p.getValue(it)) } }
                )
            )
            else -> Out.solved(o.method, "?" + a.text())
        }
    }

    private fun domain(d: RealSet?): Map<String, Any?> = if (d == null) emptyMap() else mapOf("domain" to set(d))

    fun expr(o: Outcome<Expr>, extra: (Outcome.Solved<Expr>) -> Map<String, Any?> = { emptyMap() }): Out = when (o) {
        is Outcome.Unsupported -> Out.unsupported(o.reason.key, o.log)
        is Outcome.Solved -> Out.solved(o.method, py(o.value), extra(o))
    }

    fun limit(o: Outcome<LimitValue>): Out = when (o) {
        is Outcome.Unsupported -> Out.unsupported(o.reason.key, o.log)
        is Outcome.Solved -> Out.solved(
            o.method,
            when (val v = o.value) {
                is LimitValue.Finite -> py(v.value)
                LimitValue.PlusInfinity -> "oo"
                LimitValue.MinusInfinity -> "-oo"
                LimitValue.DoesNotExist -> "dne"
            }
        )
    }
}
