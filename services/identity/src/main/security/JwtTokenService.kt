// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.security

import com.aifleet.identity.domain.Permission
import com.aifleet.identity.domain.Role
import com.aifleet.identity.domain.User
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date

@Service
class JwtTokenService(
    @Value("\${security.jwt.secret}")
    secret: String,
    @Value("\${security.jwt.issuer:aifleet-identity}")
    private val issuer: String,
    @Value("\${security.jwt.audience:aifleet-api}")
    private val audience: String,
) {

    private val key = Keys.hmacShaKeyFor(
        secret.toByteArray(StandardCharsets.UTF_8),
    )

    fun generate(
        user: User,
        expiresAt: Instant,
    ): String {
        val roles = user.roles
            .map(Role::name)
            .toSet()

        val permissions = user.roles
            .flatMap(Role::permissions)
            .map(Permission::name)
            .toSet()

        return Jwts.builder()
            .subject(requireNotNull(user.id))
            .issuer(issuer)
            .audience()
            .add(audience)
            .and()
            .claim("tenant_id", user.tenantId)
            .claim("roles", roles)
            .claim("permissions", permissions)
            .issuedAt(Date.from(Instant.now()))
            .expiration(Date.from(expiresAt))
            .signWith(key)
            .compact()
    }

    fun parse(token: String): Claims {
        return Jwts.parser()
            .verifyWith(key)
            .requireIssuer(issuer)
            .requireAudience(audience)
            .build()
            .parseSignedClaims(token)
            .payload
    }
}