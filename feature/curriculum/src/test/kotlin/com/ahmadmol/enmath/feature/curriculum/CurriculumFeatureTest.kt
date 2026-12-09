package com.ahmadmol.enmath.feature.curriculum

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class CurriculumFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.CURRICULUM, CurriculumFeature.area)
}
