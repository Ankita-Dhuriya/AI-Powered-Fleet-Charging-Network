// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity

import com.aifleet.identity.domain.Permission
import com.aifleet.identity.domain.Role
import com.aifleet.identity.repository.RoleRepository
import com.aifleet.identity.service.DuplicateRoleException
import com.aifleet.identity.service.RoleService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.util.Optional

class RoleServiceTest {

    private val repository = mock<RoleRepository>()
    private val service = RoleService(repository)

    @Test
    fun `creates role with resolved permissions`() {
        whenever(
            repository.findByTenantIdAndName(
                "system",
                "OPERATIONS",
            ),
        ).thenReturn(Optional.empty())

        val expected = Role(
            id = "role-1",
            tenantId = "system",
            name = "OPERATIONS",
            permissions = mutableSetOf(
                Permission.FLEET_READ,
            ),
        )

        whenever(repository.save(any())).thenReturn(expected)

        val result = service.create(
            "OPERATIONS",
            setOf("FLEET_READ"),
        )

        assertEquals("OPERATIONS", result.name)
        assertEquals(
            setOf(Permission.FLEET_READ),
            result.permissions,
        )
    }

    @Test
    fun `rejects duplicate role`() {
        whenever(
            repository.findByTenantIdAndName(
                "system",
                "OPERATIONS",
            ),
        ).thenReturn(
            Optional.of(
                Role(
                    tenantId = "system",
                    name = "OPERATIONS",
                ),
            ),
        )

        assertThrows(DuplicateRoleException::class.java) {
            service.create(
                "OPERATIONS",
                emptySet(),
            )
        }
    }
}