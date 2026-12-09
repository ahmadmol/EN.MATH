package com.ahmadmol.enmath

import android.content.pm.ApplicationInfo
import com.ahmadmol.enmath.core.data.ArabicMojibake
import com.ahmadmol.enmath.core.design.jankProbeEnabledFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** S00 urgent fixes: no exported QA receiver in the shipped package, and readable Arabic activity titles. */
class JankProbeAndTitleRepairTest {
    @Test fun jankProbeIsNeverEnabledForTheReleasePackage() {
        assertFalse(jankProbeEnabledFor("com.ahmadmol.enmath", applicationFlags = 0))
    }

    @Test fun jankProbeIsAvailableForDebuggableAndBenchmarkBuilds() {
        assertTrue(jankProbeEnabledFor("com.ahmadmol.enmath", ApplicationInfo.FLAG_DEBUGGABLE))
        assertTrue(jankProbeEnabledFor("com.ahmadmol.enmath.w1qa", ApplicationInfo.FLAG_DEBUGGABLE))
        assertTrue(jankProbeEnabledFor("com.ahmadmol.enmath.benchmark", applicationFlags = 0))
    }

    @Test fun storedMojibakeActivityTitlesAreRepairedOnRead() {
        val broken = mapOf(
            "Ø¯Ø±Ø³ Ù…ÙƒØªÙ…Ù„" to "درس مكتمل",
            "ØªØ¯Ø±ÙŠØ¨ Ù…ÙƒØªÙ…Ù„" to "تدريب مكتمل",
            "ØªÙ… ØªØ³Ù„ÙŠÙ… Ø§Ù„ÙˆØ§Ø¬Ø¨" to "تم تسليم الواجب",
            "ÙˆØ§Ø¬Ø¨ Ø¬Ø¯ÙŠØ¯" to "واجب جديد",
            "Ù…Ù„Ø§Ø­Ø¸Ø§Øª Ø§Ù„Ù…Ø¹Ù„Ù‘Ù…" to "ملاحظات المعلّم",
        )
        broken.forEach { (stored, expected) -> assertEquals(expected, ArabicMojibake.repair(stored)) }
    }

    @Test fun textThatIsNotMojibakeIsLeftUntouched() {
        listOf("درس مكتمل", "Lesson completed", "Øresund", "Ça va", "", "x² + 1 = 0").forEach {
            assertEquals(it, ArabicMojibake.repair(it))
        }
    }
}
