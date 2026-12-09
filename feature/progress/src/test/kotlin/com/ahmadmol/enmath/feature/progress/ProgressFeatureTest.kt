package com.ahmadmol.enmath.feature.progress

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.PROGRESS, ProgressFeature.area)
}
