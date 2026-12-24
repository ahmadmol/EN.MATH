package com.ahmadmol.enmath.l3.ex

import com.ahmadmol.enmath.l3.core.count
import kotlin.math.abs

/* Grade 9 algebra, unit 1 «Numbers & fractions»: original question templates, DRAFT until a teacher approves them (ContentReview.kt). */

internal fun g9Templates(): List<Template> = numbers() + divisors() + fractions() + roots()

private fun T(id: String, lesson: String, level: Int, type: String, make: Draw.() -> Map<String, Any?>) = Template(id, lesson, level, type, make)

/* ═══════════ 1 · kinds of numbers ═══════════ */

private const val L1 = "alg-1-1"

/** decimals that end: numerator, denominator (a product of 2s and 5s) */
private val ENDING = listOf(1 to 2, 1 to 4, 3 to 4, 1 to 5, 2 to 5, 3 to 5, 4 to 5, 1 to 8, 3 to 8, 5 to 8, 7 to 8, 3 to 20, 7 to 20, 9 to 20, 11 to 20, 3 to 25, 7 to 25, 6 to 25)
private fun dec(a: Int, b: Int): String = java.math.BigDecimal(a).divide(java.math.BigDecimal(b)).stripTrailingZeros().toPlainString()

private fun numbers() = listOf(
    T("g9.num.natural", L1, 1, "categorize") {
        val a = int(10, 40); val b = int(2, 9); val c = int(2, 12); val n = pick(2, 3, 4)
        same(fr(b * n, n), "$b"); same("\\sqrt{${b * b}}", "$b")
        sort(
            w("أيّ هذه الأعداد طبيعي؟", "Which of these numbers are natural?"), listOf(w("طبيعي", "Natural"), w("غير طبيعي", "Not natural")),
            listOf("$a" to 0, "-$c" to 1, fr(b * n, n) to 0, fr(2 * b + 1, 2) to 1, "\\sqrt{${b * b}}" to 0),
            w("العدد الطبيعي صحيح وغير سالب. احسب الكسر والجذر قبل أن تحكم.", "A natural number is whole and not negative. Work out the fraction and the root first."),
            w("الشكل قد يخدع: ${m("${fr(b * n, n)}=$b")} و${m("\\sqrt{${b * b}}=$b")} عددان طبيعيان.", "Looks can fool you: ${m("${fr(b * n, n)}=$b")} and ${m("\\sqrt{${b * b}}=$b")} are natural."),
            h(
                w("هل العدد صحيح وغير سالب؟", "Is it whole and not negative?"), w("بسّط الكسر والجذر أولًا.", "Simplify the fraction and the root first."),
                w("الناتج ${m("${fr(b * n, n)}=$b")}.", "We get ${m("${fr(b * n, n)}=$b")}."),
                w("غير الطبيعيين هما ${m("-$c")} و${m(fr(2 * b + 1, 2))}.", "Not natural: ${m("-$c")} and ${m(fr(2 * b + 1, 2))}."),
            ),
        )
    },
    T("g9.num.line", L1, 1, "numline") {
        val a = int(1, 5); val b = int(a + 1, 8); val v = a - b
        same("$a-$b", "$v"); check(v >= -6, "range")
        line(
            w("ضع النقطة عند ناتج", "Place the point at the value of"), "$a-$b", -7, 3, 1, v.toDouble(),
            w("انطلق من $a وتحرك ${steps(b)} إلى اليسار.", "Start at $a and move $b steps to the left."),
            w("طرح عدد أكبر يعطي عددًا سالبًا: ${m("$a-$b=$v")}.", "Taking away more gives a negative number: ${m("$a-$b=$v")}."),
            h(w("هل الناتج موجب أم سالب؟", "Is the result positive or negative?"), w("ابدأ من $a.", "Start at $a."), w("تحرك ${steps(b)} إلى اليسار.", "Move $b steps left."), w("الناتج ${m("$v")}.", "The value is ${m("$v")}.")),
        )
    },
    T("g9.num.set", L1, 1, "choice") {
        val n = int(2, 15); val k = int(0, 2)
        val x = when (k) { 0 -> "-$n"; 1 -> "$n"; else -> fr(2 * n + 1, 2) }
        val sets = listOf(w("الأعداد الصحيحة", "The integers"), w("الأعداد الطبيعية", "The natural numbers"), w("الأعداد العادية", "The rational numbers"))
        val why = when (k) {
            0 -> w("العدد ${m(x)} سالب، فليس طبيعيًا، لكنه صحيح.", "${m(x)} is negative: not natural, but an integer.")
            1 -> w("العدد ${m(x)} صحيح وموجب، فهو طبيعي.", "${m(x)} is whole and positive: natural.")
            else -> w("العدد ${m(x)} ليس صحيحًا، لكنه كسر، فهو عادي.", "${m(x)} is not whole, but it is a fraction: rational.")
        }
        choice(
            w("ما أصغر مجموعة ينتمي إليها هذا العدد؟", "What is the smallest set this number belongs to?"), x,
            sets.mapIndexed { i, t -> if (i == k) right(t) else O(t = t, why = why) }, why,
            h(w("هل العدد صحيح؟ هل هو سالب؟", "Is it whole? Is it negative?"), w("المجموعات متداخلة: الطبيعية داخل الصحيحة، والصحيحة داخل العادية.", "The sets are nested: natural in integer, integer in rational."), why, w("الجواب: ${sets[k].first}.", "The answer: ${sets[k].second.lowercase()}.")),
            grid = false,
        )
    },
    T("g9.num.decimal", L1, 2, "input") {
        val (a, b) = pick(ENDING); val d = dec(a, b); val top = d.drop(2).toInt(); var ten = 1; repeat(d.length - 2) { ten *= 10 }
        same(d, fr(a, b)); same(fr(top, ten), fr(a, b))
        input(
            w("اكتب العدد العشري في صورة كسر مختزل.", "Write the decimal as a reduced fraction."), d, "$a/$b", fr(a, b),
            w("العدد ${m(d)} يعني $top من $ten. اكتب ${m(fr(top, ten))} ثم اختزل.", "${m(d)} means $top out of $ten. Write ${m(fr(top, ten))}, then reduce."),
            w("نكتب ${m(fr(top, ten))}، والقاسم المشترك الأكبر ${gcdOf(top, ten)}، فيصبح ${m(fr(a, b))}.", "${m(fr(top, ten))} with GCD ${gcdOf(top, ten)} gives ${m(fr(a, b))}."),
            h(w("كم منزلة بعد الفاصلة؟", "How many digits after the point?"), w("المقام هو $ten.", "The bottom is $ten."), w("اختزل ${m(fr(top, ten))}.", "Reduce ${m(fr(top, ten))}."), w("الجواب ${m(fr(a, b))}.", "The answer is ${m(fr(a, b))}.")),
            mis = listOf(
                "$top/${ten * 10}" to w("عددت منزلة زائدة: المقام $ten وليس ${ten * 10}.", "One digit too many: the bottom is $ten, not ${ten * 10}."),
                "$b/$a" to w("قلبت الكسر: العدد أصغر من 1، فالبسط أصغر من المقام.", "Upside down: the number is less than 1, so the top is smaller."),
            ),
            reduced = w("القيمة صحيحة. اختزل الكسر حتى لا يبقى قاسم مشترك.", "Right value. Reduce it until nothing divides both."),
        )
    },
    T("g9.num.rational", L1, 2, "categorize") {
        val n = pick(2, 3, 5, 6, 7, 10, 11); val s = int(3, 9); val (a, b) = pick(ENDING); val t = int(2, 9); val k = pick(3, 7, 9, 11)
        check(t % k != 0, "a fraction"); same("\\sqrt{${s * s}}", "$s")
        sort(
            w("صنّف الأعداد: عادية أم غير عادية؟", "Sort the numbers: rational or irrational?"), listOf(w("عادي", "Rational"), w("غير عادي", "Irrational")),
            listOf(dec(a, b) to 0, "\\sqrt{$n}" to 1, "\\sqrt{${s * s}}" to 0, "$t\\pi" to 1, fr(-t, k) to 0),
            w("العدد العادي يُكتب كسرًا بسطه ومقامه صحيحان. احسب الجذور أولًا.", "A rational number can be written as a fraction of integers. Work out the roots first."),
            w("الجذر ${m("\\sqrt{${s * s}}=$s")} عدد عادي، أما ${m("\\sqrt{$n}")} و${m("$t\\pi")} فلا يُكتبان كسرًا.", "${m("\\sqrt{${s * s}}=$s")} is rational; ${m("\\sqrt{$n}")} and ${m("$t\\pi")} are not fractions."),
            h(w("هل يُكتب العدد كسرًا؟", "Can it be a fraction?"), w("كل عدد عشري منتهٍ هو كسر.", "Every decimal that ends is a fraction."), w("انتبه إلى ${m("\\sqrt{${s * s}}=$s")}.", "Note ${m("\\sqrt{${s * s}}=$s")}."), w("غير العاديين هما ${m("\\sqrt{$n}")} و${m("$t\\pi")}.", "The irrational ones: ${m("\\sqrt{$n}")} and ${m("$t\\pi")}.")),
        )
    },
    T("g9.num.quarter", L1, 2, "numline") {
        val d = pick(2, 4, 5); val n = nz(-3 * d + 1, 3 * d - 1); check(gcdOf(n, d) == 1, "reduced")
        val lo = n.floorDiv(d); val k = abs(n)
        line(
            w("ضع النقطة عند العدد", "Place the point at"), fr(n, d), -3, 3, d, n.toDouble() / d,
            w("قسّم كل وحدة إلى ${if (d == 2) "جزأين متساويين" else "$d أجزاء متساوية"}، ثم عدّ $k منها ${if (n < 0) "إلى يسار" else "إلى يمين"} الصفر.", "Split each unit into $d equal parts and count $k of them ${if (n < 0) "left" else "right"} of zero."),
            w("العدد ${m(fr(n, d))} يقع بين ${m("$lo")} و${m("${lo + 1}")}.", "${m(fr(n, d))} lies between ${m("$lo")} and ${m("${lo + 1}")}."),
            h(w("هل العدد موجب أم سالب؟", "Positive or negative?"), w("كل خطوة تساوي ${m(fr(1, d))}.", "Each step is ${m(fr(1, d))}."), w("العدد بين ${m("$lo")} و${m("${lo + 1}")}.", "It is between ${m("$lo")} and ${m("${lo + 1}")}."), w("عدّ ${steps(k)} من الصفر.", "Count $k ${if (k == 1) "step" else "steps"} from zero.")),
        )
    },
    T("g9.num.repeat", L1, 3, "input") {
        val a = int(1, 8); val g = gcdOf(a, 9)
        same("10*(${fr(a, 9)})-${fr(a, 9)}", "$a")
        input(
            w("في العدد الدوري ${m("x=0.$a$a$a\\ldots")} يتكرر الرقم $a بلا نهاية. اكتبه كسرًا مختزلًا.", "In ${m("x=0.$a$a$a\\ldots")} the digit $a repeats forever. Write it as a reduced fraction."), null, "${a / g}/${9 / g}", red(a, 9),
            w("اضرب في 10 فتجد ${m("10x=$a.$a$a\\ldots")}، ثم اطرح ${m("x")} فيختفي الجزء الدوري.", "Multiply by 10: ${m("10x=$a.$a$a\\ldots")}, then subtract ${m("x")}: the repeating part goes."),
            w("من ${m("9x=$a")} نجد ${m("x=${red(a, 9)}")}.", "From ${m("9x=$a")} we get ${m("x=${red(a, 9)}")}."),
            h(w("كيف تتخلص من الجزء الدوري؟", "How can the repeating part go?"), w("اطرح ${m("x")} من ${m("10x")}.", "Subtract ${m("x")} from ${m("10x")}."), w("نحصل على ${m("9x=$a")}.", "We get ${m("9x=$a")}."), w("الجواب ${m("x=${red(a, 9)}")}.", "So ${m("x=${red(a, 9)}")}.")),
            mis = listOf("$a/10" to w("الكسر ${m(fr(a, 10))} يساوي ${m("0.$a")} فقط، بلا تكرار.", "${m(fr(a, 10))} is only ${m("0.$a")}, with no repetition.")),
            reduced = w("القيمة صحيحة. بقي أن تختزل الكسر.", "Right value. Now reduce the fraction."),
        )
    },
    T("g9.num.order", L1, 3, "order") {
        val d = pick(3, 4, 5, 7); val k = int(2, 4); val u = k * k + int(1, 2 * k); val t = k * d - int(1, d - 1); val s = int(1, d - 1)
        check(gcdOf(t, d) == 1 && gcdOf(s, d) == 1, "reduced")
        val xs = listOf("-\\sqrt{$u}", fr(-t, d), fr(s, d), "\\sqrt{${k * k + 1}}")
        order(
            w("رتّب الأعداد من الأصغر إلى الأكبر.", "Order the numbers from smallest to largest."), null, xs,
            w("السالب أصغر من الموجب، ومن بين سالبين يكون الأبعد عن الصفر هو الأصغر.", "Negatives come first, and of two negatives the one further from zero is smaller."),
            w("قارن بالعدد ${m("-$k")}: العدد ${m(xs[0])} أصغر منه، و${m(xs[1])} أكبر منه.", "Compare with ${m("-$k")}: ${m(xs[0])} is below it, ${m(xs[1])} is above it."),
            h(w("ابدأ بالأعداد السالبة.", "Start with the negatives."), w("قارن كل عدد بأقرب عدد صحيح.", "Compare each with the nearest integer."), w("العدد ${m("-$k")} يفصل بين السالبين.", "${m("-$k")} separates the two negatives."), w("الترتيب: ${m(xs.joinToString("<"))}", "The order: ${m(xs.joinToString("<"))}")),
            kind = w("رتّب الأعداد", "Order the numbers"),
        ).also { check(t * t < u * d * d && t > 0, "order") }
    },
    T("g9.num.ends", L1, 3, "tf") {
        val b = pick(6, 8, 12, 15, 20, 25, 30, 40); val a = pick((1 until b).filter { gcdOf(it, b) == 1 })
        val ends = b % 3 != 0; val f = m(fr(a, b))
        tf(
            w("صح أم خطأ؟ الكتابة العشرية لهذا الكسر المختزل منتهية.", "True or false? The decimal form of this reduced fraction ends."), fr(a, b), ends,
            listOf(
                if (ends) right(w("صح، لأن العوامل الأولية للمقام $b هي 2 أو 5 فقط.", "True: the only primes dividing $b are 2 and 5."))
                else right(w("خطأ، لأن المقام $b يقبل القسمة على 3.", "False: $b is divisible by 3.")),
                wrong(w("صح، لأن كل كسر كتابته العشرية منتهية.", "True: every fraction has a decimal that ends."), "جرّب ${m("\\frac{1}{3}=0.333\\ldots")}، كتابته لا تنتهي.", "Try ${m("\\frac{1}{3}=0.333\\ldots")}: it never ends."),
                wrong(w("خطأ، لأن البسط $a لا يقبل القسمة على المقام $b.", "False: $a is not divisible by $b."), "هذا يعني أن الكسر ليس عددًا صحيحًا، ولا يخبرنا عن الكتابة العشرية.", "That only says the fraction is not whole."),
            ),
            w("حلّل المقام $b إلى عوامل أولية. تنتهي الكتابة العشرية عندما لا يظهر غير 2 و5.", "Factor $b into primes. The decimal ends when only 2 and 5 appear."),
            if (ends) w("يُكتب الكسر $f بمقام من قوى العشرة، فكتابته منتهية.", "$f can be written over a power of ten, so it ends.") else w("العامل 3 في المقام يمنع كتابة الكسر $f بمقام من قوى العشرة.", "The factor 3 keeps $f from being written over a power of ten."),
            h(w("الكسر مختزل: انظر إلى المقام وحده.", "It is reduced: look only at the bottom."), w("حلّل $b إلى عوامل أولية.", "Factor $b into primes."), w("هل يظهر عامل غير 2 و5؟", "Is there a factor other than 2 and 5?"), if (ends) w("لا يظهر غير 2 و5، فالعبارة صحيحة.", "Only 2 and 5: true.") else w("يظهر العامل 3، فالعبارة خاطئة.", "3 appears: false.")),
        )
    },
)

/* ═══════════ 2 · common divisors ═══════════ */

private const val L2 = "alg-1-2"

/** two numbers with their GCD and Euclid's divisions on them: a, b, quotient, remainder */
private class Eu(val a: Int, val b: Int) {
    val rows: List<List<Int>> = buildList { var x = a; var y = b; while (y != 0) { add(listOf(x, y, x / y, x % y)); val t = x % y; x = y; y = t } }
    val g = gcdOf(a, b)
}
private fun Draw.euclid(steps: IntRange, g: IntRange, k: IntRange): Eu {
    repeat(500) {
        val d = int(g.first, g.last); val p = int(k.first, k.last); val q = int(k.first, k.last)
        if (p > q && gcdOf(p, q) == 1) { val e = Eu(p * d, q * d); if (e.rows.size in steps) return e }
    }
    throw NotProved("euclid")
}
private fun row(r: List<Int>) = "${r[0]}=${r[1]}\\times ${r[2]}${if (r[3] == 0) "" else "+${r[3]}"}"

private fun divisors() = listOf(
    T("g9.gcd.divisors", L2, 1, "categorize") {
        val n = pick(12, 18, 20, 24, 28, 30, 36, 40, 42, 45)
        val yes = (2 until n).filter { n % it == 0 }.shuffled(r).take(3); val no = (3..n / 2 + 1).filter { n % it != 0 }.shuffled(r).take(2)
        yes.forEach { same("$it*${n / it}", "$n") }
        sort(
            w("أيّ هذه الأعداد يقسم $n؟", "Which of these divide $n?"), listOf(w("يقسم $n", "Divides $n"), w("لا يقسمه", "Does not")), yes.map { "$it" to 0 } + no.map { "$it" to 1 },
            w("العدد قاسم إذا كان باقي قسمة $n عليه صفرًا.", "It divides $n when the remainder is zero."),
            w("مثلًا ${m("$n=${yes[0]}\\times ${n / yes[0]}")}، أما قسمة $n على ${no[0]} فباقيها ${n % no[0]}.", "For example ${m("$n=${yes[0]}\\times ${n / yes[0]}")}, but $n divided by ${no[0]} leaves ${n % no[0]}."),
            h(w("اقسم $n على كل عدد.", "Divide $n by each number."), w("هل الباقي صفر؟", "Is the remainder zero?"), w("القسمة على ${no[0]} تترك ${n % no[0]}.", "Dividing by ${no[0]} leaves ${n % no[0]}."), w("القواسم هنا: ${yes.sorted().joinToString("، ")}.", "The divisors here: ${yes.sorted().joinToString(", ")}.")),
        )
    },
    T("g9.gcd.small", L2, 1, "input") {
        val e = euclid(1..3, 3..9, 2..6); val a = e.a; val b = e.b; val g = e.g
        val less = (2 until g).lastOrNull { g % it == 0 }
        input(
            w("احسب القاسم المشترك الأكبر للعددين.", "Find the greatest common divisor."), "$a,\\ $b", "$g", "$g",
            w("اكتب قواسم $b من الأكبر إلى الأصغر، وخذ أول ما يقسم $a.", "List the divisors of $b from the largest, and take the first that divides $a."),
            w("نجد ${m("$a=$g\\times ${a / g}")} و${m("$b=$g\\times ${b / g}")}، ولا قاسم مشترك بين ${a / g} و${b / g} غير 1.", "${m("$a=$g\\times ${a / g}")} and ${m("$b=$g\\times ${b / g}")}, and ${a / g} and ${b / g} share only 1."),
            h(w("ما قواسم العدد الأصغر $b؟", "What are the divisors of $b?"), w("ابدأ بالأكبر.", "Start from the largest."), w("جرّب العدد $g.", "Try $g."), w("الجواب $g.", "The answer is $g.")),
            mis = listOfNotNull(
                less?.let { "$it" to w("العدد $it قاسم مشترك، لكنه ليس الأكبر.", "$it is a common divisor, but not the greatest.") },
                "${a * b / g}" to w("هذا المضاعف المشترك الأصغر. المطلوب أكبر عدد يقسمهما.", "That is the least common multiple. We want the largest number dividing both."),
            ),
        )
    },
    T("g9.gcd.coprime", L2, 1, "choice") {
        var a: Int; var b: Int
        do { a = int(8, 40); b = int(5, 35) } while (a <= b || gcdOf(a, b) != 1)
        fun shared(k: Int): Pair<Int, Int> { while (true) { val x = k * int(3, 9); val y = k * int(2, 7); if (x > y) return x to y } }
        val bad = listOf(shared(3), shared(5), shared(7))
        choice(
            w("أيّ عددين أوليان فيما بينهما؟", "Which two numbers are coprime?"), null,
            listOf(right("$a,\\ $b")) + bad.map { (x, y) -> gcdOf(x, y).let { g -> wrong("$x,\\ $y", "العدد $g يقسم $x و$y معًا.", "$g divides both $x and $y.") } },
            w("القاسم المشترك الوحيد للعددين $a و$b هو 1.", "The only common divisor of $a and $b is 1."),
            h(w("أوليان فيما بينهما: قاسمهما المشترك الوحيد هو 1.", "Coprime: their only common divisor is 1."), w("جرّب القسمة على 2 و3 و5 و7.", "Try 2, 3, 5 and 7."), w("استبعد كل زوج يقبل القسمة على عدد واحد.", "Drop each pair that shares a divisor."), w("الجواب ${m("$a,\\ $b")}.", "The answer is ${m("$a,\\ $b")}.")),
        )
    },
    T("g9.gcd.order", L2, 2, "order") {
        val e = euclid(3..4, 2..9, 3..15)
        e.rows.forEach { same("${it[1]}*${it[2]}+${it[3]}", "${it[0]}") }
        order(
            w("رتّب قسمات خوارزمية إقليدس لحساب القاسم المشترك الأكبر.", "Order the divisions of Euclid's algorithm for the GCD."), "${e.a},\\ ${e.b}", e.rows.map(::row),
            w("في كل سطر جديد نقسم المقسوم عليه السابق على الباقي السابق.", "Each new line divides the last divisor by the last remainder."),
            w("آخر باقٍ غير معدوم هو ${e.g}، وهو القاسم المشترك الأكبر.", "The last non-zero remainder is ${e.g}: the GCD."),
            h(w("ابدأ بقسمة العدد الأكبر على الأصغر.", "Start by dividing the larger by the smaller."), w("انقل المقسوم عليه والباقي إلى السطر التالي.", "Carry the divisor and the remainder to the next line."), w("السطر الأول ${m(row(e.rows[0]))}.", "Line 1: ${m(row(e.rows[0]))}."), w("السطر الأخير هو الذي باقيه صفر.", "The last line has remainder zero.")),
        )
    },
    T("g9.gcd.blanks", L2, 2, "blanks") {
        val e = euclid(2..3, 3..12, 3..12); val (a, b, k, rest) = e.rows[0]
        same("$b*$k+$rest", "$a")
        blanks(
            w("أكمل القسمة الأولى في خوارزمية إقليدس.", "Complete the first division of Euclid's algorithm."), listOf("$a=$b\\times", "_", "+", "_"), listOf("$k", "$rest"),
            listOf(k + 1, rest + b, k + 2, b - rest).map { "$it" }.distinct().filter { it != "$k" && it != "$rest" }.take(2),
            w("كم مرة يدخل $b كاملًا في $a؟ وما الباقي؟ يجب أن يكون الباقي أصغر من $b.", "How many whole times does $b go into $a? The remainder must be less than $b."),
            w("لدينا ${m("$b\\times $k=${b * k}")} والباقي ${m("$a-${b * k}=$rest")}.", "${m("$b\\times $k=${b * k}")}, and ${m("$a-${b * k}=$rest")} is left."),
            h(w("كم مرة يدخل $b في $a؟", "How many times does $b go into $a?"), w("الباقي أصغر من $b.", "The remainder is less than $b."), w("الناتج ${m("$b\\times $k=${b * k}")}.", "${m("$b\\times $k=${b * k}")}."), w("الفراغان: $k ثم $rest.", "The gaps: $k, then $rest.")),
        )
    },
    T("g9.gcd.euclid", L2, 2, "input") {
        val e = euclid(3..4, 6..18, 4..13)
        input(
            w("احسب القاسم المشترك الأكبر بخوارزمية إقليدس.", "Find the GCD with Euclid's algorithm."), "${e.a},\\ ${e.b}", "${e.g}", "${e.g}",
            w("اقسم ${e.a} على ${e.b}، ثم اقسم ${e.b} على الباقي، وتابع حتى يصبح الباقي صفرًا.", "Divide ${e.a} by ${e.b}, then ${e.b} by the remainder, until the remainder is zero."),
            w("آخر باقٍ غير معدوم هو ${e.g}، لأن آخر قسمة ${m(row(e.rows.last()))}.", "The last non-zero remainder is ${e.g}: the last division is ${m(row(e.rows.last()))}."),
            h(w("ابدأ بقسمة ${e.a} على ${e.b}.", "Start by dividing ${e.a} by ${e.b}."), w("السطر الأول ${m(row(e.rows[0]))}.", "Line 1: ${m(row(e.rows[0]))}."), w("السطر الثاني ${m(row(e.rows[1]))}.", "Line 2: ${m(row(e.rows[1]))}."), w("الجواب ${e.g}.", "The answer is ${e.g}.")),
            mis = listOf(
                "${e.rows[0][3]}" to w("هذا باقي القسمة الأولى فقط. تابع حتى يصبح الباقي صفرًا.", "That is only the first remainder. Go on until it is zero."),
                "1" to w("العددان يقبلان القسمة على ${e.g}، فقاسمهما الأكبر ليس 1.", "Both are divisible by ${e.g}, so it is not 1."),
            ),
        )
    },
    T("g9.gcd.error", L2, 3, "finderr") {
        val e = euclid(3..3, 2..9, 4..15); val (a, b, k, rest) = e.rows[0]; val s = e.rows[1]
        val slip = s[3] + pick(1, 2); check(slip < s[1] && e.g != slip, "error")
        same("${s[1]}*${s[2]}+${s[3]}", "${s[0]}"); differ("${s[1]}*${s[2]}+$slip", "${s[0]}")
        findErr(
            listOf("$a=$b\\times $k+$rest", "${s[0]}=${s[1]}\\times ${s[2]}+$slip", "${s[1]}=${s[3]}\\times ${s[1] / s[3]}"), 1,
            listOf(right(row(s)), O("${s[0]}=${s[1]}\\times ${s[2] + 1}+${s[3]}"), O("${s[0]}=${s[1]}\\times ${s[2]}+${s[3] + s[1]}")),
            w("تحقق من كل سطر بالضرب والجمع: هذا السطر صحيح.", "Check each line by multiplying and adding: this one is right."),
            w("احسب ${m("${s[1]}\\times ${s[2]}=${s[1] * s[2]}")}، ثم اطرحه من ${s[0]}.", "Work out ${m("${s[1]}\\times ${s[2]}=${s[1] * s[2]}")}, then take it from ${s[0]}."),
            w("الباقي ${m("${s[0]}-${s[1] * s[2]}=${s[3]}")}، والقاسم المشترك الأكبر ${e.g}.", "The remainder is ${m("${s[0]}-${s[1] * s[2]}=${s[3]}")}, and the GCD is ${e.g}."),
            h(w("تحقق من كل قسمة بالضرب والجمع.", "Check each division by multiplying and adding."), w("هل ${m("${s[1]}\\times ${s[2]}+$slip")} يساوي ${s[0]}؟", "Is ${m("${s[1]}\\times ${s[2]}+$slip")} equal to ${s[0]}?"), w("الخطأ في السطر الثاني.", "The error is in line 2."), w("الصواب ${m(row(s))}.", "It should be ${m(row(s))}.")),
        )
    },
    T("g9.gcd.bags", L2, 3, "input") {
        val e = euclid(2..4, 4..12, 3..9); val g = e.g; check(e.a < 100, "range")
        input(
            w("لدى معلمة ${e.a} دفترًا و${e.b} قلمًا، وتريد توزيعها كلها على أكبر عدد من الحقائب المتماثلة. كم حقيبة تحتاج؟", "A teacher has ${e.a} notebooks and ${e.b} pens. She puts them all in as many identical bags as possible. How many bags?"), null, "$g", "$g",
            w("عدد الحقائب يجب أن يقسم ${e.a} و${e.b} معًا، ونريد أكبر عدد كهذا.", "The number of bags must divide both ${e.a} and ${e.b}, and we want the largest."),
            w("نأخذ القاسم المشترك الأكبر $g. في كل حقيبة ${e.a / g} من الدفاتر و${e.b / g} من الأقلام.", "The GCD is $g; each bag has ${e.a / g} notebooks and ${e.b / g} pens."),
            h(w("ماذا يعني أن الحقائب متماثلة؟", "What does identical mean here?"), w("عدد الحقائب قاسم مشترك.", "The number of bags is a common divisor."), w("نريد القاسم المشترك الأكبر للعددين ${e.a} و${e.b}.", "We want the GCD of ${e.a} and ${e.b}."), w("عدد الحقائب $g.", "$g bags.")),
            mis = listOf(
                "${e.a / g}" to w("هذا عدد الدفاتر في كل حقيبة، والسؤال عن عدد الحقائب.", "That is the notebooks per bag; the question is the number of bags."),
                "${e.b / g}" to w("هذا عدد الأقلام في كل حقيبة، والسؤال عن عدد الحقائب.", "That is the pens per bag; the question is the number of bags."),
            ),
        )
    },
    T("g9.gcd.match", L2, 3, "match") {
        val gs = listOf(4, 6, 7, 9, 12, 15, 18).shuffled(r).take(4)
        val ps = gs.map { g -> var p: Int; var q: Int; do { p = int(3, 8); q = int(2, 7) } while (p <= q || gcdOf(p, q) != 1); p * g to q * g }
        ps.forEachIndexed { i, p -> check(gcdOf(p.first, p.second) == gs[i], "gcd") }
        match(
            w("طابق كل عددين بقاسمهما المشترك الأكبر.", "Match each pair with its GCD."), ps.mapIndexed { i, p -> "${p.first},\\ ${p.second}" to "${gs[i]}" },
            w("لكل زوج، جرّب الأعداد من الأكبر: أيها يقسم العددين معًا؟", "For each pair, try the numbers from the largest: which divides both?"),
            w("تحقق: بعد القسمة على القاسم الأكبر يبقى عددان أوليان فيما بينهما.", "Check: after dividing by the GCD the two numbers are coprime."),
            h(w("ابدأ بأكبر عدد في العمود الثاني.", "Start with the largest number on the right."), w("هل يقسم العددين معًا؟", "Does it divide both?"), w("قاسم الزوج ${m("${ps[0].first},\\ ${ps[0].second}")} هو ${gs[0]}.", "The pair ${m("${ps[0].first},\\ ${ps[0].second}")} has ${gs[0]}."), w("القواسم بترتيب الأزواج: ${gs.joinToString("، ")}.", "In order: ${gs.joinToString(", ")}.")),
        )
    },
)

/* ═══════════ 3 · reduced fractions, comparing and adding ═══════════ */

private const val L3F = "alg-1-3"

/** a count and its noun, as Arabic says it: 10 أجزاء, 12 جزءًا */
private fun parts(n: Int) = count(n, "جزء واحد", "جزأين", "أجزاء", "جزءًا")
private fun steps(n: Int) = count(n, "خطوة واحدة", "خطوتين", "خطوات", "خطوة")

private fun Draw.simple(max: Int): Pair<Int, Int> { while (true) { val b = int(3, max); val a = int(1, b - 1); if (gcdOf(a, b) == 1) return a to b } }

private fun fractions() = listOf(
    T("g9.frac.shade", L3F, 1, "fraction") {
        val (a, b) = simple(6); val k = int(2, 12 / b); val need = b * k
        same(fr(a, b), fr(a * k, need))
        shade(
            w("لوّن ما يساوي ${m(fr(a, b))} من الشريط، مقسومًا إلى ${parts(need)}.", "Shade ${m(fr(a, b))} of the bar, split into $need parts."), b, need, a, b,
            w("لوّنت ${m(fr(a, b))} فعلًا. المطلوب شريط من ${parts(need)}.", "You did shade ${m(fr(a, b))}. The bar should have $need parts."),
            w("كل جزء من $b صار ${if (k == 2) "جزأين أصغر" else "$k أجزاء أصغر"}، فاضرب $a في $k.", "Each of the $b parts became $k smaller ones, so multiply $a by $k."),
            w("الكسران متكافئان: ${m("${fr(a, b)}=${fr(a * k, need)}")}.", "Equivalent fractions: ${m("${fr(a, b)}=${fr(a * k, need)}")}."),
            h(w("كم جزءًا تحتاج؟", "How many parts do you need?"), w("اجعلها ${parts(need)}.", "Make $need parts."), w("ضُرب المقام في $k، فاضرب البسط في $k.", "The bottom was multiplied by $k; do the same on top."), w("لوّن ${a * k} من $need.", "Shade ${a * k} of $need.")),
        )
    },
    T("g9.frac.equal", L3F, 1, "choice") {
        val (a, b) = simple(9); val k = int(2, 7); val p = a * k; val q = b * k
        same(fr(p, q), fr(a, b)); check(a + 1 != b && a > 1, "options")
        choice(
            w("ما الشكل المختزل لهذا الكسر؟", "What is the reduced form of this fraction?"), fr(p, q),
            listOf(
                right(fr(a, b)), wrong(fr(b, a), "قلبت الكسر: البسط $p أصغر من المقام $q.", "Upside down: $p is less than $q."),
                wrong(fr(a, q), "قسمت البسط وحده على $k. اقسم المقام أيضًا.", "You divided only the top by $k. Divide the bottom too."),
                wrong(fr(a + 1, b), "تحقق بالضرب: ${m("${a + 1}\\times $k")} لا يساوي $p.", "Check by multiplying: ${m("${a + 1}\\times $k")} is not $p."),
            ),
            w("القاسم المشترك الأكبر $k، ومنه ${m("${fr(p, q)}=${fr(a, b)}")}.", "The GCD is $k: ${m("${fr(p, q)}=${fr(a, b)}")}."),
            h(w("ما العدد الذي يقسم $p و$q معًا؟", "What divides both $p and $q?"), w("خذ أكبر قاسم مشترك.", "Take the greatest common divisor."), w("القاسم هو $k.", "It is $k."), w("الجواب ${m(fr(a, b))}.", "The answer is ${m(fr(a, b))}.")),
        )
    },
    T("g9.frac.match", L3F, 1, "match") {
        val fs = listOf(1 to 2, 1 to 3, 2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 5 to 6, 3 to 7).shuffled(r).take(4)
        val ks = fs.map { int(2, 6) }
        fs.forEachIndexed { i, (a, b) -> same(fr(a * ks[i], b * ks[i]), fr(a, b)) }
        match(
            w("طابق كل كسر بشكله المختزل.", "Match each fraction with its reduced form."), fs.mapIndexed { i, (a, b) -> fr(a * ks[i], b * ks[i]) to fr(a, b) },
            w("اقسم البسط والمقام على قاسمهما المشترك الأكبر ثم قارن.", "Divide top and bottom by their GCD, then compare."),
            w("القسمة على العدد نفسه لا تغيّر قيمة الكسر.", "Dividing both by the same number keeps the value."),
            h(w("ابدأ بالكسر الأسهل.", "Start with the easiest."), w("ابحث عن قاسم مشترك.", "Look for a common divisor."), w("الكسر الأول يُقسم على ${ks[0]}.", "The first one divides by ${ks[0]}."), w("الأشكال بالترتيب: ${fs.joinToString("، ") { (a, b) -> m(fr(a, b)) }}", "In order: ${fs.joinToString(", ") { (a, b) -> m(fr(a, b)) }}")),
        )
    },
    T("g9.frac.reduce", L3F, 2, "input") {
        val (a, b) = simple(13); val k = pick(6, 8, 9, 12, 14, 15); val p = a * k; val q = b * k
        same("$p/$q", "$a/$b")
        input(
            w("اختزل الكسر حتى النهاية.", "Reduce the fraction fully."), fr(p, q), "$a/$b", fr(a, b),
            w("احسب القاسم المشترك الأكبر للعددين $p و$q، ثم اقسم البسط والمقام عليه.", "Find the GCD of $p and $q, then divide both by it."),
            w("القاسم المشترك الأكبر $k، ومنه ${m("${fr(p, q)}=${fr(a, b)}")}.", "The GCD is $k, so ${m("${fr(p, q)}=${fr(a, b)}")}."),
            h(w("ما الذي يقسم البسط والمقام معًا؟", "What divides both?"), w("استعمل القاسم المشترك الأكبر.", "Use the GCD."), w("القاسم المشترك الأكبر هو $k.", "The GCD is $k."), w("الجواب ${m(fr(a, b))}.", "The answer is ${m(fr(a, b))}.")),
            reduced = w("القيمة صحيحة، وما زال هناك قاسم مشترك. تابع الاختزال.", "Right value, but something still divides both. Keep reducing."),
        )
    },
    T("g9.frac.order", L3F, 2, "order") {
        val d = pick(12, 18, 20, 24, 30); val ts = (1 until d).filter { gcdOf(it, d) > 1 }.shuffled(r).take(4).sorted()
        ts.forEach { same(red(it, d), fr(it, d)) }
        order(
            w("رتّب الكسور من الأصغر إلى الأكبر.", "Order the fractions from smallest to largest."), null, ts.map { red(it, d) },
            w("وحّد المقامات على $d ثم قارن البسوط.", "Write them all over $d, then compare the tops."),
            w("على المقام $d تصبح البسوط ${ts.joinToString("، ")} بهذا الترتيب.", "Over $d the tops are ${ts.joinToString(", ")}, in this order."),
            h(w("لا تقارن المقامات وحدها.", "Do not compare the bottoms alone."), w("اختر مقامًا مشتركًا.", "Choose a common bottom."), w("المقام $d يناسبها كلها.", "$d works for all."), w("الترتيب: ${m(ts.joinToString("<") { red(it, d) })}", "The order: ${m(ts.joinToString("<") { red(it, d) })}")),
            kind = w("رتّب الكسور", "Order the fractions"),
        )
    },
    T("g9.frac.adderr", L3F, 2, "finderr") {
        val (a, b) = simple(7); val (c, d) = simple(8); check(b != d && gcdOf(b, d) == 1 && a != c, "bottoms")
        val n = a * d + c * b; val q = b * d
        same("${fr(a, b)}+${fr(c, d)}", fr(n, q)); differ(fr(a + c, b + d), fr(n, q))
        findErr(
            listOf("${fr(a, b)}+${fr(c, d)}", "=\\frac{$a+$c}{$b+$d}", "=${fr(a + c, b + d)}"), 1,
            listOf(right("=\\frac{${a * d}+${c * b}}{$q}"), O("=\\frac{$a+$c}{$q}"), O("=\\frac{$a\\times $c}{$q}")),
            w("هذا السطر يتبع ما قبله. أين بدأ الخطأ في جمع الكسرين؟", "This line follows from the one before. Where did the adding first go wrong?"),
            w("وحّد المقامين على $q، واضرب كل بسط بما ضُرب به مقامه.", "Use $q as the common bottom, and multiply each top as its bottom was."),
            w("لا نجمع المقامات بل نوحّدها، والناتج ${m(red(n, q))}.", "Bottoms are made equal, never added: the sum is ${m(red(n, q))}."),
            h(w("كيف نجمع كسرين مقاماهما مختلفان؟", "How do we add with different bottoms?"), w("نوحّد المقامين أولًا.", "Make the bottoms equal first."), w("المقام المشترك ${m("$b\\times $d=$q")}.", "The common bottom is ${m("$b\\times $d=$q")}."), w("الصواب ${m("\\frac{${a * d}+${c * b}}{$q}")}.", "It should be ${m("\\frac{${a * d}+${c * b}}{$q}")}.")),
        )
    },
    T("g9.frac.add", L3F, 2, "input") {
        val (a, b) = simple(9); val (c, d) = simple(12); check(b != d && gcdOf(b, d) > 1, "bottoms"); val s = pick(1, -1); val l = b * d / gcdOf(b, d)
        val n = a * (l / b) + s * c * (l / d); check(n > 0, "positive"); val g = gcdOf(n, l); check(l / g > 1, "a fraction"); val op = if (s > 0) "+" else "-"
        same("${fr(a, b)}$op${fr(c, d)}", fr(n / g, l / g))
        input(
            w("احسب، واكتب الناتج كسرًا مختزلًا.", "Work it out, as a reduced fraction."), "${fr(a, b)}$op${fr(c, d)}", "${n / g}/${l / g}", fr(n / g, l / g),
            w("المقام المشترك الأصغر للعددين $b و$d هو $l.", "The least common bottom of $b and $d is $l."),
            w("نكتب ${m("\\frac{${a * (l / b)}$op${c * (l / d)}}{$l}=${red(n, l)}")}.", "${m("\\frac{${a * (l / b)}$op${c * (l / d)}}{$l}=${red(n, l)}")}."),
            h(w("هل المقامان متساويان؟", "Are the bottoms equal?"), w("وحّد المقامين على $l.", "Use $l as the common bottom."), w("يصبح البسطان ${a * (l / b)} و${c * (l / d)}.", "The tops become ${a * (l / b)} and ${c * (l / d)}."), w("الجواب ${m(red(n, l))}.", "The answer is ${m(red(n, l))}.")),
            mis = listOf(
                "${a + s * c}/${if (s > 0) b + d else abs(b - d)}" to w("عملت على البسطين والمقامين كل على حدة. وحّد المقامات أولًا.", "You worked on tops and bottoms separately. Make the bottoms equal first."),
                "${a + s * c}/$l" to w("وحّدت المقام دون ضرب البسطين.", "You changed the bottom without changing the tops."),
            ),
            reduced = w("القيمة صحيحة. اختزل الكسر.", "Right value. Reduce it."),
        )
    },
    T("g9.frac.line", L3F, 3, "numline") {
        val d = pick(4, 6); val e = if (d == 4) 2 else pick(2, 3); val a = nz(-2 * d + 1, 2 * d - 1); val c = nz(-2 * e + 1, 2 * e - 1)
        val n = a + c * (d / e); check(n % d != 0 && abs(n) < 3 * d && gcdOf(a, d) == 1 && gcdOf(c, e) == 1, "sum")
        same("${fr(a, d)}+(${fr(c, e)})", red(n, d))
        line(
            w("ضع النقطة عند ناتج", "Place the point at the value of"), if (c < 0) "${fr(a, d)}-${fr(-c, e)}" else "${fr(a, d)}+${fr(c, e)}", -3, 3, d, n.toDouble() / d,
            w("وحّد المقامين على $d واجمع البسطين مع إشارتيهما.", "Use $d as the common bottom and add the tops with their signs."),
            w("الناتج ${m(red(n, d))}، وكل خطوة على المستقيم ${m(fr(1, d))}.", "The value is ${m(red(n, d))}; each step on the line is ${m(fr(1, d))}."),
            h(w("احسب أولًا، ثم ضع النقطة.", "Work it out first, then place it."), w("المقام المشترك $d.", "The common bottom is $d."), w("البسط يصبح ${m("$n")}.", "The top becomes ${m("$n")}."), w("ضعها عند ${m(red(n, d))}.", "Place it at ${m(red(n, d))}.")),
        )
    },
    T("g9.frac.mixed", L3F, 3, "input") {
        val (a, b) = simple(6); val (c, d) = simple(7); val (e, f) = simple(6)
        val l = b * d * f; val n = a * d * f + c * e * b; val g = gcdOf(n, l); check(l / g in 2..200, "a fraction")
        same("${fr(a, b)}+${fr(c, d)}\\times ${fr(e, f)}", fr(n / g, l / g))
        input(
            w("احسب، واكتب الناتج كسرًا مختزلًا.", "Work it out, as a reduced fraction."), "${fr(a, b)}+${fr(c, d)}\\times ${fr(e, f)}", "${n / g}/${l / g}", fr(n / g, l / g),
            w("الضرب قبل الجمع: احسب الجداء أولًا.", "Multiply before adding: do the product first."),
            w("الجداء ${m(red(c * e, d * f))}، ثم نجمعه مع ${m(fr(a, b))} فنجد ${m(red(n, l))}.", "The product is ${m(red(c * e, d * f))}; adding ${m(fr(a, b))} gives ${m(red(n, l))}."),
            h(w("أي عملية أولًا؟", "Which operation first?"), w("الضرب له الأولوية.", "Multiplication comes first."), w("الجداء ${m(red(c * e, d * f))}.", "The product is ${m(red(c * e, d * f))}."), w("الجواب ${m(red(n, l))}.", "The answer is ${m(red(n, l))}.")),
            mis = listOf("${(a * d + c * b) * e}/$l" to w("جمعت قبل أن تضرب. الأولوية للضرب.", "You added before multiplying. Multiplication comes first.")),
            reduced = w("القيمة صحيحة. اختزل الكسر.", "Right value. Reduce it."),
        )
    },
    T("g9.frac.missing", L3F, 3, "blanks") {
        val (a, b) = simple(9); val k = int(3, 9); val n = int(2, 9); check(n != k, "two steps")
        val x = a * k; val y = b * n; check(x != y, "tokens differ"); same("$x/${b * k}", "${a * n}/$y")
        blanks(
            w("أكمل ليبقى الكسران مساويين للكسر ${m(fr(a, b))}. الشرطة المائلة تعني القسمة.", "Complete so that both stay equal to ${m(fr(a, b))}. The slash means division."), listOf("_", "/${b * k}=${a * n}/", "_"), listOf("$x", "$y"),
            listOf(x + a, y + b, x + b * k - b, b + k).map { "$it" }.distinct().filter { it != "$x" && it != "$y" }.take(2),
            w("انظر بماذا ضُرب $b ليصبح ${b * k}، واضرب البسط بالعدد نفسه.", "See what $b was multiplied by to give ${b * k}, and do the same on top."),
            w("ضربنا البسط والمقام في $k، ثم في $n: ${m("${fr(a, b)}=${fr(x, b * k)}=${fr(a * n, y)}")}.", "Multiply both by $k, then by $n: ${m("${fr(a, b)}=${fr(x, b * k)}=${fr(a * n, y)}")}."),
            h(w("بماذا ضُرب المقام $b ليصبح ${b * k}؟", "What turned $b into ${b * k}?"), w("ضُرب في $k.", "Multiplying by $k."), w("الفراغ الأول $x.", "The first gap is $x."), w("الفراغان: $x ثم $y.", "The gaps: $x, then $y.")),
        )
    },
)

/* ═══════════ 4 · square roots ═══════════ */

private const val L4 = "alg-1-4"
private fun rt(n: Int) = "\\sqrt{$n}"
private fun crt(k: Int, n: Int) = if (k == 1) rt(n) else "$k${rt(n)}"

private fun roots() = listOf(
    T("g9.root.square", L4, 1, "input") {
        val n = int(4, 15); val sq = n * n; same(rt(sq), "$n")
        input(
            w("احسب.", "Work it out."), rt(sq), "$n", "$n",
            w("ابحث عن العدد الموجب الذي مربعه $sq.", "Find the positive number whose square is $sq."), w("لأن ${m("$n^{2}=$sq")} والعدد $n موجب.", "Because ${m("$n^{2}=$sq")} and $n is positive."),
            h(w("ما العدد الذي مربعه $sq؟", "Which number squared is $sq?"), w("جرّب ${m("${n - 1}^{2}=${(n - 1) * (n - 1)}")}.", "Try ${m("${n - 1}^{2}=${(n - 1) * (n - 1)}")}."), w("جرّب العدد الذي يليه.", "Try the next one."), w("الجواب $n.", "The answer is $n.")),
            mis = listOf(
                "$sq/2" to w("أخذت النصف. الجذر عدد نضربه في نفسه فنجد $sq.", "You halved it. The root times itself gives $sq."),
                "-$n" to w("الجذر التربيعي لا يكون سالبًا.", "A square root is never negative."),
            ),
        )
    },
    T("g9.root.between", L4, 1, "choice") {
        val k = int(3, 9); val n = k * k + int(1, 2 * k)
        choice(
            w("بين أي عددين صحيحين متتاليين يقع هذا الجذر؟", "Between which two consecutive integers is this root?"), rt(n),
            listOf(right(w("$k و${k + 1}", "$k and ${k + 1}"))) + listOf(k - 1, k + 1, n / 2).distinct().filter { it != k }.map { x ->
                wrong(w("$x و${x + 1}", "$x and ${x + 1}"), "مربعاهما ${x * x} و${(x + 1) * (x + 1)}، والعدد $n ليس بينهما.", "Their squares are ${x * x} and ${(x + 1) * (x + 1)}; $n is not between them.")
            },
            w("لأن ${m("${k * k}<$n<${(k + 1) * (k + 1)}")}.", "Because ${m("${k * k}<$n<${(k + 1) * (k + 1)}")}."),
            h(w("قارن $n بالمربعات الكاملة.", "Compare $n with perfect squares."), w("ما أكبر مربع كامل أصغر من $n؟", "What is the largest square below $n?"), w("هو ${m("$k^{2}=${k * k}")}.", "It is ${m("$k^{2}=${k * k}")}."), w("الجواب: بين $k و${k + 1}.", "Between $k and ${k + 1}.")),
            grid = false,
        )
    },
    T("g9.root.line", L4, 1, "numline") {
        val a = int(2, 9); val b = int(1, 8); val v = a - b; check(v != 0 && abs(v) < 7, "range"); same("${rt(a * a)}-${rt(b * b)}", "$v")
        line(
            w("ضع النقطة عند ناتج", "Place the point at the value of"), "${rt(a * a)}-${rt(b * b)}", -7, 7, 1, v.toDouble(),
            w("احسب كل جذر وحده ثم اطرح.", "Work out each root, then subtract."), w("الناتج ${m("$a-$b=$v")}.", "The value is ${m("$a-$b=$v")}."),
            h(w("احسب الجذر الأول.", "Work out the first root."), w("الجذر الأول $a.", "The first root is $a."), w("الجذر الثاني $b.", "The second root is $b."), w("ضعها عند ${m("$v")}.", "Place it at ${m("$v")}.")),
        )
    },
    T("g9.root.simplify", L4, 2, "choice") {
        val k = int(2, 7); val n = pick(2, 3, 5, 6, 7); val x = k * k * n; same(rt(x), crt(k, n)); check(k != n, "options")
        choice(
            w("اكتب الجذر في أبسط شكل.", "Write the root in its simplest form."), rt(x),
            listOf(
                right(crt(k, n)), wrong(crt(k * k, n), "العدد ${k * k} يخرج من الجذر بصورة $k.", "${k * k} leaves the root as $k."),
                wrong(crt(n, k), "بدّلت الموضعين: الذي يخرج هو جذر المربع الكامل ${k * k}.", "Swapped: what leaves is the root of the square ${k * k}."),
                wrong("${k * n}", "العدد $n ليس مربعًا كاملًا، فيبقى تحت الجذر.", "$n is not a perfect square; it stays under the root."),
            ),
            w("نكتب ${m("$x=${k * k}\\times $n")}، ومنه ${m("${rt(x)}=${crt(k, n)}")}.", "${m("$x=${k * k}\\times $n")}, so ${m("${rt(x)}=${crt(k, n)}")}."),
            h(w("ابحث عن مربع كامل يقسم $x.", "Look for a square that divides $x."), w("المربع هو ${k * k}.", "It is ${k * k}."), w("نكتب ${m("$x=${k * k}\\times $n")}.", "${m("$x=${k * k}\\times $n")}."), w("الجواب ${m(crt(k, n))}.", "The answer is ${m(crt(k, n))}.")),
        )
    },
    T("g9.root.sum", L4, 2, "tf") {
        val (a, b, c) = pick(Triple(3, 4, 5), Triple(6, 8, 10), Triple(5, 12, 13), Triple(8, 15, 17), Triple(9, 12, 15)); val mul = pick(true, false); val op = if (mul) "\\times " else "+"
        val x = a * a; val y = b * b
        if (mul) same("\\sqrt{$x\\times $y}", "${a * b}") else { same("\\sqrt{$x+$y}", "$c"); differ("\\sqrt{$x+$y}", "${a + b}") }
        tf(
            w("صح أم خطأ؟", "True or false?"), "\\sqrt{$x$op$y}=\\sqrt{$x}$op\\sqrt{$y}", mul,
            if (mul) listOf(
                right(w("صح، لأن جذر الجداء يساوي جداء الجذرين.", "True: the root of a product is the product of the roots.")),
                wrong(w("خطأ، لأن الجذر لا يتوزع أبدًا.", "False: a root never splits."), "يتوزع الجذر على الضرب، ولا يتوزع على الجمع.", "It splits over products, not over sums."),
                wrong(w("خطأ، لأن الطرف الأيمن يساوي ${a + b}.", "False: the right side is ${a + b}."), "الإشارة ضرب لا جمع: ${m("$a\\times $b=${a * b}")}.", "It is a product: ${m("$a\\times $b=${a * b}")}."),
            ) else listOf(
                right(w("خطأ، لأن أحد الطرفين $c والآخر ${a + b}.", "False: one side is $c, the other ${a + b}.")),
                wrong(w("صح، لأن الجذر يتوزع على الجمع.", "True: a root splits over a sum."), "الجذر يتوزع على الضرب والقسمة فقط.", "It splits over products and quotients only."),
                wrong(w("خطأ، لأن جذر المجموع لا يُحسب.", "False: you cannot take the root of a sum."), "نجمع أولًا ثم نأخذ الجذر: ${m("\\sqrt{${x + y}}=$c")}.", "Add first, then take the root: ${m("\\sqrt{${x + y}}=$c")}."),
            ),
            w("احسب كل طرف وحده ثم قارن.", "Work out each side, then compare."),
            if (mul) w("الطرفان متساويان، وقيمة كل منهما ${a * b}.", "Both sides are ${a * b}.") else w("جذر المجموع ${m("\\sqrt{${x + y}}=$c")}، ومجموع الجذرين ${m("$a+$b=${a + b}")}.", "One side is ${m("\\sqrt{${x + y}}=$c")}, the other ${m("$a+$b=${a + b}")}."),
            h(w("احسب كل طرف.", "Work out each side."), w("الجذران $a و$b.", "The roots are $a and $b."), if (mul) w("الجداء تحت الجذر ${x * y}.", "The product under the root is ${x * y}.") else w("المجموع تحت الجذر ${x + y}.", "The sum under the root is ${x + y}."), if (mul) w("العبارة صحيحة.", "It is true.") else w("العبارة خاطئة.", "It is false.")),
        )
    },
    T("g9.root.sort", L4, 2, "categorize") {
        val a = int(2, 6); val n = pick(2, 3, 5, 7); val k = int(2, 5); val c = pick(3, 5, 7)
        same("${rt(n)}\\times ${crt(k, n)}", "${k * n}"); same("\\sqrt{\\frac{${a * a}}{${c * c}}}", fr(a, c)); same(rt(n * a * a), crt(a, n)); check(gcdOf(a, c) == 1, "fraction")
        sort(
            w("بعد التبسيط: هل العدد عادي أم غير عادي؟", "After simplifying: rational or irrational?"), listOf(w("عادي", "Rational"), w("غير عادي", "Irrational")),
            listOf("${rt(n)}\\times ${crt(k, n)}" to 0, "\\sqrt{\\frac{${a * a}}{${c * c}}}" to 0, "$k+${rt(n)}" to 1, rt(n * a * a) to 1, "(${rt(n)})^{2}" to 0),
            w("بسّط أولًا. جداء جذر في نفسه عدد عادي، والمجموع مع جذر غير عادي يبقى غير عادي.", "Simplify first. A root times itself is rational; adding an irrational root stays irrational."),
            w("لدينا ${m("${rt(n)}\\times ${crt(k, n)}=${k * n}")}، أما ${m("${rt(n * a * a)}=${crt(a, n)}")} فغير عادي.", "${m("${rt(n)}\\times ${crt(k, n)}=${k * n}")}, but ${m("${rt(n * a * a)}=${crt(a, n)}")} is irrational."),
            h(w("بسّط كل عدد.", "Simplify each one."), w("تذكّر أن ${m("${rt(n)}\\times ${rt(n)}=$n")}.", "Recall ${m("${rt(n)}\\times ${rt(n)}=$n")}."), w("بسّط الجذر ${m("${rt(n * a * a)}=${crt(a, n)}")}.", "${m("${rt(n * a * a)}=${crt(a, n)}")}."), w("العادية هي الجداء والمربع وجذر الكسر.", "The product, the square and the root of the fraction are rational.")),
        )
    },
    T("g9.root.sumsimple", L4, 3, "choice") {
        val n = pick(2, 3, 5, 6, 7); val a = int(2, 5); val b = int(2, 5); check(a != b, "differ"); val x = a * a * n; val y = b * b * n; same("${rt(x)}+${rt(y)}", crt(a + b, n))
        choice(
            w("بسّط المجموع.", "Simplify the sum."), "${rt(x)}+${rt(y)}",
            listOf(
                right(crt(a + b, n)), wrong(rt(x + y), "لا نجمع ما تحت الجذرين. بسّط كل جذر أولًا.", "Do not add under the roots. Simplify each first."),
                wrong(crt(a * b, n), "نجمع العاملين $a و$b ولا نضربهما.", "Add $a and $b, do not multiply."), wrong(crt(a + b, 2 * n), "الجذر المشترك يبقى كما هو، مثل جمع حدود متشابهة.", "The common root stays as it is, like adding like terms."),
            ),
            w("نبسّط ثم نجمع: ${m("${crt(a, n)}+${crt(b, n)}=${crt(a + b, n)}")}.", "Simplify: ${m("${crt(a, n)}+${crt(b, n)}=${crt(a + b, n)}")}."),
            h(w("بسّط كل جذر وحده.", "Simplify each root."), w("الأول ${m("${rt(x)}=${crt(a, n)}")}.", "First: ${m("${rt(x)}=${crt(a, n)}")}."), w("الثاني ${m("${rt(y)}=${crt(b, n)}")}.", "Second: ${m("${rt(y)}=${crt(b, n)}")}."), w("المجموع ${m(crt(a + b, n))}.", "The sum is ${m(crt(a + b, n))}.")),
        )
    },
    T("g9.root.order", L4, 3, "order") {
        val vs = (6..60).filter { n -> (1..8).none { it * it == n } }.shuffled(r).take(2); val k = int(3, 7); val a = int(2, 4); val n = pick(2, 3, 5)
        val all = (vs.map { it to rt(it) } + listOf(k * k to "$k", a * a * n to crt(a, n))).sortedBy { it.first }
        check(all.map { it.first }.distinct().size == 4, "values differ"); same(crt(a, n), rt(a * a * n))
        order(
            w("رتّب الأعداد من الأصغر إلى الأكبر.", "Order the numbers from smallest to largest."), null, all.map { it.second },
            w("كلها موجبة، فقارن مربعاتها.", "They are all positive, so compare their squares."), w("مربعاتها بالترتيب: ${all.joinToString("، ") { "${it.first}" }}.", "Their squares in order: ${all.joinToString(", ") { "${it.first}" }}."),
            h(w("كيف تقارن جذرًا بعدد صحيح؟", "How do you compare a root with an integer?"), w("احسب مربع كل عدد.", "Square each number."), w("مربع ${m(crt(a, n))} هو ${a * a * n}.", "The square of ${m(crt(a, n))} is ${a * a * n}."), w("الترتيب: ${m(all.joinToString("<") { it.second })}", "The order: ${m(all.joinToString("<") { it.second })}")),
            kind = w("رتّب الأعداد", "Order the numbers"),
        )
    },
    T("g9.root.error", L4, 3, "finderr") {
        val a = int(2, 6); val n = pick(2, 3, 5, 7)
        same("($a+${rt(n)})^{2}", "${a * a + n}+${crt(2 * a, n)}"); differ("($a+${rt(n)})^{2}", "${a * a + n}")
        findErr(
            listOf("($a+${rt(n)})^{2}", "=$a^{2}+(${rt(n)})^{2}", "=${a * a}+$n", "=${a * a + n}"), 1,
            listOf(right("=$a^{2}+${crt(2 * a, n)}+(${rt(n)})^{2}"), O("=$a^{2}-(${rt(n)})^{2}"), O("=$a^{2}+${crt(a, n)}+(${rt(n)})^{2}")),
            w("هذا السطر يتبع ما قبله. ارجع إلى نشر المربع.", "This line follows from the one before. Go back to how the square was expanded."), w("في نشر ${m("(a+b)^{2}")} يوجد حد أوسط هو ${m("2ab")}.", "${m("(a+b)^{2}")} has a middle term ${m("2ab")}."),
            w("القيمة الصحيحة ${m("${a * a + n}+${crt(2 * a, n)}")}.", "The right value is ${m("${a * a + n}+${crt(2 * a, n)}")}."),
            h(w("تذكّر نشر مربع مجموع.", "Recall the square of a sum."), w("كم حدًا في النشر؟", "How many terms does it have?"), w("الحد الأوسط ${m("2\\times $a\\times ${rt(n)}=${crt(2 * a, n)}")}.", "The middle term is ${m("2\\times $a\\times ${rt(n)}=${crt(2 * a, n)}")}."), w("السطر الثاني ينقصه الحد الأوسط.", "Line 2 is missing the middle term.")),
        )
    },
)
