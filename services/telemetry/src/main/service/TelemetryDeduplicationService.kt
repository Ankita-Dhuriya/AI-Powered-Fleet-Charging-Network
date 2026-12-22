package com.aifleet.telemetry.service

import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class TelemetryDeduplicationService {
    private val seenEvents = ConcurrentHashMap<UUID, Long>()

    fun isDuplicate(eventId: UUID): Boolean =
        seenEvents.putIfAbsent(eventId, System.currentTimeMillis()) != null

    fun markIfNew(eventId: UUID): Boolean =
        !isDuplicate(eventId)

    fun size(): Int = seenEvents.size

    fun clear() {
        seenEvents.clear()
    }
}