package com.ahmadmol.enmath.core.math.render

import java.text.Bidi as JavaBidi

/**
 * How an Arabic line is shown on screen, computed with the Unicode Bidirectional Algorithm of `java.text.Bidi`
 * (JDK 21 implements the isolates LRI, RLI, FSI and PDI). It looks only at the text, not at the runs [Bidi] chose.
 *
 * A line is cut into segments in logical order: Arabic words, and maths (the text between Arabic words, cut at
 * sentence punctuation `.` `:` `;` `!` `?` followed by a space). [problems] lists what a reader sees wrong:
 * - the line starts with maths, so a first-strong paragraph (Compose `TextDirection.Content`) is left-to-right;
 * - a maths segment is not shown in its logical order from left to right (`−1` shown as `1−`);
 * - two consecutive segments are not shown from right to left (a list `−1 و 4` shown as `4 و −1` reversed);
 * - a pair of brackets `()` or `{}` is not shown as an opening bracket on the left and a closing one on the right
 *   (the broken brackets of `x = 3 (جذر مضاعف)`).
 * Brackets, quotes and punctuation are not checked for order, only for the bracket pairs.
 */
object BidiOracle {
    private const val CONTROLS = "\u200E\u200F\u061C\u202A\u202B\u202C\u202D\u202E\u2066\u2067\u2068\u2069"
    private const val NOT_CHECKED = ".,:;!?()[]{}\"'"

    private fun arabicScript(c: Char) = c in '\u0600'..'\u06FF' ||
        c in '\u0750'..'\u077F' ||
        c in '\u08A0'..'\u08FF' ||
        c in '\uFB50'..'\uFDFF' ||
        c in '\uFE70'..'\uFEFF'

    private fun arabicWordChar(c: Char) = arabicScript(c) &&
        (Character.isLetter(c) || Character.getType(c) == Character.NON_SPACING_MARK.toInt())

    private class Segment(val arabic: Boolean, val indices: List<Int>)

    /** The problems of [text], one line at a time; empty when every line reads correctly. */
    fun problems(text: String): List<String> = text.split('\n').flatMap { line(it.trimEnd('\r')) }

    /** The line as it appears from left to right on the screen (without the controls), for messages. */
    fun visual(line: String): String {
        val pos = positions(line, levels(line))
        val chars = CharArray(line.length)
        val lv = levels(line)
        for (i in line.indices) chars[pos[i]] = if (lv[i] % 2 == 1) mirror(line[i]) else line[i]
        return String(chars).filterNot { it in CONTROLS }
    }

    private fun levels(s: String): ByteArray {
        val b = JavaBidi(s, JavaBidi.DIRECTION_RIGHT_TO_LEFT)
        return ByteArray(s.length) { b.getLevelAt(it).toByte() }
    }

    private fun positions(s: String, levels: ByteArray): IntArray {
        val order: Array<Any> = Array(s.length) { it }
        JavaBidi.reorderVisually(levels, 0, order, 0, s.length)
        val pos = IntArray(s.length)
        order.forEachIndexed { v, l -> pos[l as Int] = v }
        return pos
    }

    private fun mirror(c: Char) = when (c) {
        '(' -> ')'
        ')' -> '('
        '[' -> ']'
        ']' -> '['
        '{' -> '}'
        '}' -> '{'
        '<' -> '>'
        '>' -> '<'
        '≤' -> '≥'
        '≥' -> '≤'
        '«' -> '»'
        '»' -> '«'
        else -> c
    }

    private fun line(s: String): List<String> {
        if (s.none { arabicWordChar(it) }) return emptyList()
        val out = ArrayList<String>()
        val shown = "«${s.filterNot { it in CONTROLS }}» shown as «${visual(s)}»"
        if (JavaBidi(s, JavaBidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT).baseLevel.toInt() != 1) {
            out += "the line starts with maths, so it is laid out left-to-right: $shown"
        }
        val lv = levels(s)
        val pos = positions(s, lv)
        val segs = segments(s)
        fun text(seg: Segment) = seg.indices.joinToString("") { s[it].toString() }
        for (seg in segs.filter { !it.arabic }) {
            val p = seg.indices.map { pos[it] }
            if (p != p.sorted()) out += "maths «${text(seg)}» is not left-to-right: $shown"
        }
        for ((a, b) in segs.zipWithNext()) {
            if (b.indices.maxOf { pos[it] } > a.indices.minOf { pos[it] }) {
                out += "«${text(a)}» and then «${text(b)}» are not right-to-left: $shown"
            }
        }
        val open = ArrayDeque<Int>()
        for (i in s.indices) {
            when (s[i]) {
                '(', '{' -> open.addLast(i)
                ')', '}' -> if (open.isNotEmpty() && s[open.last()] == (if (s[i] == ')') '(' else '{')) {
                    val o = open.removeLast()
                    val (left, right) = if (pos[o] < pos[i]) o to i else i to o
                    val gl = if (lv[left] % 2 == 1) mirror(s[left]) else s[left]
                    val gr = if (lv[right] % 2 == 1) mirror(s[right]) else s[right]
                    if (gl !in "({" || gr !in ")}") out += "brackets shown as «$gl … $gr»: $shown"
                }
            }
        }
        return out
    }

    private fun segments(s: String): List<Segment> {
        val segs = ArrayList<Segment>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                arabicWordChar(c) -> {
                    val idx = ArrayList<Int>()
                    while (i < s.length && (arabicWordChar(s[i]) || s[i] in CONTROLS)) {
                        if (s[i] !in CONTROLS) idx += i
                        i++
                    }
                    segs += Segment(true, idx)
                }
                c in CONTROLS || c.isWhitespace() || arabicScript(c) || c == '«' || c == '»' -> i++
                else -> {
                    val idx = ArrayList<Int>()
                    while (i < s.length && !arabicScript(s[i]) && s[i] != '«' && s[i] != '»') {
                        if (s[i] !in CONTROLS) idx += i
                        i++
                    }
                    segs += splitMaths(s, idx)
                }
            }
        }
        return segs
    }

    private fun splitMaths(s: String, idx: List<Int>): List<Segment> {
        val out = ArrayList<Segment>()
        var cur = ArrayList<Int>()
        for ((k, i) in idx.withIndex()) {
            val c = s[i]
            val next = idx.getOrNull(k + 1)?.let { s[it] }
            val cut = (next == null || next.isWhitespace()) && c in ".:;!?"
            if (cut) {
                if (cur.isNotEmpty()) out += Segment(false, cur)
                cur = ArrayList()
            } else if (!c.isWhitespace() && c !in NOT_CHECKED) {
                cur += i
            }
        }
        if (cur.isNotEmpty()) out += Segment(false, cur)
        return out
    }
}
