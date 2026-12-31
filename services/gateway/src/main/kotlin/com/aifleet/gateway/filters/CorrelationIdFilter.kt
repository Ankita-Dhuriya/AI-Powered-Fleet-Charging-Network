package com.aifleet.gateway.filters

import org.springframework.core.Ordered
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.util.UUID

class CorrelationIdFilter : WebFilter, Ordered {

    override fun getOrder(): Int = Ordered.HIGHEST_PRECEDENCE + 10

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val incomingId = exchange.request.headers.getFirst(CORRELATION_ID_HEADER)
            ?.trim()
            ?.takeIf { it.isNotEmpty() && it.length <= MAX_ID_LENGTH }
            ?: exchange.request.headers.getFirst(REQUEST_ID_HEADER)
                ?.trim()
                ?.takeIf { it.isNotEmpty() && it.length <= MAX_ID_LENGTH }

        val correlationId = incomingId ?: UUID.randomUUID().toString()

        val mutatedRequest = exchange.request.mutate()
            .headers { headers ->
                headers.remove(CORRELATION_ID_HEADER)
                headers.add(CORRELATION_ID_HEADER, correlationId)
            }
            .build()

        val mutatedExchange = exchange.mutate().request(mutatedRequest).build()
        mutatedExchange.attributes[ATTR_CORRELATION_ID] = correlationId
        mutatedExchange.response.beforeCommit {
            mutatedExchange.response.headers.set(CORRELATION_ID_HEADER, correlationId)
            Mono.empty()
        }

        return chain.filter(mutatedExchange)
            .contextWrite { ctx -> ctx.put(ATTR_CORRELATION_ID, correlationId) }
    }

    companion object {
        const val CORRELATION_ID_HEADER = "X-Correlation-Id"
        const val REQUEST_ID_HEADER = "X-Request-Id"
        const val ATTR_CORRELATION_ID = "aifleet.correlation.id"
        private const val MAX_ID_LENGTH = 128
    }
}