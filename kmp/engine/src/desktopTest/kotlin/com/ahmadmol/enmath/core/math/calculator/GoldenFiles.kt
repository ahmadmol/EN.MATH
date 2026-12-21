package com.ahmadmol.enmath.core.math.calculator

import java.io.File

/**
 * Tab-separated golden files under `src/desktopTest/resources/golden/<area>/`. The first non-comment line is the header;
 * `#` starts a comment line. With `GOLDEN_RECORD=1` in the environment the runners write the actual rows to
 * `build/golden-actual/<area>/` for review (never over the committed files).
 */
object GoldenFiles {
    data class Row(val file: String, val line: Int, val cells: Map<String, String>) {
        operator fun get(name: String): String = cells[name] ?: ""
    }

    data class Table(val name: String, val header: List<String>, val rows: List<Row>, val comments: List<String> = emptyList())

    fun load(area: String): List<Table> {
        val dir = File("src/desktopTest/resources/golden/$area")
        require(dir.isDirectory) { "Missing golden directory $dir" }
        return dir.listFiles { f -> f.name.endsWith(".tsv") }!!.sortedBy { it.name }.map { f ->
            val all = f.readLines(Charsets.UTF_8)
            val lines = all.withIndex().filter { it.value.isNotBlank() && !it.value.startsWith("#") }
            val header = lines.first().value.split('\t')
            val rows = lines.drop(1).map { (i, l) ->
                val cells = l.split('\t')
                Row(f.name, i + 1, header.indices.associate { header[it] to cells.getOrElse(it) { "" }.trim() })
            }
            Table(f.name, header, rows, all.takeWhile { it.startsWith("#") })
        }
    }

    val recording: Boolean get() = System.getProperty("golden.record") == "true" || System.getenv("GOLDEN_RECORD") == "1"

    fun record(area: String, table: Table, actual: List<Map<String, String>>) {
        val dir = File("build/golden-actual/$area").apply { mkdirs() }
        File(dir, table.name).writeText(
            (listOf(table.header.joinToString("\t")) + actual.map { row -> table.header.joinToString("\t") { row[it] ?: "" } })
                .joinToString("\n", postfix = "\n"),
            Charsets.UTF_8
        )
    }
}
