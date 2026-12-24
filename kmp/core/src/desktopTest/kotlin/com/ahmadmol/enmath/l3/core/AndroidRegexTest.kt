package com.ahmadmol.enmath.l3.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Android's regex engine (ICU) refuses a brace that is not escaped, the desktop's accepts it: such a pattern passes every other
 * test here and then closes the app. This reads the sources of all modules.
 */
class AndroidRegexTest {
    private val literal = Regex("Regex\\(\\s*\"\"\"(.*?)\"\"\"|Regex\\(\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"|\"\"\"([^\"\\n]*)\"\"\"\\.toRegex|\"((?:[^\"\\\\]++|\\\\.)*+)\"\\.toRegex", RegexOption.DOT_MATCHES_ALL)

    /** the place of the first brace outside […] that is neither escaped nor a quantifier; -1 = none */
    private fun loose(p: String): Int {
        var i = 0; var set = false
        while (i < p.length) {
            when {
                p[i] == '\\' -> i++
                set -> if (p[i] == ']') set = false
                p[i] == '[' -> { set = true; if (p.getOrNull(i + 1) == '^') i++; if (p.getOrNull(i + 1) == ']') i++ }
                p[i] == '{' -> Regex("\\{\\d+(,\\d*)?\\}").matchAt(p, i)?.let { i = it.range.last } ?: return i
                p[i] == '}' -> return i
            }
            i++
        }
        return -1
    }

    @Test fun everyPatternCompilesOnAndroidToo() {
        assertEquals(2, loose("a)}")); assertEquals(-1, loose("a{2,3}[{}]\\}")); assertEquals(0, loose("{a"))
        val root = File("..").canonicalFile; var n = 0
        val bad = root.walkTopDown().onEnter { it.name != "build" && !it.name.startsWith(".") }
            .filter { it.extension == "kt" && ("commonMain" in it.path || "androidMain" in it.path || "${File.separator}main${File.separator}" in it.path) }
            .flatMap { f ->
                literal.findAll(f.readText()).mapNotNull { m ->
                    n++
                    val raw = m.groups[1] ?: m.groups[3]
                    val p = raw?.value ?: (m.groups[2] ?: m.groups[4])!!.value.replace("\\\\", "\\")
                    if (loose(p) < 0) null else "${f.name}: $p"
                }
            }.toList()
        assertTrue(n > 40, "found only $n patterns"); assertTrue(bad.isEmpty(), bad.joinToString("\n"))
    }
}
