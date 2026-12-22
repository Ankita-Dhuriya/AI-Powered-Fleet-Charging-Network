package com.aifleet.notification.consumer

import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import com.aifleet.notification.service.NotificationService
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class ScheduleNotificationConsumer(
    private val notificationService: NotificationService
) {

    @KafkaListener(
        topics = [
            "optimization.schedule.created",
            "optimization.schedule.updated",
            "optimization.schedule.cancelled"
        ],
        groupId = "notification-service"
    )
    fun consume(record: ConsumerRecord<String, String>) {
        notificationService.processEvent(
            eventType = "SCHEDULE",
            eventTypeCategory = NotificationType.SCHEDULE,
            priority = NotificationPriority.NORMAL,
            payload = record.value(),
            eventKey = record.key()
        )
    }
}