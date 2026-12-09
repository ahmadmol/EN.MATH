package com.ahmadmol.enmath.feature.games

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class GamesFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.GAMES, GamesFeature.area)
}
