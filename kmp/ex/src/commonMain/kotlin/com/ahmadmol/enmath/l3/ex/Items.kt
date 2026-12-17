package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.J
import kotlin.math.floor

/** a graph item's curve: q.f(x, v) with the slider values v (QT.graph) */
typealias ParamFn = (x: Double, v: Map<String, Double>) -> Double
/** a graph item's equation: q.eq(v) → TeX */
typealias EqFn = (v: Map<String, Double>) -> String

/** a number the way JS prints it: 2 → "2", 0.5 → "0.5", -1 → "-1" */
internal fun jsNum(d: Double): String =
    if (d.isFinite() && d == floor(d) && kotlin.math.abs(d) < 1e15) d.toLong().toString() else d.toString()

/** the functions of EM.items, ported by hand (export.json marks them "__fn__:<id>") */
private val ITEM_FNS: Map<String, Any> = mapOf(
    // g9 graph: f: (x, v) => v.m * x + v.p · eq: (v) => `y=${v.m}x${v.p < 0 ? '-' + -v.p : '+' + v.p}`
    "lin" to { x: Double, v: Map<String, Double> -> (v["m"] ?: 0.0) * x + (v["p"] ?: 0.0) },
    "linEq" to { v: Map<String, Double> -> val p = v["p"] ?: 0.0; "y=${jsNum(v["m"] ?: 0.0)}x${if (p < 0) "-" + jsNum(-p) else "+" + jsNum(p)}" },
    // bac plot: fns: [{ f: (x) => x * x * x - 3 * x, cls: 'ghost' }]
    "cubic" to { x: Double -> x * x * x - 3 * x },
    // bac graph: f: (x, v) => v.a * (x - 1) ** 2 + v.k · eq: (v) => `y=${v.a}(x-1)^{2}${v.k < 0 ? '-' + -v.k : '+' + v.k}`
    "para" to { x: Double, v: Map<String, Double> -> (v["a"] ?: 0.0) * (x - 1) * (x - 1) + (v["k"] ?: 0.0) },
    "paraEq" to { v: Map<String, Double> -> val k = v["k"] ?: 0.0; "y=${jsNum(v["a"] ?: 0.0)}(x-1)^{2}${if (k < 0) "-" + jsNum(-k) else "+" + jsNum(k)}" },
)

internal object ItemBank {
    val root: J by lazy {
        val raw = J.parse(ITEMS_JSON).raw
        @Suppress("UNCHECKED_CAST")
        val tree = walk(raw) as LinkedHashMap<String, Any?>
        @Suppress("UNCHECKED_CAST") val g9 = tree["g9"] as LinkedHashMap<String, Any?>
        @Suppress("UNCHECKED_CAST") val bac = tree["bac"] as LinkedHashMap<String, Any?>
        // types that exist in one stage only borrow from the other in the exercise gallery
        listOf("blanks", "fraction", "balance", "construct").forEach { bac[it] = g9[it] }
        g9["multi"] = bac["multi"]
        J.of(tree)
    }

    private fun walk(v: Any?): Any? = when (v) {
        is Map<*, *> -> LinkedHashMap<String, Any?>().also { m -> v.forEach { (k, x) -> m[k.toString()] = walk(x) } }
        is List<*> -> v.map { walk(it) }
        is String -> if (v.startsWith("__fn__:")) ITEM_FNS[v.removePrefix("__fn__:")] ?: error("item function ${v}") else v
        else -> v
    }
}

/* ── typed access to the item functions ── */

@Suppress("UNCHECKED_CAST")
internal fun J.paramFn(): ParamFn? = raw as? ParamFn

@Suppress("UNCHECKED_CAST")
internal fun J.eqFn(): EqFn? = raw as? EqFn
