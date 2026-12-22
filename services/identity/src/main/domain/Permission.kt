// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.domain

enum class Permission {
    ADMIN_ALL,

    TENANT_READ,
    TENANT_WRITE,

    USER_READ,
    USER_WRITE,

    FLEET_READ,
    FLEET_WRITE,

    VEHICLE_READ,
    VEHICLE_WRITE,

    STATION_READ,
    STATION_WRITE,

    CHARGING_SESSION_READ,
    CHARGING_SESSION_WRITE,

    SCHEDULE_READ,
    SCHEDULE_WRITE,

    OPTIMIZATION_READ,
    OPTIMIZATION_WRITE,

    ANALYTICS_READ,
    AUDIT_READ,
}