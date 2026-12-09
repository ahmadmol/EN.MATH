package com.ahmadmol.enmath.core.testing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The legacy fixtures must stay byte-exact after the E01 move (B-04); any re-encoding or edit fails here. */
class FixtureIntegrityTest {
    @Test fun fixturesMatchTheirRecordedSha256() {
        val manifest = requireNotNull(javaClass.classLoader.getResource(LegacyFixtures.MANIFEST)).readText()
            .lineSequence().filter { it.isNotBlank() }
            .associate { line -> line.substringAfter("  ") to line.substringBefore("  ") }
            .toSortedMap()
        val actual = LegacyFixtures.digests()
        assertTrue("both scenarios and the gems database are present", actual.keys.any { it.endsWith(".db") })
        assertEquals(manifest, actual)
    }
}
