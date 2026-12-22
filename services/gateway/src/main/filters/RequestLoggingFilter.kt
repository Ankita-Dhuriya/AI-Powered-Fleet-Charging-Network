package com.aifleet.gateway.filters

import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.time.Duration
import java.time.Instant

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
class RequestLoggingFilter : WebFilter {

    private val logger =
        LoggerFactory.getLogger(RequestLoggingFilter::class.java)

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain,
    ): Mono<Void> {
        val started = Instant.now()

        return chain.filter(exchange)
            .doFinally {
                val duration = Duration.between(
                    started,
                    Instant.now(),
                ).toMillis()

                logger.info(
                    "gateway_request method={} path={} status={} " +
                        "duration_ms={} correlation_id={} tenant_id={}",
                    exchange.request.method,
                    exchange.request.path.value(),
                    exchange.response.statusCode?.value(),
                    duration,
                    exchange.request.headers.getFirst(
                        CorrelationIdFilter.HEADER,
                    ),
                    exchange.request.headers.getFirst(
                        "X-Tenant-Id",
                    ),
                )
            }
    }
}