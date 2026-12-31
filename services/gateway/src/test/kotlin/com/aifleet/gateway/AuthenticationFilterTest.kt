package com.aifleet.gateway

import com.aifleet.gateway.filters.AuthenticationFilter
import com.aifleet.gateway.filters.CorrelationIdFilter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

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
    fun `rejects non-bearer authorization scheme`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/fleets")
                .header(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz")
                .build(),
        )

        filter.filter(
            exchange,
            WebFilterChain { Mono.empty() },
        ).block()

        assertEquals(401, exchange.response.statusCode?.value())
    }

    @Test
    fun `rejects expired jwt`() {
        val token = buildHs256Jwt(
            sub = "user-123",
            iss = "aifleet-identity",
            aud = "aifleet-api",
            expEpoch = Instant.now().epochSecond - 60,
        )
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/fleets")
                .header(HttpHeaders.AUTHORIZATION, "Bearer $token")
                .build(),
        )

        filter.filter(
            exchange,
            WebFilterChain { Mono.empty() },
        ).block()

        assertEquals(401, exchange.response.statusCode?.value())
    }

    @Test
    fun `accepts valid jwt and propagates subject header`() {
        val token = buildHs256Jwt(
            sub = "user-123",
            iss = "aifleet-identity",
            aud = "aifleet-api",
            expEpoch = Instant.now().epochSecond + 300,
        )
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/fleets")
                .header(HttpHeaders.AUTHORIZATION, "Bearer $token")
                .build(),
        )

        var called = false
        var propagatedSubject: String? = null

        filter.filter(
            exchange,
            WebFilterChain { nex ->
                called = true
                propagatedSubject = nex.request.headers.getFirst("X-Authenticated-Subject")
                Mono.empty()
            },
        ).block()

        assertEquals(true, called)
        assertEquals("user-123", propagatedSubject)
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

    @Test
    fun `correlation filter generates and echoes correlation id`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/fleets").build(),
        )

        var requestCorrelationId: String? = null
        CorrelationIdFilter().filter(
            exchange,
            WebFilterChain { nex ->
                requestCorrelationId = nex.request.headers.getFirst(CorrelationIdFilter.CORRELATION_ID_HEADER)
                Mono.empty()
            },
        ).block()

        assertNotNull(requestCorrelationId)
        assertEquals(
            requestCorrelationId,
            exchange.response.headers.getFirst(CorrelationIdFilter.CORRELATION_ID_HEADER),
        )
    }

    private fun buildHs256Jwt(
        sub: String,
        iss: String,
        aud: String,
        expEpoch: Long,
    ): String {
        val encoder = Base64.getUrlEncoder().withoutPadding()
        val header = encoder.encodeToString("""{"alg":"HS256","typ":"JWT"}""".toByteArray(StandardCharsets.UTF_8))
        val payload = encoder.encodeToString(
            """{"sub":"$sub","iss":"$iss","aud":"$aud","exp":$expEpoch}""".toByteArray(StandardCharsets.UTF_8),
        )
        val signingInput = "$header.$payload"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        val signature = encoder.encodeToString(mac.doFinal(signingInput.toByteArray(StandardCharsets.UTF_8)))
        return "$signingInput.$signature"
    }
}
```[cite: 6]