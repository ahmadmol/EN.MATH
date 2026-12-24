package com.ahmadmol.enmath.l3.sec.tools

import com.ahmadmol.enmath.core.math.MathEngine
import com.ahmadmol.enmath.core.math.calculus.LimitPoint
import com.ahmadmol.enmath.core.math.calculus.LimitValue
import com.ahmadmol.enmath.core.math.calculus.Side
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.render.Latex
import com.ahmadmol.enmath.core.math.steps.Outcome
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Statements
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.model.StudyStage
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random

/*
 * The Baccalaureate's calculus in the step-by-step solver: derivative, limit, primitive and integral, all from the
 * maths engine (`:engine`), whose every step is verified. No screen code here; specs/engine-tools.md.
 */

/** what the student asks: [f] and the bounds are engine text ([engineText]); [at] = "+inf", "-inf" or a number */
internal data class CalcAsk(val op: String, val f: String, val at: String = "", val side: String = "both", val from: String = "", val to: String = "")

/** the solver's operations for the Baccalaureate; "eq" is the site's equation solver */
internal val CALC_OPS = listOf(
    "eq" to A("معادلة", "Equation"), "der" to A("مشتق", "Derivative"), "lim" to A("نهاية", "Limit"),
    "prim" to A("تابع أصلي", "Primitive"), "int" to A("تكامل", "Integral"),
    "log" to A("أسية ولوغاريتمية", "Exponential and log"), "trig" to A("معادلة مثلثية", "Trigonometric"), "cpx" to A("جذور عقدية", "Complex roots"),
)

/** the operations whose text is an equation, not a function */
internal val EQ_OPS = setOf("log", "trig", "cpx")

/** the two sides of an equation typed as engine text; null while it cannot be read */
internal fun sidesOf(text: String): Pair<Expr, Expr>? = try {
    (Statements.relation(MathEngine.parseNode(text)) as? Statement.Relation)?.let { it.lhs to it.rhs }
} catch (_: RuntimeException) { null }

internal fun readableAsk(q: CalcAsk): Boolean = if (q.op in EQ_OPS) sidesOf(q.f) != null else exprOf(q.f) != null

/** an answer, or the engine's own reason for having none */
internal class CalcAnswer(val sol: Sol?, val reason: Ar?)

/** the keypad's linear form in the engine's syntax (the keys eˣ and xⁿ are printed signs, not maths text) */
internal fun engineText(lin: String): String = lin.replace("eˣ", "e^(x)").replace("xⁿ", "x^").replace("²", "^2")

internal fun exprOf(text: String): Expr? = if (text.isBlank()) null else try { MathEngine.expression(text) } catch (_: RuntimeException) { null }

private fun ar(m: Message): Ar = A(m.text(Lang.AR), m.text(Lang.EN))

/** engine TeX in the subset the app typesets: infinities and words come as `\mathrm{…}` names */
internal fun calcTex(s: String): String = s
    .replace("\\mathrm{+∞}", "+\\infty").replace("\\mathrm{−∞}", "-\\infty").replace("\\mathrm{-∞}", "-\\infty")
    .replace(Regex("""\\mathrm\{([^{}]*[\u0600-\u06FF][^{}]*)\}""")) { "\\text{${it.groupValues[1]}}" }
    .replace("\\mathrm{0⁺}", "0^{+}").replace("\\mathrm{0⁻}", "0^{-}")

internal fun texOf(e: Expr): String = calcTex(Latex.of(e))

private fun paren(e: Expr): String = texOf(e).let { if (e is Expr.Add) "\\left($it\\right)" else it }

private fun pointTex(at: String): String = when (at) {
    "+inf" -> "+\\infty"
    "-inf" -> "-\\infty"
    else -> exprOf(at)?.let(::texOf) ?: at
}

/** the engine's printed point ("2", "0⁺", "−∞") in TeX */
private fun pointArg(s: String): String = s.replace("∞", "\\infty").replace("−", "-").replace("⁺", "^{+}").replace("⁻", "^{-}")

internal fun problemTex(q: CalcAsk): String {
    if (q.op in EQ_OPS) return try { (Statements.relation(MathEngine.parseNode(q.f)) as? Statement.Relation)?.let(::stTex)?.let(::calcTex) } catch (_: RuntimeException) { null } ?: q.f
    val f = exprOf(q.f)?.let(::paren) ?: q.f
    return when (q.op) {
        "der" -> "\\left(${exprOf(q.f)?.let(::texOf) ?: q.f}\\right)'"
        "lim" -> "\\lim_{x\\to ${pointTex(q.at)}${when (q.side) { "right" -> "^{+}"; "left" -> "^{-}"; else -> "" }}}$f"
        "int" -> "\\int_{${pointTex(q.from)}}^{${pointTex(q.to)}}$f\\,dx"
        else -> "\\int $f\\,dx"
    }
}

private fun valueTex(v: LimitValue): String = when (v) {
    is LimitValue.Finite -> texOf(v.value)
    LimitValue.PlusInfinity -> "+\\infty"
    LimitValue.MinusInfinity -> "-\\infty"
    LimitValue.DoesNotExist -> "\\text{${t("غير موجودة", "does not exist")}}"
}

private fun <V> run(o: Outcome<V>, then: (Outcome.Solved<V>) -> Sol): CalcAnswer = when (o) {
    is Outcome.Solved -> CalcAnswer(then(o), null)
    is Outcome.Unsupported -> CalcAnswer(null, ar(o.reason))
}

/** asks the engine. Slow for hard functions: call it off the main thread. */
internal fun calculus(q: CalcAsk): CalcAnswer {
    if (q.op in EQ_OPS) return equation(q)
    val f = exprOf(q.f) ?: return CalcAnswer(null, A("لم أستطع قراءة هذا التابع. راجع الأقواس والرموز.", "I could not read this function. Check the brackets and symbols."))
    val lines = { s: Step -> stepLines(q, s) }
    return try {
        when (q.op) {
            "der" -> run(MathEngine.derivative(q.f)) { o -> Sol(stepsOf(o.steps, lines), emptyList(), "der", "f'(x)=${texOf(o.value)}") }
            "lim" -> {
                val at = when (q.at) {
                    "+inf" -> LimitPoint.PlusInfinity
                    "-inf" -> LimitPoint.MinusInfinity
                    else -> LimitPoint.At(exprOf(q.at)?.takeIf { it.variables().isEmpty() } ?: return CalcAnswer(null, A("اكتب عددًا يقترب منه x.", "Type the number x tends to.")))
                }
                val side = when (q.side) { "left" -> Side.LEFT; "right" -> Side.RIGHT; else -> Side.BOTH }
                run(MathEngine.limit(q.f, "x", at, side)) { o -> Sol(stepsOf(o.steps, lines), emptyList(), "lim", "${problemTex(q)}=${valueTex(o.value)}") }
            }
            "int" -> {
                if (listOf(q.from, q.to).any { exprOf(it)?.variables()?.isEmpty() != true }) return CalcAnswer(null, A("اكتب حدّي التكامل عددين.", "Type both bounds as numbers."))
                run(MathEngine.integral(q.f, "x", q.from, q.to)) { o -> Sol(stepsOf(o.steps, lines), emptyList(), "int", "${problemTex(q)}=${texOf(o.value)}") }
            }
            else -> run(MathEngine.antiderivative(q.f)) { o -> Sol(stepsOf(o.steps, lines), emptyList(), "prim", "F(x)=${texOf(o.value)}+c") }
        }
    } catch (_: RuntimeException) {
        // an expression outside every rule of the engine: say so instead of crashing the tool
        CalcAnswer(null, A("هذا التابع خارج ما يحلّه المحلّل الآن: ${"$"}${texOf(f)}${"$"}", "This function is outside what the solver handles now: ${"$"}${texOf(f)}${"$"}"))
    }
}

private val UNREAD = A("لم أستطع قراءة هذه المعادلة. راجع الأقواس والرموز.", "I could not read this equation. Check the brackets and symbols.")

/** the answer card's lines: one alternative on each */
private fun rows(s: Statement): String = ((s as? Statement.AnyOf)?.relations ?: listOf(s)).joinToString("\n") { calcTex(stTex(it).orEmpty()) }

/** an equation with ln, e, sin, cos or tan, or a quadratic one in the complex numbers */
private fun equation(q: CalcAsk): CalcAnswer {
    if (sidesOf(q.f) == null) return CalcAnswer(null, UNREAD)
    val lines = { s: Step ->
        // several alternatives do not fit on one line of the card: one under the other
        val many = (s.after as? Statement.AnyOf)?.relations?.takeIf { r -> r.size > 2 || r.sumOf { it.text().length } > 26 }
        many?.mapIndexed { i, r -> (if (i == 0) "" else "\\text{${t("أو", "or")}}\\quad ") + calcTex(stTex(r).orEmpty()) } ?: listOfNotNull(stTex(s.after)?.let(::calcTex))
    }
    return when (q.op) {
        "trig" -> run(MathEngine.trig(q.f)) { o ->
            val general = o.steps.dropLast(1).lastOrNull()?.after
            val answer = if (o.value.families.isEmpty() || general == null) "S=\\emptyset" else rows(general) + "\n${o.value.parameter}\\in\\mathbb{Z}"
            Sol(stepsOf(o.steps, lines), emptyList(), "trig", answer)
        }
        "cpx" -> run(MathEngine.complexRoots(q.f)) { o -> Sol(stepsOf(o.steps, lines), emptyList(), "cpx", rows(o.steps.last().after)) }
        else -> run(MathEngine.solve(q.f, stage = StudyStage.BAC)) { o -> Sol(stepsOf(o.steps, lines), emptyList(), "log", calcTex(stTex(o.value.answer).orEmpty())) }
    }
}

private fun stepsOf(steps: List<Step>, lines: (Step) -> List<String>): List<SStep> =
    steps.mapIndexed { i, s -> SStep(calcRule(s.ruleId, i), lines(s), ar(s.explanation)) }

private fun stepLines(q: CalcAsk, s: Step): List<String> {
    val b = (s.before as? Statement.Expression)?.expr
    val a = (s.after as? Statement.Expression)?.expr ?: return listOf(s.after.text())
    if (b == null) return listOf(texOf(a))
    val id = s.ruleId
    return when {
        id.startsWith("limit.") -> {
            val pt = s.explanation.args["point"]?.let(::pointArg) ?: pointTex(q.at)
            val l = "\\lim_{x\\to $pt}"
            listOf("$l${paren(b)}", "=" + if (a.contains("x")) l + paren(a) else "\\hl{${texOf(a)}}")
        }
        id.startsWith("derivative.simplify") -> listOf("=\\hl{${texOf(a)}}")
        id.startsWith("derivative.") -> listOf("\\left(${texOf(b)}\\right)'", "=${texOf(a)}")
        id == "antiderivative.result" -> listOf("F(x)=\\hl{${texOf(a)}+c}")
        id.startsWith("antiderivative.simplify") || id.startsWith("antiderivative.expand") || id.startsWith("antiderivative.split") -> listOf(texOf(b), "=${texOf(a)}")
        id == "antiderivative.by_parts" -> {
            fun arg(k: String) = s.explanation.args[k]?.let(::exprOf)?.let(::texOf) ?: "\\,?"
            listOf("u=${arg("u")},\\quad v'=${arg("dv")}", "u'=${arg("du")},\\quad v=${arg("v")}")
        }
        id == "antiderivative.by_parts_result" -> {
            fun arg(k: String) = s.explanation.args[k]?.let(::exprOf)?.let(::texOf) ?: "\\,?"
            listOf("${arg("uv")}-\\left(${arg("G")}\\right)", "=${texOf(a)}")
        }
        id.startsWith("antiderivative.") -> listOf("${texOf(b)}\\ \\to\\ ${texOf(a)}")
        id == "integral.result" || id == "integral.result_chasles" -> listOf("${problemTex(q)}=\\hl{${texOf(a)}}")
        id == "integral.fundamental" -> listOf("F(${pointTex(q.to)})-F(${pointTex(q.from)})", "=${texOf(b)}", "=\\hl{${texOf(a)}}")
        else -> listOf(texOf(b), "=${texOf(a)}")
    }
}

/** the tag of a calculus step: by its full id, then its family */
internal fun calcRule(id: String, i: Int): Ar {
    val k = id.substringAfter('.')
    return CALC_RULES[id] ?: CALC_RULES[k] ?: RULES[id] ?: RULES[k] ?: when {
        k.startsWith("simplify") -> A("التبسيط", "Simplify")
        k.startsWith("table") || k.startsWith("affine") -> A("جدول التوابع الأصلية", "Table of primitives")
        k.startsWith("u_prime") -> A("شكل مشهور مع u′", "A known form with u′")
        k.startsWith("by_parts") -> A("التكامل بالتجزئة", "Integration by parts")
        k.startsWith("famous") -> A("نهاية شهيرة", "A famous limit")
        k.startsWith("growth") -> A("تزايد مقارن", "Compared growth")
        k.startsWith("check_domain") -> A("المقارنة بمجموعة التعريف", "Compare with the domain")
        k.startsWith("factor") || k.startsWith("write_squares") -> A("التحليل إلى عوامل", "Factor")
        k.startsWith("canonical") -> A("الشكل القانوني", "Canonical form")
        k.startsWith("isolate_square") || k.startsWith("square") -> A("الجذر التربيعي", "Square root")
        k.startsWith("zero_factor") || k.startsWith("power_zero") -> A("خاصية الجداء الصفري", "Zero-product property")
        k.startsWith("sign_table") -> A("جدول الإشارات", "Sign table")
        k.startsWith("root") || k.startsWith("no_root") || k.startsWith("forbidden") -> A("جذور كل عامل", "Roots of each factor")
        k.startsWith("solution") || k == "impossible" || k == "always" -> A("مجموعة الحلول", "The solution set")
        k == "double_root" -> A("جذر مضاعف", "A double root")
        k.startsWith("over_zero") -> A("عدد على صفر", "A number over zero")
        k.startsWith("zero_") -> A("إشارة الصفر", "The sign of zero")
        k.startsWith("reference") -> A("نهاية مرجعية", "A reference limit")
        k.startsWith("squeeze") -> A("الإحاطة", "Squeeze")
        k.startsWith("both_sides") || k.startsWith("no_limit") -> A("من الجهتين", "From both sides")
        k.startsWith("result") -> A("النتيجة", "Result")
        k.startsWith("abs") || k.startsWith("piece") -> A("تجزئة المجال", "Split the interval")
        else -> A("الخطوة ${i + 1}", "Step ${i + 1}")
    }
}

private val CALC_RULES = mapOf(
    "derivative.polynomial" to A("مشتق كثير الحدود", "Derivative of a polynomial"),
    "derivative.sum" to A("مشتق المجموع", "Sum rule"),
    "derivative.product" to A("مشتق الجداء", "Product rule"),
    "derivative.quotient" to A("مشتق القسمة", "Quotient rule"),
    "derivative.reciprocal" to A("مشتق المقلوب", "Reciprocal rule"),
    "derivative.power_chain" to A("مشتق القوة", "Power rule"),
    "derivative.table" to A("جدول المشتقات", "Table of derivatives"),
    "derivative.constant" to A("مشتق الثابت", "A constant"),
    "derivative.sqrt" to A("مشتق الجذر", "Root rule"),
    "derivative.exp" to A("مشتق الأسّي", "Exponential"),
    "derivative.exp_base" to A("مشتق الأسّي", "Exponential"),
    "derivative.ln" to A("مشتق اللوغاريتم", "Logarithm"),
    "derivative.ln_abs" to A("مشتق اللوغاريتم", "Logarithm"),
    "derivative.sin" to A("مشتق الجيب", "Sine"),
    "derivative.cos" to A("مشتق جيب التمام", "Cosine"),
    "derivative.tan" to A("مشتق الظل", "Tangent function"),
    "limit.substitution" to A("تعويض مباشر", "Direct substitution"),
    "limit.factor" to A("التحليل إلى عوامل", "Factor"),
    "limit.cancel" to A("اختصار العامل المشترك", "Cancel the common factor"),
    "limit.conjugate" to A("الضرب بالمرافق", "Use the conjugate"),
    "limit.dominant_term" to A("الحد الأعلى درجة", "The leading term"),
    "limit.dominant_quotient" to A("قسمة الحدين الأعلى درجة", "Ratio of leading terms"),
    "limit.factor_dominant" to A("إخراج الحد المسيطر", "Factor out the leading term"),
    "limit.sum" to A("نهاية مجموع", "Limit of a sum"),
    "limit.product" to A("نهاية جداء", "Limit of a product"),
    "limit.quotient" to A("نهاية قسمة", "Limit of a quotient"),
    "limit.composite" to A("نهاية تابع مركب", "Limit of a composite"),
    "limit.exp" to A("نهاية تابع مركب", "Limit of a composite"),
    "limit.root" to A("نهاية جذر", "Limit of a root"),
    "limit.power" to A("نهاية قوة", "Limit of a power"),
    "limit.same_denominator" to A("توحيد المقامات", "Common denominator"),
    "limit.as_quotient" to A("الكتابة على شكل كسر", "Write it as a quotient"),
    "antiderivative.polynomial" to A("تابع أصلي لكثير حدود", "Primitive of a polynomial"),
    "antiderivative.linearity" to A("حدًّا حدًّا", "Term by term"),
    "antiderivative.constant_factor" to A("إخراج الثابت", "Take the constant out"),
    "antiderivative.expand" to A("النشر", "Expand"),
    "antiderivative.split_fraction" to A("تفريق الكسر", "Split the fraction"),
    "antiderivative.result" to A("كل التوابع الأصلية", "All the primitives"),
    "log.domain" to A("شرط الوجود", "Where it is defined"),
    "log.domain_set" to A("مجموعة التعريف", "The domain"),
    "log.move" to A("نقل الحدود", "Move the terms"),
    "log.join" to A("لوغاريتم واحد", "One logarithm"),
    "log.equal" to A("تساوي لوغاريتمين", "Equal logarithms"),
    "log.compare" to A("التابع ln متزايد", "ln is increasing"),
    "log.compare_ln" to A("التابع ln متزايد", "ln is increasing"),
    "log.write_ln" to A("كتابة العدد لوغاريتمًا", "Write the number as ln"),
    "log.take_exp" to A("من ln إلى e", "From ln to e"),
    "exp.equal" to A("تساوي قوتين", "Equal powers of e"),
    "exp.compare" to A("التابع الأسي متزايد", "exp is increasing"),
    "exp.take_ln_u" to A("أخذ اللوغاريتم", "Take ln"),
    "exp.take_ln_value" to A("أخذ اللوغاريتم", "Take ln"),
    "exp.take_ln_compare" to A("أخذ اللوغاريتم", "Take ln"),
    "exp.reject_t" to A("رفض الجذر السالب", "Reject the negative root"),
    "exp.positive" to A("الأسي موجب دومًا", "e to a power is positive"),
    "exp.positive_all" to A("الأسي موجب دومًا", "e to a power is positive"),
    "standard_form" to A("الشكل القياسي", "Standard form"),
    "substitute" to A("تغيير المجهول", "Change the unknown"),
    "back" to A("العودة إلى المجهول", "Back to the unknown"),
    "back_reject" to A("العودة إلى المجهول", "Back to the unknown"),
    "no_t" to A("لا حلول", "No solution"),
    "collect" to A("نقل الحدود", "Move the terms"),
    "move" to A("نقل الحدود", "Move the terms"),
    "divide" to A("القسمة على المعامل", "Divide by the coefficient"),
    "divide_negative" to A("القسمة على المعامل", "Divide by the coefficient"),
    "reduce" to A("الاختصار", "Simplify"),
    "trig.table" to A("الزوايا الشهيرة", "Remarkable angles"),
    "trig.circle" to A("الدائرة المثلثية", "The unit circle"),
    "trig.sin" to A("قاعدة الجيب", "Sine rule for equations"),
    "trig.cos" to A("قاعدة جيب التمام", "Cosine rule for equations"),
    "trig.tan" to A("قاعدة الظل", "Tangent rule for equations"),
    "trig.solve_x" to A("إيجاد المجهول", "Solve for the unknown"),
    "trig.solve_one" to A("إيجاد المجهول", "Solve for the unknown"),
    "trig.none" to A("لا حلول", "No solution"),
    "trig.outside" to A("خارج مجال القيم", "Outside the range"),
    "trig.together" to A("الحل العام", "The general solution"),
    "trig.principal" to A("الحلول في الدورة الأولى", "Solutions in the first turn"),
    "trig.same_function" to A("نسبة مثلثية واحدة", "One function"),
    "trig.zero_product" to A("خاصية الجداء الصفري", "Zero-product property"),
    "trig.double_angle" to A("ضعف الزاوية", "Double angle"),
    "trig.pythagoras" to A("المتطابقة الأساسية", "The basic identity"),
    "complex.square" to A("جذر المميّز السالب", "Root of a negative discriminant"),
    "complex.roots" to A("الجذران المترافقان", "The conjugate roots"),
    "integral.fundamental" to A("تعويض الحدّين", "Put the bounds in"),
)

/* ── a similar exercise, with numbers the engine has checked ── */

private fun Random.nz(n: Int): Int { while (true) { val v = nextInt(-n, n + 1); if (v != 0) return v } }

private fun lin(a: Int, b: Int) = "${if (a == 1) "" else if (a == -1) "-" else "$a"}x${if (b == 0) "" else if (b > 0) "+$b" else "$b"}"

/** exercises of the same family as [q] (a product stays a product, an integral keeps two bounds) */
private fun draw(q: CalcAsk, r: Random): CalcAsk {
    val exp = "e" in q.f; val ln = "ln" in q.f; val trig = "sin" in q.f || "cos" in q.f; val frac = "/" in q.f
    val a = r.nextInt(1, 5); val b = r.nz(6); val k = r.nz(4)
    return when (q.op) {
        "log" -> q.copy(
            f = when {
                ln && q.f.indexOf("ln") != q.f.lastIndexOf("ln") -> { val x = r.nextInt(2, 7); "ln(x)+ln(x${poly(b)})=ln(${x * (x + b)})" }
                ln -> "${a + 1}ln(x)${poly(b)}=${b + (a + 1) * k}"
                Regex("""e\^\(?2x""").containsMatchIn(q.f) -> { val m = r.nextInt(1, 5); val n = r.nextInt(1, 6); "e^(2x)-${m + n}e^x+${m * n}=0" }
                else -> "e^(${lin(a, b)})=${r.nextInt(2, 9)}"
            },
        )
        "trig" -> {
            val v = listOf("1/2", "-1/2", "sqrt(2)/2", "-sqrt(2)/2", "sqrt(3)/2", "-sqrt(3)/2", "1", "0").random(r)
            val g = if (r.nextBoolean()) "sin" else "cos"
            q.copy(
                f = when {
                    "^" in q.f || "²" in q.f -> { val (m, n) = listOf(1 to 1, -1 to 1, 1 to -1, -1 to -1).random(r); "2$g(x)^2${poly(-(2 * n + m))}$g(x)${poly(m * n)}=0".replace("+0$g(x)", "") }
                    "tan" in q.f -> "tan(${lin(a, 0)})=${listOf("1", "-1", "sqrt(3)", "-sqrt(3)", "0").random(r)}"
                    "sin" in q.f && "cos" in q.f -> "sin(${lin(a, 0)})=cos(x)"
                    a > 1 -> "$g(${lin(a, 0)})=$v"
                    else -> "2$g(x)${poly(listOf(1, -1, 2, -2).random(r))}=0"
                },
            )
        }
        "cpx" -> { val m = r.nextInt(-4, 5); val n = r.nextInt(1, 6); q.copy(f = "x^2${if (m == 0) "" else "${poly(-2 * m)}x"}+${m * m + n * n}=0") }
        "der" -> q.copy(
            f = when {
                ln -> if (r.nextBoolean()) "x^2*ln(x)" else "${a + 1}x*ln(x)${if (b > 0) "+$b" else "$b"}x"
                exp -> "(${lin(a, b)})*e^(${lin(k, 0)})"
                trig -> "${a + 1}x*sin(x)${if (b > 0) "+" else ""}${b}cos(x)"
                frac -> "(${lin(a, b)})/(${lin(1, k)})"
                else -> "x^3${if (b > 0) "+$b" else "$b"}x^2${if (k > 0) "+$k" else "$k"}x+$a"
            },
        )
        "lim" -> if (q.at.endsWith("inf")) {
            q.copy(f = if (exp) "${a + 1}x${if (r.nextBoolean()) "^2" else ""}*e^(${if (q.at == "+inf") "-" else ""}x)${if (b > 0) "+$b" else "$b"}" else "(${a + 1}x^2${if (b > 0) "+$b" else "$b"}x)/(x^2+${abs(k)})")
        } else {
            // (x − k)(x − b) over (x − k): 0/0, cleared by factoring
            q.copy(f = "(x^2${poly(-(k + b))}x${if (k * b > 0) "+" else ""}${k * b})/(${lin(1, -k)})".replace("+0x", ""), at = "$k", side = "both")
        }
        else -> {
            val f = when {
                exp -> if (q.f.contains("x*e") || q.f.contains("xe") || q.f.contains(")*e") || q.f.contains(")e")) "(${lin(a, b)})*e^x" else "${a + 1}e^(${lin(k, 0)})"
                ln -> "${a + 1}x*ln(x)"
                trig -> "${a + 1}cos(x)${if (b > 0) "+" else ""}${b}sin(x)"
                frac -> "${2 * a}x/(x^2+$a)"
                else -> "${3 * a}x^2${if (b > 0) "+" else ""}${2 * b}x${if (k > 0) "+" else ""}$k"
            }
            if (q.op == "int") { val lo = if (ln) 1 else r.nextInt(0, 2); q.copy(f = f, from = "$lo", to = "${lo + r.nextInt(1, 3)}") } else q.copy(f = f)
        }
    }
}

private fun poly(v: Int) = if (v >= 0) "+$v" else "$v"

/** a new exercise like [q] and its verified steps; null when the engine solved none of the draws */
internal fun similarCalc(q: CalcAsk, r: Random = Random.Default): Pair<CalcAsk, Sol>? {
    repeat(12) {
        val n = draw(q, r)
        if (n != q) calculus(n).sol?.let { return n to it }
    }
    return null
}

/* ── the graph that shows the answer ── */

/** a numeric f for the plotter, NaN outside the domain; null when [text] is no function of x */
internal fun compiled(text: String): ((Double) -> Double)? {
    val e = exprOf(text) ?: return null
    if ((e.variables() - "x").isNotEmpty()) return null
    return numeric(e)
}

internal fun numeric(e: Expr): (Double) -> Double {
    val g = Evaluator.compile(e, "x")
    return { x -> try { g(x).let { if (it.isInfinite()) Double.NaN else it } } catch (_: ArithmeticException) { Double.NaN } }
}

/** a window [lo, hi] high enough for the middle of the curve: poles do not flatten the rest of it */
internal fun fitY(fs: List<(Double) -> Double>, xmin: Double, xmax: Double, keep: List<Double> = emptyList()): Pair<Double, Double> {
    val ys = fs.flatMap { f -> (0..160).map { f(xmin + (xmax - xmin) * it / 160) } }.filter { it.isFinite() }.sorted()
    if (ys.isEmpty()) return -5.0 to 5.0
    val cut = ys.size / 8
    var lo = minOf(ys[cut], 0.0, keep.minOrNull() ?: 0.0)
    var hi = maxOf(ys[ys.size - 1 - cut], 0.0, keep.maxOrNull() ?: 0.0)
    if (hi - lo < 4) { val m = (hi + lo) / 2; lo = m - 2; hi = m + 2 }
    val pad = (hi - lo) * .12
    return floor(lo - pad) to ceil(hi + pad)
}

/** the step between axis labels: 1, 2, 5, 10 …, at most eight of them on the range */
internal fun tick(range: Double): Double {
    var ten = 1.0
    while (true) {
        for (k in listOf(1.0, 2.0, 5.0)) if (range / (k * ten) <= 8) return k * ten
        ten *= 10
    }
}

/** the map of a [com.ahmadmol.enmath.l3.math.Plot] over a window, curves cut at its edge and the grid dropped when it would be a wall */
internal fun window(xmin: Double, xmax: Double, ymin: Double, ymax: Double, h: Int): Map<String, Any?> = mapOf(
    "xmin" to xmin, "xmax" to xmax, "ymin" to ymin, "ymax" to ymax, "w" to 320, "h" to h,
    "stepX" to tick(xmax - xmin), "stepY" to tick(ymax - ymin), "grid" to (xmax - xmin <= 24 && ymax - ymin <= 24),
)

internal fun clipY(f: (Double) -> Double, lo: Double, hi: Double): (Double) -> Double {
    val m = (hi - lo) * .04
    return { x -> f(x).let { if (it < lo - m || it > hi + m) Double.NaN else it } }
}
