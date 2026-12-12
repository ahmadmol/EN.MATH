package com.ahmadmol.enmath.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockTest {
    @Test fun fixedClockIsDeterministic() {
        val clock = Clock.fixed(1_700_000_000_000)
        assertEquals(1_700_000_000_000, clock.nowMillis())
        assertEquals(clock.nowMillis(), clock.nowMillis())
    }

    @Test fun systemClockMovesForward() {
        val first = Clock.System.nowMillis()
        assertTrue(Clock.System.nowMillis() >= first)
    }
}
