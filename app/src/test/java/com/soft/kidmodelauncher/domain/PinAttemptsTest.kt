package com.soft.kidmodelauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PinAttemptsTest {
    private val now = 1_000_000L

    private fun afterFailures(count: Int): PinAttempts =
        (1..count).fold(PinAttempts()) { attempts, _ -> attempts.afterFailure(now) }

    @Test
    fun firstFourMistakesDoNotLock() {
        assertEquals(0L, afterFailures(4).remainingMillis(now))
    }

    @Test
    fun fifthMistakeLocksForThirtySeconds() {
        val attempts = afterFailures(5)
        assertEquals(30_000L, attempts.remainingMillis(now))
        assertEquals(0L, attempts.remainingMillis(now + 30_000L))
    }

    @Test
    fun lockDoublesAndStopsAtFifteenMinutes() {
        assertEquals(60_000L, afterFailures(6).remainingMillis(now))
        assertEquals(PinAttempts.MAX_LOCK_MILLIS, afterFailures(500).remainingMillis(now))
    }

    @Test
    fun movingTheClockBackDoesNotLockTheParentOut() {
        val aYear = 365L * 24 * 60 * 60 * 1000
        assertEquals(0L, afterFailures(5).remainingMillis(now - aYear))
    }
}
