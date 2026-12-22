// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.logging

/**
 * Removes or masks fields that must never be written to application logs.
 *
 * This is defense-in-depth. Callers should still avoid constructing sensitive
 * log messages in the first place.
 */
object SensitiveDataFilter {

    private val sensitiveKeys = setOf(
        "authorization",
        "access_token",
        "refresh_token",
        "id_token",
        "password",
        "passwd",
        "secret",
        "client_secret",
        "api_key",
        "apikey",
        "private_key",
        "credit_card",
        "card_number",
        "cvv",
        "otp",
        "cookie",
        "set-cookie"
    )

    fun filter(
        fields: Map<String, Any?>
    ): Map<String, Any?> =
        fields.mapValues { (key, value) ->
            if (isSensitiveKey(key)) MASKED_VALUE else sanitizeValue(value)
        }

    fun isSensitiveKey(key: String): Boolean =
        key.lowercase().replace("-", "_") in sensitiveKeys

    private fun sanitizeValue(value: Any?): Any? =
        when (value) {
            is String -> {
                if (value.length > MAX_STRING_LENGTH) {
                    value.take(MAX_STRING_LENGTH) + "..."
                } else {
                    value
                }
            }

            is Map<*, *> -> {
                value.entries.associate { entry ->
                    val key = entry.key?.toString() ?: "null"
                    key to if (isSensitiveKey(key)) {
                        MASKED_VALUE
                    } else {
                        sanitizeValue(entry.value)
                    }
                }
            }

            is Collection<*> ->
                value.take(MAX_COLLECTION_ELEMENTS).map(::sanitizeValue)

            else -> value
        }

    private const val MASKED_VALUE = "[REDACTED]"
    private const val MAX_STRING_LENGTH = 4_096
    private const val MAX_COLLECTION_ELEMENTS = 100
}