package com.ahmadmol.enmath.core.math.calculator

import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Golden cases of the calculator: `golden/calculator/<file>.tsv`, cross-checked by `tools/oracle/calculator_check.py`.
 * Columns: input, angle (DEG/RAD), decimals, exact (SymPy form or `-`), decimal (displayed text or `-`),
 * shown (display in EXACT mode, or `-`), error (`CODE@position` or `-`), sympy (optional oracle override).
 */
class CalculatorGoldenTest {
    private fun actual(row: GoldenFiles.Row): Map<String, String> {
        val settings = CalculatorSettings(
            angleUnit = AngleUnit.valueOf(row["angle"]),
            decimals = row["decimals"].toInt()
        )
        val out = row.cells.toMutableMap()
        when (val r = Calculator.evaluate(row["input"], settings)) {
            is CalcResult.Value -> {
                out["exact"] = r.exact?.let(ExprPrinter::sympy) ?: "-"
                out["decimal"] = r.decimalText
                out["shown"] = r.display(DisplayMode.EXACT)
                out["error"] = "-"
            }
            is CalcResult.Error -> {
                out["exact"] = "-"
                out["decimal"] = "-"
                out["shown"] = "-"
                out["error"] = "${r.code}@${r.start + 1}"
            }
        }
        return out
    }

    @Test fun goldenCases() {
        val tables = GoldenFiles.load("calculator")
        val failures = ArrayList<String>()
        var count = 0
        for (t in tables) {
            val rows = t.rows.map { row ->
                count++
                val a = actual(row)
                for (col in listOf("exact", "decimal", "shown", "error")) {
                    if (a[col] !=
                        row[col]
                    ) {
                        failures += "${row.file}:${row.line} ${row["input"]} [$col] expected «${row[col]}» but was «${a[col]}»"
                    }
                }
                a
            }
            if (GoldenFiles.recording) GoldenFiles.record("calculator", t, rows)
        }
        assertTrue("no golden cases", count > 0)
        println("calculator golden cases: $count")
        if (failures.isNotEmpty()) fail("${failures.size} golden mismatches:\n" + failures.joinToString("\n"))
    }
}
