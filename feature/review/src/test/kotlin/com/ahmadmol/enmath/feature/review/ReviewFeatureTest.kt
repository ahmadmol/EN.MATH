package com.ahmadmol.enmath.feature.review

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.REVIEW, ReviewFeature.area)
}
