package com.ahmadmol.enmath.l3.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** specs/profile-persistence.md: what EM saves comes back as it was; no typed name shows the demo name */
class SavedStateTest {
    private val before = EM.saved()

    @AfterTest fun putBack() = EM.restore(before)

    @Test fun savedThenRestoredIsTheSame() {
        EM.st.name = "سامي"; EM.st.onboarded = true; EM.st.goal["bac"] = 40; EM.st.examM = 6; EM.st.examUnknown = true
        EM.st.owned["g9"] = listOf("nuqta"); EM.st.theme = "dark"
        val s = EM.saved()
        EM.restore(before)
        EM.restore(s)
        assertEquals(s, EM.saved())
    }

    @Test fun typedNameWins() {
        EM.st.name = "سامي"
        assertEquals("سامي", EM.name())
        EM.st.name = "  "
        assertEquals(EM.T(EM.me()["name"]), EM.name())
    }
}
