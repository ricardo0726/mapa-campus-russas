package com.ricardocarvalho.mapacampusrussas.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncPolicyTest {
    private val now = 1_800_000_000_000L

    @Test
    fun firstCheckIsDue() {
        assertTrue(SyncPolicy.isDue(null, now))
    }

    @Test
    fun checksAtExactlyTwentyFourHours() {
        assertFalse(SyncPolicy.isDue(now - 86_399_999L, now))
        assertTrue(SyncPolicy.isDue(now - 86_400_000L, now))
        assertTrue(SyncPolicy.isDue(now - 86_400_001L, now))
    }

    @Test
    fun clockRollbackDoesNotBlockFutureChecks() {
        assertTrue(SyncPolicy.isDue(now + 1L, now))
    }
}
