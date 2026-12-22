// TODO: Generate the complete implementation for this source file.


package com.aifleet.notification

import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import com.aifleet.notification.sender.EmailSender
import com.aifleet.notification.sender.PushNotificationSender
import com.aifleet.notification.sender.SimulatedSmsSender
import com.aifleet.notification.service.NotificationService
import com.aifleet.notification.service.NotificationTemplateService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.argThat

class NotificationServiceTest {

    private val templateService = NotificationTemplateService()
    private val email = mock<EmailSender>()
    private val push = mock<PushNotificationSender>()
    private val sms = mock<SimulatedSmsSender>()

    private val service = NotificationService(
        templateService,
        email,
        push,
        sms
    )

    @Test
    fun `critical notification uses sms`() {
        service.processEvent(
            eventType = "FAILURE",
            eventTypeCategory = NotificationType.FAILURE,
            priority = NotificationPriority.CRITICAL,
            payload = """
                {
                  "tenantId":"550e8400-e29b-41d4-a716-446655440000",
                  "correlationId":"550e8400-e29b-41d4-a716-446655440001"
                }
            """.trimIndent(),
            eventKey = "550e8400-e29b-41d4-a716-446655440002"
        )

        verify(sms).send(argThat { priority == NotificationPriority.CRITICAL })
    }
}