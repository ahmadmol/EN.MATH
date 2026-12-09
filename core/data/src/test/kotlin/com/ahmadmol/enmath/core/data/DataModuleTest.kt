package com.ahmadmol.enmath.core.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DataModuleTest {
    @Test fun moduleIsWired() = assertEquals(":core:data", DataModule.PATH)
}
