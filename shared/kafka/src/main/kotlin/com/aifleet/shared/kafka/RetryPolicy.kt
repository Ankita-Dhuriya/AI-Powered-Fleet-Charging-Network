// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.kafka

import java.time.Duration

/**
 * Immutable Kafka retry policy.
 *
 * The policy uses exponential backoff with a configurable cap and is intended
 * to be consumed by Spring Kafka error handlers or application-level retry
 * orchestration.
 */
data class RetryPolicy(
    val maxAttempts: Int = 3,
    val initialDelay: Duration = Duration.ofSeconds(1),
    val multiplier: Double = 2.0,
    val maxDelay: Duration = Duration.ofMinutes(1),
    val jitterRatio: Double = 0.20
) {

    init {
        require(maxAttempts >= 1)
        require(!initialDelay.isZero && !initialDelay.isNegative)
        require(multiplier >= 1.0)
        require(!maxDelay.isZero && !maxDelay.isNegative)
        require(maxDelay >= initialDelay)
        require(jitterRatio in 0.0..1.0)
    }

    fun shouldRetry(attempt: Int): Boolean =
        attempt >= 1 && attempt < maxAttempts

    fun delayFor(
        attempt: Int,
        jitterSource: () -> Double = { Math.random() }
    ): Duration {
        require(attempt >= 1) {
            "Retry attempt must be at least 1"
        }

        val exponent = attempt - 1
        val exponentialMillis =
            initialDelay.toMillis()
                .toDouble()
                .times(Math.pow(multiplier, exponent.toDouble()))
                .coerceAtMost(maxDelay.toMillis().toDouble())

        val jitterMultiplier =
            1.0 + ((jitterSource().coerceIn(0.0, 1.0) * 2.0) - 1.0) * jitterRatio

        val jitteredMillis =
            (exponentialMillis * jitterMultiplier)
                .toLong()
                .coerceIn(1L, maxDelay.toMillis())

        return Duration.ofMillis(jitteredMillis)
    }
}