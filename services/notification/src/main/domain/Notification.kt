package com.aifleet.notification.domain

import java.time.Instant
import java.util.UUID

data class Notification(
    val id: UUID,
    val tenantId: UUID,
    val recipientId: UUID?,
    val type: NotificationType,
    val priority: NotificationPriority,
    val title: String,
    val body: String,
    val channel: Channel,
    val sourceEventId: UUID,
    val correlationId: UUID,
    val createdAt: Instant = Instant.now(),
    val metadata: Map<String, String> = emptyMap()
) {
    init {
        require(title.isNotBlank()) { "Notification title must not be blank" }
        require(body.isNotBlank()) { "Notification body must not be blank" }
        require(title.length <= 200) { "Notification title exceeds 200 characters" }
        require(body.length <= 10_000) { "Notification body exceeds 10,000 characters" }
    }

    enum class Channel {
        EMAIL,
        PUSH,
        SMS
    }
}