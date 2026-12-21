package com.ahmadmol.enmath.core.math.graph

import com.ahmadmol.enmath.core.math.calculator.GoldenFiles
import com.ahmadmol.enmath.core.math.steps.Outcome
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Golden cases of the function study: `golden/graph/<file>.tsv`, cross-checked by `tools/oracle/graph_check.py`.
 * Columns: function, on (study interval `lo,hi` or `-`), status (`exact`, `approx`, `incomplete` or
 * `UNSUPPORTED:<key>`), domain, table, asymptotes, intercepts, inflections, sympy (optional oracle override).
 */
class GraphGoldenTest {
    private fun actual(row: GoldenFiles.Row): Map<String, String> {
        val out = row.cells.toMutableMap()
        val on = row["on"].takeIf { it != "-" && it.isNotEmpty() }?.split(",")?.let { it[0].trim() to it[1].trim() }
        when (val r = FunctionStudy.study(row["function"], "x", on)) {
            is Outcome.Unsupported -> {
                out["status"] = "UNSUPPORTED:" + r.reason.key
                for (c in listOf("domain", "table", "asymptotes", "intercepts", "inflections")) out[c] = "-"
            }
            is Outcome.Solved -> {
                val s = r.value
                out["status"] = when {
                    !s.complete -> "incomplete"
                    s.approximate -> "approx"
                    else -> "exact"
                }
                out["domain"] = s.domain.signature()
                out["table"] = s.table.signature()
                out["asymptotes"] = s.asymptotes.joinToString("; ") { it.signature() }.ifEmpty { "-" }
                out["intercepts"] = "Y:" + (s.yIntercept?.y?.signature() ?: "-") + "; X:" +
                    (s.xIntercepts.joinToString("|") { it.x.signature() }.ifEmpty { "-" })
                out["inflections"] = s.inflections.joinToString("|") { it.signature() }.ifEmpty { "-" }
            }
        }
        return out
    }

    @Test fun goldenCases() {
        val failures = ArrayList<String>()
        var count = 0
        for (t in GoldenFiles.load("graph")) {
            val rows = t.rows.map { row ->
                count++
                val a = actual(row)
                for (col in listOf("status", "domain", "table", "asymptotes", "intercepts", "inflections")) {
                    if (a[col] == row[col]) continue
                    failures += "${row.file}:${row.line} ${row["function"]} [$col]\n  expected «${row[col]}»\n  but was  «${a[col]}»"
                }
                a
            }
            if (GoldenFiles.recording) GoldenFiles.record("graph", t, rows)
        }
        assertTrue("no golden cases", count > 0)
        println("graph golden cases: $count")
        if (failures.isNotEmpty()) fail("${failures.size} golden mismatches:\n" + failures.joinToString("\n"))
    }
}
