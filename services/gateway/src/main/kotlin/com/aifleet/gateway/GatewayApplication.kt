package com.aifleet.gateway

import com.aifleet.gateway.config.GatewayConfig
import com.aifleet.gateway.config.RateLimitConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication(
    scanBasePackages = [
        "com.aifleet.gateway",
    ],
)
@EnableConfigurationProperties(
    GatewayConfig::class,
    RateLimitConfig::class,
)
class GatewayApplication

fun main(args: Array<String>) {
    runApplication<GatewayApplication>(*args)
}