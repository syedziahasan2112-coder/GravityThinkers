package com.example.myapplication.feature.home

import org.junit.Assert.*
import org.junit.Test

class RewardTest {
    @Test fun insufficientPoints() {
        assertFalse(RewardTotals(1,0,0).canRedeem)
    }
    @Test fun exactBalanceAndRedemption() {
        val before=RewardTotals(2,0,0)
        assertTrue(before.canRedeem)
        val after=before.copy(vouchers=1)
        assertEquals(0,after.available)
        assertFalse(after.canRedeem)
        assertEquals(before.earned,after.earned)
    }
    @Test fun migrationKeepsPriorSpend() {
        val totals=RewardTotals(5,100,1)
        assertEquals(200,totals.redeemed)
        assertEquals(50,totals.available)
    }
}
