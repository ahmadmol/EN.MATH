package com.ahmadmol.enmath.feature.teacher

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class TeacherFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.TEACHER, TeacherFeature.area)
}
