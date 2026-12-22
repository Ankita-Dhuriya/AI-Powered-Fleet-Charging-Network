package com.aifleet.gateway.filters

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.util.UUID

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class CorrelationIdFilter : WebFilter {

    companion object {
        const val HEADER = "X-Correlation-Id"
    }

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain,
    ): Mono<Void> {
        val supplied = exchange.request.headers
            .getFirst(HEADER)

        val correlationId = supplied
            ?.takeIf { isValid(it) }
            ?: UUID.randomUUID().toString()

        val mutated = exchange.mutate()
            .request(
                exchange.request.mutate()
                    .header(HEADER, correlationId)
                    .build(),
            )
            .response(
                exchange.response.apply {
                    headers.set(HEADER, correlationId)
                },
            )
            .build()

        return chain.filter(mutated)
    }

    private fun isValid(value: String): Boolean {
        return runCatching {
            UUID.fromString(value)
        }.isSuccess
    }
}