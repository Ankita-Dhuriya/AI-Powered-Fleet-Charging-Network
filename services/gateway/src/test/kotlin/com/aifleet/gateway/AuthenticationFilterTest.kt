package com.aifleet.gateway

import com.aifleet.gateway.filters.AuthenticationFilter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets

class AuthenticationFilterTest {

    private val secret =
        "12345678901234567890123456789012"

    private val filter = AuthenticationFilter(
        secret,
        "aifleet-identity",
        "aifleet-api",
    )

    @Test
    fun `rejects request without authorization`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/fleets").build(),
        )

        filter.filter(
            exchange,
            WebFilterChain { Mono.empty() },
        ).block()

        assertEquals(
            401,
            exchange.response.statusCode?.value(),
        )
    }

    @Test
    fun `allows public health endpoint`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/actuator/health").build(),
        )

        var called = false

        filter.filter(
            exchange,
            WebFilterChain {
                called = true
                Mono.empty()
            },
        ).block()

        assertEquals(true, called)
    }
}