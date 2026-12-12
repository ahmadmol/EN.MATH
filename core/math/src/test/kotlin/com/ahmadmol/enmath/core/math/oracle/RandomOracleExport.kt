package com.ahmadmol.enmath.core.math.oracle

import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.random.Random
import org.junit.Assume.assumeTrue
import org.junit.Test

/** What the engine answered for one case. [output] is in SymPy syntax (a string, or a list/map of strings). */
internal data class Out(
    val outcome: String,
    val method: String? = null,
    val reason: String? = null,
    val log: String? = null,
    val output: Any? = null,
    val extra: Map<String, Any?> = emptyMap()
) {
    companion object {
        fun solved(method: String?, output: Any?, extra: Map<String, Any?> = emptyMap()) =
            Out("Solved", method, output = output, extra = extra)
        fun unsupported(reason: String, log: String? = null) = Out("Unsupported", reason = reason, log = log?.take(300))
    }
}

/** One random problem: the family, the operation the oracle checks, the input in both syntaxes, and the engine call. */
internal class Case(val family: String, val op: String, val input: Dual, val args: Map<String, Any?> = emptyMap(), val run: () -> Out)

/** A family of random cases with its weight (share of the total, roughly by curriculum importance). */
internal class Family(val name: String, val weight: Int, val make: (Gen) -> Case)

/**
 * AC-E03-03: random cases for the SymPy oracle. Writes `build/oracle/cases.json` (one object per case: id, family, op,
 * input in the app syntax and in SymPy syntax, arguments, outcome Solved/Unsupported, method, reason, engine output in
 * SymPy syntax), checked by `tools/oracle/sympy_check.py`. Skipped unless `-Doracle.export=true` or `ORACLE_EXPORT=1`;
 * `-Doracle.seed=` and `-Doracle.count=` override the seed (default 3003) and the number of cases (default 10,000).
 */
class RandomOracleExport {
    @Test fun export() {
        val enabled = System.getProperty("oracle.export") == "true" || System.getenv("ORACLE_EXPORT") in setOf("1", "true")
        assumeTrue("random oracle export disabled (use -Doracle.export=true)", enabled)
        val seed = System.getProperty("oracle.seed")?.toLongOrNull() ?: System.getenv("ORACLE_SEED")?.toLongOrNull() ?: DEFAULT_SEED
        val total = System.getProperty("oracle.count")?.toIntOrNull() ?: System.getenv("ORACLE_COUNT")?.toIntOrNull() ?: DEFAULT_COUNT
        val families = OracleFamilies.all
        val weights = families.sumOf { it.weight }
        val out = File("build/oracle").also { it.mkdirs() }
        val file = File(out, "cases.json")
        val started = System.nanoTime()
        var executor = newExecutor()
        var n = 0
        file.bufferedWriter(Charsets.UTF_8).use { w ->
            w.write("{\"seed\": $seed, \"cases\": [\n")
            families.forEachIndexed { fi, fam ->
                val count = Math.round(fam.weight.toDouble() * total / weights).toInt()
                val gen = Gen(Random(seed * 1_000_003L + fi))
                for (i in 0 until count) {
                    val c = try {
                        fam.make(gen)
                    } catch (e: RuntimeException) {
                        throw IllegalStateException("generator ${fam.name} failed", e)
                    }
                    val t0 = System.nanoTime()
                    val result = try {
                        executor.submit<Out> { safely(c) }.get(CASE_TIMEOUT_S, TimeUnit.SECONDS)
                    } catch (_: TimeoutException) {
                        executor.shutdownNow()
                        executor = newExecutor()
                        Out("Timeout", log = "engine took more than $CASE_TIMEOUT_S s")
                    }
                    val ms = (System.nanoTime() - t0) / 1_000_000
                    val obj = linkedMapOf<String, Any?>(
                        "id" to "%s-%05d".format(fam.name, i),
                        "family" to fam.name,
                        "op" to c.op,
                        "input" to c.input.app,
                        "sympy" to c.input.py,
                        "args" to c.args,
                        "outcome" to result.outcome,
                        "method" to result.method,
                        "reason" to result.reason,
                        "log" to result.log,
                        "output" to result.output,
                        "extra" to result.extra,
                        "ms" to ms
                    )
                    if (n > 0) w.write(",\n")
                    w.write(Json.write(obj))
                    n++
                }
            }
            w.write("\n]}\n")
        }
        executor.shutdownNow()
        println("random oracle: $n cases (seed $seed) written to ${file.absolutePath} in ${(System.nanoTime() - started) / 1_000_000} ms")
    }

    private fun safely(c: Case): Out = try {
        c.run()
    } catch (e: StackOverflowError) {
        Out("Crash", log = "StackOverflowError")
    } catch (e: Exception) {
        Out("Crash", log = "${e.javaClass.simpleName}: ${e.message}".take(300))
    }

    private fun newExecutor(): ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(null, r, "oracle-case", 64L shl 20).apply { isDaemon = true }
    }

    companion object {
        const val DEFAULT_SEED = 3003L
        const val DEFAULT_COUNT = 10_000
        const val CASE_TIMEOUT_S = 30L
    }
}

/** Minimal JSON writer (strings, numbers, booleans, null, lists, maps). */
internal object Json {
    fun write(v: Any?): String = StringBuilder().also { write(v, it) }.toString()

    private fun write(v: Any?, sb: StringBuilder) {
        when (v) {
            null -> sb.append("null")
            is String -> string(v, sb)
            is Boolean, is Int, is Long -> sb.append(v.toString())
            is Map<*, *> -> {
                sb.append('{')
                var first = true
                for ((k, x) in v) {
                    if (!first) sb.append(", ")
                    first = false
                    string(k.toString(), sb)
                    sb.append(": ")
                    write(x, sb)
                }
                sb.append('}')
            }
            is List<*> -> {
                sb.append('[')
                v.forEachIndexed { i, x ->
                    if (i > 0) sb.append(", ")
                    write(x, sb)
                }
                sb.append(']')
            }
            else -> string(v.toString(), sb)
        }
    }

    private fun string(s: String, sb: StringBuilder) {
        sb.append('"')
        for (ch in s) {
            when {
                ch == '"' -> sb.append("\\\"")
                ch == '\\' -> sb.append("\\\\")
                ch == '\n' -> sb.append("\\n")
                ch == '\t' -> sb.append("\\t")
                ch < ' ' -> sb.append("\\u%04x".format(ch.code))
                else -> sb.append(ch)
            }
        }
        sb.append('"')
    }
}
