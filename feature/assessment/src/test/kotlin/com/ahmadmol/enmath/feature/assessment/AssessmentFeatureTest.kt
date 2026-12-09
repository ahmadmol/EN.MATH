package com.ahmadmol.enmath.feature.assessment

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class AssessmentFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.ASSESSMENT, AssessmentFeature.area)
}
