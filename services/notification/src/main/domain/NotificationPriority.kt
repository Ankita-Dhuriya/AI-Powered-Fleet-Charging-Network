package com.aifleet.notification.domain

enum class NotificationPriority {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL;

    companion object {
        fun from(value: String?): NotificationPriority =
            value?.trim()?.uppercase()?.let {
                entries.firstOrNull { priority -> priority.name == it }
            } ?: NORMAL
    }
}