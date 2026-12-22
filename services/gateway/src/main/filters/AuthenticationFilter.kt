package com.aifleet.gateway.filters

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets
import java.util.UUID

@Component
class AuthenticationFilter(
    @Value("\${security.jwt.secret}")
    secret: String,
    @Value("\${security.jwt.issuer:aifleet-identity}")
    private val issuer: String,
    @Value("\${security.jwt.audience:aifleet-api}")
    private val audience: String,
) : WebFilter {

    private val signingKey = Keys.hmacShaKeyFor(
        secret.toByteArray(StandardCharsets.UTF_8),
    )

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain,
    ): Mono<Void> {
        val path = exchange.request.path.value()

        if (
            path == "/actuator/health" ||
            path.startsWith("/api/v1/auth/")
        ) {
            return chain.filter(exchange)
        }

        val header = exchange.request.headers.getFirst(
            HttpHeaders.AUTHORIZATION,
        )

        if (header.isNullOrBlank() ||
            !header.startsWith("Bearer ", ignoreCase = true)
        ) {
            exchange.response.statusCode = HttpStatus.UNAUTHORIZED
            return exchange.response.setComplete()
        }

        val token = header.substringAfter(" ", "").trim()

        return try {
            val claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .build()
                .parseSignedClaims(token)
                .payload

            val subject = claims.subject
                ?: throw IllegalArgumentException("Missing subject")

            val tenantId = claims["tenant_id"]?.toString()
                ?: throw IllegalArgumentException("Missing tenant_id")

            UUID.fromString(tenantId)

            exchange.mutate()
                .request(
                    exchange.request.mutate()
                        .header("X-Authenticated-User", subject)
                        .header("X-Tenant-Id", tenantId)
                        .build(),
                )
                .build()
                .let(chain::filter)
        } catch (_: Exception) {
            exchange.response.statusCode = HttpStatus.UNAUTHORIZED
            exchange.response.setComplete()
        }
    }

    companion object {
        @Suppress("UNUSED_PARAMETER")
        private fun claimsTypeReference(
            claims: Claims,
        ): Unit = Unit
    }
}