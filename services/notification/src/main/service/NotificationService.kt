// TODO: Generate the complete implementation for this source file.


package com.aifleet.notification.service

import com.aifleet.notification.domain.Notification
import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import com.aifleet.notification.sender.EmailSender
import com.aifleet.notification.sender.PushNotificationSender
import com.aifleet.notification.sender.SimulatedSmsSender
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID

@Service
class NotificationService(
    private val templateService: NotificationTemplateService,
    private val emailSender: EmailSender,
    private val pushSender: PushNotificationSender,
    private val smsSender: SimulatedSmsSender
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun processEvent(
        eventType: String,
        eventTypeCategory: NotificationType,
        priority: NotificationPriority,
        payload: String,
        eventKey: String?
    ) {
        val sourceEventId = parseUuid(eventKey)
            ?: deterministicUuid(eventType, payload)

        val tenantId = extractUuid(payload, "tenantId")
            ?: run {
                logger.warn(
                    "Ignoring notification event without tenantId eventType={} sourceEventId={}",
                    eventType,
                    sourceEventId
                )
                return
            }

        val correlationId = extractUuid(payload, "correlationId")
            ?: sourceEventId

        val notification = Notification(
            id = deterministicUuid("notification", sourceEventId.toString()),
            tenantId = tenantId,
            recipientId = extractUuid(payload, "recipientId"),
            type = eventTypeCategory,
            priority = priority,
            title = templateService.title(eventTypeCategory, priority),
            body = templateService.body(eventTypeCategory, payload),
            channel = selectChannel(priority),
            sourceEventId = sourceEventId,
            correlationId = correlationId
        )

        deliver(notification)
    }

    fun deliver(notification: Notification) {
        when (notification.channel) {
            Notification.Channel.EMAIL -> emailSender.send(notification)
            Notification.Channel.PUSH -> pushSender.send(notification)
            Notification.Channel.SMS -> smsSender.send(notification)
        }

        logger.info(
            "Notification delivered notificationId={} tenantId={} type={} priority={}",
            notification.id,
            notification.tenantId,
            notification.type,
            notification.priority
        )
    }

    private fun selectChannel(priority: NotificationPriority): Notification.Channel =
        when (priority) {
            NotificationPriority.CRITICAL -> Notification.Channel.SMS
            NotificationPriority.HIGH -> Notification.Channel.PUSH
            NotificationPriority.NORMAL,
            NotificationPriority.LOW -> Notification.Channel.EMAIL
        }

    private fun extractUuid(payload: String, field: String): UUID? =
        Regex("\"$field\"\\s*:\\s*\"([0-9a-fA-F-]{36})\"")
            .find(payload)
            ?.groupValues
            ?.getOrNull(1)
            ?.let { runCatching { UUID.fromString(it) }.getOrNull() }

    private fun parseUuid(value: String?): UUID? =
        value?.let { runCatching { UUID.fromString(it) }.getOrNull() }

    private fun deterministicUuid(vararg values: String): UUID {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(values.joinToString("|").toByteArray(StandardCharsets.UTF_8))

        return UUID.nameUUIDFromBytes(digest.copyOf(16))
    }
}