package com.aifleet.gateway

import com.aifleet.gateway.config.RateLimitConfig
import com.aifleet.gateway.filters.RateLimitFilter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import org.springframework.data.redis.core.ReactiveValueOperations
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono

class RateLimitFilterTest {

    @Test
    fun `allows request within configured burst`() {
        val redis = mock<ReactiveStringRedisTemplate>()
        val operations = mock<ReactiveValueOperations<String, String>>()

        whenever(redis.opsForValue()).thenReturn(operations)
        whenever(
            operations.increment(org.mockito.kotlin.any()),
        ).thenReturn(Mono.just(1L))
        whenever(
            redis.expire(
                org.mockito.kotlin.any(),
                org.mockito.kotlin.any(),
            ),
        ).thenReturn(Mono.just(true))

        val filter = RateLimitFilter(
            redis,
            RateLimitConfig(
                enabled = true,
                requestsPerSecond = 10,
                burstCapacity = 10,
            ),
        )

        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/fleets").build(),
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