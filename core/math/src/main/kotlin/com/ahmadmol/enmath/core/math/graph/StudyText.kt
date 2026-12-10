package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.i18n.Message

/** The study written out line by line, as in the Baccalaureate book, with keys of the `graph` bundle. */
internal object StudyText {
    private fun side(s: Side) = if (s == Side.PLUS_INFINITY) "+∞" else "−∞"

    private fun line(slope: Expr, intercept: Expr, v: String): String =
        ExprPrinter.unicode(Simplifier.add(Simplifier.mul(slope, Expr.Var(v)), intercept))

    fun lines(s: Study): List<Message> {
        val out = ArrayList<Message>()
        out += Message("graph.domain", mapOf("set" to s.domain.text()))
        val cols = s.table.columns
        for (c in cols) {
            when (val x = c.x) {
                XValue.MinusInfinity, XValue.PlusInfinity -> c.value?.let { out += limit(x.text(), it) }
                is XValue.At -> {
                    c.leftLimit?.let { out += limit(x.text() + "⁻", it) }
                    c.rightLimit?.let { out += limit(x.text() + "⁺", it) }
                }
            }
        }
        for (a in s.asymptotes) {
            out += when (a) {
                is Asymptote.Vertical -> Message("graph.asymptote.vertical", mapOf("x" to ExprPrinter.unicode(a.x)))
                is Asymptote.Horizontal -> Message(
                    "graph.asymptote.horizontal",
                    mapOf(
                        "y" to ExprPrinter.unicode(a.y),
                        "side" to side(a.side)
                    )
                )
                is Asymptote.Oblique -> Message(
                    "graph.asymptote.oblique",
                    mapOf(
                        "line" to line(a.slope, a.intercept, s.variable),
                        "side" to side(a.side)
                    )
                )
            }
            val position =
                (a as? Asymptote.Horizontal)?.let { it.position to it.side } ?: (a as? Asymptote.Oblique)?.let { it.position to it.side }
            if (position != null && position.first != 0) {
                out +=
                    Message(
                        if (position.first >
                            0
                        ) {
                            "graph.position.above"
                        } else {
                            "graph.position.below"
                        },
                        mapOf("side" to side(position.second))
                    )
            }
        }
        val shown = StudyDerivative.bookForm(s.derivative, s.variable)
        out += Message("graph.derivative", mapOf("expr" to ExprPrinter.unicode(shown)))
        StudyDerivative.signReason(shown, s.variable)?.let {
            out += Message(
                "graph.derivative.sign",
                mapOf("expr" to ExprPrinter.unicode(it.carrier), "positive" to ExprPrinter.unicode(it.positive))
            )
        }
        for (c in cols) {
            val x = c.x as? XValue.At ?: continue
            if (c.derivative == DerivativeMark.ZERO) out += Message("graph.critical", mapOf("x" to x.text()))
            if (c.derivative == DerivativeMark.UNDEFINED &&
                c.value != null
            ) {
                out += Message("graph.derivative.undefined", mapOf("x" to x.text()))
            }
        }
        s.table.intervals.forEachIndexed { i, t ->
            val key = when (t.variation) {
                Variation.INCREASING -> "graph.variation.increasing"
                Variation.DECREASING -> "graph.variation.decreasing"
                Variation.CONSTANT -> "graph.variation.constant"
                Variation.OUTSIDE_DOMAIN -> return@forEachIndexed
            }
            out += Message(key, mapOf("interval" to interval(cols[i], cols[i + 1])))
        }
        for (e in s.extrema) {
            val key = if (e.kind == ExtremumKind.MAXIMUM) "graph.extremum.max" else "graph.extremum.min"
            out += Message(key, mapOf("x" to e.point.x.text(), "y" to e.point.y.text()))
        }
        s.yIntercept?.let { out += Message("graph.intercept.y", mapOf("point" to it.text())) }
        if (s.xIntercepts.isEmpty()) out += Message("graph.intercept.x.none")
        s.xIntercepts.forEach { out += Message("graph.intercept.x", mapOf("point" to it.text())) }
        s.inflections.forEach { out += Message("graph.inflection", mapOf("point" to it.text())) }
        if (s.approximate) out += Message("graph.approximate")
        return out
    }

    private fun limit(at: String, y: YValue) = if (y == YValue.Undetermined) {
        Message("graph.limit.undetermined", mapOf("at" to at))
    } else {
        Message("graph.limit", mapOf("at" to at, "value" to y.text()))
    }

    /** Interval between two columns in French notation, closed where f is defined at the end. */
    private fun interval(a: TableColumn, b: TableColumn): String {
        val left = if (a.x is XValue.At && a.value != null) "[" else "]"
        val right = if (b.x is XValue.At && b.value != null) "]" else "["
        return left + a.x.text() + ", " + b.x.text() + right
    }
}
