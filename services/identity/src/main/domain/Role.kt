// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.domain

import jakarta.persistence.*

@Entity
@Table(
    name = "roles",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_roles_tenant_name",
            columnNames = ["tenant_id", "name"],
        ),
    ],
)
class Role(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(nullable = false, length = 100)
    var name: String,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "role_permissions",
        joinColumns = [
            JoinColumn(name = "role_id"),
        ],
    )
    @Column(name = "permission", nullable = false)
    @Enumerated(EnumType.STRING)
    var permissions: MutableSet<Permission> =
        mutableSetOf(),
)