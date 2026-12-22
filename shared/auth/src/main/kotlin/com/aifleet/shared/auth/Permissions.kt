// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.auth

/**
 * Centralized role-to-permission policy.
 *
 * The mapping is intentionally immutable and evaluated in memory. Services
 * can use the resulting permission set when issuing JWTs while the
 * AuthorizationService remains responsible for enforcing those permissions.
 */
object Permissions {

    private val rolePermissions: Map<Role, Set<Permission>> = mapOf(
        Role.PLATFORM_ADMIN to Permission.entries.toSet(),

        Role.TENANT_ADMIN to setOf(
            Permission.TENANT_READ,
            Permission.TENANT_UPDATE,
            Permission.USER_READ,
            Permission.USER_CREATE,
            Permission.USER_UPDATE,
            Permission.USER_DELETE,
            Permission.FLEET_READ,
            Permission.FLEET_CREATE,
            Permission.FLEET_UPDATE,
            Permission.FLEET_DELETE,
            Permission.DEPOT_READ,
            Permission.DEPOT_CREATE,
            Permission.DEPOT_UPDATE,
            Permission.DEPOT_DELETE,
            Permission.VEHICLE_READ,
            Permission.VEHICLE_CREATE,
            Permission.VEHICLE_UPDATE,
            Permission.VEHICLE_DELETE,
            Permission.STATION_READ,
            Permission.STATION_CREATE,
            Permission.STATION_UPDATE,
            Permission.STATION_DELETE,
            Permission.CONNECTOR_READ,
            Permission.CONNECTOR_UPDATE,
            Permission.CHARGING_SESSION_READ,
            Permission.CHARGING_SESSION_CREATE,
            Permission.CHARGING_SESSION_UPDATE,
            Permission.CHARGING_SESSION_CANCEL,
            Permission.SCHEDULE_READ,
            Permission.SCHEDULE_CREATE,
            Permission.SCHEDULE_UPDATE,
            Permission.SCHEDULE_CANCEL,
            Permission.OPTIMIZATION_READ,
            Permission.OPTIMIZATION_EXECUTE,
            Permission.FORECAST_READ,
            Permission.FORECAST_EXECUTE,
            Permission.ENERGY_READ,
            Permission.ENERGY_UPDATE,
            Permission.NOTIFICATION_READ,
            Permission.NOTIFICATION_SEND,
            Permission.ANALYTICS_READ,
            Permission.AUDIT_READ
        ),

        Role.FLEET_MANAGER to setOf(
            Permission.TENANT_READ,
            Permission.FLEET_READ,
            Permission.FLEET_CREATE,
            Permission.FLEET_UPDATE,
            Permission.VEHICLE_READ,
            Permission.VEHICLE_CREATE,
            Permission.VEHICLE_UPDATE,
            Permission.DEPOT_READ,
            Permission.DEPOT_UPDATE,
            Permission.STATION_READ,
            Permission.CHARGING_SESSION_READ,
            Permission.CHARGING_SESSION_CREATE,
            Permission.CHARGING_SESSION_UPDATE,
            Permission.CHARGING_SESSION_CANCEL,
            Permission.SCHEDULE_READ,
            Permission.SCHEDULE_CREATE,
            Permission.SCHEDULE_UPDATE,
            Permission.SCHEDULE_CANCEL,
            Permission.OPTIMIZATION_READ,
            Permission.OPTIMIZATION_EXECUTE,
            Permission.FORECAST_READ,
            Permission.ANALYTICS_READ
        ),

        Role.OPERATIONS_MANAGER to setOf(
            Permission.TENANT_READ,
            Permission.FLEET_READ,
            Permission.DEPOT_READ,
            Permission.VEHICLE_READ,
            Permission.VEHICLE_UPDATE,
            Permission.STATION_READ,
            Permission.STATION_UPDATE,
            Permission.CONNECTOR_READ,
            Permission.CONNECTOR_UPDATE,
            Permission.CHARGING_SESSION_READ,
            Permission.CHARGING_SESSION_CREATE,
            Permission.CHARGING_SESSION_UPDATE,
            Permission.CHARGING_SESSION_CANCEL,
            Permission.SCHEDULE_READ,
            Permission.SCHEDULE_CREATE,
            Permission.SCHEDULE_UPDATE,
            Permission.SCHEDULE_CANCEL,
            Permission.OPTIMIZATION_READ,
            Permission.OPTIMIZATION_EXECUTE,
            Permission.NOTIFICATION_READ,
            Permission.NOTIFICATION_SEND,
            Permission.ANALYTICS_READ
        ),

        Role.DISPATCHER to setOf(
            Permission.FLEET_READ,
            Permission.DEPOT_READ,
            Permission.VEHICLE_READ,
            Permission.VEHICLE_UPDATE,
            Permission.STATION_READ,
            Permission.CONNECTOR_READ,
            Permission.CHARGING_SESSION_READ,
            Permission.CHARGING_SESSION_CREATE,
            Permission.CHARGING_SESSION_UPDATE,
            Permission.CHARGING_SESSION_CANCEL,
            Permission.SCHEDULE_READ,
            Permission.SCHEDULE_CREATE,
            Permission.SCHEDULE_UPDATE,
            Permission.SCHEDULE_CANCEL,
            Permission.OPTIMIZATION_READ,
            Permission.OPTIMIZATION_EXECUTE,
            Permission.NOTIFICATION_READ,
            Permission.NOTIFICATION_SEND
        ),

        Role.ANALYST to setOf(
            Permission.TENANT_READ,
            Permission.FLEET_READ,
            Permission.DEPOT_READ,
            Permission.VEHICLE_READ,
            Permission.STATION_READ,
            Permission.CONNECTOR_READ,
            Permission.CHARGING_SESSION_READ,
            Permission.SCHEDULE_READ,
            Permission.OPTIMIZATION_READ,
            Permission.FORECAST_READ,
            Permission.ENERGY_READ,
            Permission.NOTIFICATION_READ,
            Permission.ANALYTICS_READ,
            Permission.AUDIT_READ
        ),

        Role.DRIVER to setOf(
            Permission.VEHICLE_READ,
            Permission.VEHICLE_TELEMETRY_WRITE,
            Permission.CHARGING_SESSION_READ,
            Permission.CHARGING_SESSION_CREATE,
            Permission.CHARGING_SESSION_UPDATE,
            Permission.SCHEDULE_READ
        ),

        Role.SERVICE_ACCOUNT to setOf(
            Permission.VEHICLE_READ,
            Permission.VEHICLE_TELEMETRY_WRITE,
            Permission.STATION_READ,
            Permission.CONNECTOR_READ,
            Permission.CHARGING_SESSION_READ,
            Permission.CHARGING_SESSION_CREATE,
            Permission.CHARGING_SESSION_UPDATE,
            Permission.SCHEDULE_READ,
            Permission.OPTIMIZATION_READ,
            Permission.OPTIMIZATION_EXECUTE,
            Permission.FORECAST_READ,
            Permission.FORECAST_EXECUTE,
            Permission.ENERGY_READ,
            Permission.NOTIFICATION_SEND,
            Permission.ANALYTICS_READ
        )
    )

    /**
     * Returns the effective permissions for a set of roles.
     */
    fun forRoles(roles: Set<Role>): Set<Permission> =
        roles
            .flatMapTo(mutableSetOf()) { role ->
                rolePermissions[role].orEmpty()
            }
            .toSet()

    fun permissionsFor(role: Role): Set<Permission> =
        rolePermissions[role].orEmpty()

    fun hasPermission(
        roles: Set<Role>,
        permission: Permission
    ): Boolean =
        permission in forRoles(roles)

    fun requirePermission(
        roles: Set<Role>,
        permission: Permission
    ) {
        if (!hasPermission(roles, permission)) {
            throw AuthorizationException(
                "Roles do not grant permission '${permission.value}'"
            )
        }
    }
}