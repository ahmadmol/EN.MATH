package com.ahmadmol.enmath.core.math.speak

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.parse.MathParser
import com.ahmadmol.enmath.core.math.parse.ParseResult
import com.ahmadmol.enmath.core.math.render.FenceRole
import com.ahmadmol.enmath.core.math.render.MathLayouts
import com.ahmadmol.enmath.core.math.render.MathNode
import com.ahmadmol.enmath.core.math.render.MathNode.Fenced
import com.ahmadmol.enmath.core.math.render.MathNode.FunctionName
import com.ahmadmol.enmath.core.math.render.MathNode.Operator
import com.ahmadmol.enmath.core.math.render.MathNode.Row
import com.ahmadmol.enmath.core.math.render.OperatorRole

/**
 * Spoken text of mathematics for TalkBack, in Arabic and English («x تربيع زائد ثلاثة x ناقص واحد»,
 * "x squared plus three x minus one"). Works on the [MathNode] layout, so the same reading is produced for what
 * the student typed ([speak] of a [Node]) and for an expression ([speak] of an [Expr]). Words come from the
 * `speak` message bundle; a comma marks the end of a fraction, root, exponent or function argument when more
 * follows, so `√(x + 1) + 2` and `√(x + 1 + 2)` sound different.
 */
object MathSpeech {
    fun speak(e: Expr, lang: Lang): String = speak(MathLayouts.fromExpr(e), lang)

    fun speak(n: Node, lang: Lang): String = speak(MathLayouts.fromNode(n), lang)

    /** Spoken form of typed text, or null when it does not parse. */
    fun speak(text: String, lang: Lang): String? = when (val r = MathParser().parse(text)) {
        is ParseResult.Ok -> speak(r.node, lang)
        is ParseResult.Failed -> null
    }

    fun speak(n: MathNode, lang: Lang): String =
        Speaker(lang).node(n).replace(Regex("\\s+"), " ").replace(" ,", ",").replace(" ،", "،").trim()

    private class Speaker(val lang: Lang) {
        val pause = if (lang == Lang.AR) "،" else ","

        fun w(key: String, vararg args: Pair<String, String>): String = MathText.format("speak.$key", lang, args.toMap())

        fun node(n: MathNode): String = when (n) {
            is Row -> row(n.children)
            is MathNode.Number -> NumberWords.of(n.text, lang)
            is MathNode.Identifier -> identifier(n.name)
            is FunctionName -> function(n.name, null, null)
            is MathNode.Text -> n.text
            is Operator -> operator(n, prefix = n.role == OperatorRole.PREFIX)
            is MathNode.Fraction -> w("fraction", "num" to node(n.numerator), "den" to node(n.denominator))
            is MathNode.Superscript -> power(node(n.base), n.exponent)
            is MathNode.Subscript -> w("subscript", "base" to node(n.base), "sub" to node(n.subscript))
            is MathNode.Root -> root(n)
            is Fenced -> fenced(n)
            is MathNode.Abs -> w("abs", "x" to node(n.content))
        }

        fun identifier(name: String): String = when (name) {
            "π" -> w("pi")
            "∞" -> w("infinity")
            "ℝ" -> w("reals")
            "∅" -> w("empty_set")
            else -> name
        }

        fun operator(o: Operator, prefix: Boolean): String {
            if (prefix) {
                return when (o.symbol) {
                    "−", "-" -> w("negative")
                    "+" -> w("positive")
                    else -> o.symbol
                }
            }
            return when (o.symbol) {
                "+" -> w("plus")
                "−", "-" -> w("minus")
                "×", "·", "*" -> w("times")
                "÷" -> w("divided_by")
                "±" -> w("plus_minus")
                "=" -> w("eq")
                "≠" -> w("ne")
                "<" -> w("lt")
                "≤" -> w("le")
                ">" -> w("gt")
                "≥" -> w("ge")
                "∈" -> w("in")
                "∉" -> w("not_in")
                "∪" -> w("union")
                "∩" -> w("intersection")
                "!" -> w("factorial")
                "°" -> w("degrees")
                "," -> pause
                ";" -> if (lang == Lang.AR) "؛" else ";"
                else -> o.symbol
            }
        }

        /** A structure whose end must be heard when something follows it. */
        fun needsEnd(n: MathNode): Boolean = when (n) {
            is MathNode.Fraction, is MathNode.Root -> true
            is MathNode.Superscript -> !(n.exponent is MathNode.Number || n.exponent is MathNode.Identifier)
            is Fenced -> n.role == FenceRole.CALL && n.content is Row
            else -> false
        }

        fun row(children: List<MathNode>): String {
            val out = ArrayList<String>()
            var i = 0
            while (i < children.size) {
                val c = children[i]
                val head = functionHead(c)
                if (head != null && i + 1 < children.size && children[i + 1] !is Operator) {
                    val arg = children[i + 1]
                    out += function(head.first, head.second, arg)
                    i += 2
                    if (i < children.size && !isSimple(arg)) out += pause
                    continue
                }
                if (c is Operator) {
                    val prefix = c.role == OperatorRole.PREFIX
                    out += operator(c, prefix)
                } else {
                    out += node(c)
                    // 2√3 is read «two times the square root of three»
                    if (c is MathNode.Number && children.getOrNull(i + 1) is MathNode.Root) out += w("times")
                    if (i + 1 < children.size && needsEnd(c)) out += pause
                }
                i++
            }
            return out.joinToString(" ")
        }

        fun isSimple(arg: MathNode): Boolean = arg is MathNode.Number ||
            arg is MathNode.Identifier ||
            arg is Fenced &&
            (arg.content is MathNode.Number || arg.content is MathNode.Identifier)

        /** (name, power) when [n] is a function name, possibly raised (`sin²`) or with a base (`log₂`). */
        fun functionHead(n: MathNode): Pair<String, MathNode?>? = when {
            n is FunctionName -> n.name to null
            n is MathNode.Superscript && n.base is FunctionName -> (n.base as FunctionName).name to n.exponent
            n is MathNode.Subscript && n.base is FunctionName -> "log_base:" + node(n.subscript) to null
            else -> null
        }

        fun function(name: String, power: MathNode?, arg: MathNode?): String {
            val x = when (arg) {
                null -> ""
                is Fenced -> if (arg.role == FenceRole.CALL) callArgs(arg.content) else node(arg)
                else -> node(arg)
            }
            val spoken = when {
                name.startsWith("log_base:") -> w("fn.log_base", "base" to name.removePrefix("log_base:"), "x" to x)
                name == "C" || name == "P" -> {
                    val parts = (arg as? Fenced)?.content?.let { splitArgs(it) }
                    if (parts != null && parts.size == 2) {
                        w(if (name == "C") "fn.ncr" else "fn.npr", "n" to node(parts[0]), "k" to node(parts[1]))
                    } else {
                        name + " " + x
                    }
                }
                MathText.has("speak.fn.$name", lang) -> w("fn.$name", "x" to x)
                else -> name + " " + x
            }
            return if (power == null) spoken else w("fn.power", "f" to spoken, "p" to powerWord(power))
        }

        fun splitArgs(content: MathNode): List<MathNode> {
            val children = (content as? Row)?.children ?: return listOf(content)
            val parts = ArrayList<MathNode>()
            var cur = ArrayList<MathNode>()
            for (c in children) {
                if (c is Operator && c.symbol == ",") {
                    parts += if (cur.size == 1) cur[0] else Row(cur)
                    cur = ArrayList()
                } else {
                    cur += c
                }
            }
            parts += if (cur.size == 1) cur[0] else Row(cur)
            return parts
        }

        fun callArgs(content: MathNode): String = node(content)

        fun powerWord(p: MathNode): String = when ((p as? MathNode.Number)?.text) {
            "2" -> w("squared_word")
            "3" -> w("cubed_word")
            else -> w("power_word", "p" to node(p))
        }

        fun power(base: String, exp: MathNode): String = when ((exp as? MathNode.Number)?.text) {
            "2" -> w("squared", "b" to base)
            "3" -> w("cubed", "b" to base)
            else -> w("power", "b" to base, "p" to node(exp))
        }

        fun root(r: MathNode.Root): String = when ((r.index as? MathNode.Number)?.text) {
            null, "2" -> w("sqrt", "x" to node(r.radicand))
            "3" -> w("cbrt", "x" to node(r.radicand))
            else -> w("root", "n" to node(r.index!!), "x" to node(r.radicand))
        }

        fun fenced(f: Fenced): String = when (f.role) {
            FenceRole.GROUP -> w("group", "x" to node(f.content))
            FenceRole.CALL -> node(f.content)
            FenceRole.POINT -> w("point", "x" to node(f.content))
            FenceRole.SET -> if (f.content is Row &&
                (f.content as Row).children.isEmpty()
            ) {
                w("empty_set")
            } else {
                w("set", "x" to node(f.content))
            }
            FenceRole.INTERVAL -> interval(f)
        }

        fun interval(f: Fenced): String {
            val parts = splitArgs(f.content)
            if (parts.size != 2) return node(f.content)
            val a = node(parts[0])
            val b = node(parts[1])
            val lowClosed = f.open == "["
            val highClosed = f.close == "]"
            val key = when {
                lowClosed && highClosed -> "interval.closed"
                !lowClosed && !highClosed -> "interval.open"
                lowClosed -> "interval.closed_open"
                else -> "interval.open_closed"
            }
            return w(key, "a" to a, "b" to b)
        }
    }
}
