// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.service

import com.aifleet.identity.domain.User
import com.aifleet.identity.repository.RoleRepository
import com.aifleet.identity.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

class UserNotFoundException(
    id: String,
) : RuntimeException("User not found: $id")

class DuplicateUserException(
    email: String,
) : RuntimeException("User already exists: $email")

@Service
class UserService(
    private val userRepository: UserRepository,
    private val roleRepository: RoleRepository,
    private val passwordEncoder: PasswordEncoder,
) {

    @Transactional
    fun create(
        email: String,
        password: String,
        displayName: String,
        tenantId: String,
        roleIds: Set<String>,
    ): User {
        val normalizedEmail = email.trim().lowercase()

        if (
            userRepository.findByTenantIdAndEmail(
                tenantId,
                normalizedEmail,
            ).isPresent
        ) {
            throw DuplicateUserException(normalizedEmail)
        }

        require(password.length >= 12) {
            "Password must contain at least 12 characters."
        }

        val roles = roleIds.map {
            roleRepository.findById(it).orElseThrow {
                RoleNotFoundException(it)
            }
        }

        require(
            roles.all { role -> role.tenantId == tenantId },
        ) {
            "All roles must belong to the user's tenant."
        }

        return userRepository.save(
            User(
                tenantId = tenantId,
                email = normalizedEmail,
                passwordHash = passwordEncoder.encode(password),
                displayName = displayName.trim(),
                roles = roles.toMutableSet(),
            ),
        )
    }

    @Transactional(readOnly = true)
    fun get(id: String): User {
        return userRepository.findById(id).orElseThrow {
            UserNotFoundException(id)
        }
    }
}