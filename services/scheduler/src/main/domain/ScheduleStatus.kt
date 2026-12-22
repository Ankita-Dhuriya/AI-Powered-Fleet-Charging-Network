package com.aifleet.scheduler.domain

enum class ScheduleStatus {
    DRAFT,
    OPTIMIZING,
    ACTIVE,
    SUPERSEDED,
    CANCELLED,
    FAILED
}