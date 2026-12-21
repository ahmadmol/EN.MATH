package com.ahmadmol.enmath.core.math.calculus

import java.io.File
import org.junit.Assert.fail

/**
 * Data-driven golden files: `src/desktopTest/resources/golden/<area>/<name>.tsv`, one case per line, columns separated by
 * tabs, `#` comments. The first [inputs] columns are the input; the rest are the expected output. The actual output
 * of every case is also written to `build/golden-actual/<area>/<name>.tsv` so that a reviewed change can be copied
 * back. Expected values are cross-checked independently by `tools/oracle/<area>_check.py` (SymPy).
 */
object Golden {
    data class Case(val line: Int, val columns: List<String>)

    fun cases(area: String, name: String): List<Case> {
        val stream = Golden::class.java.getResourceAsStream("/golden/$area/$name") ?: error("missing golden file $area/$name")
        return stream.bufferedReader(Charsets.UTF_8).readLines().mapIndexedNotNull { i, raw ->
            val line = raw.trimEnd('\r')
            if (line.isBlank() || line.startsWith("#")) null else Case(i + 1, line.split('\t'))
        }
    }

    fun run(area: String, name: String, inputs: Int, compute: (List<String>) -> List<String>): Int {
        val all = cases(area, name)
        val failures = ArrayList<String>()
        val actualLines = ArrayList<String>()
        for (c in all) {
            val input = c.columns.take(inputs)
            val actual = try {
                compute(input)
            } catch (e: Exception) {
                listOf("EXCEPTION", e.toString())
            }
            actualLines += (input + actual).joinToString("\t")
            val expected = c.columns.drop(inputs)
            if (expected !=
                actual
            ) {
                failures +=
                    "line ${c.line} ${input.joinToString(
                        " | "
                    )}: expected ${expected.joinToString(" | ")} got ${actual.joinToString(" | ")}"
            }
        }
        val out = File("build/golden-actual/$area/$name")
        out.parentFile.mkdirs()
        out.writeText(actualLines.joinToString("\n", postfix = "\n"), Charsets.UTF_8)
        if (failures.isNotEmpty()) {
            fail(
                "${failures.size} of ${all.size} golden cases differ in $area/$name:\n" + failures.take(40).joinToString("\n")
            )
        }
        return all.size
    }
}
