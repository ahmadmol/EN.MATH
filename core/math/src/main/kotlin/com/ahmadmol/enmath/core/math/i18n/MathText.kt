package com.ahmadmol.enmath.core.math.i18n

import java.io.InputStreamReader
import java.util.Properties

enum class Lang(val code: String) { AR("ar"), EN("en") }

/** A message key with named arguments, rendered later in the student's language. */
data class Message(val key: String, val args: Map<String, String> = emptyMap()) {
    fun text(lang: Lang): String = MathText.format(key, lang, args)
}

/**
 * Translated strings of the maths engine (parse errors, step explanations, unsupported reasons).
 * Loaded once from UTF-8 `.properties` resources so translators edit text, not code.
 * Placeholders are `{name}`. A missing key falls back to English, then to the key itself.
 */
object MathText {
    private val tables: Map<Lang, Properties> by lazy {
        Lang.entries.associateWith { lang -> load("messages_${lang.code}.properties") }
    }

    private fun load(name: String): Properties {
        val props = Properties()
        val stream = MathText::class.java.getResourceAsStream("/com/ahmadmol/enmath/core/math/i18n/$name") ?: return props
        stream.use { props.load(InputStreamReader(it, Charsets.UTF_8)) }
        return props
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
