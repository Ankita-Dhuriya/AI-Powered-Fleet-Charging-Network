// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity

import com.aifleet.identity.domain.Role
import com.aifleet.identity.domain.User
import com.aifleet.identity.repository.RoleRepository
import com.aifleet.identity.repository.UserRepository
import com.aifleet.identity.service.DuplicateUserException
import com.aifleet.identity.service.UserService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.Optional

class UserServiceTest {

    private val users = mock<UserRepository>()
    private val roles = mock<RoleRepository>()
    private val encoder = mock<PasswordEncoder>()

    private val service = UserService(
        users,
        roles,
        encoder,
    )

    @Test
    fun `creates tenant user`() {
        whenever(
            users.findByTenantIdAndEmail(
                "tenant-1",
                "user@example.com",
            ),
        ).thenReturn(Optional.empty())

        val role = Role(
            id = "role-1",
            tenantId = "tenant-1",
            name = "FLEET_MANAGER",
        )

        whenever(roles.findById("role-1"))
            .thenReturn(Optional.of(role))

        whenever(
            encoder.encode("very-secure-password"),
        ).thenReturn("hashed")

        whenever(users.save(any<User>()))
            .thenAnswer { it.arguments[0] as User }

        val result = service.create(
            email = "USER@example.com",
            password = "very-secure-password",
            displayName = "Fleet Manager",
            tenantId = "tenant-1",
            roleIds = setOf("role-1"),
        )

        assertEquals(
            "user@example.com",
            result.email,
        )
        assertEquals("hashed", result.passwordHash)
        assertEquals(1, result.roles.size)
    }

    @Test
    fun `rejects duplicate user`() {
        whenever(
            users.findByTenantIdAndEmail(
                "tenant-1",
                "user@example.com",
            ),
        ).thenReturn(
            Optional.of(
                User(
                    tenantId = "tenant-1",
                    email = "user@example.com",
                    passwordHash = "hash",
                    displayName = "Existing",
                ),
            ),
        )

        assertThrows(DuplicateUserException::class.java) {
            service.create(
                email = "USER@example.com",
                password = "very-secure-password",
                displayName = "New",
                tenantId = "tenant-1",
                roleIds = emptySet(),
            )
        }
    }
}