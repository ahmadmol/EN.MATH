package com.ahmadmol.enmath.core.math.speak

import com.ahmadmol.enmath.core.math.i18n.Lang
import java.math.BigInteger

/** Grammatical case of an Arabic number: after «على»، «لـ»، «من»، «إلى» genitive; after «يساوي» accusative. */
enum class NumberCase { NOMINATIVE, GENITIVE, ACCUSATIVE }

/**
 * Cardinal numbers in words for speech. Arabic uses the counting (masculine) form read in class: «ثلاثة»،
 * «واحد وعشرون»، «ثلاثة آلاف», declined by [NumberCase] («على اثنين»، «يساوي صفرًا»، «يساوي واحدًا وعشرين»).
 * Numbers of 13 digits or more are read digit by digit.
 */
object NumberWords {
    private val LIMIT = BigInteger.TEN.pow(12)

    /** Words for a literal written with digits 0–9 and an optional `.`, in the case [case] (Arabic only). */
    fun of(text: String, lang: Lang, case: NumberCase = NumberCase.NOMINATIVE): String {
        val words = nominative(text, lang)
        if (lang != Lang.AR || case == NumberCase.NOMINATIVE || text.length > 12 && '.' !in text) return words
        return arabicCase(words, case)
    }

    /** Duals and tens take «ين» in the genitive and accusative; a component starting with صفر، واحد، ألف، مليون or
     *  مليار takes «ًا» in the accusative. The decimal part after «فاصلة» is read as digits and is not declined. */
    private fun arabicCase(words: String, case: NumberCase): String {
        val point = words.indexOf(" فاصلة ")
        val whole = if (point < 0) words else words.substring(0, point)
        val tanween = case == NumberCase.ACCUSATIVE && point < 0
        val out = whole.split(" ").mapIndexed { i, token ->
            val conj = token.length > 1 && token.startsWith("و") && token != "واحد"
            val core = if (conj) token.substring(1) else token
            val declined = AR_OBLIQUE[core]
                ?: if (tanween && (i == 0 || conj) && core in AR_TANWEEN) core + "ًا" else core
            (if (conj) "و" else "") + declined
        }
        return out.joinToString(" ") + if (point < 0) "" else words.substring(point)
    }

    private val AR_OBLIQUE = mapOf(
        "اثنان" to "اثنين", "اثنا" to "اثني", "مئتان" to "مئتين", "ألفان" to "ألفين", "مليونان" to "مليونين",
        "ملياران" to "مليارين", "عشرون" to "عشرين", "ثلاثون" to "ثلاثين", "أربعون" to "أربعين", "خمسون" to "خمسين",
        "ستون" to "ستين", "سبعون" to "سبعين", "ثمانون" to "ثمانين", "تسعون" to "تسعين"
    )
    private val AR_TANWEEN = setOf("صفر", "واحد", "ألف", "مليون", "مليار")

    /** Words for a literal written with digits 0–9 and an optional `.`. */
    private fun nominative(text: String, lang: Lang): String {
        val dot = text.indexOf('.')
        if (dot < 0) return integer(BigInteger(text), lang)
        val whole = text.substring(0, dot).ifEmpty { "0" }
        val frac = text.substring(dot + 1)
        val point = if (lang == Lang.AR) "فاصلة" else "point"
        val fracWords = if (lang == Lang.AR) {
            val zeros = frac.takeWhile { it == '0' }.length
            val rest = frac.drop(zeros)
            (
                List(zeros) {
                    "صفر"
                } + listOfNotNull(rest.takeIf { it.isNotEmpty() }?.let { integer(BigInteger(it), lang) })
                ).joinToString(" ")
        } else {
            frac.map { integer(BigInteger.valueOf((it - '0').toLong()), lang) }.joinToString(" ")
        }
        return integer(BigInteger(whole), lang) + " " + point + " " + fracWords
    }

    fun integer(n: BigInteger, lang: Lang): String {
        if (n.signum() < 0) return (if (lang == Lang.AR) "سالب " else "negative ") + integer(n.negate(), lang)
        if (n >= LIMIT) return n.toString().map { integer(BigInteger.valueOf((it - '0').toLong()), lang) }.joinToString(" ")
        val v = n.toLong()
        return if (lang == Lang.AR) arabic(v) else english(v)
    }

    // ---- Arabic ----

    private val AR_ONES = listOf("صفر", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة", "عشرة")
    private val AR_TEENS = mapOf(11 to "أحد عشر", 12 to "اثنا عشر")
    private val AR_TENS = listOf("", "عشرة", "عشرون", "ثلاثون", "أربعون", "خمسون", "ستون", "سبعون", "ثمانون", "تسعون")
    private val AR_HUNDREDS = listOf("", "مئة", "مئتان", "ثلاثمئة", "أربعمئة", "خمسمئة", "ستمئة", "سبعمئة", "ثمانمئة", "تسعمئة")

    private fun arabicBelow1000(n: Int): String {
        val parts = ArrayList<String>()
        val h = n / 100
        val r = n % 100
        if (h > 0) parts += AR_HUNDREDS[h]
        if (r > 0) {
            parts += when {
                r <= 10 -> AR_ONES[r]
                r in AR_TEENS -> AR_TEENS.getValue(r)
                r < 20 -> AR_ONES[r - 10] + " عشر"
                r % 10 == 0 -> AR_TENS[r / 10]
                else -> AR_ONES[r % 10] + " و" + AR_TENS[r / 10]
            }
        }
        return parts.joinToString(" و")
    }

    /** One scale group (thousands, millions, …): `count` of `unit`, with the dual and plural forms. */
    private fun arabicScale(count: Int, one: String, two: String, plural: String, accusative: String): String = when {
        count == 1 -> one
        count == 2 -> two
        count in 3..10 -> arabicBelow1000(count) + " " + plural
        count % 100 in 11..99 -> arabicBelow1000(count) + " " + accusative
        else -> arabicBelow1000(count) + " " + one
    }

    private fun arabic(v: Long): String {
        if (v == 0L) return AR_ONES[0]
        val billions = (v / 1_000_000_000L).toInt()
        val millions = (v / 1_000_000L % 1000).toInt()
        val thousands = (v / 1000L % 1000).toInt()
        val rest = (v % 1000).toInt()
        val parts = ArrayList<String>()
        if (billions > 0) parts += arabicScale(billions, "مليار", "ملياران", "مليارات", "مليارًا")
        if (millions > 0) parts += arabicScale(millions, "مليون", "مليونان", "ملايين", "مليونًا")
        if (thousands > 0) parts += arabicScale(thousands, "ألف", "ألفان", "آلاف", "ألفًا")
        if (rest > 0) parts += arabicBelow1000(rest)
        return parts.joinToString(" و")
    }

    // ---- English ----

    private val EN_ONES = listOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"
    )
    private val EN_TENS = listOf("", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")

    private fun englishBelow1000(n: Int): String {
        val parts = ArrayList<String>()
        if (n >= 100) parts += EN_ONES[n / 100] + " hundred"
        val r = n % 100
        if (r > 0) {
            parts += when {
                r < 20 -> EN_ONES[r]
                r % 10 == 0 -> EN_TENS[r / 10]
                else -> EN_TENS[r / 10] + "-" + EN_ONES[r % 10]
            }
        }
        return parts.joinToString(" ")
    }

    private fun english(v: Long): String {
        if (v == 0L) return EN_ONES[0]
        val scales = listOf(1_000_000_000L to "billion", 1_000_000L to "million", 1000L to "thousand")
        val parts = ArrayList<String>()
        var rest = v
        for ((size, name) in scales) {
            val k = (rest / size).toInt()
            if (k > 0) parts += englishBelow1000(k) + " " + name
            rest %= size
        }
        if (rest > 0) parts += englishBelow1000(rest.toInt())
        return parts.joinToString(" ")
    }
}
