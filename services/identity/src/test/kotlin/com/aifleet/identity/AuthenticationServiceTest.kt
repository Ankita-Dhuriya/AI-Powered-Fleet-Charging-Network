// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity

import com.aifleet.identity.config.IdentityConfig
import com.aifleet.identity.domain.User
import com.aifleet.identity.repository.UserRepository
import com.aifleet.identity.security.JwtTokenService
import com.aifleet.identity.service.AuthenticationException
import com.aifleet.identity.service.AuthenticationService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.Optional

class AuthenticationServiceTest {

    private val users = mock<UserRepository>()
    private val encoder = mock<PasswordEncoder>()
    private val tokenService = mock<JwtTokenService>()

    private val service = AuthenticationService(
        users,
        encoder,
        tokenService,
        IdentityConfig(),
    )

    @Test
    fun `authenticates valid credentials`() {
        val user = User(
            id = "user-1",
            tenantId = "tenant-1",
            email = "user@example.com",
            passwordHash = "hash",
            displayName = "Test User",
        )

        whenever(users.findByEmail("user@example.com"))
            .thenReturn(Optional.of(user))

        whenever(
            encoder.matches("correct-password", "hash"),
        ).thenReturn(true)

        whenever(
            tokenService.generate(
                eq(user),
                any(),
            ),
        ).thenReturn("jwt")

        val response = service.authenticate(
            "user@example.com",
            "correct-password",
        )

        assertEquals("jwt", response.accessToken)
        verify(users).save(user)
    }

    @Test
    fun `rejects invalid password`() {
        val user = User(
            id = "user-1",
            tenantId = "tenant-1",
            email = "user@example.com",
            passwordHash = "hash",
            displayName = "Test User",
        )

        whenever(users.findByEmail("user@example.com"))
            .thenReturn(Optional.of(user))

        whenever(
            encoder.matches("wrong", "hash"),
        ).thenReturn(false)

        assertThrows(AuthenticationException::class.java) {
            service.authenticate(
                "user@example.com",
                "wrong",
            )
        }
    }
}