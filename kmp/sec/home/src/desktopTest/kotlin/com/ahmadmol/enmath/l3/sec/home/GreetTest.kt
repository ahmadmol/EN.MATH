package com.ahmadmol.enmath.l3.sec.home

import com.ahmadmol.enmath.l3.core.EM
import kotlin.test.Test
import kotlin.test.assertEquals

/** The greeting follows the clock of the phone. */
class GreetTest {
    @Test fun followsTheHour() {
        val keep = EM.hour; val lang = EM.st.lang
        try {
            fun at(h: Int, l: String): String { EM.hour = { h }; EM.st.lang = l; return greet() }
            assertEquals(listOf("مساء الخير", "صباح الخير", "صباح الخير", "مساء الخير", "مساء الخير"), listOf(3, 4, 11, 12, 21).map { at(it, "ar") })
            assertEquals(listOf("Good evening", "Good morning", "Good afternoon", "Good evening"), listOf(0, 9, 14, 17).map { at(it, "en") })
        } finally { EM.hour = keep; EM.st.lang = lang }
    }
}
