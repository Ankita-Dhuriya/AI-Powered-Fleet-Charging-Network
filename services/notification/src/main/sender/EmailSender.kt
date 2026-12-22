package com.aifleet.notification.sender

import com.aifleet.notification.domain.Notification
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class EmailSender {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun send(notification: Notification): DeliveryResult {
        require(notification.channel == Notification.Channel.EMAIL) {
            "EmailSender received non-email notification"
        }

        logger.info(
            "Sending email notification notificationId={} tenantId={} priority={}",
            notification.id,
            notification.tenantId,
            notification.priority
        )

        /*
         * SMTP/provider integration is intentionally isolated behind this class.
         * Production deployments can replace the transport implementation without
         * changing notification orchestration.
         */
        return DeliveryResult.accepted(notification.id)
    }
}

data class DeliveryResult(
    val notificationId: java.util.UUID,
    val accepted: Boolean
) {
    companion object {
        fun accepted(id: java.util.UUID) = DeliveryResult(id, true)
        fun rejected(id: java.util.UUID) = DeliveryResult(id, false)
    }
}