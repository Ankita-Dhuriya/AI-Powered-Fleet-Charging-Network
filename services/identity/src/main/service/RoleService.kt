// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.service

import com.aifleet.identity.domain.Permission
import com.aifleet.identity.domain.Role
import com.aifleet.identity.repository.RoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

class RoleNotFoundException(
    id: String,
) : RuntimeException("Role not found: $id")

class DuplicateRoleException(
    name: String,
) : RuntimeException("Role already exists: $name")

@Service
class RoleService(
    private val repository: RoleRepository,
) {

    fun list(): List<Role> =
        repository.findAll()

    @Transactional
    fun create(
        name: String,
        permissions: Set<String>,
        tenantId: String = "system",
    ): Role {
        val normalizedName = name.trim()

        if (
            repository.findByTenantIdAndName(
                tenantId,
                normalizedName,
            ).isPresent
        ) {
            throw DuplicateRoleException(normalizedName)
        }

        val resolvedPermissions = permissions.map {
            runCatching {
                Permission.valueOf(it.uppercase())
            }.getOrElse {
                throw IllegalArgumentException(
                    "Unknown permission: $it",
                )
            }
        }.toMutableSet()

        return repository.save(
            Role(
                tenantId = tenantId,
                name = normalizedName,
                permissions = resolvedPermissions,
            ),
        )
    }

    fun get(id: String): Role =
        repository.findById(id).orElseThrow {
            RoleNotFoundException(id)
        }
}