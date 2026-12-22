package com.aifleet.notification.consumer

import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import com.aifleet.notification.service.NotificationService
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class FailureNotificationConsumer(
    private val notificationService: NotificationService
) {

    @KafkaListener(
        topics = ["fleet.charging.failed", "station.unavailable", "forecasting.anomaly_detected"],
        groupId = "notification-service"
    )
    fun consume(record: ConsumerRecord<String, String>) {
        notificationService.processEvent(
            eventType = "FAILURE",
            eventTypeCategory = NotificationType.FAILURE,
            priority = NotificationPriority.CRITICAL,
            payload = record.value(),
            eventKey = record.key()
        )
    }
}