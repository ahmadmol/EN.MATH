package com.ahmadmol.enmath.core.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningAccessTest {
    @Test fun coreLearningNeverNeedsEnergyOrGems() {
        LearningActivity.entries.filter { it.core }.forEach {
            assertTrue(it.name, LearningAccess.allowed(it, energy = 0, gems = 0))
        }
    }

    @Test fun optionalChallengeMayUseEnergy() = assertFalse(
        LearningAccess.allowed(LearningActivity.OPTIONAL_CHALLENGE, energy = 0, gems = 0)
    )
}
