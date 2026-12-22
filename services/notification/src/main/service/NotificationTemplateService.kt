// TODO: Generate the complete implementation for this source file.


package com.aifleet.notification.service

import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import org.springframework.stereotype.Service

@Service
class NotificationTemplateService {

    fun title(type: NotificationType, priority: NotificationPriority): String =
        when (type) {
            NotificationType.FAILURE -> "Fleet charging failure"
            NotificationType.READINESS -> "Vehicle readiness update"
            NotificationType.SCHEDULE -> "Charging schedule update"
            NotificationType.CHARGING -> "Charging session update"
            NotificationType.SYSTEM -> "Fleet charging system notification"
        }.let { base ->
            if (priority == NotificationPriority.CRITICAL) {
                "CRITICAL: $base"
            } else {
                base
            }
        }

    fun body(type: NotificationType, payload: String): String {
        val normalized = payload
            .replace("\u0000", "")
            .trim()
            .take(9_000)

        return when (type) {
            NotificationType.FAILURE ->
                "A critical fleet charging event requires attention. Event details: $normalized"

            NotificationType.READINESS ->
                "Vehicle readiness information has changed. Event details: $normalized"

            NotificationType.SCHEDULE ->
                "A charging schedule has changed. Event details: $normalized"

            NotificationType.CHARGING ->
                "A charging session has changed. Event details: $normalized"

            NotificationType.SYSTEM ->
                "A fleet charging system event occurred. Event details: $normalized"
        }
    }
}