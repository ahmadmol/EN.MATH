package com.ahmadmol.enmath.feature.tools

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolsFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.TOOLS, ToolsFeature.area)
}
