// TODO: Generate the complete implementation for this source file.


package com.aifleet.notification

import com.aifleet.notification.domain.NotificationPriority
import com.aifleet.notification.domain.NotificationType
import com.aifleet.notification.service.NotificationTemplateService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class NotificationTemplateServiceTest {

    private val service = NotificationTemplateService()

    @Test
    fun `critical failure title contains critical marker`() {
        val title = service.title(
            NotificationType.FAILURE,
            NotificationPriority.CRITICAL
        )

        assertThat(title).startsWith("CRITICAL:")
    }

    @Test
    fun `body is bounded`() {
        val body = service.body(
            NotificationType.SCHEDULE,
            "x".repeat(20_000)
        )

        assertThat(body.length).isLessThanOrEqualTo(9_100)
    }
}