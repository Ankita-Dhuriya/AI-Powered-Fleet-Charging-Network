// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.domain

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(
    name = "users",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_users_tenant_email",
            columnNames = ["tenant_id", "email"],
        ),
    ],
)
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(nullable = false, length = 320)
    var email: String,

    @Column(name = "password_hash", nullable = false)
    var passwordHash: String,

    @Column(name = "display_name", nullable = false)
    var displayName: String,

    @Column(nullable = false)
    var enabled: Boolean = true,

    @Column(name = "failed_login_attempts", nullable = false)
    var failedLoginAttempts: Int = 0,

    @Column(name = "locked_until")
    var lockedUntil: Instant? = null,

    @Column(name = "last_login_at")
    var lastLoginAt: Instant? = null,

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = [
            JoinColumn(name = "user_id"),
        ],
        inverseJoinColumns = [
            JoinColumn(name = "role_id"),
        ],
    )
    var roles: MutableSet<Role> = mutableSetOf(),
)