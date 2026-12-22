// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity

import com.aifleet.identity.domain.Permission
import com.aifleet.identity.domain.Role
import com.aifleet.identity.domain.User
import com.aifleet.identity.security.JwtTokenService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class JwtTokenServiceTest {

    private val service = JwtTokenService(
        secret = "12345678901234567890123456789012",
        issuer = "aifleet-identity",
        audience = "aifleet-api",
    )

    @Test
    fun `generates token containing identity claims`() {
        val role = Role(
            id = "role-1",
            tenantId = "tenant-1",
            name = "FLEET_MANAGER",
            permissions = mutableSetOf(
                Permission.FLEET_READ,
            ),
        )

        val user = User(
            id = "user-1",
            tenantId = "tenant-1",
            email = "user@example.com",
            passwordHash = "hash",
            displayName = "Test",
            roles = mutableSetOf(role),
        )

        val expiry = Instant.now().plusSeconds(900)

        val token = service.generate(user, expiry)
        val claims = service.parse(token)

        assertEquals("user-1", claims.subject)
        assertEquals(
            "tenant-1",
            claims["tenant_id"],
        )
    }
}