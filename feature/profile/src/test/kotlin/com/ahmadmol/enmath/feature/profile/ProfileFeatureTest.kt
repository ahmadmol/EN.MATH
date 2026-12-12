package com.ahmadmol.enmath.feature.profile

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.PROFILE, ProfileFeature.area)
}
