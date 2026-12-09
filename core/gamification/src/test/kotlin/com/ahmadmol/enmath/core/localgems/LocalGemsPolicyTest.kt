package com.ahmadmol.enmath.core.localgems

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalGemsPolicyTest {
    private val start = 1_796_000_000_000L // a fixed instant; days are computed in Asia/Damascus

    @Test fun rewardValuesMatchTheProductRules() {
        assertEquals(10, GemReward.LESSON.units)
        assertEquals(5, GemReward.PRACTICE.units)
        assertEquals(40, LocalGemsPolicy.DAILY_CAP)
        assertEquals(120, LocalGemsPolicy.WEEKLY_CAP)
    }

    @Test fun dailyCapStopsAtFortyAndNothingIsLost() {
        var account = GemAccount(owner = "nour", activatedAt = start)
        repeat(6) { account = LocalGemsPolicy.award(account, GemReward.LESSON, "lesson-$it", start + it * 60_000L) }
        assertEquals(40, account.balance)
        LocalGemsPolicy.validate(account)
    }
}
