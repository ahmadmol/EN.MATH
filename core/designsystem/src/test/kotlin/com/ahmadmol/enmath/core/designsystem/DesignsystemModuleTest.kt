package com.ahmadmol.enmath.core.designsystem

import org.junit.Assert.assertEquals
import org.junit.Test

class DesignsystemModuleTest {
    @Test fun moduleIsWired() = assertEquals(":core:designsystem", DesignsystemModule.PATH)
}
