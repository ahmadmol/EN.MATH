package com.ahmadmol.enmath.feature.planner

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class PlannerFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.PLANNER, PlannerFeature.area)
}
