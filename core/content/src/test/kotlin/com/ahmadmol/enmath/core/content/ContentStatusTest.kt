package com.ahmadmol.enmath.core.content

import org.junit.Assert.assertEquals
import org.junit.Test

class ContentStatusTest {
    @Test fun onlyPublishedContentIsReleasable() = assertEquals(
        listOf(ContentStatus.PUBLISHED),
        ContentStatus.entries.filter { it.releasable }
    )
}
