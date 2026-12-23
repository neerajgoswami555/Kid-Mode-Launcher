package com.soft.kidmodelauncher.domain

/** Tracks wrong PIN entries and works out how long the PIN pad stays locked. */
data class PinAttempts(
    val failures: Int = 0,
    val lockedUntil: Long = 0L
) {
    fun remainingMillis(now: Long): Long {
        val remaining = lockedUntil - now
        // A longer wait than we ever set means the clock was moved back, so ignore it.
        // Otherwise a clock change could lock the parent out for months.
        return if (remaining in 1..MAX_LOCK_MILLIS) remaining else 0L
    }

    fun afterFailure(now: Long): PinAttempts {
        val newFailures = failures + 1
        if (newFailures < FREE_ATTEMPTS) return copy(failures = newFailures)
        val doublings = (newFailures - FREE_ATTEMPTS).coerceAtMost(10)
        val lock = (FIRST_LOCK_MILLIS shl doublings).coerceAtMost(MAX_LOCK_MILLIS)
        return PinAttempts(newFailures, now + lock)
    }

    companion object {
        const val FREE_ATTEMPTS = 5
        const val FIRST_LOCK_MILLIS = 30_000L
        const val MAX_LOCK_MILLIS = 15 * 60_000L
    }
}
