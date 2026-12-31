package com.aifleet.gateway.filters

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.core.Ordered
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class AuthenticationFilter(
    private val signingSecret: String,
    private val expectedIssuer: String,
    private val expectedAudience: String,
    private val objectMapper: ObjectMapper = jacksonObjectMapper(),
) : WebFilter, Ordered {

    init {
        require(signingSecret.toByteArray(StandardCharsets.UTF_8).size >= 32) {
            "signingSecret must be at least 32 bytes for HS256"
        }
    }

    override fun getOrder(): Int = Ordered.HIGHEST_PRECEDENCE + 20

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val path = exchange.request.path.value()
        if (isPublicPath(path)) {
            return chain.filter(exchange)
        }

        val authHeader = exchange.request.headers.getFirst(HttpHeaders.AUTHORIZATION)
        val token = extractBearerToken(authHeader)
            ?: return unauthorized(exchange, "Missing or malformed Bearer token")

        val claims = verifyAndParseHs256Jwt(token)
            ?: return unauthorized(exchange, "Invalid or expired token")

        val subject = claims["sub"] as? String
        if (subject.isNullOrBlank()) {
            return unauthorized(exchange, "Token missing subject claim")
        }

        val mutatedRequest = exchange.request.mutate()
            .headers { headers ->
                headers.remove("X-Authenticated-Subject")
                headers.add("X-Authenticated-Subject", subject)
                (claims["tenantId"] as? String)?.takeIf { it.isNotBlank() }?.let { tenantId ->
                    headers.remove("X-Tenant-Id")
                    headers.add("X-Tenant-Id", tenantId)
                }
            }
            .build()

        val mutatedExchange = exchange.mutate().request(mutatedRequest).build()
        mutatedExchange.attributes[ATTR_CLAIMS] = claims

        return chain.filter(mutatedExchange)
            .contextWrite { ctx -> ctx.put(ATTR_CLAIMS, claims) }
    }

    private fun isPublicPath(path: String): Boolean =
        path == "/actuator/health" || path.startsWith("/actuator/health/")

    private fun extractBearerToken(headerValue: String?): String? {
        if (headerValue.isNullOrBlank()) return null
        val parts = headerValue.trim().split(Regex("\\s+"))
        if (parts.size != 2 || !parts[0].equals("Bearer", ignoreCase = true)) {
            return null
        }
        return parts[1].takeIf { it.isNotBlank() }
    }

    private fun verifyAndParseHs256Jwt(token: String): Map<String, Any>? {
        val segments = token.split('.')
        if (segments.size != 3) return null

        val (encodedHeader, encodedPayload, encodedSignature) = segments
        val signingInput = "$encodedHeader.$encodedPayload"

        val headerMap = decodeJsonObject(encodedHeader) ?: return null
        if (headerMap["alg"] != "HS256") return null

        val expectedSig = computeHmacSha256(signingInput)
        val providedSig = runCatching { Base64.getUrlDecoder().decode(encodedSignature) }.getOrNull()
            ?: return null

        if (!MessageDigest.isEqual(expectedSig, providedSig)) {
            return null
        }

        val claims = decodeJsonObject(encodedPayload) ?: return null

        if (claims["iss"] != expectedIssuer) return null

        val audienceValid = when (val aud = claims["aud"]) {
            is String -> aud == expectedAudience
            is Collection<*> -> aud.any { it == expectedAudience }
            else -> false
        }
        if (!audienceValid) return null

        val nowEpoch = Instant.now().epochSecond
        val expEpoch = toEpochSeconds(claims["exp"]) ?: return null
        if (expEpoch <= nowEpoch) return null

        claims["nbf"]?.let { nbf ->
            val nbfEpoch = toEpochSeconds(nbf) ?: return null
            if (nbfEpoch > nowEpoch) return null
        }

        return claims
    }

    private fun computeHmacSha256(signingInput: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        val keySpec = SecretKeySpec(signingSecret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
        mac.init(keySpec)
        return mac.doFinal(signingInput.toByteArray(StandardCharsets.UTF_8))
    }

    private fun decodeJsonObject(base64UrlSegment: String): Map<String, Any>? =
        runCatching {
            val decoded = Base64.getUrlDecoder().decode(base64UrlSegment)
            objectMapper.readValue>(decoded)
        }.getOrNull()

    private fun toEpochSeconds(value: Any): Long? = when (value) {
        is Number -> value.toLong()
        is String -> value.toLongOrNull()
        else -> null
    }

    private fun unauthorized(exchange: ServerWebExchange, reason: String): Mono<Void> {
        val response = exchange.response
        response.statusCode = HttpStatus.UNAUTHORIZED
        response.headers.set(HttpHeaders.WWW_AUTHENTICATE, """Bearer error="invalid_token"""")
        response.headers.contentType = MediaType.APPLICATION_JSON

        val body = """{"error":"unauthorized","message":"${escapeJson(reason)}"}"""
        val buffer = response.bufferFactory().wrap(body.toByteArray(StandardCharsets.UTF_8))
        return response.writeWith(Mono.just(buffer))
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    companion object {
        const val ATTR_CLAIMS = "aifleet.auth.claims"
    }
}