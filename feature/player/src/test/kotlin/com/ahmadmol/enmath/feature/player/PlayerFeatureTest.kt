package com.ahmadmol.enmath.feature.player

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.PLAYER, PlayerFeature.area)
}
