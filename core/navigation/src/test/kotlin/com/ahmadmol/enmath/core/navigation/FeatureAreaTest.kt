package com.ahmadmol.enmath.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class FeatureAreaTest {
    @Test fun everyAreaMapsToItsOwnFeatureModule() {
        FeatureArea.entries.forEach { assertEquals(":feature:" + it.name.lowercase(), it.modulePath) }
        assertEquals(12, FeatureArea.entries.map { it.modulePath }.toSet().size)
    }
}
