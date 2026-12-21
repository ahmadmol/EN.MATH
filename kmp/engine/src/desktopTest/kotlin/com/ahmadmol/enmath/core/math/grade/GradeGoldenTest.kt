package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.i18n.Lang
import com.ahmadmol.enmath.core.math.i18n.MathText
import java.io.File
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Builds answer specs from the golden files' compact notation (kind, expected, `key=value&…` options). */
object SpecDsl {
    fun options(s: String): Map<String, String> = if (s == "-" ||
        s.isBlank()
    ) {
        emptyMap()
    } else {
        s.split('&').associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
    }

    private fun domain(s: String?): Map<String, VarRange> = s?.split(',')?.associate { d ->
        val m = Regex("([a-z])(>=|>|<=|<)(-?\\d+)").matchEntire(d.trim()) ?: error("bad domain $d")
        val (v, op, k) = m.destructured
        val b = k.toDouble()
        v to when (op) {
            ">" -> VarRange(b, b + 10, lowOpen = true)
            ">=" -> VarRange(b, b + 10)
            "<" -> VarRange(b - 10, b, highOpen = true)
            else -> VarRange(b - 10, b)
        }
    } ?: emptyMap()

    private fun forms(s: String?) = s?.split(',')?.map(FormPolicy::parse) ?: emptyList()

    private fun tolerance(o: Map<String, String>): Tolerance =
        o["tol"]?.let { Tolerance.Absolute(BigDecimal(it)) } ?: o["places"]?.let { Tolerance.DecimalPlaces(it.toInt()) } ?: Tolerance.Exact

    fun spec(kind: String, expected: String, opts: Map<String, String>): AnswerSpec {
        val v = opts["var"] ?: "x"
        return when (kind) {
            "expr" -> AnswerSpec.Expression(
                expected,
                forms(opts["forms"]),
                domain(opts["domain"]),
                opts["problem"],
                if (opts["numeric"] == "proof") NumericPolicy.REQUIRE_PROOF else NumericPolicy.ACCEPT_SAMPLED
            )
            "number" -> AnswerSpec.Number(expected, tolerance(opts), forms(opts["forms"]), opts["problem"])
            "set" -> AnswerSpec.SolutionSet(expected, v, forms(opts["forms"]), opts["problem"])
            "relsol" -> AnswerSpec.RelationWithSolutions(expected, v)
            "eqrel" -> AnswerSpec.EquivalentRelation(expected, domain(opts["domain"]))
            "point" -> AnswerSpec.Point(expected, tolerance(opts), forms = forms(opts["forms"]))
            "antideriv" -> AnswerSpec.Antiderivative(
                expected,
                v,
                constantRequired = opts["const"] == "required",
                forms = forms(opts["forms"]),
                domain = domain(opts["domain"])
            )
            "values" -> AnswerSpec.Values(expected.split(';'), opts["ordered"] == "true", tolerance(opts), forms(opts["forms"]))
            "choice" -> AnswerSpec.Choice(
                expected.split(',').toSet(),
                distractors =
                opts["distractors"]?.split('|')?.associate { it.substringBefore(':') to MisconceptionId(it.substringAfter(':')) }
                    ?: emptyMap()
            )
            else -> error("unknown kind $kind")
        }
    }
}

/** Golden cases of [Grader.check]: the TSV files in `src/desktopTest/resources/golden/grade`. */
class GradeGoldenTest {
    data class Case(val file: String, val line: Int, val cols: List<String>)

    private fun cases(): List<Case> {
        val dir = File(javaClass.getResource("/golden/grade")!!.toURI())
        return dir.listFiles { f -> f.name.endsWith(".tsv") && f.name != "working.tsv" }!!.sortedBy { it.name }.flatMap { f ->
            f.readLines(Charsets.UTF_8).mapIndexedNotNull { i, l ->
                if (l.isBlank() || l.startsWith("#")) null else Case(f.name, i + 1, l.split('\t').let { it + List(7 - it.size) { "-" } })
            }
        }
    }

    @Test fun goldenCases() {
        val all = cases()
        val failures = ArrayList<String>()
        for (c in all) {
            val (kind, expected, options, student) = c.cols
            val (verdict, form, misc) = c.cols.drop(4)
            val r = try {
                Grader.check(SpecDsl.spec(kind, expected, SpecDsl.options(options)), student)
            } catch (e: RuntimeException) {
                failures += "${c.file}:${c.line} threw $e"
                continue
            }
            val gotForm = r.unmetForm?.id ?: "-"
            val gotMisc = r.misconception?.code ?: "-"
            if (r.verdict.name != verdict || gotForm != form || gotMisc != misc) {
                failures +=
                    "${c.file}:${c.line} [$kind $expected | $student] expected $verdict/$form/$misc got ${r.verdict}/$gotForm/$gotMisc " +
                    "(${r.feedback.text(Lang.EN)})"
            }
            // Every feedback is translated in both languages.
            for (lang in Lang.entries) {
                if (!MathText.has(r.feedback.key, lang)) failures += "${c.file}:${c.line} missing ${lang.code} text for ${r.feedback.key}"
            }
        }
        println("grade golden: ${all.size} cases, ${failures.size} failures")
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
        assertTrue("at least 300 golden cases", all.size >= 300)
    }

    @Test fun formPolicyIdsRoundTrip() {
        val ids = listOf(
            "reduced_fraction", "simplified_radical", "rationalized_denominator", "factored", "expanded", "decimal(3)",
            "integer", "exact", "interval", "set", "solved"
        )
        for (id in ids) {
            assertEquals(id, FormPolicy.parse(id).id)
        }
    }
}
