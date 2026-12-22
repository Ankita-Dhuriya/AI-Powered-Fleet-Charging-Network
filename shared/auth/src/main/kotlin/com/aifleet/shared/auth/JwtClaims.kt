// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.auth

import java.time.Instant
import java.util.UUID

/**
 * Immutable, validated representation of the JWT claims consumed by
 * application services.
 *
 * The raw JWT is deliberately not exposed from this object. Services should
 * depend on validated claims rather than parsing token strings themselves.
 */
data class JwtClaims(
    val subject: String,
    val tenantId: UUID,
    val roles: Set<Role>,
    val permissions: Set<Permission>,
    val scopes: Set<AuthScope>,
    val issuedAt: Instant,
    val expiresAt: Instant,
    val tokenId: String? = null
) {

    init {
        require(subject.isNotBlank()) {
            "JWT subject must not be blank"
        }

        require(expiresAt.isAfter(issuedAt)) {
            "JWT expiration must be after issuance"
        }
    }

    fun hasRole(role: Role): Boolean =
        role in roles

    fun hasAnyRole(requiredRoles: Set<Role>): Boolean =
        requiredRoles.any(::hasRole)

    fun hasAllRoles(requiredRoles: Set<Role>): Boolean =
        requiredRoles.all(::hasRole)

    fun hasPermission(permission: Permission): Boolean =
        permission in permissions || Permission.ADMIN_ALL in permissions

    fun hasAnyPermission(requiredPermissions: Set<Permission>): Boolean =
        requiredPermissions.any(::hasPermission)

    fun hasAllPermissions(requiredPermissions: Set<Permission>): Boolean =
        requiredPermissions.all(::hasPermission)

    fun hasScope(scope: AuthScope): Boolean =
        scope in scopes

    fun isExpired(now: Instant = Instant.now()): Boolean =
        !expiresAt.isAfter(now)

    fun isValidAt(now: Instant = Instant.now()): Boolean =
        issuedAt <= now && expiresAt.isAfter(now)
}

/**
 * Application roles.
 *
 * The role-to-permission mapping belongs in the authorization layer rather
 * than inside JWT parsing. This keeps token validation independent of
 * authorization policy.
 */
enum class Role(val value: String) {
    PLATFORM_ADMIN("platform_admin"),
    TENANT_ADMIN("tenant_admin"),
    FLEET_MANAGER("fleet_manager"),
    OPERATIONS_MANAGER("operations_manager"),
    DISPATCHER("dispatcher"),
    ANALYST("analyst"),
    DRIVER("driver"),
    SERVICE_ACCOUNT("service_account")
}

/**
 * Fine-grained authorization capabilities.
 *
 * Values intentionally follow resource:action semantics so they can be used
 * consistently by HTTP, gRPC, messaging and scheduled workloads.
 */
enum class Permission(val value: String) {
    ADMIN_ALL("admin:*"),

    TENANT_READ("tenant:read"),
    TENANT_UPDATE("tenant:update"),

    USER_READ("user:read"),
    USER_CREATE("user:create"),
    USER_UPDATE("user:update"),
    USER_DELETE("user:delete"),

    FLEET_READ("fleet:read"),
    FLEET_CREATE("fleet:create"),
    FLEET_UPDATE("fleet:update"),
    FLEET_DELETE("fleet:delete"),

    DEPOT_READ("depot:read"),
    DEPOT_CREATE("depot:create"),
    DEPOT_UPDATE("depot:update"),
    DEPOT_DELETE("depot:delete"),

    VEHICLE_READ("vehicle:read"),
    VEHICLE_CREATE("vehicle:create"),
    VEHICLE_UPDATE("vehicle:update"),
    VEHICLE_DELETE("vehicle:delete"),

    VEHICLE_TELEMETRY_WRITE("vehicle:telemetry:write"),

    STATION_READ("station:read"),
    STATION_CREATE("station:create"),
    STATION_UPDATE("station:update"),
    STATION_DELETE("station:delete"),

    CONNECTOR_READ("connector:read"),
    CONNECTOR_UPDATE("connector:update"),

    CHARGING_SESSION_READ("charging_session:read"),
    CHARGING_SESSION_CREATE("charging_session:create"),
    CHARGING_SESSION_UPDATE("charging_session:update"),
    CHARGING_SESSION_CANCEL("charging_session:cancel"),

    SCHEDULE_READ("schedule:read"),
    SCHEDULE_CREATE("schedule:create"),
    SCHEDULE_UPDATE("schedule:update"),
    SCHEDULE_CANCEL("schedule:cancel"),

    OPTIMIZATION_READ("optimization:read"),
    OPTIMIZATION_EXECUTE("optimization:execute"),

    FORECAST_READ("forecast:read"),
    FORECAST_EXECUTE("forecast:execute"),

    ENERGY_READ("energy:read"),
    ENERGY_UPDATE("energy:update"),

    NOTIFICATION_READ("notification:read"),
    NOTIFICATION_SEND("notification:send"),

    ANALYTICS_READ("analytics:read"),

    AUDIT_READ("audit:read")
}