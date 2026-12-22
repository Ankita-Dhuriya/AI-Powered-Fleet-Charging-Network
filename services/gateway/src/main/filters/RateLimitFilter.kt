package com.aifleet.gateway.filters

import com.aifleet.gateway.config.RateLimitConfig
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.time.Duration

@Component
class RateLimitFilter(
    private val redis: ReactiveStringRedisTemplate,
    private val config: RateLimitConfig,
) : WebFilter {

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain,
    ): Mono<Void> {
        if (!config.enabled) {
            return chain.filter(exchange)
        }

        val key = buildKey(exchange)

        return redis.opsForValue()
            .increment(key)
            .flatMap { count ->
                if (count == 1L) {
                    redis.expire(
                        key,
                        Duration.ofSeconds(1),
                    ).thenReturn(count)
                } else {
                    Mono.just(count)
                }
            }
            .flatMap { count ->
                if (count > config.burstCapacity) {
                    exchange.response.statusCode =
                        HttpStatus.TOO_MANY_REQUESTS

                    exchange.response.headers
                        .add("Retry-After", "1")

                    exchange.response.setComplete()
                } else {
                    chain.filter(exchange)
                }
            }
            .onErrorResume {
                // Availability of Redis must not make the public API
                // unavailable. Fail open and rely on upstream controls.
                chain.filter(exchange)
            }
    }

    private fun buildKey(
        exchange: ServerWebExchange,
    ): String {
        val tenant = exchange.request.headers
            .getFirst("X-Tenant-Id")
            ?: "anonymous"

        val address = exchange.request.remoteAddress
            ?.address
            ?.hostAddress
            ?: "unknown"

        return "${config.keyPrefix}:$tenant:$address"
    }
}