package com.ahmadmol.enmath.feature.home

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.HOME, HomeFeature.area)
}
