package com.ahmadmol.enmath

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * DECISIONS 2026-12-09, decision 1: the legacy store keeps its synchronous `SharedPreferences.commit()` calls until
 * its screens move to Room, and no new one is added. Each screen moved to Room drops its commit() path; lower [MAX]
 * to the new count in the same change. Never raise it.
 */
class LegacyCommitRatchetTest {
    @Test fun commitCallSitesInAppMainNeverGrow() {
        val main = listOf(File("src/main"), File("app/src/main")).first { it.isDirectory }
        val sites = main.walkTopDown().filter { it.isFile && it.extension in setOf("kt", "java") }.sortedBy { it.path }.flatMap { file ->
            file.readLines().withIndex()
                .filter { (_, line) -> CALL.containsMatchIn(line) && !line.trimStart().let { it.startsWith("//") || it.startsWith("*") } }
                .map { (index, _) -> "${file.relativeTo(main).invariantSeparatorsPath}:${index + 1}" }
        }.toList()
        assertTrue(
            "commit() call sites in app/src/main: ${sites.size}, allowed $MAX.\n" + sites.joinToString("\n") +
                "\nNew storage goes through the Room/DataStore repositories in :core:data, off the main thread " +
                "(Dispatchers.IO), not through SharedPreferences.commit(). See ENMATH_PROGRAM/DECISIONS.md (2026-12-09).",
            sites.size <= MAX,
        )
    }

    companion object {
        /** Count on 2026-12-09: LocalDemoRepository 6, LocalLearnerStore 1, ProductRepository 1, StudentSession 1. */
        const val MAX = 9
        private val CALL = Regex("""\.\s*commit\s*\(\s*\)""")
    }
}
