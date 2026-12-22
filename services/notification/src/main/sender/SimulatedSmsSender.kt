// TODO: Generate the complete implementation for this source file.


package com.aifleet.notification.sender

import com.aifleet.notification.domain.Notification
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * Local/non-production SMS transport.
 *
 * No actual SMS is sent. The implementation intentionally provides a transport
 * seam for Twilio/SNS/etc. without coupling the domain service to a vendor.
 */
@Component
class SimulatedSmsSender {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun send(notification: Notification): DeliveryResult {
        require(notification.channel == Notification.Channel.SMS) {
            "SimulatedSmsSender received non-SMS notification"
        }

        logger.info(
            "SIMULATED_SMS notificationId={} tenantId={} priority={} recipient={}",
            notification.id,
            notification.tenantId,
            notification.priority,
            notification.recipientId
        )

        return DeliveryResult.accepted(notification.id)
    }
}