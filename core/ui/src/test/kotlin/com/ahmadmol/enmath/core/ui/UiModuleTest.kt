package com.ahmadmol.enmath.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class UiModuleTest {
    @Test fun moduleIsWired() = assertEquals(":core:ui", UiModule.PATH)
}
