package com.aifleet.gateway.health

import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class GatewayHealthController : HealthIndicator {

    @GetMapping("/internal/gateway/health")
    fun health(): Health = health()

    override fun health(): Health {
        return Health.up()
            .withDetail("service", "gateway")
            .withDetail("status", "ready")
            .build()
    }
}