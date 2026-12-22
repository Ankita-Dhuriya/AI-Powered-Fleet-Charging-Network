// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.errors

import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.FieldError
import org.springframework.web.ErrorResponseException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.time.Instant
import java.util.UUID

/**
 * Central Spring MVC exception boundary.
 *
 * Responsibilities:
 * - translate expected domain errors into stable HTTP responses;
 * - normalize Bean Validation failures;
 * - prevent sensitive internal exception messages from reaching clients;
 * - attach a correlation identifier to every error response;
 * - provide structured field-level validation information.
 *
 * This class intentionally does not expose stack traces, SQL messages,
 * downstream responses, filesystem paths or other internal implementation
 * details.
 */
@RestControllerAdvice
class GlobalExceptionHandler(
    private val correlationIdResolver: CorrelationIdResolver = DefaultCorrelationIdResolver()
) : ResponseEntityExceptionHandler() {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(DomainException::class)
    fun handleDomainException(
        exception: DomainException,
        request: HttpServletRequest
    ): ResponseEntity<ApiErrorResponse> {
        val status = statusFor(exception.errorCode)
        val correlationId = correlationIdResolver.resolve(request)

        logger.info(
            "Domain error: code={}, status={}, path={}, correlationId={}",
            exception.errorCode.value,
            status.value(),
            request.requestURI,
            correlationId
        )

        return response(
            status = status,
            errorCode = exception.errorCode,
            message = exception.message,
            correlationId = correlationId,
            path = request.requestURI,
            details = exception.details
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        exception: ConstraintViolationException,
        request: HttpServletRequest
    ): ResponseEntity<ApiErrorResponse> {
        val correlationId = correlationIdResolver.resolve(request)

        val fieldErrors = exception.constraintViolations
            .map {
                ValidationError(
                    field = it.propertyPath.toString(),
                    message = it.message,
                    rejectedValue = sanitizeRejectedValue(it.invalidValue)
                )
            }
            .sortedBy(ValidationError::field)

        return response(
            status = HttpStatus.UNPROCESSABLE_ENTITY,
            errorCode = ErrorCode.VALIDATION_FAILED,
            message = ErrorCode.VALIDATION_FAILED.defaultMessage,
            correlationId = correlationId,
            path = request.requestURI,
            validationErrors = fieldErrors
        )
    }

    override fun handleMethodArgumentNotValid(
        exception: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        val correlationId = correlationIdResolver.resolve(request)

        val validationErrors = exception.bindingResult
            .allErrors
            .map { error ->
                when (error) {
                    is FieldError -> ValidationError(
                        field = error.field,
                        message = error.defaultMessage
                            ?: "Invalid value",
                        rejectedValue = sanitizeRejectedValue(error.rejectedValue)
                    )

                    else -> ValidationError(
                        field = error.objectName,
                        message = error.defaultMessage
                            ?: "Invalid value"
                    )
                }
            }
            .sortedBy(ValidationError::field)

        val body = ApiErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.UNPROCESSABLE_ENTITY.value(),
            error = ErrorCode.VALIDATION_FAILED.value,
            message = ErrorCode.VALIDATION_FAILED.defaultMessage,
            correlationId = correlationId,
            path = extractPath(request),
            validationErrors = validationErrors
        )

        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_ENTITY)
            .headers(headers)
            .body(body)
    }

    override fun handleHttpMessageNotReadable(
        exception: HttpMessageNotReadableException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        val correlationId = correlationIdResolver.resolve(request)

        logger.debug(
            "Malformed request body: correlationId={}, cause={}",
            correlationId,
            exception.mostSpecificCause?.javaClass?.simpleName
        )

        val body = ApiErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.BAD_REQUEST.value(),
            error = ErrorCode.MALFORMED_REQUEST.value,
            message = ErrorCode.MALFORMED_REQUEST.defaultMessage,
            correlationId = correlationId,
            path = extractPath(request)
        )

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .headers(headers)
            .body(body)
    }

    override fun handleErrorResponseException(
        exception: ErrorResponseException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any> {
        val correlationId = correlationIdResolver.resolve(request)

        val resolvedStatus = HttpStatusCode.valueOf(status.value())

        val body = ApiErrorResponse(
            timestamp = Instant.now(),
            status = resolvedStatus.value(),
            error = errorCodeForStatus(resolvedStatus),
            message = publicMessageForStatus(resolvedStatus),
            correlationId = correlationId,
            path = extractPath(request)
        )

        return ResponseEntity
            .status(resolvedStatus)
            .headers(headers)
            .body(body)
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(
        exception: Exception,
        request: HttpServletRequest
    ): ResponseEntity<ApiErrorResponse> {
        val correlationId = correlationIdResolver.resolve(request)

        logger.error(
            "Unhandled application exception: path={}, correlationId={}",
            request.requestURI,
            correlationId,
            exception
        )

        return response(
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            errorCode = ErrorCode.INTERNAL_ERROR,
            message = ErrorCode.INTERNAL_ERROR.defaultMessage,
            correlationId = correlationId,
            path = request.requestURI
        )
    }

    private fun response(
        status: HttpStatus,
        errorCode: ErrorCode,
        message: String,
        correlationId: String,
        path: String,
        details: Map<String, Any?> = emptyMap(),
        validationErrors: List<ValidationError> = emptyList()
    ): ResponseEntity<ApiErrorResponse> {
        val body = ApiErrorResponse(
            timestamp = Instant.now(),
            status = status.value(),
            error = errorCode.value,
            message = message,
            correlationId = correlationId,
            path = path,
            details = details,
            validationErrors = validationErrors
        )

        return ResponseEntity
            .status(status)
            .body(body)
    }

    private fun statusFor(errorCode: ErrorCode): HttpStatus =
    when (errorCode) {
        ErrorCode.UNAUTHENTICATED,
        ErrorCode.INVALID_TOKEN ->
            HttpStatus.UNAUTHORIZED

        ErrorCode.FORBIDDEN,
        ErrorCode.TENANT_ACCESS_DENIED ->
            HttpStatus.FORBIDDEN

        ErrorCode.RESOURCE_NOT_FOUND,
        ErrorCode.VEHICLE_NOT_FOUND,
        ErrorCode.FLEET_NOT_FOUND,
        ErrorCode.DEPOT_NOT_FOUND,
        ErrorCode.STATION_NOT_FOUND,
        ErrorCode.CONNECTOR_NOT_FOUND,
        ErrorCode.CHARGING_SESSION_NOT_FOUND,
        ErrorCode.CHARGING_REQUIREMENT_NOT_FOUND,
        ErrorCode.SCHEDULE_NOT_FOUND,
        ErrorCode.FORECAST_NOT_FOUND ->
            HttpStatus.NOT_FOUND

        ErrorCode.RESOURCE_ALREADY_EXISTS,
        ErrorCode.CONFLICT,
        ErrorCode.OPTIMISTIC_LOCK_CONFLICT,
        ErrorCode.IDEMPOTENCY_CONFLICT,
        ErrorCode.CHARGING_SESSION_CONFLICT,
        ErrorCode.SCHEDULE_CONFLICT,
        ErrorCode.CONNECTOR_UNAVAILABLE ->
            HttpStatus.CONFLICT

        ErrorCode.VALIDATION_FAILED,
        ErrorCode.INVALID_REQUEST,
        ErrorCode.MALFORMED_REQUEST ->
            HttpStatus.UNPROCESSABLE_ENTITY

        ErrorCode.RATE_LIMIT_EXCEEDED ->
            HttpStatus.TOO_MANY_REQUESTS

        ErrorCode.DEPENDENCY_UNAVAILABLE,
        ErrorCode.DATABASE_UNAVAILABLE,
        ErrorCode.MESSAGE_BROKER_UNAVAILABLE,
        ErrorCode.MODEL_UNAVAILABLE,
        ErrorCode.SERVICE_UNAVAILABLE ->
            HttpStatus.SERVICE_UNAVAILABLE

        ErrorCode.UNSUPPORTED_OPERATION ->
            HttpStatus.NOT_IMPLEMENTED

        ErrorCode.OPTIMIZATION_FAILED,
        ErrorCode.OPTIMIZATION_INFEASIBLE,
        ErrorCode.INTERNAL_ERROR ->
            HttpStatus.INTERNAL_SERVER_ERROR
    }

    private fun errorCodeForStatus(status: HttpStatusCode): String =
        when (status.value()) {
            400 -> ErrorCode.INVALID_REQUEST.value
            401 -> ErrorCode.UNAUTHENTICATED.value
            403 -> ErrorCode.FORBIDDEN.value
            404 -> ErrorCode.RESOURCE_NOT_FOUND.value
            409 -> ErrorCode.CONFLICT.value
            422 -> ErrorCode.VALIDATION_FAILED.value
            429 -> ErrorCode.RATE_LIMIT_EXCEEDED.value
            in 500..599 -> ErrorCode.INTERNAL_ERROR.value
            else -> ErrorCode.INVALID_REQUEST.value
        }

    private fun publicMessageForStatus(status: HttpStatusCode): String =
        when (status.value()) {
            400 -> ErrorCode.INVALID_REQUEST.defaultMessage
            401 -> ErrorCode.UNAUTHENTICATED.defaultMessage
            403 -> ErrorCode.FORBIDDEN.defaultMessage
            404 -> ErrorCode.RESOURCE_NOT_FOUND.defaultMessage
            409 -> ErrorCode.CONFLICT.defaultMessage
            422 -> ErrorCode.VALIDATION_FAILED.defaultMessage
            429 -> ErrorCode.RATE_LIMIT_EXCEEDED.defaultMessage
            in 500..599 -> ErrorCode.INTERNAL_ERROR.defaultMessage
            else -> ErrorCode.INVALID_REQUEST.defaultMessage
        }

    private fun extractPath(request: WebRequest): String =
        request.getDescription(false)
            .removePrefix("uri=")

    private fun sanitizeRejectedValue(value: Any?): Any? =
        when (value) {
            null -> null

            is String ->
                if (value.length > MAX_REJECTED_STRING_LENGTH) {
                    value.take(MAX_REJECTED_STRING_LENGTH) + "..."
                } else {
                    value
                }

            is Number,
            is Boolean -> value

            else -> null
        }

    companion object {
        private const val MAX_REJECTED_STRING_LENGTH = 100
    }
}

/**
 * Stable API error representation.
 *
 * `details` is intended for non-sensitive structured metadata. Validation
 * failures are represented separately so clients can reliably bind errors to
 * form fields.
 */
data class ApiErrorResponse(
    val timestamp: Instant,
    val status: Int,
    val error: String,
    val message: String,
    val correlationId: String,
    val path: String,
    val details: Map<String, Any?> = emptyMap(),
    val validationErrors: List<ValidationError> = emptyList()
)

data class ValidationError(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null
)

/**
 * Abstraction makes correlation-ID behavior independently testable and lets
 * services integrate their tracing implementation without changing the
 * exception handler.
 */
fun interface CorrelationIdResolver {
    fun resolve(request: HttpServletRequest): String

    fun resolve(request: WebRequest): String =
        request.getHeader(CORRELATION_ID_HEADER)
            ?.takeIf(String::isNotBlank)
            ?: UUID.randomUUID().toString()

    companion object {
        const val CORRELATION_ID_HEADER = "X-Correlation-ID"
    }
}

class DefaultCorrelationIdResolver : CorrelationIdResolver {

    override fun resolve(request: HttpServletRequest): String =
        request.getHeader(CorrelationIdResolver.CORRELATION_ID_HEADER)
            ?.trim()
            ?.takeIf { it.length <= 128 && it.isNotEmpty() }
            ?: UUID.randomUUID().toString()
}