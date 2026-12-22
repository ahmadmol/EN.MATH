package com.ahmadmol.enmath.l3.core

/**
 * A small JSON tree for the prototype's fixture data (js/data.js), read the way the JS reads it:
 * `D["students"]["g9"]["xp"].int`. Missing keys give [J.NULL], never an exception.
 */
class J private constructor(private val v: Any?) {
    val isNull get() = v == null
    val isStr get() = v is String
    val isNum get() = v is Number
    val isList get() = v is List<*>
    val isMap get() = v is Map<*, *>
    operator fun get(k: String): J = J((v as? Map<*, *>)?.get(k))
    operator fun get(i: Int): J = J((v as? List<*>)?.getOrNull(i))
    val str: String get() = when (v) { null -> ""; is Double -> if (v == kotlin.math.floor(v) && !v.isInfinite()) v.toLong().toString() else v.toString(); else -> v.toString() }
    val strOrNull: String? get() = v?.let { str }
    val int: Int get() = (v as? Number)?.toInt() ?: (v as? String)?.toIntOrNull() ?: (if (v == true) 1 else 0)
    val dbl: Double get() = (v as? Number)?.toDouble() ?: (v as? String)?.toDoubleOrNull() ?: 0.0
    val bool: Boolean get() = when (v) { null -> false; is Boolean -> v; is Number -> v.toDouble() != 0.0; is String -> v.isNotEmpty(); else -> true }
    val list: List<J> get() = (v as? List<*>)?.map { J(it) } ?: emptyList()
    val size: Int get() = (v as? List<*>)?.size ?: (v as? Map<*, *>)?.size ?: 0
    val keys: List<String> get() = (v as? Map<*, *>)?.keys?.map { it.toString() } ?: emptyList()
    val entries: List<Pair<String, J>> get() = (v as? Map<*, *>)?.entries?.map { it.key.toString() to J(it.value) } ?: emptyList()
    fun has(k: String) = (v as? Map<*, *>)?.containsKey(k) == true
    /** the {ar, en} pair of a bilingual node */
    val ae: Pair<String, String> get() = this["ar"].str to (this["en"].strOrNull ?: this["ar"].str)
    val raw: Any? get() = v
    override fun toString() = str

    companion object {
        val NULL = J(null)
        fun of(v: Any?) = J(v)
        fun parse(s: String): J = J(Parser(s).value())
    }

    private class Parser(val s: String) {
        var i = 0
        fun ws() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun value(): Any? {
            ws()
            return when (val c = s[i]) {
                '{' -> obj(); '[' -> arr(); '"' -> string()
                't' -> { i += 4; true }; 'f' -> { i += 5; false }; 'n' -> { i += 4; null }
                else -> if (c == '-' || c.isDigit()) num() else error("JSON at $i: $c")
            }
        }
        fun obj(): Map<String, Any?> {
            val m = LinkedHashMap<String, Any?>(); i++; ws()
            if (s[i] == '}') { i++; return m }
            while (true) {
                ws(); val k = string(); ws(); i++ /* : */
                m[k] = value(); ws()
                if (s[i++] == '}') return m
            }
        }
        fun arr(): List<Any?> {
            val l = ArrayList<Any?>(); i++; ws()
            if (s[i] == ']') { i++; return l }
            while (true) { l.add(value()); ws(); if (s[i++] == ']') return l }
        }
        fun string(): String {
            val b = StringBuilder(); i++
            while (true) {
                val c = s[i++]
                when (c) {
                    '"' -> return b.toString()
                    '\\' -> when (val e = s[i++]) {
                        'n' -> b.append('\n'); 't' -> b.append('\t'); 'r' -> b.append('\r'); 'b' -> b.append('\b'); 'f' -> b.append('\u000C')
                        'u' -> { b.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                        else -> b.append(e)
                    }
                    else -> b.append(c)
                }
            }
        }
        fun num(): Double {
            val st = i
            while (i < s.length && (s[i].isDigit() || s[i] in "+-.eE")) i++
            return s.substring(st, i).toDouble()
        }
    }
}

/** EM.data: the prototype's reference students, curriculum outline, path, quests, mistakes, skills, achievements, shop… */
object D {
    /** the demo tree */
    val root: J by lazy { J.parse(DATA_JSON) }
    /** the student's own numbers where they are recorded (EM.startProgress), else the demo tree */
    operator fun get(k: String): J = EM.live[k] ?: root[k]
}
