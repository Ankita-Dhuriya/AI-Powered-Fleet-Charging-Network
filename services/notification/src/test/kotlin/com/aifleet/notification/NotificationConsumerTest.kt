// TODO: Generate the complete implementation for this source file.


package com.aifleet.notification

import com.aifleet.notification.consumer.FailureNotificationConsumer
import com.aifleet.notification.service.NotificationService
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class NotificationConsumerTest {

    private val notificationService = mock<NotificationService>()

    @Test
    fun `failure consumer delegates event`() {
        val consumer = FailureNotificationConsumer(notificationService)
        val record = ConsumerRecord(
            "fleet.charging.failed",
            0,
            1L,
            "event-key",
            """{"tenantId":"550e8400-e29b-41d4-a716-446655440000"}"""
        )

        consumer.consume(record)

        verify(notificationService).processEvent(
            eventType = "FAILURE",
            eventTypeCategory = com.aifleet.notification.domain.NotificationType.FAILURE,
            priority = com.aifleet.notification.domain.NotificationPriority.CRITICAL,
            payload = record.value(),
            eventKey = record.key()
        )
    }
}