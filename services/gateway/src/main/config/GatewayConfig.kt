package com.aifleet.gateway.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "gateway")
data class GatewayConfig(
    val requestTimeoutMs: Long = 10_000,
    val maxRequestBodyBytes: Long = 10 * 1024 * 1024,
    val trustForwardHeaders: Boolean = false,
)