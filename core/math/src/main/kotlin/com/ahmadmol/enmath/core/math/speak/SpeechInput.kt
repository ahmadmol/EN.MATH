package com.ahmadmol.enmath.core.math.speak

import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseOptions
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.render.MathLayouts
import com.ahmadmol.enmath.core.math.render.MathNode

/** Notation the parser does not read but explanations and students write; spoken by [MathSpeech] (mn-20). */
internal sealed interface Special {
    /** `f′`, `f″`: [order] primes. */
    data class Prime(val name: String, val order: Int) : Special

    /** `x₁`, `uₙ₊₁`, `u_(n+1)`. */
    data class Sub(val base: String, val sub: MathNode) : Special

    /** `lim_(x→a) body`; [side] is +1 for `a⁺` (from the right), −1 for `a⁻`, 0 otherwise. */
    data class Limit(val variable: String, val point: MathNode, val side: Int, val body: MathNode) : Special

    /** `∫ₐᵇ body dv`, or `∫ body dv` without bounds. */
    data class Integral(val lower: MathNode?, val upper: MathNode?, val body: MathNode, val variable: String) : Special
}

/**
 * Typed text prepared for speech: each prime, subscript, limit and integral is replaced by a Greek letter the text
 * does not use (the parser reads Greek letters as variables), and the letter is spoken as the notation it stands
 * for. Primed names are read as functions before `(`, like `f`, `g` and `h`; `F`, `G` and `H` too, for primitives.
 */
internal class SpeechInput(original: String) {
    val specials = HashMap<String, Special>()
    private val functions = hashSetOf("f", "g", "h", "F", "G", "H")
    private val pool = ('α'..'ω').filter { it != 'π' && it != 'ς' && it !in original }.map { it.toString() }.iterator()

    /** Layout of [text] with its special notation replaced, or null when it does not parse. */
    fun layout(text: String): MathNode? {
        val rewritten = rewrite(text) ?: return null
        return when (val r = MathParser(ParseOptions(functionNames = functions)).parse(rewritten)) {
            is ParseResult.Ok -> MathLayouts.fromNode(r.node)
            is ParseResult.Failed -> null
        }
    }

    private fun placeholder(s: Special): String? {
        if (!pool.hasNext()) return null
        val p = pool.next()
        specials[p] = s
        return p
    }

    private fun rewrite(input: String): String? {
        var t = input
        while (true) {
            val i = t.indexOf('∫')
            if (i < 0) break
            t = integral(t, i) ?: return null
        }
        while (true) {
            val m = LIM.find(t) ?: break
            t = limit(t, m) ?: return null
        }
        var failed = false
        t = PRIME.replace(t) { m ->
            val order = if (m.groupValues[2] == "″") {
                2
            } else if (m.groupValues[2] == "‴") {
                3
            } else {
                m.groupValues[2].length
            }
            val p = placeholder(Special.Prime(m.groupValues[1], order))
            if (p == null) failed = true else functions += p
            p ?: m.value
        }
        t = SUB_CHARS.replace(t) { m ->
            if (m.groupValues[1] == "g" && t.regionMatches(m.range.first - 2, "lo", 0, 2)) return@replace m.value
            sub(m.groupValues[1], m.groupValues[2].map { SUB_MAP.getValue(it) }.joinToString("")) ?: m.value.also { failed = true }
        }
        t = SUB_LINE.replace(t) { m ->
            val s = m.groupValues[2].let { if (it.startsWith("(") || it.startsWith("{")) it.substring(1, it.length - 1) else it }
            sub(m.groupValues[1], s) ?: m.value.also { failed = true }
        }
        return if (failed) null else t
    }

    private fun sub(base: String, text: String): String? {
        val node = layout(text) ?: return null
        return placeholder(Special.Sub(base, node))
    }

    /** `∫` at [at], its bounds, then the body up to `dv`. */
    private fun integral(t: String, at: Int): String? {
        var i = at + 1
        fun bound(chars: Map<Char, Char>, marker: Char): String? {
            if (i < t.length && t[i] in chars) {
                val start = i
                while (i < t.length && t[i] in chars) i++
                return t.substring(start, i).map { chars.getValue(it) }.joinToString("")
            }
            if (i < t.length && t[i] == marker) {
                i++
                if (i < t.length && t[i] == '(') {
                    val close = matching(t, i) ?: return null
                    val s = t.substring(i + 1, close)
                    i = close + 1
                    return s
                }
                val start = i
                if (i < t.length && (t[i] == '−' || t[i] == '-')) i++
                while (i < t.length && (t[i].isLetterOrDigit() || t[i] == '.' || t[i] == '∞')) i++
                return t.substring(start, i)
            }
            return null
        }
        val lower = bound(SUB_MAP, '_')
        val upper = bound(SUP_MAP, '^')
        val d = DIFFERENTIAL.find(t, i) ?: return null
        val body = layout(t.substring(i, d.range.first).trim()) ?: return null
        val a = lower?.let { layout(it) ?: return null }
        val b = upper?.let { layout(it) ?: return null }
        if ((a == null) != (b == null)) return null
        val p = placeholder(Special.Integral(a, b, body, d.groupValues[1])) ?: return null
        return t.substring(0, at) + " " + p + " " + t.substring(d.range.last + 1)
    }

    /** `lim_(x→a)`, `lim(x→a)` or `lim x→a`, then the body up to the first relation outside brackets. */
    private fun limit(t: String, m: MatchResult): String? {
        var i = m.range.last + 1
        val open = m.groupValues[1]
        val pointText: String
        if (open.isNotEmpty()) {
            val close = matching(t, m.range.first + m.value.indexOf(open[0])) ?: return null
            pointText = t.substring(i, close).trim()
            i = close + 1
        } else {
            val start = i
            while (i < t.length && !t[i].isWhitespace()) i++
            pointText = t.substring(start, i)
        }
        var point = pointText
        var side = 0
        if (point.length > 1 && point.last() in "⁺⁻+−-") {
            side = if (point.last() in "⁺+") 1 else -1
            point = point.dropLast(1)
        }
        var depth = 0
        var end = i
        while (end < t.length) {
            val c = t[end]
            if (c in "([{") depth++
            if (c in ")]}") depth--
            if (depth < 0 || depth == 0 && c in "=≠<>≤≥") break
            end++
        }
        val body = layout(t.substring(i, end).trim()) ?: return null
        val a = layout(point) ?: return null
        val p = placeholder(Special.Limit(m.groupValues[2], a, side, body)) ?: return null
        return t.substring(0, m.range.first) + " " + p + " " + t.substring(end)
    }

    private fun matching(t: String, open: Int): Int? {
        val o = t[open]
        val c = if (o == '(') ')' else '}'
        var depth = 0
        for (k in open until t.length) {
            if (t[k] == o) depth++
            if (t[k] == c && --depth == 0) return k
        }
        return null
    }

    private companion object {
        val SUB_MAP: Map<Char, Char> =
            "₀₁₂₃₄₅₆₇₈₉₊₋ₐₑₓₙₖᵢⱼₘₚ".zip("0123456789+−aexnkijmp").toMap()
        val SUP_MAP: Map<Char, Char> = "⁰¹²³⁴⁵⁶⁷⁸⁹⁺⁻ᵃᵇᵉⁿ".zip("0123456789+−aben").toMap()
        val LIM = Regex("""(?<![A-Za-z])lim\s*_?\s*([({]?)\s*([A-Za-z])\s*(?:→|->)\s*""")
        val PRIME = Regex("""([A-Za-z])(‴|″|′+|'+)""")
        val SUB_CHARS = Regex("""([A-Za-z])([₀₁₂₃₄₅₆₇₈₉₊₋ₐₑₓₙₖᵢⱼₘₚ]+)""")
        val SUB_LINE = Regex("""([A-Za-z])_(\([^()]*\)|\{[^{}]*\}|[A-Za-z0-9]+)""")
        val DIFFERENTIAL = Regex("""(?<![A-Za-z0-9])d([A-Za-z])(?![A-Za-z0-9(])""")
    }
}
