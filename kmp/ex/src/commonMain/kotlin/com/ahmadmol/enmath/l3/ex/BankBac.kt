package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.core.math.calculus.Side
import kotlin.math.abs

/* Baccalaureate, part 1, unit 2 «Limits & continuity»: original question templates, DRAFT until a teacher approves them (ContentReview.kt). */

internal fun bacTemplates(): List<Template> = atInfinity() + atNumber() + operations() + continuity()

private fun T(id: String, lesson: String, level: Int, type: String, make: Draw.() -> Map<String, Any?>) = Template(id, lesson, level, type, make)

private const val PINF = "+\\infty"
private const val MINF = "-\\infty"
private val TABS = listOf("123", "fx", "lim")
private fun lim(at: String, f: String) = "\\lim_{x\\to $at}$f"
private fun par(s: String) = "\\left($s\\right)"

/* ═══════════ 1 · limits at infinity ═══════════ */

private const val B1 = "p1-2-1"

private fun atInfinity() = listOf(
    T("bac.inf.poly", B1, 1, "choice") {
        val a = nz(-4, 4); val b = nz(-6, 6); val c = nz(-9, 9); val deg = pick(2, 3); val plus = pick(true, false)
        val f = if (deg == 2) poly(a, b, c) else poly(a, 0, b, c); val lead = if (deg == 2) poly(a, 0, 0) else poly(a, 0, 0, 0)
        val up = (a > 0) == (plus || deg == 2)
        limit(f, if (plus) "+inf" else "-inf", if (up) "+inf" else "-inf")
        val at = if (plus) PINF else MINF; val ans = if (up) PINF else MINF
        choice(
            w("احسب النهاية.", "Compute the limit."), lim(at, par(f)),
            listOf(
                right(ans), wrong(if (up) MINF else PINF, "انتبه إلى إشارة ${m("$a")}${if (plus) "" else " وإلى إشارة قوة عدد سالب"}.", "Mind the sign of ${m("$a")}${if (plus) "" else " and of a power of a negative number"}."),
                wrong("$a", "المعامل وحده لا يعطي النهاية: القوة ${m("x^{$deg}")} تكبر بلا حد.", "The coefficient alone is not the limit: ${m("x^{$deg}")} grows without bound."), wrong("$c", "الحد الثابت يُهمَل أمام القوى العليا.", "The constant is negligible next to the higher powers."),
            ),
            w("نهاية كثير الحدود عند اللانهاية هي نهاية الحد الأعلى درجة ${m(lead)}.", "At infinity a polynomial behaves like its leading term ${m(lead)}."),
            h(w("أي حد يسيطر عند اللانهاية؟", "Which term wins at infinity?"), w("الحد الأعلى درجة هو ${m(lead)}.", "The leading term is ${m(lead)}."), w("القوة ${m("x^{$deg}")} تسعى إلى ${m(if (plus || deg == 2) PINF else MINF)}.", "${m("x^{$deg}")} tends to ${m(if (plus || deg == 2) PINF else MINF)}."), w("نضرب في ${m("$a")} فنجد ${m(ans)}.", "Times ${m("$a")}: ${m(ans)}.")),
        )
    },
    T("bac.inf.same", B1, 1, "input") {
        val a = nz(-6, 6); val d = nz(1, 5); val b = nz(-7, 7); val c = nz(-7, 7); val f = int(1, 9)
        val top = poly(a, b, c); val bot = poly(d, 0, f); val e = "\\frac{$top}{$bot}"; val g = gcdOf(a, d)
        limit(e, "+inf", fr(a, d))
        val acc = if (d / g == 1) "${a / g}" else "${a / g}/${d / g}"
        input(
            w("احسب النهاية.", "Compute the limit."), lim(PINF, e), acc, red(a, d),
            w("الدرجتان متساويتان: خذ نسبة معاملي ${m("x^{2}")}.", "Equal degrees: take the ratio of the ${m("x^{2}")} coefficients."),
            w("نكتفي بالحدين الأعلى درجة: ${m("\\frac{${poly(a, 0, 0)}}{${poly(d, 0, 0)}}=${red(a, d)}")}.", "Keep the leading terms: ${m("\\frac{${poly(a, 0, 0)}}{${poly(d, 0, 0)}}=${red(a, d)}")}."),
            h(w("قارن درجتي البسط والمقام.", "Compare the degrees."), w("الدرجتان متساويتان.", "They are equal."), w("خذ معاملي ${m("x^{2}")} في البسط والمقام.", "Take the ${m("x^{2}")} coefficients."), w("الجواب ${m(red(a, d))}.", "The answer is ${m(red(a, d))}.")),
            mis = listOf(
                "$c/$f" to w("هذه القيمة عند ${m("x=0")}، والمطلوب عند اللانهاية.", "That is the value at ${m("x=0")}, not at infinity."),
                "0" to w("النهاية صفر عندما تكون درجة المقام أكبر، والدرجتان هنا متساويتان.", "It is 0 only when the bottom has the higher degree."),
            ),
            tabs = TABS,
        )
    },
    T("bac.inf.sort", B1, 1, "categorize") {
        val a = int(2, 5); val b = int(2, 9); val c = int(2, 6); val d = int(2, 5)
        val items = listOf(poly(a, -b, 0) to 0, poly(-c, 0, b, 1) to 1, "$b-e^{x}" to 1, "\\sqrt{x}+$d" to 0, "\\ln x-$c" to 0)
        items.forEach { (f, k) -> limit(f, "+inf", if (k == 0) "+inf" else "-inf") }
        sort(
            w("صنّف كل عبارة حسب نهايتها عندما ${m("x\\to$PINF")}.", "Sort each expression by its limit as ${m("x\\to$PINF")}."), listOf(w("+∞", "+∞"), w("−∞", "−∞")), items,
            w("انظر إلى الحد المسيطر وإشارته.", "Look at the leading term and its sign."),
            w("كلٌّ من ${m("e^{x}")} و${m("\\sqrt{x}")} و${m("\\ln x")} يسعى إلى ${m(PINF)}، والإشارة قبله تحسم.", "${m("e^{x}")}, ${m("\\sqrt{x}")} and ${m("\\ln x")} all tend to ${m(PINF)}; the sign in front decides."),
            h(w("أي حد يكبر أسرع؟", "Which term grows fastest?"), w("انظر إلى إشارة هذا الحد.", "Look at the sign of that term."), w("العبارة ${m("$b-e^{x}")} يسبق فيها الأسَّ إشارةُ ناقص.", "In ${m("$b-e^{x}")} the exponential has a minus sign."), w("اثنتان تسعيان إلى ${m(MINF)}: ${m(items[1].first)} و${m(items[2].first)}.", "Two tend to ${m(MINF)}: ${m(items[1].first)} and ${m(items[2].first)}.")),
        )
    },
    T("bac.inf.degree", B1, 2, "match") {
        val a = int(2, 5); val b = int(1, 9); val c = int(2, 9); val k = int(2, 6)
        val ps = listOf("\\frac{${poly(a, b)}}{${poly(1, 0, c)}}" to "0", "\\frac{${poly(1, 0, -b)}}{${poly(a, c)}}" to PINF, "\\frac{${poly(-1, 0, c)}}{${poly(k, b)}}" to MINF, "\\frac{${poly(a * k, b)}}{${poly(a, -c)}}" to "$k")
        ps.forEach { (f, v) -> limit(f, "+inf", when (v) { PINF -> "+inf"; MINF -> "-inf"; else -> v }) }
        match(
            w("طابق كل كسر بنهايته عند ${m(PINF)}.", "Match each quotient with its limit at ${m(PINF)}."), ps,
            w("قارن الدرجات: درجة المقام أكبر تعطي صفرًا، ودرجة البسط أكبر تعطي لانهاية.", "Compare degrees: a higher bottom gives 0, a higher top gives infinity."),
            w("عند تساوي الدرجتين تكون النهاية نسبة المعاملين، وهنا ${m("$k")}.", "With equal degrees the limit is the ratio of the coefficients, here ${m("$k")}."),
            h(w("ما درجة البسط؟ وما درجة المقام؟", "What are the two degrees?"), w("اختصر الحدين الأعلى درجة.", "Simplify the two leading terms."), w("الكسر الأول درجة مقامه أكبر، فنهايته 0.", "The first has a higher bottom: 0."), w("الكسر الأخير نهايته ${m("$k")}.", "The last one tends to ${m("$k")}.")),
        )
    },
    T("bac.inf.minus", B1, 2, "input") {
        val a = nz(-5, 5); val b = nz(-9, 9); val c = int(1, 9); val k = nz(-6, 6); val e = "$k+\\frac{${poly(a, b)}}{${poly(1, 0, c)}}"
        limit(e, "-inf", "$k")
        input(
            w("احسب النهاية.", "Compute the limit."), lim(MINF, par(e)), "$k", "$k",
            w("درجة المقام أكبر، فالكسر يسعى إلى الصفر.", "The bottom has the higher degree, so the quotient tends to 0."), w("الكسر يسعى إلى 0، فتبقى ${m("$k")}.", "The quotient tends to 0, leaving ${m("$k")}."),
            h(w("ما نهاية الكسر وحده؟", "What does the quotient tend to?"), w("قارن الدرجتين.", "Compare the degrees."), w("نهاية الكسر 0.", "It tends to 0."), w("الجواب ${m("$k")}.", "The answer is ${m("$k")}.")),
            mis = listOf("${k + a}" to w("أضفت معامل البسط. النسبة تُؤخذ عند تساوي الدرجتين فقط.", "You added the top's coefficient. That works only for equal degrees."), "0" to w("هذه نهاية الكسر وحده. أضف ${m("$k")}.", "That is the quotient alone. Add ${m("$k")}.")), tabs = TABS,
        )
    },
    T("bac.inf.steps", B1, 2, "order") {
        val a = int(2, 7); val b = nz(-6, 6); val c = int(2, 5); val d = nz(-6, 6)
        val e = "\\frac{${poly(a, b)}}{${poly(c, d)}}"; limit(e, "+inf", fr(a, c)); check(gcdOf(a, c) == 1, "ratio")
        fun over(n: Int) = if (n < 0) "-\\frac{${-n}}{x}" else "+\\frac{$n}{x}"
        order(
            w("رتّب خطوات حساب النهاية عند ${m(PINF)}.", "Order the steps of the limit at ${m(PINF)}."), lim(PINF, e),
            listOf("=${lim(PINF, "\\frac{x(${a}${over(b)})}{x(${c}${over(d)})}")}", "=${lim(PINF, "\\frac{$a${over(b)}}{$c${over(d)}}")}", "=\\frac{$a+0}{$c+0}", "=${fr(a, c)}"),
            w("نُخرج ${m("x")} عاملًا مشتركًا، ثم نختصر، ثم نأخذ النهاية.", "Take out ${m("x")}, cancel it, then pass to the limit."), w("الحدود من الشكل ${m("\\frac{k}{x}")} تسعى إلى الصفر.", "Terms like ${m("\\frac{k}{x}")} tend to 0."),
            h(w("ما العامل المشترك المناسب؟", "Which factor helps?"), w("أخرج ${m("x")} من البسط والمقام.", "Take ${m("x")} out of top and bottom."), w("بعد الاختصار تبقى حدود من الشكل ${m("\\frac{k}{x}")}.", "After cancelling, terms like ${m("\\frac{k}{x}")} remain."), w("آخر سطر هو ${m("=${fr(a, c)}")}.", "The last line is ${m("=${fr(a, c)}")}.")),
        )
    },
    T("bac.inf.root", B1, 3, "input") {
        val a = nz(-8, 8); val b = int(1, 9); val s = poly(1, a, b); val e = "\\sqrt{$s}-x"; val g = gcdOf(a, 2)
        limit(e, "+inf", fr(a, 2))
        val acc = if (2 / g == 1) "${a / g}" else "$a/2"
        input(
            w("احسب النهاية. انتبه إلى حالة عدم التعيين.", "Compute the limit. Mind the indeterminate form."), lim(PINF, par(e)), acc, red(a, 2),
            w("الحالة ${m("\\infty-\\infty")}: اضرب بالمرافق واقسم عليه.", "The form is ${m("\\infty-\\infty")}: multiply and divide by the conjugate."),
            w("بعد الضرب بالمرافق نجد ${m("\\frac{${poly(a, b)}}{\\sqrt{$s}+x}")}، ونهايته ${m(red(a, 2))}.", "The conjugate gives ${m("\\frac{${poly(a, b)}}{\\sqrt{$s}+x}")}, which tends to ${m(red(a, 2))}."),
            h(w("ما حالة عدم التعيين هنا؟", "Which indeterminate form is it?"), w("استعمل المرافق ${m("\\sqrt{$s}+x")}.", "Use the conjugate ${m("\\sqrt{$s}+x")}."), w("يصبح البسط ${m(poly(a, b))}، والمقام من رتبة ${m("2x")}.", "The top becomes ${m(poly(a, b))} and the bottom behaves like ${m("2x")}."), w("الجواب ${m(red(a, 2))}.", "The answer is ${m(red(a, 2))}.")),
            mis = listOf("0" to w("لا يصح أن نطرح لانهايتين. الحالة تحتاج تحويلًا.", "Two infinities cannot be subtracted. The form needs work."), "$a" to w("المقام يسعى إلى ${m("2x")} لا إلى ${m("x")}.", "The bottom behaves like ${m("2x")}, not ${m("x")}.")), tabs = TABS,
        )
    },
    T("bac.inf.error", B1, 3, "finderr") {
        val b = nz(-6, 6); val c = int(1, 9); val s = poly(1, b, c)
        limit("\\frac{\\sqrt{$s}}{x}", "-inf", "-1")
        findErr(
            listOf(lim(MINF, "\\frac{\\sqrt{$s}}{x}"), "=${lim(MINF, "\\frac{|x|\\sqrt{1${if (b < 0) "-\\frac{${-b}}{x}" else "+\\frac{$b}{x}"}+\\frac{$c}{x^{2}}}}{x}")}", "=${lim(MINF, "\\sqrt{1${if (b < 0) "-\\frac{${-b}}{x}" else "+\\frac{$b}{x}"}+\\frac{$c}{x^{2}}}")}", "=1"), 2,
            listOf(right("=${lim(MINF, "-\\sqrt{1${if (b < 0) "-\\frac{${-b}}{x}" else "+\\frac{$b}{x}"}+\\frac{$c}{x^{2}}}")}"), O("=${lim(MINF, "x\\sqrt{1${if (b < 0) "-\\frac{${-b}}{x}" else "+\\frac{$b}{x}"}+\\frac{$c}{x^{2}}}")}"), O("=0")),
            w("هذا السطر سليم. أين اختُصرت القيمة المطلقة؟", "This line is fine. Where was the absolute value cancelled?"), w("عندما ${m("x<0")} يكون ${m("|x|=-x")}.", "When ${m("x<0")}, ${m("|x|=-x")}."),
            w("النهاية ${m("-1")} لأن ${m("\\frac{|x|}{x}=-1")} عندما يكون x سالبًا.", "The limit is ${m("-1")}, because ${m("\\frac{|x|}{x}=-1")} for negative x."),
            h(w("ما إشارة x عند ${m(MINF)}؟", "What is the sign of x near ${m(MINF)}?"), w("تذكّر أن ${m("\\sqrt{x^{2}}=|x|")}.", "Recall ${m("\\sqrt{x^{2}}=|x|")}."), w("هنا ${m("|x|=-x")}.", "Here ${m("|x|=-x")}."), w("السطر الثالث ينقصه إشارة ناقص.", "Line 3 is missing a minus sign.")),
        )
    },
    T("bac.inf.exp", B1, 3, "choice") {
        val a = nz(-5, 5); val b = nz(-9, 9); val k = int(2, 6); val e = "(${poly(a, b)})e^{-x}+$k"
        // the engine settles a product of one power with an exponential, so each term is checked on its own
        limit("${a}x*e^{-x}+$k", "+inf", "$k"); limit("($b)*e^{-x}+$k", "+inf", "$k")
        choice(
            w("احسب النهاية.", "Compute the limit."), lim(PINF, "\\left[$e\\right]"),
            listOf(right("$k"), wrong(if (a > 0) PINF else MINF, "الأسّي ${m("e^{-x}")} يسعى إلى 0 أسرع من نمو كثير الحدود.", "${m("e^{-x}")} goes to 0 faster than the polynomial grows."), wrong("${k + b}", "هذه القيمة عند ${m("x=0")}.", "That is the value at ${m("x=0")}."), wrong("0", "الجداء يسعى إلى 0، ثم يبقى الحد ${m("$k")}.", "The product tends to 0; ${m("$k")} remains.")).distinctBy { it.m },
            w("من النهايات المألوفة ${m(lim(PINF, "xe^{-x}=0"))}، فتبقى ${m("$k")}.", "By the standard limit ${m(lim(PINF, "xe^{-x}=0"))}, ${m("$k")} remains."),
            h(w("اكتب ${m("e^{-x}=\\frac{1}{e^{x}}")}.", "Write ${m("e^{-x}=\\frac{1}{e^{x}}")}."), w("الأسّي يغلب كل كثير حدود.", "The exponential beats every polynomial."), w("الجداء يسعى إلى 0.", "The product tends to 0."), w("الجواب ${m("$k")}.", "The answer is ${m("$k")}.")),
        )
    },
)

/* ═══════════ 2 · limits at a real number ═══════════ */

private const val B2 = "p1-2-2"
/** (x − a) written out: x−3, x+2 */
private fun xm(a: Int) = "x${sg(-a)}"

private fun atNumber() = listOf(
    T("bac.num.direct", B2, 1, "input") {
        val a = nz(-3, 3); val b = nz(-4, 4); val c = nz(-6, 6); val d = int(1, 5); val top = poly(b, c); val bot = poly(1, 0, d); val n = b * a + c; val q = a * a + d
        val g = if (n == 0) q else gcdOf(n, q); val e = "\\frac{$top}{$bot}"; limit(e, "$a", fr(n, q)); check(n != 0, "not zero")
        input(
            w("احسب النهاية.", "Compute the limit."), lim("$a", e), if (q / g == 1) "${n / g}" else "${n / g}/${q / g}", red(n, q),
            w("المقام لا ينعدم عند ${m("x=$a")}، فعوّض مباشرة.", "The bottom is not zero at ${m("x=$a")}: substitute directly."), w("بالتعويض: ${m("\\frac{$n}{$q}${if (g == 1) "" else "=${red(n, q)}"}")}.", "Substituting: ${m("\\frac{$n}{$q}${if (g == 1) "" else "=${red(n, q)}"}")}."),
            h(w("هل ينعدم المقام عند ${m("x=$a")}؟", "Is the bottom zero at ${m("x=$a")}?"), w("لا ينعدم، فعوّض.", "No: substitute."), w("البسط ${m("$n")} والمقام $q.", "Top ${m("$n")}, bottom $q."), w("الجواب ${m(red(n, q))}.", "The answer is ${m(red(n, q))}.")), tabs = TABS,
        )
    },
    T("bac.num.sort", B2, 1, "categorize") {
        val a = int(1, 4); val b = int(1, 6); val c = int(2, 6)
        val items = listOf("\\frac{${poly(1, 0, -a * a)}}{${xm(a)}}" to 1, "\\frac{x+$b}{x+$c}" to 0, "\\frac{\\sqrt{x}-\\sqrt{$a}}{${xm(a)}}" to 1, "x^{2}+$b" to 0, "\\frac{${poly(1, -a, 0)}}{${poly(1, 0, -a * a)}}" to 1)
        limit(items[0].first, "$a", "${2 * a}"); limit(items[4].first, "$a", "\\frac{1}{2}"); check(b != c, "differ")
        sort(
            w("عوّض ${m("x=$a")} في كل عبارة. أين تظهر حالة عدم التعيين ${m("\\frac{0}{0}")}؟", "Put ${m("x=$a")} in each. Where does ${m("\\frac{0}{0}")} appear?"), listOf(w("تعويض مباشر", "Substitute"), w("عدم تعيين", "Indeterminate")), items,
            w("ابحث عن العبارات التي ينعدم فيها البسط والمقام معًا.", "Look for the ones whose top and bottom are both zero."), w("انعدام البسط والمقام معًا يعني وجود عامل مشترك ${m(xm(a))}.", "When both vanish they share the factor ${m(xm(a))}."),
            h(w("ابدأ بالمقام.", "Start with the bottom."), w("إذا انعدم المقام فاحسب البسط.", "If it is zero, work out the top."), w("العبارة ${m(items[1].first)} مقامها ${a + c} لا ينعدم.", "${m(items[1].first)} has bottom ${a + c}, not zero."), w("التعويض مباشر في ${m(items[1].first)} و${m(items[3].first)}.", "Substitute directly in ${m(items[1].first)} and ${m(items[3].first)}.")),
        )
    },
    T("bac.num.square", B2, 1, "choice") {
        val a = nz(-6, 6); val e = "\\frac{x^{2}-${a * a}}{${xm(a)}}"; limit(e, "$a", "${2 * a}")
        choice(
            w("احسب النهاية.", "Compute the limit."), lim("$a", e),
            listOf(right("${2 * a}"), wrong("0", "الحالة ${m("\\frac{0}{0}")} ليست صفرًا، بل تحتاج تحويلًا.", "${m("\\frac{0}{0}")} is not zero; it needs work."), wrong("$a", "بقي بعد الاختصار ${m("x${sg(a)}")}، فعوّض فيه.", "After cancelling, ${m("x${sg(a)}")} remains: substitute there."), wrong("${-2 * a}", "اختصرت العامل الخطأ. الباقي هو ${m("x${sg(a)}")}.", "You cancelled the wrong factor; ${m("x${sg(a)}")} remains.")),
            w("نحلّل: ${m("x^{2}-${a * a}=(${xm(a)})(x${sg(a)})")}، والنهاية ${m("${2 * a}")}.", "Factor: ${m("x^{2}-${a * a}=(${xm(a)})(x${sg(a)})")}; the limit is ${m("${2 * a}")}."),
            h(w("ماذا يعطي التعويض؟", "What does substitution give?"), w("البسط فرق مربعين.", "The top is a difference of squares."), w("بعد الاختصار يبقى ${m("x${sg(a)}")}.", "After cancelling, ${m("x${sg(a)}")} remains."), w("الجواب ${m("${2 * a}")}.", "The answer is ${m("${2 * a}")}.")),
        )
    },
    T("bac.num.factor", B2, 2, "input") {
        val a = nz(-4, 4); val b = nz(-6, 6); val c = nz(-6, 6); check(b != a && c != a && b != c, "roots")
        val e = "\\frac{${poly(1, -a - b, a * b)}}{${poly(1, -a - c, a * c)}}"; val n = a - b; val d = a - c; val g = gcdOf(n, d) * if (d < 0) -1 else 1
        limit(e, "$a", "\\frac{$n}{$d}")
        input(
            w("احسب النهاية.", "Compute the limit."), lim("$a", e), if (d / g == 1) "${n / g}" else "${n / g}/${d / g}", red(n, d),
            w("البسط والمقام ينعدمان عند ${m("$a")}: أخرج العامل ${m(xm(a))} من كل منهما.", "Both vanish at ${m("$a")}: take the factor ${m(xm(a))} out of each."),
            w("بعد الاختصار ${m("\\frac{${xm(b)}}{${xm(c)}}")}، وعند ${m("x=$a")} نجد ${m(red(n, d))}.", "After cancelling: ${m("\\frac{${xm(b)}}{${xm(c)}}")}, which gives ${m(red(n, d))} at ${m("x=$a")}."),
            h(w("ماذا يعطي التعويض؟", "What does substitution give?"), w("حلّل البسط والمقام، وأحد العوامل ${m("(${xm(a)})")}.", "Factor both; one factor is ${m("(${xm(a)})")}."), w("يبقى ${m("\\frac{${xm(b)}}{${xm(c)}}")}.", "${m("\\frac{${xm(b)}}{${xm(c)}}")} remains."), w("الجواب ${m(red(n, d))}.", "The answer is ${m(red(n, d))}.")),
            mis = listOf("0" to w("الحالة ${m("\\frac{0}{0}")} ليست صفرًا.", "${m("\\frac{0}{0}")} is not zero."), "1" to w("نختصر العوامل لا الحدود: لا يجوز حذف ${m("x^{2}")} وحده.", "Cancel factors, not terms: ${m("x^{2}")} alone cannot go.")), tabs = TABS,
        )
    },
    T("bac.num.order", B2, 2, "order") {
        val a = nz(-4, 4); val b = nz(-6, 6); check(a != b, "roots"); val e = "\\frac{${poly(1, -a - b, a * b)}}{${xm(a)}}"; limit(e, "$a", "${a - b}")
        order(
            w("رتّب خطوات حساب النهاية.", "Order the steps of the limit."), lim("$a", e),
            listOf("\\frac{0}{0}", "=${lim("$a", "\\frac{(${xm(a)})(${xm(b)})}{${xm(a)}}")}", "=${lim("$a", "(${xm(b)})")}", "=$a${sg(-b)}", "=${a - b}").distinct(),
            w("نعوّض أولًا لنكشف حالة عدم التعيين، ثم نحلّل ونختصر ونعوّض من جديد.", "Substitute first to see the form, then factor, cancel and substitute again."), w("الاختصار مسموح لأن ${m("x\\neq $a")} بجوار ${m("$a")}.", "Cancelling is allowed because ${m("x\\neq $a")} near ${m("$a")}."),
            h(w("ما أول ما نجرّبه؟", "What do we try first?"), w("التعويض يعطي ${m("\\frac{0}{0}")}.", "Substitution gives ${m("\\frac{0}{0}")}."), w("ثم نحلّل البسط.", "Then factor the top."), w("آخر سطر ${m("=${a - b}")}.", "The last line is ${m("=${a - b}")}.")),
        )
    },
    T("bac.num.line", B2, 2, "numline") {
        val a = nz(-3, 3); val b = nz(-6, 6); check(a != b && abs(a - b) <= 6, "range"); val e = "\\frac{${poly(1, -a - b, a * b)}}{${xm(a)}}"; val v = a - b; limit(e, "$a", "$v")
        line(
            w("ضع النقطة عند قيمة النهاية", "Place the point at the limit"), lim("$a", e), -6, 6, 1, v.toDouble(),
            w("حلّل البسط واختصر ${m(xm(a))}.", "Factor the top and cancel ${m(xm(a))}."), w("بعد الاختصار يبقى ${m(xm(b))}، وعند ${m("x=$a")} نجد ${m("$v")}.", "${m(xm(b))} remains, and at ${m("x=$a")} it gives ${m("$v")}."),
            h(w("ما حالة التعويض المباشر؟", "What does direct substitution give?"), w("حلّل البسط: أحد عامليه ${m("(${xm(a)})")}.", "Factor the top: one factor is ${m("(${xm(a)})")}."), w("يبقى ${m(xm(b))}.", "${m(xm(b))} remains."), w("ضع النقطة عند ${m("$v")}.", "Place it at ${m("$v")}.")),
        )
    },
    T("bac.num.side", B2, 2, "choice") {
        val a = nz(-5, 5); val k = nz(-7, 7); val rightSide = pick(true, false); val up = (k > 0) == rightSide; val e = "\\frac{$k}{${xm(a)}}"
        limit(e, "$a", if (up) "+inf" else "-inf", if (rightSide) Side.RIGHT else Side.LEFT); val at = "$a^{${if (rightSide) "+" else "-"}}"; val z = "0^{${if (rightSide) "+" else "-"}}"
        choice(
            w("احسب النهاية من جهة واحدة.", "Compute the one-sided limit."), lim(at, e),
            listOf(right(if (up) PINF else MINF), wrong(if (up) MINF else PINF, "المقام يسعى إلى ${m(z)}. انتبه إلى إشارته وإشارة البسط.", "The bottom tends to ${m(z)}. Mind its sign and the top's."), wrong("0", "قسمة عدد على ما يقترب من الصفر تكبر بلا حد.", "Dividing by something near zero grows without bound."), wrong("$k", "البسط وحده لا يعطي النهاية.", "The top alone is not the limit.")),
            w("المقام يسعى إلى ${m(z)} والبسط ${m("$k")}، فالنهاية ${m(if (up) PINF else MINF)}.", "The bottom tends to ${m(z)} and the top is ${m("$k")}: ${m(if (up) PINF else MINF)}."),
            h(w("خذ قيمة قريبة من ${m("$a")} من الجهة المطلوبة.", "Take a value near ${m("$a")} on the right side."), w("ما إشارة المقام هناك؟", "What is the sign of the bottom there?"), w("المقام ${m(z)}.", "The bottom is ${m(z)}."), w("الجواب ${m(if (up) PINF else MINF)}.", "The answer is ${m(if (up) PINF else MINF)}.")),
        )
    },
    T("bac.num.error", B2, 2, "finderr") {
        val a = nz(-4, 4); val b = nz(-6, 6); check(b != a && b != -a && a - b != a + b, "roots"); val e = "\\frac{${poly(1, -a - b, a * b)}}{${xm(a)}}"; limit(e, "$a", "${a - b}")
        findErr(
            listOf(lim("$a", e), "=${lim("$a", "\\frac{(${xm(a)})(x${sg(b)})}{${xm(a)}}")}", "=${lim("$a", "(x${sg(b)})")}", "=${a + b}"), 1,
            listOf(right("=${lim("$a", "\\frac{(${xm(a)})(${xm(b)})}{${xm(a)}}")}"), O("=${lim("$a", "\\frac{(x${sg(a)})(${xm(b)})}{${xm(a)}}")}"), O("=\\frac{0}{0}=0")),
            w("هذا السطر يتبع ما قبله. تحقق من التحليل بالنشر.", "This line follows from the one before. Check the factoring by expanding."), w("جداء الجذرين ${m("${a * b}")} ومجموعهما ${m("${a + b}")}.", "The roots multiply to ${m("${a * b}")} and add to ${m("${a + b}")}."),
            w("التحليل الصحيح ${m("(${xm(a)})(${xm(b)})")} والنهاية ${m("${a - b}")}.", "The factors are ${m("(${xm(a)})(${xm(b)})")} and the limit is ${m("${a - b}")}."),
            h(w("انشر ما كُتب في السطر الثاني.", "Expand line 2."), w("هل يعطي البسط الأصلي؟", "Does it give the original top?"), w("الجذر الثاني هو ${m("$b")}.", "The other root is ${m("$b")}."), w("الخطأ في إشارة العامل الثاني.", "The sign in the second factor is wrong.")),
        )
    },
    T("bac.num.root", B2, 3, "input") {
        val k = int(2, 7); val s = k * k; val e = "\\frac{\\sqrt{x+$s}-$k}{x}"; limit(e, "0", "\\frac{1}{${2 * k}}")
        input(
            w("احسب النهاية.", "Compute the limit."), lim("0", e), "1/${2 * k}", "\\frac{1}{${2 * k}}",
            w("اضرب بالمرافق ${m("\\sqrt{x+$s}+$k")} لتزيل ${m("\\frac{0}{0}")}.", "Multiply by the conjugate ${m("\\sqrt{x+$s}+$k")} to remove ${m("\\frac{0}{0}")}."), w("نجد ${m("\\frac{1}{\\sqrt{x+$s}+$k}")}، ونهايته ${m("\\frac{1}{${2 * k}}")}.", "We get ${m("\\frac{1}{\\sqrt{x+$s}+$k}")}, which tends to ${m("\\frac{1}{${2 * k}}")}."),
            h(w("ما حالة عدم التعيين؟", "Which form is it?"), w("استعمل المرافق.", "Use the conjugate."), w("البسط يصبح ${m("x")} فيُختصر.", "The top becomes ${m("x")} and cancels."), w("الجواب ${m("\\frac{1}{${2 * k}}")}.", "The answer is ${m("\\frac{1}{${2 * k}}")}.")),
            mis = listOf("0" to w("الحالة ${m("\\frac{0}{0}")} ليست صفرًا.", "${m("\\frac{0}{0}")} is not zero."), "1/$k" to w("المرافق عند 0 يساوي ${m("$k+$k=${2 * k}")}.", "At 0 the conjugate is ${m("$k+$k=${2 * k}")}."), "${2 * k}" to w("المرافق يبقى في المقام.", "The conjugate stays in the bottom.")), tabs = TABS,
        )
    },
    T("bac.num.cube", B2, 3, "input") {
        val a = nz(-5, 5); val c = a * a * a; val e = "\\frac{x^{3}${sg(-c)}}{${xm(a)}}"; val v = 3 * a * a; limit(e, "$a", "$v")
        input(
            w("احسب النهاية.", "Compute the limit."), lim("$a", e), "$v", "$v",
            w("البسط ${m("x^{3}${sg(-c)}")} يقبل القسمة على ${m(xm(a))}.", "The top ${m("x^{3}${sg(-c)}")} is divisible by ${m(xm(a))}."), w("نحلّل: ${m("x^{3}${sg(-c)}=(${xm(a)})(${poly(1, a, a * a)})")}، والنهاية ${m("$v")}.", "Factor: ${m("x^{3}${sg(-c)}=(${xm(a)})(${poly(1, a, a * a)})")}; the limit is ${m("$v")}."),
            h(w("ماذا يعطي التعويض؟", "What does substitution give?"), w("استعمل ${m("a^{3}-b^{3}=(a-b)(a^{2}+ab+b^{2})")}.", "Use ${m("a^{3}-b^{3}=(a-b)(a^{2}+ab+b^{2})")}."), w("يبقى ${m(poly(1, a, a * a))}.", "${m(poly(1, a, a * a))} remains."), w("الجواب ${m("$v")}.", "The answer is ${m("$v")}.")),
            mis = listOf("${a * a}" to w("بقيت ثلاثة حدود بعد الاختصار، وقيمة كل منها ${m("${a * a}")}.", "Three terms remain, each worth ${m("${a * a}")}."), "0" to w("الحالة ${m("\\frac{0}{0}")} ليست صفرًا.", "${m("\\frac{0}{0}")} is not zero.")), tabs = TABS,
        )
    },
    T("bac.num.exists", B2, 3, "tf") {
        val a = nz(-4, 4); val k = int(1, 6); val even = pick(true, false); val e = "\\frac{$k}{(${xm(a)})^{${if (even) 2 else 3}}}"
        limit(e, "$a", "+inf", Side.RIGHT); limit(e, "$a", if (even) "+inf" else "-inf", Side.LEFT)
        tf(
            w("صح أم خطأ؟ لهذا التابع نهاية عند ${m("$a")} من الجهتين معًا، وهي ${m(PINF)}.", "True or false? The limit at ${m("$a")} is ${m(PINF)} from both sides."), "f(x)=$e", even,
            listOf(
                if (even) right(w("صح، لأن المقام مربع موجب من الجهتين.", "True: the bottom is a square, positive on both sides."))
                else right(w("خطأ، لأن المقام سالب من جهة اليسار.", "False: the bottom is negative on the left.")),
                wrong(w("خطأ، لأن المقام ينعدم فلا توجد نهاية.", "False: the bottom is zero, so there is no limit."), "انعدام المقام لا يمنع أن تكون النهاية لانهائية.", "A zero bottom can still give an infinite limit."),
                wrong(w("صح، لأن البسط موجب دائمًا.", "True: the top is always positive."), "إشارة المقام مهمة أيضًا.", "The sign of the bottom matters too."),
            ),
            w("ادرس إشارة المقام يمين ${m("$a")} ثم يسارها.", "Study the sign of the bottom right of ${m("$a")}, then left."), if (even) w("القوة زوجية، فالمقام يسعى إلى ${m("0^{+}")} من الجهتين.", "An even power: the bottom tends to ${m("0^{+}")} on both sides.") else w("القوة فردية: النهاية ${m(PINF)} من اليمين و${m(MINF)} من اليسار.", "An odd power: ${m(PINF)} on the right and ${m(MINF)} on the left."),
            h(w("ادرس كل جهة وحدها.", "Study each side."), w("ما إشارة قوة ${if (even) "زوجية" else "فردية"} لعدد سالب؟", "What is the sign of an ${if (even) "even" else "odd"} power of a negative?"), if (even) w("موجبة.", "Positive.") else w("سالبة.", "Negative."), if (even) w("العبارة صحيحة.", "It is true.") else w("العبارة خاطئة.", "It is false.")),
        )
    },
)

/* ═══════════ 3 · operations on limits, comparison theorems ═══════════ */

private const val B3 = "p1-2-3"

private fun operations() = listOf(
    T("bac.op.sum", B3, 1, "input") {
        val l = nz(-6, 6); val k = nz(-6, 6); val a = pick(-3, -2, 2, 3, 4); val v = a * l + k
        same("$a*($l)+($k)", "$v")
        input(
            w("إذا كانت ${m("\\lim f=$l")} و${m("\\lim g=$k")} عند النقطة نفسها، فاحسب نهاية هذا التابع.", "Given ${m("\\lim f=$l")} and ${m("\\lim g=$k")} at the same point, compute the limit of:"), "${a}f+g", "$v", "$v",
            w("نهاية المجموع هي مجموع النهايتين، والثابت يخرج عاملًا.", "The limit of a sum is the sum of the limits, and a constant factors out."), w("نحسب ${m("$a\\times ($l)+($k)=$v")}.", "${m("$a\\times ($l)+($k)=$v")}."),
            h(w("كيف تتصرف النهاية مع الجمع؟", "How do limits treat sums?"), w("ابدأ بنهاية ${m("${a}f")}.", "Start with ${m("${a}f")}."), w("نهايته ${m("${a * l}")}.", "It tends to ${m("${a * l}")}."), w("الجواب ${m("$v")}.", "The answer is ${m("$v")}.")),
            mis = listOf("${l + k}" to w("نسيت أن تضرب نهاية f في ${m("$a")}.", "You forgot to multiply f's limit by ${m("$a")}."), "${a * (l + k)}" to w("العامل ${m("$a")} يخص f وحده.", "${m("$a")} multiplies f only.")), tabs = TABS,
        )
    },
    T("bac.op.forms", B3, 1, "categorize") {
        val l = int(2, 7); val all = listOf("$PINF$PINF" to 0, "$l\\times($MINF)" to 0, "\\frac{$l}{$PINF}" to 0, "$PINF\\times($MINF)" to 0, "$MINF-$l" to 0)
        val bad = listOf("$PINF-\\infty" to 1, "0\\times\\infty" to 1, "\\frac{\\infty}{\\infty}" to 1, "\\frac{0}{0}" to 1); check(l > 0, "sign")
        sort(
            w("هل تحسم قواعد العمليات النهاية، أم أن الحالة عدم تعيين؟", "Do the rules settle the limit, or is it indeterminate?"), listOf(w("محسومة", "Settled"), w("عدم تعيين", "Indeterminate")), all.shuffled(r).take(3) + bad.shuffled(r).take(3),
            w("حالات عدم التعيين أربع: ${m("\\infty-\\infty")} و${m("0\\times\\infty")} و${m("\\frac{\\infty}{\\infty}")} و${m("\\frac{0}{0}")}.", "Four forms are indeterminate: ${m("\\infty-\\infty")}, ${m("0\\times\\infty")}, ${m("\\frac{\\infty}{\\infty}")} and ${m("\\frac{0}{0}")}."),
            w("كل ما عدا الحالات الأربع تحسمه القواعد.", "Everything but those four is settled."),
            h(w("كم حالة عدم تعيين تعرف؟", "How many indeterminate forms are there?"), w("هي أربع.", "Four."), w("جمع لانهايتين من الإشارة نفسها محسوم.", "Two infinities of the same sign add up."), w("عدم التعيين: ${m("\\infty-\\infty")} و${m("0\\times\\infty")} و${m("\\frac{\\infty}{\\infty}")} و${m("\\frac{0}{0}")}.", "Indeterminate: ${m("\\infty-\\infty")}, ${m("0\\times\\infty")}, ${m("\\frac{\\infty}{\\infty}")}, ${m("\\frac{0}{0}")}.")),
        )
    },
    T("bac.op.match", B3, 1, "match") {
        val l = int(2, 6); val c = int(2, 9)
        val ps = listOf("x^{2}+\\frac{$c}{x}" to PINF, "\\frac{$c}{x}-$l" to "-$l", "\\frac{$c}{x^{2}}" to "0", "-$l x+\\frac{1}{x}" to MINF)
        ps.forEach { (f, v) -> limit(f, "+inf", when (v) { PINF -> "+inf"; MINF -> "-inf"; else -> v }) }
        match(
            w("طابق كل تابع بنهايته عند ${m(PINF)}.", "Match each function with its limit at ${m(PINF)}."), ps,
            w("خذ نهاية كل حد وحده ثم اجمع.", "Take the limit of each term, then add."), w("الحدود ${m("\\frac{k}{x}")} تسعى إلى الصفر، فيحسم الحد الآخر.", "Terms like ${m("\\frac{k}{x}")} tend to 0, so the other term decides."),
            h(w("ما نهاية ${m("\\frac{$c}{x}")}؟", "What is the limit of ${m("\\frac{$c}{x}")}?"), w("نهايته 0.", "It is 0."), w("العبارة ${m("\\frac{$c}{x}-$l")} نهايتها ${m("-$l")}.", "${m("\\frac{$c}{x}-$l")} tends to ${m("-$l")}."), w("العبارة الأولى نهايتها ${m(PINF)}.", "The first tends to ${m(PINF)}.")),
        )
    },
    T("bac.op.composite", B3, 2, "input") {
        val k = int(2, 7); val c = nz(-9, 9); val d = int(1, 9); val e = "\\sqrt{\\frac{${poly(k * k, c)}}{x+$d}}"; limit(e, "+inf", "$k")
        input(
            w("احسب نهاية هذا التابع المركب.", "Compute the limit of this composite function."), lim(PINF, e), "$k", "$k",
            w("احسب نهاية ما تحت الجذر أولًا، ثم خذ جذرها.", "Find the limit under the root first, then take its root."), w("ما تحت الجذر يسعى إلى ${m("${k * k}")}، والجذر إلى ${m("\\sqrt{${k * k}}=$k")}.", "Under the root: ${m("${k * k}")}, so the root tends to ${m("\\sqrt{${k * k}}=$k")}."),
            h(w("ابدأ من الداخل.", "Start from the inside."), w("نهاية الكسر نسبة المعاملين.", "The quotient tends to the ratio of coefficients."), w("نهايته ${m("${k * k}")}.", "It is ${m("${k * k}")}."), w("الجواب ${m("$k")}.", "The answer is ${m("$k")}.")),
            mis = listOf("${k * k}" to w("نسيت الجذر.", "You forgot the root.")), tabs = TABS,
        )
    },
    T("bac.op.squeeze", B3, 2, "order") {
        val a = int(2, 7); val fn = pick("\\sin x", "\\cos x"); val e = "\\frac{$a$fn}{x}"
        order(
            w("رتّب خطوات إثبات النهاية بمبرهنة الإحاطة.", "Order the steps of the squeeze argument."), lim(PINF, "$e"),
            listOf("-1\\le $fn\\le 1", "-$a\\le $a$fn\\le $a", "-\\frac{$a}{x}\\le $e\\le\\frac{$a}{x}\\quad(x>0)", lim(PINF, "\\frac{$a}{x}=0"), lim(PINF, "$e=0")),
            w("ابدأ بما تعرفه عن ${m(fn)}، ثم ابنِ عليه التابع المطلوب.", "Start from what you know about ${m(fn)}, then build the function."), w("التابع محصور بين تابعين يسعيان إلى 0، فنهايته 0.", "It is squeezed between two functions that tend to 0."),
            h(w("ما الحصر المعروف؟", "Which bounds do you know?"), w("القيم بين ${m("-1")} و1.", "Values between ${m("-1")} and 1."), w("اضرب في $a، ثم اقسم على ${m("x>0")}.", "Multiply by $a, then divide by ${m("x>0")}."), w("النتيجة في السطر الأخير: النهاية 0.", "The last line is the conclusion: 0.")),
        )
    },
    T("bac.op.product", B3, 2, "choice") {
        val l = nz(-5, 5); val plus = pick(true, false); val up = (l > 0) == plus; val s = if (plus) PINF else MINF
        check(l != 0, "sign")
        choice(
            w("إذا كانت ${m("\\lim f=$l")} و${m("\\lim g=$s")}، فما نهاية الجداء؟", "If ${m("\\lim f=$l")} and ${m("\\lim g=$s")}, what is the limit of the product?"), "f\\times g",
            listOf(right(if (up) PINF else MINF), wrong(if (up) MINF else PINF, "طبّق قاعدة الإشارات على ${m("$l")} و${m(s)}.", "Apply the sign rule to ${m("$l")} and ${m(s)}."), wrong("$l", "الجداء في لانهاية لا يبقى عددًا.", "A product with infinity is not a number."), O(t = w("عدم تعيين", "Indeterminate"), why = w("عدم التعيين يظهر عندما تكون نهاية f صفرًا.", "It would be, if f tended to 0."))),
            w("عدد غير معدوم في لانهاية يعطي لانهاية، والإشارة من قاعدة الإشارات.", "A non-zero number times infinity is infinite, with the usual sign rule."),
            h(w("هل نهاية f معدومة؟", "Is f's limit zero?"), w("ليست معدومة، فلا عدم تعيين.", "No, so the form is settled."), w("طبّق قاعدة الإشارات.", "Use the sign rule."), w("الجواب ${m(if (up) PINF else MINF)}.", "The answer is ${m(if (up) PINF else MINF)}.")),
            grid = true,
        )
    },
    T("bac.op.sinus", B3, 3, "input") {
        val a = nz(-7, 7); val b = int(2, 9); val fn = pick("\\sin x", "\\cos x"); val d = pick(1, 2, 3); val g = gcdOf(a, d)
        // the bounded part over x: |b·sin x / (d x)| ≤ b / (d x), checked on the bound
        limit("\\frac{${poly(a, b)}}{${poly(d, 0)}}", "+inf", fr(a, d)); limit("\\frac{${poly(a, -b)}}{${poly(d, 0)}}", "+inf", fr(a, d))
        val e = "\\frac{${poly(a, 0)}+$b$fn}{${poly(d, 0)}}"
        input(
            w("احسب النهاية بمبرهنة الإحاطة.", "Compute the limit with the squeeze theorem."), lim(PINF, e), if (d / g == 1) "${a / g}" else "${a / g}/${d / g}", red(a, d),
            w("اكتب الكسر مجموعًا: الجزء الذي فيه ${m(fn)} محصور ويُقسم على ${m("x")}.", "Split it: the part with ${m(fn)} is bounded and divided by ${m("x")}."), w("الجزء المحصور يسعى إلى 0، فيبقى ${m(red(a, d))}.", "The bounded part tends to 0, leaving ${m(red(a, d))}."),
            h(w("هل للتابع ${m(fn)} نهاية عند ${m(PINF)}؟", "Does ${m(fn)} have a limit at ${m(PINF)}?"), w("لا، لكنه محصور بين ${m("-1")} و1.", "No, but it lies between ${m("-1")} and 1."), w("قسمته على ${m("x")} تسعى إلى 0.", "Divided by ${m("x")} it tends to 0."), w("الجواب ${m(red(a, d))}.", "The answer is ${m(red(a, d))}.")),
            mis = listOf("${a + b}/$d" to w("اعتبرت أن ${m(fn)} يسعى إلى 1، وهو لا نهاية له.", "You took ${m(fn)} to tend to 1; it has no limit.")), tabs = TABS,
        )
    },
    T("bac.op.compare", B3, 3, "choice") {
        val a = int(2, 6); val low = pick(true, false); val bound = if (low) poly(a, -1) else poly(-a, 1); limit(bound, "+inf", if (low) "+inf" else "-inf")
        val rel = if (low) "f(x)\\ge $bound" else "f(x)\\le $bound"
        choice(
            w("إذا كانت هذه المتراجحة صحيحة من أجل كل ${m("x>0")}، فما نهاية f عند ${m(PINF)}؟", "This holds for every ${m("x>0")}. What is the limit of f at ${m(PINF)}?"), rel,
            listOf(right(if (low) PINF else MINF), wrong(if (low) MINF else PINF, "انتبه إلى اتجاه المتراجحة وإلى نهاية ${m(bound)}.", "Mind the direction and the limit of ${m(bound)}."), wrong("0", "لا شيء يحصر f حول الصفر.", "Nothing keeps f near zero."), O(t = w("لا يمكن الجزم", "Cannot be settled"), why = w("يمكن: التابع f ${if (low) "أكبر من تابع يسعى إلى" else "أصغر من تابع يسعى إلى"} ${m(if (low) PINF else MINF)}.", "It can: f is ${if (low) "above" else "below"} a function that tends to ${m(if (low) PINF else MINF)}."))),
            w("مبرهنة المقارنة: الطرف ${m(bound)} يسعى إلى ${m(if (low) PINF else MINF)} فيجرّ f معه.", "Comparison: ${m(bound)} tends to ${m(if (low) PINF else MINF)} and takes f with it."),
            h(w("ما نهاية ${m(bound)}؟", "What is the limit of ${m(bound)}?"), w("نهايته ${m(if (low) PINF else MINF)}.", "It is ${m(if (low) PINF else MINF)}."), w("هل f فوقه أم تحته؟", "Is f above or below it?"), w("الجواب ${m(if (low) PINF else MINF)}.", "The answer is ${m(if (low) PINF else MINF)}.")),
            grid = true,
        )
    },
    T("bac.op.error", B3, 3, "finderr") {
        val a = int(2, 6); val b = int(1, 6); val e = "(${poly(1, 0, 0)}+$b)-(${poly(1, 0, 0)}-${a}x)"; limit("x^{2}+$b-(x^{2}-${a}x)", "+inf", "+inf")
        findErr(
            listOf(lim(PINF, "\\left[$e\\right]"), "=$PINF-(+\\infty)", "=0"), 2,
            listOf(right("=${lim(PINF, "(${a}x+$b)")}=$PINF"), O("=${lim(PINF, "(-${a}x+$b)")}=$MINF"), O("=$b")),
            w("هذا السطر وصف صحيح للحالة. ماذا استُنتج منه؟", "This line describes the form correctly. What was concluded from it?"), w("بسّط قبل أن تأخذ النهاية.", "Simplify before passing to the limit."), w("الحالة ${m("\\infty-\\infty")} عدم تعيين، وبعد التبسيط نجد ${m("${a}x+$b")}.", "${m("\\infty-\\infty")} is indeterminate; simplifying gives ${m("${a}x+$b")}."),
            h(w("هل يجوز طرح لانهايتين؟", "Can two infinities be subtracted?"), w("لا، هذه حالة عدم تعيين.", "No, the form is indeterminate."), w("احذف القوسين وبسّط.", "Remove the brackets and simplify."), w("يبقى ${m("${a}x+$b")} ونهايته ${m(PINF)}.", "${m("${a}x+$b")} remains, tending to ${m(PINF)}.")),
        )
    },
)

/* ═══════════ 7 · continuity ═══════════ */

private const val B7 = "p1-2-7"

private fun continuity() = listOf(
    T("bac.cont.value", B7, 1, "input") {
        val a = nz(-4, 4); val b = nz(-5, 5); val c = nz(-9, 9); val v = a * a + b * a + c; check(v != 0, "not zero"); val e = poly(1, b, c); limit(e, "$a", "$v")
        input(
            w("التابع f مستمر عند ${m("$a")}، ويساوي ${m(e)} من أجل ${m("x\\neq $a")}. احسب ${m("f($a)")}.", "f is continuous at ${m("$a")} and equals ${m(e)} for ${m("x\\neq $a")}. Find ${m("f($a)")}."), null, "$v", "$v",
            w("الاستمرار يعني أن ${m("f($a)")} تساوي نهاية f عند ${m("$a")}.", "Continuity means ${m("f($a)")} equals the limit at ${m("$a")}."), w("نعوّض في كثير الحدود فنجد ${m("f($a)=$v")}.", "Substitute in the polynomial: ${m("f($a)=$v")}."),
            h(w("ما تعريف الاستمرار عند نقطة؟", "What does continuous at a point mean?"), w("احسب ${m(lim("$a", "(${e})"))}.", "Compute ${m(lim("$a", "(${e})"))}."), w("عوّض ${m("x=$a")}.", "Put ${m("x=$a")}."), w("الجواب ${m("$v")}.", "The answer is ${m("$v")}.")), tabs = TABS,
        )
    },
    T("bac.cont.sort", B7, 1, "categorize") {
        val a = int(1, 5); val b = int(2, 7); val c = int(1, 6)
        val items = listOf("x^{2}-$b" to 0, "\\frac{$b}{${xm(a)}}" to 1, "\\sqrt{x+$c}" to 0, "\\frac{x+$c}{${poly(1, 0, -a * a)}}" to 1, "e^{x}+$c" to 0); check(c != a, "factor")
        sort(
            w("أيّ هذه التوابع مستمر عند ${m("x=$a")}؟", "Which functions are continuous at ${m("x=$a")}?"), listOf(w("مستمر", "Continuous"), w("غير معرّف", "Undefined")), items,
            w("ابحث عن المقام الذي ينعدم عند ${m("x=$a")}.", "Look for a bottom that is zero at ${m("x=$a")}."), w("كثيرات الحدود والجذر والأسّي مستمرة على مجموعات تعريفها.", "Polynomials, roots and exponentials are continuous where defined."),
            h(w("هل التابع معرّف عند ${m("x=$a")}؟", "Is it defined at ${m("x=$a")}?"), w("عوّض في كل مقام.", "Substitute in each bottom."), w("المقام ${m(xm(a))} ينعدم.", "${m(xm(a))} is zero."), w("تابعان غير معرّفين: ${m(items[1].first)} و${m(items[3].first)}.", "Two are undefined: ${m(items[1].first)} and ${m(items[3].first)}.")),
        )
    },
    T("bac.cont.def", B7, 1, "choice") {
        val a = nz(-5, 5); val l = nz(-6, 6); val v = l + nz(-3, 3); check(v != a, "differ")
        choice(
            w("إذا كانت ${m("\\lim_{x\\to $a}f(x)=$l")} و${m("f($a)=$v")}، فما القول الصحيح؟", "Given ${m("\\lim_{x\\to $a}f(x)=$l")} and ${m("f($a)=$v")}, what is true?"), null,
            listOf(
                right(w("التابع غير مستمر عند ${m("$a")}", "f is not continuous at ${m("$a")}")),
                wrong(w("التابع مستمر عند ${m("$a")}", "f is continuous at ${m("$a")}"), "الاستمرار يحتاج أن تساوي النهاية القيمة ${m("f($a)")}.", "Continuity needs the limit to equal ${m("f($a)")}."),
                wrong(w("التابع غير معرّف عند ${m("$a")}", "f is undefined at ${m("$a")}"), "القيمة ${m("f($a)=$v")} معطاة، فالتابع معرّف.", "${m("f($a)=$v")} is given, so it is defined."),
            ),
            w("النهاية ${m("$l")} لا تساوي القيمة ${m("$v")}.", "The limit ${m("$l")} is not the value ${m("$v")}."),
            h(w("ما شرط الاستمرار؟", "What does continuity need?"), w("قارن النهاية بالقيمة.", "Compare the limit with the value."), w("النهاية ${m("$l")} والقيمة ${m("$v")}.", "Limit ${m("$l")}, value ${m("$v")}."), w("هما مختلفتان، فالتابع غير مستمر.", "They differ: not continuous.")),
            grid = false,
        )
    },
    T("bac.cont.param", B7, 2, "input") {
        val a = nz(-3, 3); val b = nz(-5, 5); val p = nz(-4, 4); val left = a * a + b; val k = left - p * a; val l1 = poly(1, 0, b); val l2 = "${poly(p, 0)}+k"
        same("($p)*($a)+($k)", "$left"); limit(l1, "$a", "$left")
        input(
            w("عيّن العدد ${m("k")} ليكون f مستمرًا عند ${m("$a")}: يساوي ${m(l1)} إذا كان ${m("x\\le $a")}، ويساوي ${m(l2)} إذا كان ${m("x>$a")}.", "Find ${m("k")} so that f is continuous at ${m("$a")}: f is ${m(l1)} for ${m("x\\le $a")} and ${m(l2)} for ${m("x>$a")}."), null, "$k", "$k",
            w("ساوِ بين النهاية من اليسار والنهاية من اليمين عند ${m("$a")}.", "Set the left and right limits at ${m("$a")} equal."), w("النهاية من اليسار ${m("$left")}، ومن اليمين ${m("${p * a}+k")}، فيكون ${m("k=$k")}.", "Left: ${m("$left")}; right: ${m("${p * a}+k")}; so ${m("k=$k")}."),
            h(w("ما شرط الاستمرار عند نقطة الوصل؟", "What must hold at the joint?"), w("احسب النهاية من اليسار.", "Compute the left limit."), w("نحصل على ${m("${p * a}+k=$left")}.", "We get ${m("${p * a}+k=$left")}."), w("الجواب ${m("k=$k")}.", "So ${m("k=$k")}.")),
            mis = listOf("$left" to w("هذه النهاية من اليسار. بقي أن تطرح ${m("${p * a}")}.", "That is the left limit. Subtract ${m("${p * a}")}."), "${left + p * a}" to w("انتبه إلى الإشارة عند نقل ${m("${p * a}")}.", "Mind the sign when moving ${m("${p * a}")}.")), tabs = TABS,
        )
    },
    T("bac.cont.order", B7, 2, "order") {
        val a = nz(-4, 4); val v = 2 * a; val e = "\\frac{x^{2}-${a * a}}{${xm(a)}}"; limit(e, "$a", "$v")
        order(
            w("رتّب خطوات إثبات أن f مستمر عند ${m("$a")}، علمًا أن ${m("f($a)=$v")}.", "Order the proof that f is continuous at ${m("$a")}, given ${m("f($a)=$v")}."), "f(x)=$e\\quad(x\\neq $a)",
            listOf("x\\neq $a:\\ f(x)=\\frac{(${xm(a)})(x${sg(a)})}{${xm(a)}}", "f(x)=x${sg(a)}", lim("$a", "f(x)=$v"), lim("$a", "f(x)=f($a)")),
            w("نبسّط العبارة، ثم نحسب النهاية، ثم نقارنها بالقيمة.", "Simplify, take the limit, then compare with the value."), w("النهاية تساوي ${m("f($a)")}، وهذا تعريف الاستمرار.", "The limit equals ${m("f($a)")}: that is continuity."),
            h(w("ما الذي يجب إثباته في النهاية؟", "What must the last line say?"), w("النهاية تساوي ${m("f($a)")}.", "The limit equals ${m("f($a)")}."), w("ابدأ بتحليل البسط.", "Start by factoring the top."), w("الترتيب: تحليل، اختصار، نهاية، مقارنة.", "Factor, cancel, limit, compare.")),
        )
    },
    T("bac.cont.line", B7, 2, "numline") {
        val a = nz(-3, 3); val b = nz(-6, 6); check(a != b && abs(a - b) <= 6, "range"); val v = a - b; val e = "\\frac{${poly(1, -a - b, a * b)}}{${xm(a)}}"; limit(e, "$a", "$v")
        line(
            w("ضع النقطة عند القيمة ${m("f($a)")} التي تجعل هذا التابع مستمرًا عند ${m("$a")}", "Place the point at the value ${m("f($a)")} that makes f continuous at ${m("$a")}"), "f(x)=$e", -6, 6, 1, v.toDouble(),
            w("القيمة المطلوبة هي نهاية f عند ${m("$a")}.", "The value needed is the limit at ${m("$a")}."), w("بعد الاختصار ${m("f(x)=${xm(b)}")}، والنهاية ${m("$v")}.", "After cancelling ${m("f(x)=${xm(b)}")}, with limit ${m("$v")}."),
            h(w("ما العلاقة بين القيمة والنهاية؟", "How are the value and the limit related?"), w("حلّل البسط واختصر.", "Factor the top and cancel."), w("يبقى ${m(xm(b))}.", "${m(xm(b))} remains."), w("ضع النقطة عند ${m("$v")}.", "Place it at ${m("$v")}.")),
        )
    },
    T("bac.cont.tf", B7, 2, "tf") {
        val a = int(1, 5); val b = int(1, 6); val v = nz(-4, 4); val jump = pick(true, false); val r0 = a + b; val r1 = if (jump) r0 + v else r0
        val f2 = "x^{2}${sg(r1 - a * a)}"; limit(f2, "$a", "$r1"); limit("x+$b", "$a", "$r0")
        tf(
            w("صح أم خطأ؟ التابع الذي يساوي ${m("x+$b")} إذا كان ${m("x\\le $a")} و${m(f2)} إذا كان ${m("x>$a")} مستمر عند ${m("$a")}.", "True or false? f, equal to ${m("x+$b")} for ${m("x\\le $a")} and ${m(f2)} for ${m("x>$a")}, is continuous at ${m("$a")}."), null, !jump,
            listOf(
                if (jump) right(w("خطأ، لأن النهايتين من الجهتين مختلفتان.", "False: the one-sided limits differ.")) else right(w("صح، لأن النهايتين من الجهتين تساويان القيمة.", "True: both one-sided limits equal the value.")),
                wrong(w("صح، لأن كل عبارة كثير حدود.", "True: each formula is a polynomial."), "كل عبارة مستمرة وحدها، والمشكلة قد تظهر عند نقطة الوصل.", "Each is continuous on its own; the joint may still break."),
                wrong(w("خطأ، لأن التابع معرّف بعبارتين.", "False: f has two formulas."), "وجود عبارتين لا يمنع الاستمرار إذا التقتا.", "Two formulas can still meet."),
            ),
            w("احسب النهاية من كل جهة عند ${m("$a")} وقارن.", "Compute both one-sided limits at ${m("$a")} and compare."), w("النهاية من اليسار ${m("$r0")} ومن اليمين ${m("$r1")}.", "Left ${m("$r0")}, right ${m("$r1")}."),
            h(w("انظر إلى نقطة الوصل.", "Look at the joint."), w("النهاية من اليسار ${m("$r0")}.", "Left limit: ${m("$r0")}."), w("النهاية من اليمين ${m("$r1")}.", "Right limit: ${m("$r1")}."), if (jump) w("هما مختلفتان، فالعبارة خاطئة.", "They differ: false.") else w("هما متساويتان، فالعبارة صحيحة.", "They agree: true.")),
        )
    },
    T("bac.cont.hole", B7, 3, "input") {
        val k = int(2, 6); val s = k * k; val c = int(2, 6); val e = "\\frac{${c}x}{\\sqrt{x+$s}-$k}"; val v = 2 * k * c; limit(e, "0", "$v")
        input(
            w("أي قيمة نعطيها للعدد ${m("f(0)")} ليصبح هذا التابع مستمرًا عند 0؟", "Which value of ${m("f(0)")} makes this function continuous at 0?"), "f(x)=$e", "$v", "$v",
            w("احسب نهاية f عند 0 بعد الضرب بالمرافق.", "Compute the limit at 0 after using the conjugate."), w("بعد التبسيط ${m("f(x)=$c(\\sqrt{x+$s}+$k)")}، والنهاية ${m("$v")}.", "It simplifies to ${m("f(x)=$c(\\sqrt{x+$s}+$k)")}, with limit ${m("$v")}."),
            h(w("ما حالة عدم التعيين عند 0؟", "Which form appears at 0?"), w("اضرب بالمرافق ${m("\\sqrt{x+$s}+$k")}.", "Use the conjugate ${m("\\sqrt{x+$s}+$k")}."), w("المقام يصبح ${m("x")} فيُختصر.", "The bottom becomes ${m("x")} and cancels."), w("الجواب ${m("$v")}.", "The answer is ${m("$v")}.")),
            mis = listOf("0" to w("الحالة ${m("\\frac{0}{0}")} ليست صفرًا.", "${m("\\frac{0}{0}")} is not zero."), "${2 * k}" to w("نسيت العامل $c.", "You forgot the factor $c.")), tabs = TABS,
        )
    },
    T("bac.cont.ivt", B7, 3, "choice") {
        val a = int(1, 3); val c = int(1, 9)
        fun f(x: Int) = x * x * x + a * x - c
        val n = (0..4).firstOrNull { f(it) < 0 && f(it + 1) > 0 } ?: throw NotProved("root"); val e = poly(1, 0, a, -c); limit(e, "$n", "${f(n)}"); limit(e, "${n + 1}", "${f(n + 1)}")
        choice(
            w("في أي مجال تضمن مبرهنة القيمة الوسطى حلًا للمعادلة ${m("f(x)=0")}؟", "On which interval does the intermediate value theorem give a root of ${m("f(x)=0")}?"), "f(x)=$e",
            listOf(right("]$n,${n + 1}[")) + listOf(n - 1, n + 1, n + 2).map { x -> wrong("]$x,${x + 1}[", "الإشارة لا تتغير: ${m("f($x)=${f(x)}")} و${m("f(${x + 1})=${f(x + 1)}")}.", "No sign change: ${m("f($x)=${f(x)}")} and ${m("f(${x + 1})=${f(x + 1)}")}.").also { check(f(x) * f(x + 1) > 0, "one interval") } },
            w("التابع مستمر، و${m("f($n)=${f(n)}")} سالب و${m("f(${n + 1})=${f(n + 1)}")} موجب.", "f is continuous, ${m("f($n)=${f(n)}")} is negative and ${m("f(${n + 1})=${f(n + 1)}")} is positive."),
            h(w("ابحث عن تغيّر الإشارة.", "Look for a change of sign."), w("احسب f عند طرفي كل مجال.", "Work out f at both ends."), w("القيمة ${m("f($n)=${f(n)}")}.", "${m("f($n)=${f(n)}")}."), w("المجال ${m("]$n,${n + 1}[")}.", "The interval ${m("]$n,${n + 1}[")}.")),
            grid = true,
        )
    },
    T("bac.cont.error", B7, 3, "finderr") {
        val a = nz(-4, 4); val k = 2 * a; val wrongV = pick(1, 2, 3); check(k != wrongV, "differ"); val e = "\\frac{x^{2}-${a * a}}{${xm(a)}}"; limit(e, "$a", "$k")
        findErr(
            listOf("f(x)=$e,\\quad f($a)=$wrongV", "${lim("$a", "f(x)")}=${lim("$a", "(x${sg(a)})")}=$k", "${lim("$a", "f(x)")}=f($a)"), 2,
            listOf(right("${lim("$a", "f(x)")}\\neq f($a)"), O("${lim("$a", "f(x)")}=$wrongV"), O("f($a)=$k")),
            w("هذا السطر صحيح. ما الذي ينتج عن اختلاف القيمتين؟", "This line is right. What follows from the two values being different?"), w("النهاية تختلف عن ${m("f($a)")}، فلا استمرار.", "The limit is not ${m("f($a)")}, so f is not continuous."), w("الاستمرار عند ${m("$a")} يحتاج ${m("f($a)=$k")}.", "Continuity at ${m("$a")} needs ${m("f($a)=$k")}."),
            h(w("اقرأ الاستنتاج الأخير.", "Read the conclusion."), w("ما تعريف الاستمرار؟", "What is continuity?"), w("النهاية ${m("$k")} والقيمة ${m("$wrongV")}.", "Limit ${m("$k")}, value ${m("$wrongV")}."), w("السطر الأخير خاطئ: النهاية لا تساوي القيمة، فالتابع غير مستمر.", "The last line is wrong: f is not continuous.")),
        )
    },
)
