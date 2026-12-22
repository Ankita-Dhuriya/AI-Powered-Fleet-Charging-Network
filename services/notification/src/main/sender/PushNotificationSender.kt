// TODO: Generate the complete implementation for this source file.

package com.aifleet.notification.sender

import com.aifleet.notification.domain.Notification
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class PushNotificationSender {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun send(notification: Notification): DeliveryResult {
        require(notification.channel == Notification.Channel.PUSH) {
            "PushNotificationSender received non-push notification"
        }

        logger.info(
            "Sending push notification notificationId={} tenantId={} priority={}",
            notification.id,
            notification.tenantId,
            notification.priority
        )

        return DeliveryResult.accepted(notification.id)
    }
}