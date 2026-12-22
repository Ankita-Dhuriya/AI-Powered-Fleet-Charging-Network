// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.errors

/**
 * Stable machine-readable application error identifiers.
 *
 * These values form part of the public API contract. Once released, values
 * must not be renamed or repurposed. New error conditions should receive new
 * codes instead.
 */
enum class ErrorCode(
    val value: String,
    val defaultMessage: String
) {

    // Generic request errors
    INVALID_REQUEST(
        "INVALID_REQUEST",
        "The request is invalid."
    ),

    VALIDATION_FAILED(
        "VALIDATION_FAILED",
        "One or more request fields are invalid."
    ),

    MALFORMED_REQUEST(
        "MALFORMED_REQUEST",
        "The request could not be parsed."
    ),

    UNSUPPORTED_OPERATION(
        "UNSUPPORTED_OPERATION",
        "The requested operation is not supported."
    ),

    // Resource lifecycle
    RESOURCE_NOT_FOUND(
        "RESOURCE_NOT_FOUND",
        "The requested resource was not found."
    ),

    RESOURCE_ALREADY_EXISTS(
        "RESOURCE_ALREADY_EXISTS",
        "The requested resource already exists."
    ),

    CONFLICT(
        "CONFLICT",
        "The requested operation conflicts with the current resource state."
    ),

    OPTIMISTIC_LOCK_CONFLICT(
        "OPTIMISTIC_LOCK_CONFLICT",
        "The resource was modified by another request."
    ),

    IDEMPOTENCY_CONFLICT(
        "IDEMPOTENCY_CONFLICT",
        "The idempotency key has already been used with a different request."
    ),

    // Authentication / authorization
    UNAUTHENTICATED(
        "UNAUTHENTICATED",
        "Authentication is required."
    ),

    INVALID_TOKEN(
        "INVALID_TOKEN",
        "The authentication token is invalid or expired."
    ),

    FORBIDDEN(
        "FORBIDDEN",
        "You are not authorized to perform this operation."
    ),

    TENANT_ACCESS_DENIED(
        "TENANT_ACCESS_DENIED",
        "The requested resource does not belong to the current tenant."
    ),

    // Fleet domain
    VEHICLE_NOT_FOUND(
        "VEHICLE_NOT_FOUND",
        "The requested vehicle was not found."
    ),

    FLEET_NOT_FOUND(
        "FLEET_NOT_FOUND",
        "The requested fleet was not found."
    ),

    DEPOT_NOT_FOUND(
        "DEPOT_NOT_FOUND",
        "The requested depot was not found."
    ),

    STATION_NOT_FOUND(
        "STATION_NOT_FOUND",
        "The requested charging station was not found."
    ),

    CONNECTOR_NOT_FOUND(
        "CONNECTOR_NOT_FOUND",
        "The requested connector was not found."
    ),

    // Charging domain
    CHARGING_SESSION_NOT_FOUND(
        "CHARGING_SESSION_NOT_FOUND",
        "The requested charging session was not found."
    ),

    CHARGING_SESSION_CONFLICT(
        "CHARGING_SESSION_CONFLICT",
        "The charging session conflicts with the current charging state."
    ),

    CONNECTOR_UNAVAILABLE(
        "CONNECTOR_UNAVAILABLE",
        "The selected charging connector is unavailable."
    ),

    CHARGING_REQUIREMENT_NOT_FOUND(
        "CHARGING_REQUIREMENT_NOT_FOUND",
        "The requested charging requirement was not found."
    ),

    // Scheduling / optimization
    SCHEDULE_NOT_FOUND(
        "SCHEDULE_NOT_FOUND",
        "The requested schedule was not found."
    ),

    SCHEDULE_CONFLICT(
        "SCHEDULE_CONFLICT",
        "The requested schedule conflicts with an existing assignment."
    ),

    OPTIMIZATION_FAILED(
        "OPTIMIZATION_FAILED",
        "The optimization request could not produce a valid result."
    ),

    OPTIMIZATION_INFEASIBLE(
        "OPTIMIZATION_INFEASIBLE",
        "No feasible optimization solution could be found."
    ),

    // Forecasting / ML
    FORECAST_NOT_FOUND(
        "FORECAST_NOT_FOUND",
        "The requested forecast was not found."
    ),

    MODEL_UNAVAILABLE(
        "MODEL_UNAVAILABLE",
        "The required machine-learning model is unavailable."
    ),

    // Infrastructure / dependency errors
    DEPENDENCY_UNAVAILABLE(
        "DEPENDENCY_UNAVAILABLE",
        "A required downstream dependency is unavailable."
    ),

    DATABASE_UNAVAILABLE(
        "DATABASE_UNAVAILABLE",
        "The database is temporarily unavailable."
    ),

    MESSAGE_BROKER_UNAVAILABLE(
        "MESSAGE_BROKER_UNAVAILABLE",
        "The messaging infrastructure is temporarily unavailable."
    ),

    RATE_LIMIT_EXCEEDED(
        "RATE_LIMIT_EXCEEDED",
        "Too many requests were received."
    ),

    SERVICE_UNAVAILABLE(
        "SERVICE_UNAVAILABLE",
        "The service is temporarily unavailable."
    ),

    INTERNAL_ERROR(
        "INTERNAL_ERROR",
        "An unexpected internal error occurred."
    );

    override fun toString(): String = value
}