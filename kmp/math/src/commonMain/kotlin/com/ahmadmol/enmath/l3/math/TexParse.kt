package com.ahmadmol.enmath.l3.math

/*
 * Port of js/math.js: the tokenizer and parse() of the TeX subset. The node tree mirrors the JS one
 * ({k:'frac', n, d}, {k:'ss', b, sup, sub} …) so that layout can follow render()/node() line by line.
 */

internal sealed class N {
    class Num(val v: String) : N()
    class Var(val v: String) : N()
    class Sym(val v: String) : N()
    object Punc : N()
    class Text(val v: String) : N()
    class Rm(val c: List<N>) : N()
    class Grp(val c: List<N>) : N()
    class Op(val v: String, val raw: String? = null, val rel: Boolean = false) : N()
    class Fn(val v: String) : N()
    class Del(val v: String) : N()
    class Frac(val n: List<N>, val d: List<N>, val small: Boolean) : N()
    class Sqrt(val idx: List<N>?, val b: List<N>) : N()
    class Over(val c: List<N>) : N()
    class Vec(val c: List<N>) : N()
    object Caret : N()
    object Bx : N()
    class Hl(val c: List<N>) : N()
    class Lim(var up: List<N>? = null, var lo: List<N>? = null) : N()
    class Big(val v: String, val int: Boolean, var up: List<N>? = null, var lo: List<N>? = null) : N()
    class LR(val l: String, val r: String, val c: List<N>) : N()
    class Env(val name: String, val rows: List<List<List<N>>>) : N()
    class SS(val b: N, val sup: List<N>?, val sub: List<N>?) : N()

    /** the JS node's `v` (used to spell an environment name) */
    val v0: String
        get() = when (this) {
            is Num -> v; is Var -> v; is Sym -> v; is Text -> v; is Op -> v; is Fn -> v; is Del -> v; is Big -> v
            is Punc -> ","; is Lim -> "lim"; else -> ""
        }
}

internal object TexTables {
    val SYM = mapOf(
        "infty" to "\u221e", "pi" to "\u03c0", "alpha" to "\u03b1", "beta" to "\u03b2", "gamma" to "\u03b3", "delta" to "\u03b4",
        "Delta" to "\u0394", "theta" to "\u03b8", "lambda" to "\u03bb", "mu" to "\u03bc", "sigma" to "\u03c3", "omega" to "\u03c9",
        "varphi" to "\u03c6", "phi" to "\u03c6", "epsilon" to "\u03b5", "emptyset" to "\u2205", "angle" to "\u2220", "triangle" to "\u25b3",
        "circ" to "\u2218", "deg" to "\u00b0", "ldots" to "\u2026", "cdots" to "\u22ef", "forall" to "\u2200", "exists" to "\u2203",
        "partial" to "\u2202", "prime" to "\u2032", "nabla" to "\u2207", "ell" to "\u2113", "{" to "{", "}" to "}", "%" to "%",
        "|" to "\u2016", "," to "\u2009", ";" to "\u2005", "quad" to "\u2003", "qquad" to "\u2003\u2003", "!" to "",
    )
    val REL = mapOf(
        "to" to "\u2192", "le" to "\u2264", "leq" to "\u2264", "ge" to "\u2265", "geq" to "\u2265", "ne" to "\u2260", "neq" to "\u2260",
        "approx" to "\u2248", "equiv" to "\u2261", "Rightarrow" to "\u21d2", "implies" to "\u21d2", "Leftrightarrow" to "\u21d4",
        "iff" to "\u21d4", "in" to "\u2208", "notin" to "\u2209", "subset" to "\u2282", "subseteq" to "\u2286", "perp" to "\u22a5",
        "parallel" to "\u2225", "mid" to "\u2223", "mapsto" to "\u21a6", "rightarrow" to "\u2192", "longrightarrow" to "\u27f6",
        "sim" to "\u223c", "cong" to "\u2245",
    )
    val BIN = mapOf(
        "cdot" to "\u00b7", "times" to "\u00d7", "div" to "\u00f7", "pm" to "\u00b1", "mp" to "\u2213", "cup" to "\u222a",
        "cap" to "\u2229", "setminus" to "\u2216", "wedge" to "\u2227", "vee" to "\u2228",
    )
    val FN = setOf("sin", "cos", "tan", "cot", "ln", "log", "exp", "lim", "max", "min", "arg", "det", "Im", "Re", "mod", "gcd", "card", "Var", "P", "E")
    val BB = mapOf("R" to "\u211d", "N" to "\u2115", "Z" to "\u2124", "Q" to "\u211a", "C" to "\u2102")
    val OPCH = mapOf("+" to "+", "-" to "\u2212", "=" to "=", "<" to "<", ">" to ">", "*" to "\u00d7", "/" to "/")

    /** ITAL: a–z, A–Z → Mathematical Italic (h → ℎ, the plane-1 slot is unassigned) */
    fun ital(c: String): String {
        if (c == "h") return "\u210e"
        if (c.length != 1) return c
        val ch = c[0]
        val cp = when (ch) { in 'a'..'z' -> 0x1D44E + (ch - 'a'); in 'A'..'Z' -> 0x1D434 + (ch - 'A'); else -> return c }
        val v = cp - 0x10000
        return charArrayOf((0xD800 + (v shr 10)).toChar(), (0xDC00 + (v and 0x3FF)).toChar()).concatToString()
    }
}

internal class Tok(val t: Char, val v: String) {
    fun ch(s: String) = t == 'h' && v == s
    fun cmd(s: String) = t == 'c' && v == s
}

/** thrown where the JS would throw (a TypeError on a missing token): the formula then renders as .m-err */
internal class TexError(msg: String) : RuntimeException(msg)

private fun isAsciiLetter(c: Char) = c in 'a'..'z' || c in 'A'..'Z'

internal fun tokenize(s: String): List<Tok> {
    val out = ArrayList<Tok>()
    var i = 0
    while (i < s.length) {
        val c = s[i]
        if (c == '\\') {
            var j = i + 1
            // JS: /[a-zA-Z]/.test(undefined) is true, so a trailing backslash gives an empty command either way
            if (j < s.length && isAsciiLetter(s[j])) { while (j < s.length && isAsciiLetter(s[j])) j++ } else j++
            out += Tok('c', s.substring(i + 1, minOf(j, s.length))); i = j; continue
        }
        if (c == ' ' || c == '\n') { i++; continue }
        if (c in '0'..'9' || c == '.') {
            var j = i
            while (j < s.length && (s[j] in '0'..'9' || s[j] == '.')) j++
            out += Tok('n', s.substring(i, j)); i = j; continue
        }
        out += Tok('h', c.toString()); i++
    }
    return out
}

internal fun parseTex(src: String): List<N> = TexParser(tokenize(src)).seq(null)

private class TexParser(val tk: List<Tok>) {
    var p = 0

    fun group(): List<N> {
        val t = tk.getOrNull(p) ?: return emptyList()
        if (t.ch("{")) { p++; val g = seq("}"); p++; return g }
        return listOfNotNull(atom())
    }

    fun optArg(): List<N>? {
        val t = tk.getOrNull(p)
        if (t != null && t.ch("[")) { p++; val g = seq("]"); p++; return g }
        return null
    }

    fun rawText(): String {
        val t = tk.getOrNull(p)
        if (t == null || t.v != "{") return ""
        p++
        var depth = 1
        val s = StringBuilder()
        while (p < tk.size) {
            val u = tk[p]
            if (u.ch("{")) depth++
            if (u.ch("}")) { depth--; if (depth == 0) { p++; break } }
            s.append(if (u.t == 'c') TexTables.SYM[u.v] ?: "" else u.v)
            p++
        }
        return s.toString()
    }

    fun env(name: String): N {
        val rows = mutableListOf(mutableListOf(mutableListOf<N>()))
        while (p < tk.size) {
            val t = tk[p]
            if (t.cmd("end")) { p++; group(); break }
            if (t.cmd("\\")) { p++; rows += mutableListOf(mutableListOf<N>()); continue }
            if (t.ch("&")) { p++; rows.last() += mutableListOf<N>(); continue }
            val a = atom() ?: throw TexError("env")
            rows.last().last() += a
        }
        return N.Env(name, rows.filter { r -> r.any { it.isNotEmpty() } })
    }

    fun atom(): N? {
        val t = tk.getOrNull(p++) ?: return null
        var node: N
        if (t.t == 'n') node = N.Num(t.v)
        else if (t.t == 'h') {
            val v = t.v
            node = when {
                v == "{" -> { val g = seq("}"); p++; N.Grp(g) }
                TexTables.OPCH[v] != null && v != "/" -> N.Op(TexTables.OPCH.getValue(v), raw = v)
                v == "'" -> N.Sym("\u2032")
                v.length == 1 && isAsciiLetter(v[0]) -> N.Var(v)
                v == "(" || v == ")" || v == "[" || v == "]" -> N.Del(v)
                v == "|" -> N.Del("|")
                v == "," -> N.Punc
                else -> N.Sym(v)
            }
        } else {
            val c = t.v
            node = when {
                c == "frac" || c == "dfrac" || c == "tfrac" -> { val n = group(); val d = group(); N.Frac(n, d, c == "tfrac") }
                c == "sqrt" -> { val idx = optArg(); N.Sqrt(idx, group()) }
                c == "text" -> N.Text(rawText())
                c == "mathrm" || c == "textrm" -> N.Rm(group())
                c == "mathbb" -> { val g = group(); N.Sym(TexTables.BB[g.firstOrNull()?.v0] ?: "?") }
                c == "overline" || c == "bar" -> N.Over(group())
                c == "vec" || c == "overrightarrow" -> N.Vec(group())
                c == "caret" -> N.Caret
                c == "box" -> N.Bx
                c == "hl" -> N.Hl(group())
                c == "lim" -> N.Lim()
                c == "int" || c == "sum" || c == "prod" -> N.Big(if (c == "int") "\u222b" else if (c == "sum") "\u2211" else "\u220f", c == "int")
                c == "left" -> {
                    val d = tk.getOrNull(p++) ?: throw TexError("left")
                    val inner = seq("right"); p++
                    val d2 = tk.getOrNull(p++) ?: throw TexError("right")
                    N.LR(d.v, d2.v, inner)
                }
                c == "begin" -> { val g = group(); env(g.joinToString("") { it.v0 }) }
                c in TexTables.FN -> N.Fn(c)
                TexTables.REL[c] != null -> N.Op(TexTables.REL.getValue(c), rel = true)
                TexTables.BIN[c] != null -> N.Op(TexTables.BIN.getValue(c))
                c == "lvert" || c == "rvert" -> N.Del("|")
                c == "lbrace" -> N.Del("{")
                c == "rbrace" -> N.Del("}")
                c in TexTables.SYM -> N.Sym(TexTables.SYM.getValue(c))
                else -> N.Sym(c)
            }
        }
        // scripts
        while (true) {
            val s = tk.getOrNull(p) ?: break
            if (!(s.ch("^") || s.ch("_"))) break
            val up = s.v == "^"; p++
            val g = group()
            val n0 = node
            node = when {
                n0 is N.Lim -> { if (up) n0.up = g else n0.lo = g; n0 }
                n0 is N.Big && !n0.int -> { if (up) n0.up = g else n0.lo = g; n0 }
                n0 is N.SS -> N.SS(n0.b, if (up) g else n0.sup, if (!up) g else n0.sub)
                else -> if (up) N.SS(n0, g, null) else N.SS(n0, null, g)
            }
        }
        return node
    }

    fun seq(stop: String?): List<N> {
        val out = ArrayList<N>()
        while (p < tk.size) {
            val t = tk[p]
            if (stop == "}" && t.ch("}")) break
            if (stop == "]" && t.ch("]")) break
            if (stop == "right" && t.cmd("right")) break
            atom()?.let { out += it }
        }
        return out
    }
}

/** tall(): the content holds a fraction, an environment or a big operator anywhere */
internal fun tall(nodes: List<N>?): Boolean = nodes != null && nodes.any { n ->
    when (n) {
        is N.Frac, is N.Env, is N.Big -> true
        is N.Grp -> tall(n.c); is N.Rm -> tall(n.c); is N.Hl -> tall(n.c); is N.Over -> tall(n.c); is N.Vec -> tall(n.c)
        is N.Sqrt -> tall(n.idx) || tall(n.b)
        is N.Lim -> tall(n.up) || tall(n.lo)
        is N.LR -> tall(n.c)
        is N.SS -> tall(listOf(n.b)) || tall(n.sup) || tall(n.sub)
        else -> false
    }
}

/** EMM.speak: the spoken, linear form (contentDescription) */
fun texSpeak(tex: String): String = tex
    .replace(Regex("""\\[dt]?frac\{([^{}]*)\}\{([^{}]*)\}"""), "($1)/($2)")
    .replace(Regex("""\\sqrt\{([^{}]*)\}"""), "sqrt($1)")
    .replace(Regex("""\\text\{([^{}]*)\}"""), " $1 ")
    .replace(Regex("""\\(left|right)"""), "")
    .replace("\\infty", "\u221e").replace("\\to", "\u2192").replace("\\le", "\u2264").replace("\\ge", "\u2265").replace("\\ne", "\u2260")
    .replace(Regex("""\\cdot|\\times"""), "\u00d7").replace("\\pi", "\u03c0").replace("\\", "").replace(Regex("[{}]"), "")
    .replace(Regex("""\s+"""), " ").trim()
