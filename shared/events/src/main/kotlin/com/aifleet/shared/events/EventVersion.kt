// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.events

/**
 * Semantic version for an event contract.
 *
 * Event versions are intentionally represented independently from the
 * application version. A service can release a new implementation without
 * necessarily changing the wire contract.
 *
 * Versioning policy:
 *
 * MAJOR
 * - breaking change;
 * - incompatible payload change;
 * - removed/renamed required field.
 *
 * MINOR
 * - backward-compatible extension;
 * - optional field addition;
 * - additional metadata.
 *
 * PATCH
 * - documentation or non-contractual correction.
 */
data class EventVersion(
    val major: Int,
    val minor: Int = 0,
    val patch: Int = 0
) : Comparable<EventVersion> {

    init {
        require(major >= 1) {
            "Event major version must be greater than or equal to 1"
        }

        require(minor >= 0) {
            "Event minor version must not be negative"
        }

        require(patch >= 0) {
            "Event patch version must not be negative"
        }
    }

    override fun compareTo(other: EventVersion): Int =
        compareValuesBy(
            this,
            other,
            EventVersion::major,
            EventVersion::minor,
            EventVersion::patch
        )

    override fun toString(): String =
        "$major.$minor.$patch"

    /**
     * Returns the major-version representation used by the Batch 6 event
     * schemas, where eventVersion is currently represented as an integer.
     */
    fun majorVersion(): Int = major

    companion object {

        val V1: EventVersion = EventVersion(1, 0, 0)

        fun parse(value: String): EventVersion {
            val normalized = value.trim()

            require(normalized.isNotEmpty()) {
                "Event version must not be blank"
            }

            val parts = normalized.split('.')

            require(parts.size in 1..3) {
                "Event version must use MAJOR, MAJOR.MINOR, or MAJOR.MINOR.PATCH format"
            }

            val numbers = parts.mapIndexed { index, part ->
                require(part.isNotEmpty() && part.all(Char::isDigit)) {
                    "Invalid event version component at position ${index + 1}: $part"
                }

                part.toIntOrNull()
                    ?: throw IllegalArgumentException(
                        "Event version component is outside the supported integer range: $part"
                    )
            }

            return EventVersion(
                major = numbers[0],
                minor = numbers.getOrElse(1) { 0 },
                patch = numbers.getOrElse(2) { 0 }
            )
        }
    }
}