package com.aifleet.gateway

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource

@SpringBootTest(
    classes = [GatewayApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
)
@TestPropertySource(
    properties = [
        "security.jwt.secret=12345678901234567890123456789012",
        "spring.cloud.gateway.enabled=false",
    ],
)
class GatewayApplicationTest {

    @Test
    fun `application context loads`() {
        // Context loading itself verifies configuration wiring.
    }
}