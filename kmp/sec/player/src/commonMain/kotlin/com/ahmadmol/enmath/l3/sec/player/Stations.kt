package com.ahmadmol.enmath.l3.sec.player

import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.STATION_QUESTIONS
import com.ahmadmol.enmath.l3.core.Try
import com.ahmadmol.enmath.l3.core.lessonOf
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ex.Bank
import com.ahmadmol.enmath.l3.ex.Template
import kotlin.random.Random

/*
 * What a station of the path asks (specs/content-bank.md): the introduction of its own lesson, then questions of that lesson's
 * templates, easy first, following the student's answers (PATH-4, PATH-5). A station whose lesson has no questions that may be
 * shown keeps the site's sample station.
 */

/** a lesson's idea in one card: what to notice, then the rule in words and symbols */
internal class Idea(val title: AE, val lines: List<String>, val note: AE, val rule: AE, val formula: String)

private const val LEARN_N = 6
private const val LONG_N = 8

/** the questions of a station's lesson that belong to it; empty = the site's sample station */
internal fun pool(sid: String?): List<Template> {
    if (EM.progress == null || sid == null) return emptyList()
    val stage = EM.st.stage
    return Bank.lesson(EM.content?.station(stage, sid)?.lesson ?: lessonOf(D.root, stage, sid)).filter { it.stage == stage && (sid != "g1" || it.id !in NOT_YET) }
}
/** the first station is about natural numbers and integers: decimals come in the second */
private val NOT_YET = setOf("g9.num.decimal", "g9.num.repeat", "g9.num.ends")

/** how many questions the station asks (the bar on the path card) */
internal fun questionsOf(kind: String, sid: String): Int = if (pool(sid).isEmpty()) STATION_QUESTIONS else if (kind == "LEARN") LEARN_N else LONG_N

/** the station [sid] ready to play, going on after the answers it was left with */
internal fun station(stage: String, sid: String?): Ply {
    val own = pool(sid)
    val prior = sid?.let { EM.progress?.unfinished(it) }.orEmpty().filter { (Bank.of(it.item) != null) == own.isNotEmpty() }
    if (own.isEmpty()) return Ply(lesson(stage), PlyOpts(sid = sid, prior = prior))
    val kind = findStation(sid!!)["kind"].str
    val open = List(questionsOf(kind, sid)) { Step(q = "") }
    return Ply(if (kind == "LEARN") intro(stage, sid) + open else open, PlyOpts(sid = sid, prior = prior, pick = { past -> nextQuestion(own, past) }))
}

/** the next question after the answers [past] */
internal fun nextQuestion(own: List<Template>, past: List<Try>, r: Random = Random.Default): String? {
    val main = past.filter { !it.twin && Bank.of(it.item) != null }
    val level = Bank.nextLevel(main.map { t -> Bank.of(t.item)!!.level to when { t.result == "ok" && t.first && !t.hinted -> true; t.result == "ok" -> null; else -> false } })
    val ids = own.mapTo(HashSet()) { it.id }
    return Bank.next(own.map { it.lesson }.distinct(), level, main.map { it.item }, r) { it.id in ids }
}

/** try first → the idea → a worked example; the site's own steps where it has them */
private fun intro(stage: String, sid: String): List<Step> = INTROS[sid] ?: if (sid == "g7" || sid == "b5") lesson(stage).filter { it.type != null } else emptyList()

private fun t(text: AE, math: String?, opts: List<TryOpt>, fact: AE) = Step("try", text = text, math = math, opts = opts, fact = fact, fig = "")
private fun i(title: AE, lines: List<String>, note: AE, rule: AE, formula: String) = Step("concept", idea = Idea(title, lines, note, rule, formula))
private fun e(q: String, steps: List<ExLine>, opts: List<TryOpt>) = Step("example", ex = Ex(q, steps, opts))
private fun yes(m: String) = TryOpt(m, ok = true)
private fun no(m: String) = TryOpt(m)

/** DRAFT texts, like the questions they introduce: shown only with them */
private val INTROS: Map<String, List<Step>> by lazy {
    mapOf(
        "g1" to listOf(
            t("قبل أي شرح: كم الناتج؟" to "Before any explanation: what is the result?", "3-5", listOf(no("2"), yes("-2"), no("8")),
                "الناتج أصغر من الصفر بخطوتين. لهذا نحتاج <b>الأعداد الصحيحة</b>: الطبيعية ومعها السالبة." to "Two steps below zero. That is why we need the <b>integers</b>: the naturals and the negatives."),
            i("كل مجموعة داخل التي بعدها" to "Each set sits inside the next", listOf("0,\\ 1,\\ 2,\\ 3,\\ \\ldots", "\\ldots,\\ -2,\\ -1,\\ 0,\\ 1,\\ 2,\\ \\ldots", "-\\frac{3}{4},\\ 0.5,\\ \\frac{7}{2},\\ \\ldots"),
                "السطر الأول طبيعية، والثاني صحيحة، والثالث عادية." to "Line 1: naturals. Line 2: integers. Line 3: rationals.",
                "كل عدد طبيعي صحيح، وكل عدد صحيح عادي، لأنه يُكتب على المقام 1." to "Every natural is an integer, and every integer is rational: write it over 1.", "\\mathbb{N}\\subset\\mathbb{Z}\\subset\\mathbb{Q}"),
            e("-\\frac{12}{4}", listOf(
                ExLine("بسّط الكسر" to "Simplify the fraction", listOf("12\\div 4=\\hl{3}"), "البسط يقبل القسمة على المقام." to "The top is divisible by the bottom."),
                ExLine("أعد الإشارة" to "Put the sign back", listOf("-\\frac{12}{4}=\\hl{-3}"), "العدد سالب، فليس طبيعيًا." to "It is negative, so not natural."),
                ExLine("ما أصغر مجموعة ينتمي إليها؟" to "What is its smallest set?", listOf("-3\\in\\,?"), "العدد صحيح وسالب." to "It is whole and negative."),
            ), listOf(no("\\mathbb{N}"), yes("\\mathbb{Z}"), no("\\mathbb{Q}"))),
        ),
        "g2" to listOf(
            t("قبل أي شرح: أي كسر يساوي هذا العدد؟" to "Before any explanation: which fraction equals this number?", "0.75", listOf(no("\\frac{7}{5}"), yes("\\frac{3}{4}"), no("\\frac{75}{10}")),
                "العدد 0.75 يعني 75 من مئة، والكسر المختزل هو 3/4. كل عدد عشري منتهٍ هو <b>عدد عادي</b>." to "0.75 means 75 hundredths, which reduces to 3/4. Every decimal that ends is a <b>rational number</b>."),
            i("من العشري إلى الكسر" to "From decimal to fraction", listOf("0.6=\\frac{6}{10}=\\frac{3}{5}", "0.35=\\frac{35}{100}=\\frac{7}{20}", "0.333\\ldots=\\frac{1}{3}"),
                "عدد المنازل يحدد المقام: 10 ثم 100 ثم 1000." to "The number of digits gives the bottom: 10, 100, 1000.",
                "العدد العادي يُكتب كسرًا بسطه ومقامه صحيحان. كتابته العشرية منتهية أو دورية." to "A rational number is a fraction of integers. Its decimal ends or repeats.", "\\frac{a}{b},\\quad b\\neq 0"),
            e("0.24", listOf(
                ExLine("اكتبه من مئة" to "Write it over 100", listOf("0.24=\\hl{\\frac{24}{100}}"), "منزلتان بعد الفاصلة، فالمقام 100." to "Two digits after the point: the bottom is 100."),
                ExLine("القاسم المشترك الأكبر" to "Greatest common divisor", listOf("24=\\hl{4}\\times 6", "100=\\hl{4}\\times 25"), "أكبر عدد يقسم 24 و100 هو 4." to "The largest number dividing 24 and 100 is 4."),
                ExLine("اقسم البسط والمقام على 4" to "Divide both by 4", listOf("\\frac{24\\hl{\\div 4}}{100\\hl{\\div 4}}=\\,?"), "القيمة لا تتغير." to "The value stays the same."),
            ), listOf(yes("\\frac{6}{25}"), no("\\frac{12}{50}"), no("\\frac{6}{100}"))),
        ),
        "g4" to listOf(
            t("قبل أي شرح: ما أكبر عدد يقسم 12 و18 معًا؟" to "Before any explanation: what is the largest number dividing both 12 and 18?", null, listOf(no("3"), yes("6"), no("36")),
                "العدد 6 يقسمهما معًا، ولا يوجد أكبر منه. نسميه <b>القاسم المشترك الأكبر</b>." to "6 divides both and nothing larger does. It is the <b>greatest common divisor</b>."),
            i("نكرر القسمة حتى يصبح الباقي صفرًا" to "Divide until the remainder is zero", listOf("48=18\\times 2+12", "18=12\\times 1+\\hl{6}", "12=6\\times 2"),
                "في كل سطر نقسم المقسوم عليه السابق على الباقي السابق." to "Each line divides the last divisor by the last remainder.",
                "آخر باقٍ غير معدوم هو القاسم المشترك الأكبر. هذه <b>خوارزمية إقليدس</b>." to "The last non-zero remainder is the GCD. This is <b>Euclid's algorithm</b>.", "a=b\\times q+r,\\quad 0\\le r<b"),
            e("60,\\ 42", listOf(
                ExLine("اقسم الأكبر على الأصغر" to "Divide the larger by the smaller", listOf("60=42\\times 1+\\hl{18}"), "الباقي 18 أصغر من 42." to "The remainder 18 is less than 42."),
                ExLine("اقسم 42 على 18" to "Divide 42 by 18", listOf("42=18\\times 2+\\hl{6}"), "نستعمل المقسوم عليه والباقي." to "Use the divisor and the remainder."),
                ExLine("اقسم 18 على 6" to "Divide 18 by 6", listOf("18=6\\times 3"), "الباقي صفر، فنتوقف. ما آخر باقٍ غير معدوم؟" to "The remainder is zero: stop. What was the last non-zero one?"),
            ), listOf(no("18"), yes("6"), no("3"))),
        ),
        "g12" to listOf(
            t("قبل أي شرح: مربع مساحته 9، فما طول ضلعه؟" to "Before any explanation: a square has area 9. How long is its side?", null, listOf(yes("3"), no("4.5"), no("81")),
                "الضلع 3 لأن 3 × 3 = 9. نسمي 3 <b>الجذر التربيعي</b> للعدد 9." to "The side is 3, because 3 × 3 = 9. We call 3 the <b>square root</b> of 9."),
            i("الجذر يتوزع على الضرب لا على الجمع" to "A root splits over products, not sums", listOf("\\sqrt{4\\times 9}=2\\times 3=6", "\\sqrt{9+16}=\\sqrt{25}=5", "\\sqrt{9}+\\sqrt{16}=7"),
                "قارن السطرين الأخيرين: الناتجان مختلفان." to "Compare the last two lines: the results differ.",
                "لتبسيط جذر نبحث عن مربع كامل يقسم ما تحته، ثم نُخرجه." to "To simplify a root, find a square that divides what is under it and take it out.", "\\sqrt{k^{2}\\times n}=k\\sqrt{n}"),
            e("\\sqrt{50}", listOf(
                ExLine("ابحث عن مربع كامل" to "Find a perfect square", listOf("50=\\hl{25}\\times 2"), "المربعات: 4 و9 و16 و25." to "Squares: 4, 9, 16, 25."),
                ExLine("وزّع الجذر على الجداء" to "Split the root over the product", listOf("\\sqrt{50}=\\hl{\\sqrt{25}\\times\\sqrt{2}}"), "الجذر يتوزع على الضرب." to "A root splits over a product."),
                ExLine("احسب جذر المربع" to "Work out the square's root", listOf("\\sqrt{25}\\times\\sqrt{2}=\\,?"), "العدد 2 يبقى تحت الجذر." to "2 stays under the root."),
            ), listOf(yes("5\\sqrt{2}"), no("25\\sqrt{2}"), no("2\\sqrt{5}"))),
        ),
        "b1" to listOf(
            t("من أجل x كبير جدًا، أيهما يسيطر على المجموع؟" to "For very large x, which term wins the sum?", "x^{2}-100x", listOf(yes("x^{2}"), no("-100x"), no("0")),
                "عند x = 1000 نجد 1000000 − 100000. الحد <b>الأعلى درجة</b> يسيطر دائمًا." to "At x = 1000 this is 1000000 − 100000. The <b>highest power</b> always wins."),
            i("الحد الأعلى درجة يحسم" to "The leading term decides", listOf("\\lim_{x\\to +\\infty}x^{n}=+\\infty", "\\lim_{x\\to +\\infty}\\frac{1}{x^{n}}=0", "\\lim_{x\\to -\\infty}x^{3}=-\\infty"),
                "عند −∞ انتبه إلى زوجية القوة." to "At −∞, mind whether the power is even.",
                "نهاية كثير الحدود هي نهاية حده الأعلى درجة، ونهاية الكسر هي نهاية نسبة الحدين الأعلى درجة." to "A polynomial behaves like its leading term, and a quotient like the ratio of leading terms.", "\\lim\\frac{ax^{n}+\\cdots}{bx^{m}+\\cdots}=\\lim\\frac{ax^{n}}{bx^{m}}"),
            e("\\lim_{x\\to +\\infty}\\frac{6x^{2}-x}{2x^{2}+5}", listOf(
                ExLine("حدّد الحدين الأعلى درجة" to "Find the leading terms", listOf("\\hl{6x^{2}},\\quad\\hl{2x^{2}}"), "الدرجتان متساويتان." to "The degrees are equal."),
                ExLine("خذ نسبتهما" to "Take their ratio", listOf("\\lim_{x\\to +\\infty}\\frac{\\hl{6x^{2}}}{\\hl{2x^{2}}}"), "بقية الحدود تُهمَل عند اللانهاية." to "The rest is negligible at infinity."),
                ExLine("اختصر" to "Cancel", listOf("\\frac{6}{2}=\\,?"), "نختصر العامل المشترك." to "Cancel the common factor."),
            ), listOf(yes("3"), no("0"), no("+\\infty"))),
        ),
        "b2" to listOf(
            t("من أجل x كبير جدًا، إلى أي عدد تقترب القيمة؟" to "For very large x, which number does this approach?", "2+\\frac{1}{x}", listOf(no("0"), yes("2"), no("3")),
                "الكسر يصبح مهملًا، فتقترب القيم من 2. الخط <b>y = 2</b> مقارب أفقي." to "The fraction fades, so the values approach 2. The line <b>y = 2</b> is a horizontal asymptote."),
            i("النهاية المنتهية تعني مقاربًا أفقيًا" to "A finite limit means a horizontal asymptote", listOf("\\lim_{x\\to +\\infty}f(x)=l", "y=l"),
                "المنحنى يقترب من المستقيم كلما ابتعدنا." to "The curve gets closer to the line as we move away.",
                "إذا كانت نهاية f عند اللانهاية عددًا، فالمستقيم الأفقي عند هذا العدد مقارب للخط البياني." to "If f has a finite limit at infinity, the horizontal line at that value is an asymptote.", "\\lim_{x\\to\\pm\\infty}f(x)=l\\ \\Rightarrow\\ y=l"),
            e("f(x)=\\frac{4x+1}{x-3}", listOf(
                ExLine("قارن الدرجتين" to "Compare the degrees", listOf("\\frac{\\hl{4x}}{\\hl{x}}"), "الدرجتان متساويتان." to "They are equal."),
                ExLine("احسب النهاية" to "Compute the limit", listOf("\\lim_{x\\to +\\infty}f(x)=\\hl{4}"), "نسبة المعاملين." to "The ratio of the coefficients."),
                ExLine("اكتب معادلة المقارب" to "Write the asymptote", listOf("y=\\,?"), "المقارب مستقيم أفقي." to "The asymptote is a horizontal line."),
            ), listOf(yes("4"), no("3"), no("1"))),
        ),
        "b8" to listOf(
            t("نهاية f هي 3 ونهاية g هي +∞. ما نهاية المجموع؟" to "f tends to 3 and g to +∞. What does the sum tend to?", "f+g", listOf(no("3"), yes("+\\infty"), no("0")),
                "عدد ثابت لا يوقف نمو g. لكن <b>أربع حالات</b> لا تحسمها القواعد." to "A number does not stop g from growing. Yet <b>four forms</b> are not settled by the rules."),
            i("متى لا تكفي القواعد؟" to "When are the rules not enough?", listOf("\\infty-\\infty,\\quad 0\\times\\infty", "\\frac{\\infty}{\\infty},\\quad\\frac{0}{0}"),
                "في هذه الحالات نحوّل العبارة: تحليل، أو مرافق، أو إحاطة." to "Then we transform: factor, conjugate, or squeeze.",
                "مبرهنة الإحاطة: إذا انحصر f بين تابعين لهما النهاية نفسها، فله هذه النهاية." to "Squeeze: if f lies between two functions with the same limit, f has that limit.", "u\\le f\\le v,\\ \\lim u=\\lim v=l\\ \\Rightarrow\\ \\lim f=l"),
            e("\\lim_{x\\to +\\infty}\\frac{\\sin x}{x}", listOf(
                ExLine("احصر البسط" to "Bound the top", listOf("-1\\le\\sin x\\le\\hl{1}"), "صحيح من أجل كل x." to "True for every x."),
                ExLine("اقسم على x الموجب" to "Divide by positive x", listOf("-\\frac{1}{x}\\le\\frac{\\sin x}{x}\\le\\hl{\\frac{1}{x}}"), "القسمة على عدد موجب لا تغيّر الاتجاه." to "Dividing by a positive keeps the direction."),
                ExLine("خذ نهاية الطرفين" to "Take the limits of both ends", listOf("\\lim_{x\\to +\\infty}\\frac{1}{x}=0\\ \\Rightarrow\\ \\lim_{x\\to +\\infty}\\frac{\\sin x}{x}=\\,?"), "الطرفان لهما النهاية نفسها." to "Both ends have the same limit."),
            ), listOf(yes("0"), no("1"), no("+\\infty"))),
        ),
        "b11" to listOf(
            t("إذا رسمت المنحنى دون رفع القلم عند x = 1، فماذا تستنتج؟" to "You draw the curve through x = 1 without lifting the pen. What follows?", null, listOf(TryOpt(t = "النهاية عند 1 تساوي f(1)" to "The limit at 1 equals f(1)", ok = true), TryOpt(t = "المشتق عند 1 معدوم" to "The derivative at 1 is zero"), TryOpt(t = "لا نستنتج شيئًا" to "Nothing follows")),
                "لا قفزة ولا ثقب: النهاية تساوي القيمة. هذا معنى <b>الاستمرار</b>." to "No jump and no hole: the limit equals the value. That is <b>continuity</b>."),
            i("النهاية تساوي القيمة" to "The limit equals the value", listOf("\\lim_{x\\to a^{-}}f(x)=\\lim_{x\\to a^{+}}f(x)=f(a)"),
                "عند نقطة وصل بين عبارتين نتحقق من الجهتين." to "Where two formulas meet, check both sides.",
                "كثيرات الحدود والجذر والأسّي واللوغاريتم مستمرة على مجموعات تعريفها." to "Polynomials, roots, exponentials and logarithms are continuous where defined.", "\\lim_{x\\to a}f(x)=f(a)"),
            e("f(x)=\\frac{x^{2}-1}{x-1},\\quad f(1)=k", listOf(
                ExLine("حلّل البسط" to "Factor the top", listOf("\\frac{\\hl{(x-1)(x+1)}}{x-1}"), "فرق مربعين." to "A difference of squares."),
                ExLine("اختصر" to "Cancel", listOf("x\\neq 1:\\ f(x)=\\hl{x+1}"), "نختصر لأن x لا يساوي 1." to "We may cancel because x is not 1."),
                ExLine("ساوِ القيمة بالنهاية" to "Set the value equal to the limit", listOf("k=\\lim_{x\\to 1}(x+1)=\\,?"), "هذا شرط الاستمرار." to "That is the condition for continuity."),
            ), listOf(yes("2"), no("0"), no("1"))),
        ),
    )
}
