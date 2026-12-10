package com.ahmadmol.enmath.core.math.i18n

import com.ahmadmol.enmath.core.math.render.Bidi
import java.io.InputStreamReader
import java.util.Properties

enum class Lang(val code: String) { AR("ar"), EN("en") }

/**
 * A message key with named arguments, rendered later in the student's language. In Arabic, an argument that holds
 * Arabic words (a list `−1 و 4`, a word such as «مستحيلة») is isolated right-to-left, with its maths isolated
 * left-to-right, so it reads correctly even where the template puts it inside a formula (MJ-01).
 */
data class Message(val key: String, val args: Map<String, String> = emptyMap()) {
    fun text(lang: Lang): String = MathText.format(key, lang, if (lang == Lang.AR) args.mapValues { (_, v) -> arabicArg(v) } else args)

    private fun arabicArg(v: String): String = if (v.any { Bidi.isArabicLetter(it) }) Bidi.isolateArabic(Bidi.isolateMathInArabic(v)) else v
}

/**
 * Translated strings of the maths engine (parse errors, step explanations, unsupported reasons).
 * Loaded once from UTF-8 `.properties` resources so translators edit text, not code.
 * Placeholders are `{name}`. A missing key falls back to English, then to the key itself.
 */
object MathText {
    /**
     * One file per engine area so areas can be edited independently:
     * `{bundle}_{lang}.properties` for each bundle below. Later bundles may not redefine earlier keys.
     */
    val BUNDLES = listOf("messages", "solve", "algebra", "calculus", "graph", "calculator", "grade", "speak")

    private val tables: Map<Lang, Properties> by lazy {
        Lang.entries.associateWith { lang ->
            Properties().also { all -> BUNDLES.forEach { b -> load("${b}_${lang.code}.properties", all) } }
        }
    }

    private fun load(name: String, into: Properties) {
        val stream = MathText::class.java.getResourceAsStream("/com/ahmadmol/enmath/core/math/i18n/$name") ?: return
        stream.use { into.load(InputStreamReader(it, Charsets.UTF_8)) }
    }

    fun has(key: String, lang: Lang): Boolean = tables.getValue(lang).containsKey(key)

    fun keys(lang: Lang): Set<String> = tables.getValue(lang).stringPropertyNames()

    fun format(key: String, lang: Lang, args: Map<String, String> = emptyMap()): String {
        val template = tables.getValue(lang).getProperty(key) ?: tables.getValue(Lang.EN).getProperty(key) ?: return key
        var out = template
        for ((k, v) in args) out = out.replace("{$k}", v)
        return out
    }
}
