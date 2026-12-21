package com.ahmadmol.enmath.core.math.speak

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import com.ahmadmol.enmath.core.math.render.FenceRole
import com.ahmadmol.enmath.core.math.render.MathLayouts
import com.ahmadmol.enmath.core.math.render.MathNode
import com.ahmadmol.enmath.core.math.render.MathNode.Fenced
import com.ahmadmol.enmath.core.math.render.MathNode.FunctionName
import com.ahmadmol.enmath.core.math.render.MathNode.Identifier
import com.ahmadmol.enmath.core.math.render.MathNode.Operator
import com.ahmadmol.enmath.core.math.render.MathNode.Row
import com.ahmadmol.enmath.core.math.render.OperatorRole
import com.ahmadmol.enmath.core.math.speak.NumberCase.ACCUSATIVE
import com.ahmadmol.enmath.core.math.speak.NumberCase.GENITIVE
import com.ahmadmol.enmath.core.math.speak.NumberCase.NOMINATIVE

/**
 * Spoken text of mathematics for TalkBack, in Arabic and English («x تربيع زائد ثلاثة x ناقص واحد»,
 * "x squared plus three x minus one"). Works on the [MathNode] layout, so the same reading is produced for what
 * the student typed ([speak] of a [Node]) and for an expression ([speak] of an [Expr]). Words come from the
 * `speak` message bundle.
 *
 * Every structure is heard to start and to end (MJ-12): an absolute value, root, exponent, fraction denominator,
 * function argument, subscript or limit whose content is more than one number or letter is closed by its own end
 * word («انتهت القيمة المطلقة», "end absolute value"); with a single number or letter inside, a pause marks its end
 * when more follows. So `|x − 1|` and `|x| − 1`, `e^(x+1)` and `e^x + 1`, `ln(x+1)` and `ln x + 1` sound different.
 * Arabic numbers are declined after the word that governs them («على اثنين»، «يساوي صفرًا»، «من اثنين وثلاثة»).
 * Typed text may use `f′`, `x₁`, `lim` and `∫`, which the parser does not read ([SpeechInput]).
 */
object MathSpeech {
    fun speak(e: Expr, lang: Lang): String = speak(MathLayouts.fromExpr(e), lang)

    fun speak(n: Node, lang: Lang): String = speak(MathLayouts.fromNode(n), lang)

    /** Spoken form of typed text, or null when it does not parse. */
    fun speak(text: String, lang: Lang): String? {
        val input = SpeechInput(text)
        val layout = input.layout(text) ?: return null
        return clean(Speaker(lang, input.specials).node(layout))
    }

    fun speak(n: MathNode, lang: Lang): String = clean(Speaker(lang, emptyMap()).node(n))

    private fun clean(s: String) = s.replace(Regex("\\s+"), " ").replace(" ,", ",").replace(" ،", "،").trim()

    private class Speaker(val lang: Lang, val specials: Map<String, Special>) {
        val pause = if (lang == Lang.AR) "،" else ","

        fun w(key: String, vararg args: Pair<String, String>): String = MathText.format("speak.$key", lang, args.toMap())

        /** [text] followed by the end word [endKey] when [content] is compound. */
        fun closed(text: String, content: MathNode, endKey: String): String =
            if (isAtom(content)) text else text + pause + " " + MathText.format(endKey, lang)

        fun node(n: MathNode, case: NumberCase = NOMINATIVE): String = when (n) {
            is Row -> row(n.children, case)
            is MathNode.Number -> NumberWords.of(n.text, lang, case)
            is Identifier -> identifier(n.name)
            is FunctionName -> function(n.name, null, null)
            is MathNode.Text -> n.text
            is Operator -> operator(n, prefix = n.role == OperatorRole.PREFIX)
            is MathNode.Fraction -> closed(
                w("fraction", "num" to node(n.numerator), "den" to node(n.denominator, GENITIVE)),
                n.denominator,
                "speak.end.fraction"
            )
            is MathNode.Superscript -> power(node(n.base, case), n.exponent)
            is MathNode.Subscript -> subscript(node(n.base), n.subscript)
            is MathNode.Root -> root(n)
            is Fenced -> fenced(n)
            is MathNode.Abs -> closed(w("abs", "x" to node(n.content, GENITIVE)), n.content, "speak.end.abs")
        }

        fun identifier(name: String): String = when (name) {
            "π" -> w("pi")
            "∞" -> w("infinity")
            "ℝ" -> w("reals")
            "∅" -> w("empty_set")
            else -> specials[name]?.let { special(it) } ?: name
        }

        fun special(s: Special): String = when (s) {
            is Special.Prime -> w(
                when (s.order) {
                    1 -> "prime"
                    2 -> "prime2"
                    else -> "prime3"
                },
                "f" to s.name
            )
            is Special.Sub -> subscript(s.base, s.sub)
            is Special.Limit -> closed(
                w(
                    "limit",
                    "v" to s.variable,
                    "a" to node(s.point, GENITIVE),
                    "side" to if (s.side == 0) "" else w(if (s.side > 0) "side.right" else "side.left"),
                    "x" to node(s.body, GENITIVE)
                ),
                s.body,
                "speak.end.limit"
            )
            is Special.Integral -> if (s.lower != null && s.upper != null) {
                w(
                    "integral",
                    "a" to node(s.lower, GENITIVE),
                    "b" to node(s.upper, GENITIVE),
                    "x" to node(s.body, GENITIVE),
                    "v" to s.variable
                )
            } else {
                w("integral_indefinite", "x" to node(s.body, GENITIVE), "v" to s.variable)
            }
        }

        fun subscript(base: String, sub: MathNode): String =
            closed(w("subscript", "base" to base, "sub" to node(sub)), sub, "speak.end.sub")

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

        /** The case of a number right after [o]: accusative after «يساوي», genitive after «من»، «إلى»، «سالب»، «زائد»… */
        fun governs(o: Operator): NumberCase = when (o.symbol) {
            "=", "≠", "≤", "≥" -> ACCUSATIVE
            ",", ";", "!", "°" -> NOMINATIVE
            else -> GENITIVE
        }

        /** A single number or letter (possibly signed, squared or with a subscript): no end word is needed. */
        fun isAtom(n: MathNode): Boolean = when (n) {
            is MathNode.Number -> true
            is Identifier -> specials[n.name].let { it == null || it is Special.Prime || it is Special.Sub && isAtom(it.sub) }
            is MathNode.Superscript -> (n.base is MathNode.Number || n.base is Identifier) && isAtom(n.exponent)
            is MathNode.Subscript -> isAtom(n.base) && isAtom(n.subscript)
            is Row -> n.children.size == 2 && (n.children[0] as? Operator)?.role == OperatorRole.PREFIX && isAtom(n.children[1])
            // a bracket, set, interval or point is heard to close; a call's argument is not
            is Fenced -> n.role != FenceRole.CALL || isAtom(n.content)
            else -> false
        }

        /** A structure followed by a pause when more follows: after its end word, or after its single number or letter. */
        fun needsPause(n: MathNode): Boolean = when (n) {
            is MathNode.Fraction, is MathNode.Root, is MathNode.Abs -> true
            is MathNode.Superscript -> !isAtom(n.exponent)
            is MathNode.Subscript -> !isAtom(n.subscript)
            is Identifier -> specials[n.name].let { it is Special.Limit || it is Special.Sub } && !isAtom(n)
            else -> false
        }

        fun row(children: List<MathNode>, case: NumberCase): String {
            val out = ArrayList<String>()
            var next = case
            var i = 0
            while (i < children.size) {
                val c = children[i]
                val after = children.getOrNull(i + 1)
                val head = functionHead(c)
                if (head != null && after != null && after !is Operator) {
                    out += function(head.first, head.second, after)
                    if (i + 2 < children.size && !isAtom(callContent(after))) out += pause
                    i += 2
                    next = NOMINATIVE
                    continue
                }
                if (c is Identifier && after is Fenced && after.role == FenceRole.CALL) {
                    out +=
                        closed(
                            w("apply", "f" to identifier(c.name), "x" to node(after.content, GENITIVE)),
                            after.content,
                            "speak.end.apply"
                        )
                    if (i + 2 < children.size && !isAtom(after.content)) out += pause
                    i += 2
                    next = NOMINATIVE
                    continue
                }
                if (c is Operator) {
                    out += operator(c, c.role == OperatorRole.PREFIX)
                    next = governs(c)
                } else {
                    out += node(c, next)
                    next = NOMINATIVE
                    // 2√3 is read «two times the square root of three»
                    if (c is MathNode.Number && after is MathNode.Root) out += w("times")
                    if (after != null && needsPause(c)) out += pause
                }
                i++
            }
            return out.joinToString(" ")
        }

        /** (name, power) when [n] is a function name, possibly raised (`sin²`) or with a base (`log₂`). */
        fun functionHead(n: MathNode): Pair<String, MathNode?>? = when {
            n is FunctionName -> n.name to null
            n is MathNode.Superscript && n.base is FunctionName -> (n.base as FunctionName).name to n.exponent
            n is MathNode.Subscript && n.base is FunctionName -> "log_base:" + node(n.subscript, GENITIVE) to null
            else -> null
        }

        fun function(name: String, power: MathNode?, arg: MathNode?): String {
            val content = arg?.let { callContent(it) }
            val x = content?.let { node(it, GENITIVE) } ?: ""
            val key = if (name.startsWith("log_base:")) "log_base" else name
            val spoken = when {
                key == "log_base" -> w("fn.log_base", "base" to name.removePrefix("log_base:"), "x" to x)
                name == "C" || name == "P" -> {
                    val parts = (arg as? Fenced)?.content?.let { splitArgs(it) }
                    if (parts != null && parts.size == 2) {
                        return w(if (name == "C") "fn.ncr" else "fn.npr", "n" to node(parts[0], GENITIVE), "k" to node(parts[1], GENITIVE))
                    }
                    "$name $x"
                }
                MathText.has("speak.fn.$name", lang) -> w("fn.$name", "x" to x)
                else -> "$name $x"
            }
            val raised = if (power == null) spoken else w("fn.power", "f" to spoken, "p" to powerWord(power))
            if (content == null) return raised
            val end = if (MathText.has("speak.end.fn.$key", lang)) "speak.end.fn.$key" else "speak.end.fn"
            return closed(raised, content, end)
        }

        fun callContent(arg: MathNode): MathNode = if (arg is Fenced && arg.role == FenceRole.CALL) arg.content else arg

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

        fun powerWord(p: MathNode): String = when ((p as? MathNode.Number)?.text) {
            "2" -> w("squared_word")
            "3" -> w("cubed_word")
            else -> w("power_word", "p" to node(p, GENITIVE))
        }

        fun power(base: String, exp: MathNode): String = when ((exp as? MathNode.Number)?.text) {
            "2" -> w("squared", "b" to base)
            "3" -> w("cubed", "b" to base)
            else -> closed(w("power", "b" to base, "p" to node(exp, GENITIVE)), exp, "speak.end.power")
        }

        fun root(r: MathNode.Root): String {
            val x = node(r.radicand, GENITIVE)
            val text = when ((r.index as? MathNode.Number)?.text) {
                null, "2" -> w("sqrt", "x" to x)
                "3" -> w("cbrt", "x" to x)
                else -> w("root", "n" to node(r.index!!), "x" to x)
            }
            return closed(text, r.radicand, "speak.end.root")
        }

        fun fenced(f: Fenced): String = when (f.role) {
            FenceRole.GROUP -> w("group", "x" to node(f.content))
            FenceRole.CALL -> node(f.content)
            FenceRole.POINT -> w("point", "x" to node(f.content))
            FenceRole.SET -> if (f.content is Row && (f.content as Row).children.isEmpty()) w("empty_set") else set(f.content)
            FenceRole.INTERVAL -> interval(f)
        }

        /** «المجموعة المؤلفة من اثنين وثلاثة»: the elements in the genitive, joined by «و». */
        fun set(content: MathNode): String {
            val items = splitArgs(content).map { node(it, GENITIVE) }
            val list = if (lang == Lang.AR) {
                items.first() + items.drop(1).joinToString("") { " " + if (it.first() in 'ء'..'ي') "و$it" else "و $it" }
            } else {
                items.joinToString(", ")
            }
            return w("set", "x" to list)
        }

        fun interval(f: Fenced): String {
            val parts = splitArgs(f.content)
            if (parts.size != 2) return node(f.content)
            val a = node(parts[0], GENITIVE)
            val b = node(parts[1], GENITIVE)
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
