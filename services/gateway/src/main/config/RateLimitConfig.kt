package com.aifleet.gateway.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "gateway.rate-limit")
data class RateLimitConfig(
    val enabled: Boolean = true,
    val requestsPerSecond: Long = 100,
    val burstCapacity: Long = 200,
    val keyPrefix: String = "gateway:rate-limit",
) {
    init {
        require(requestsPerSecond > 0) {
            "requestsPerSecond must be positive"
        }
        require(burstCapacity >= requestsPerSecond) {
            "burstCapacity must be >= requestsPerSecond"
        }
        require(keyPrefix.isNotBlank()) {
            "keyPrefix must not be blank"
        }
    }
}