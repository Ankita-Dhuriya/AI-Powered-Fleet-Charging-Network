// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.auth

import io.jsonwebtoken.Claims
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import java.nio.charset.StandardCharsets
import java.security.Key
import java.time.Instant
import java.util.UUID

/**
 * Validates signed JWT access tokens and converts them into immutable
 * application claims.
 *
 * Security properties:
 * - signature verification is mandatory;
 * - issuer is validated;
 * - audience is validated;
 * - expiration and not-before are validated by the JWT library;
 * - algorithm is explicitly restricted;
 * - tenant identity comes from the signed token;
 * - malformed authorization claims fail closed.
 *
 * The validator accepts a secret key for the current deployment. In
 * production this should be supplied by a secret manager/KMS-backed
 * configuration rather than committed to source control.
 */
class JwtValidator(
    secret: String,
    private val issuer: String,
    private val audience: String,
    private val clockSkewSeconds: Long = 30
) {

    private val logger = LoggerFactory.getLogger(JwtValidator::class.java)

    private val signingKey: Key = createSigningKey(secret)

    init {
        require(issuer.isNotBlank()) {
            "JWT issuer must not be blank"
        }

        require(audience.isNotBlank()) {
            "JWT audience must not be blank"
        }

        require(clockSkewSeconds in 0..300) {
            "JWT clock skew must be between 0 and 300 seconds"
        }
    }

    /**
     * Parses and validates an access token.
     *
     * @throws InvalidJwtException for any invalid authentication token.
     */
    fun validate(token: String): JwtClaims {
        val normalizedToken = normalizeToken(token)

        try {
            val claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .clockSkewSeconds(clockSkewSeconds)
                .build()
                .parseSignedClaims(normalizedToken)
                .payload

            return mapClaims(claims)
        } catch (exception: JwtException) {
            logger.debug("JWT validation failed: {}", exception.message)

            throw InvalidJwtException(
                "Invalid or expired authentication token",
                exception
            )
        } catch (exception: IllegalArgumentException) {
            logger.debug("JWT validation failed: {}", exception.message)

            throw InvalidJwtException(
                "Invalid authentication token",
                exception
            )
        }
    }

    private fun mapClaims(claims: Claims): JwtClaims {
        val subject = claims.subject
            ?: throw InvalidJwtException("JWT subject is required")

        val tenantId = parseRequiredUuid(
            claims["tenant_id"],
            "tenant_id"
        )

        val roles = parseRoles(claims["roles"])
        val permissions = parsePermissions(claims["permissions"])
        val scopes = parseScopes(claims["scope"])

        val issuedAt = claims.issuedAt?.toInstant()
            ?: throw InvalidJwtException("JWT issued-at claim is required")

        val expiresAt = claims.expiration?.toInstant()
            ?: throw InvalidJwtException("JWT expiration claim is required")

        val tokenId = claims.id?.takeIf(String::isNotBlank)

        return JwtClaims(
            subject = subject,
            tenantId = tenantId,
            roles = roles,
            permissions = permissions,
            scopes = scopes,
            issuedAt = issuedAt,
            expiresAt = expiresAt,
            tokenId = tokenId
        )
    }

    private fun parseRoles(raw: Any?): Set<Role> {
        return parseStringSet(raw)
            .mapNotNull { value ->
                Role.entries.firstOrNull { it.value == value }
                    ?: throw InvalidJwtException("Unknown JWT role '$value'")
            }
            .toSet()
    }

    private fun parsePermissions(raw: Any?): Set<Permission> {
        return parseStringSet(raw)
            .mapNotNull { value ->
                Permission.entries.firstOrNull { it.value == value }
                    ?: throw InvalidJwtException(
                        "Unknown JWT permission '$value'"
                    )
            }
            .toSet()
    }

    private fun parseScopes(raw: Any?): Set<AuthScope> {
        val values = when (raw) {
            null -> emptySet()
            is String -> raw
                .split(' ')
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()

            is Collection<*> -> raw
                .filterIsInstance<String>()
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()

            else -> throw InvalidJwtException("Invalid JWT scope claim")
        }

        return values
            .mapNotNull { value ->
                AuthScope.entries.firstOrNull { it.value == value }
                    ?: throw InvalidJwtException("Unknown JWT scope '$value'")
            }
            .toSet()
    }

    private fun parseStringSet(raw: Any?): Set<String> {
        return when (raw) {
            null -> emptySet()

            is String -> raw
                .split(',', ' ')
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()

            is Collection<*> -> raw
                .map {
                    it as? String
                        ?: throw InvalidJwtException(
                            "JWT claim contains a non-string value"
                        )
                }
                .map(String::trim)
                .filter(String::isNotEmpty)
                .toSet()

            else -> throw InvalidJwtException(
                "JWT claim must be a string or collection"
            )
        }
    }

    private fun parseRequiredUuid(
        value: Any?,
        claimName: String
    ): UUID {
        val raw = value as? String
            ?: throw InvalidJwtException(
                "JWT '$claimName' claim is required"
            )

        return try {
            UUID.fromString(raw)
        } catch (exception: IllegalArgumentException) {
            throw InvalidJwtException(
                "JWT '$claimName' must contain a valid UUID",
                exception
            )
        }
    }

    private fun normalizeToken(token: String): String {
        val normalized = token
            .trim()
            .removePrefix("Bearer ")
            .trim()

        if (normalized.isBlank()) {
            throw InvalidJwtException("Authentication token is empty")
        }

        return normalized
    }

    private fun createSigningKey(secret: String): Key {
        val bytes = secret.toByteArray(StandardCharsets.UTF_8)

        require(bytes.size >= MINIMUM_HMAC_KEY_BYTES) {
            "JWT signing secret must contain at least $MINIMUM_HMAC_KEY_BYTES bytes"
        }

        return Keys.hmacShaKeyFor(bytes)
    }

    companion object {
        private const val MINIMUM_HMAC_KEY_BYTES = 32
    }
}

class InvalidJwtException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)