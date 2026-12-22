// TODO: Generate the complete implementation for this source file.

package com.aifleet.fleet.domain

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "fleets")
class Fleet(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(length = 500)
    var description: String? = null,

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    var status: Status = Status.ACTIVE,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    enum class Status {
        ACTIVE,
        SUSPENDED,
        ARCHIVED,
    }

    @PreUpdate
    fun touch() {
        updatedAt = Instant.now()
    }
}