package com.aifleet.notification.consumer

import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import com.aifleet.notification.service.NotificationService
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class ReadinessNotificationConsumer(
    private val notificationService: NotificationService
) {

    @KafkaListener(
        topics = ["vehicle.state.updated"],
        groupId = "notification-service"
    )
    fun consume(record: ConsumerRecord<String, String>) {
        notificationService.processEvent(
            eventType = "READINESS",
            eventTypeCategory = NotificationType.READINESS,
            priority = NotificationPriority.HIGH,
            payload = record.value(),
            eventKey = record.key()
        )
    }
}