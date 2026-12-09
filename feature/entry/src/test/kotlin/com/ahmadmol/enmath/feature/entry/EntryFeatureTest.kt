package com.ahmadmol.enmath.feature.entry

import com.ahmadmol.enmath.core.navigation.FeatureArea
import org.junit.Assert.assertEquals
import org.junit.Test

class EntryFeatureTest {
    @Test fun ownsItsFeatureArea() = assertEquals(FeatureArea.ENTRY, EntryFeature.area)
}
