// TODO: Generate the complete implementation for this source file.


package com.aifleet.state

import com.aifleet.state.domain.VehicleState
import com.aifleet.state.redis.VehicleStateRedisRepository
import com.aifleet.state.service.VehicleStateService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals

class VehicleStateServiceTest {

    @Test
    fun `newer state replaces existing state`() {
        val repository = mock<VehicleStateRedisRepository>()
        val tenant = UUID.randomUUID()
        val vehicle = UUID.randomUUID()

        val old = VehicleState(
            tenant, vehicle, Instant.parse("2026-01-01T00:00:00Z"),
            null, null, null, null, null, null, UUID.randomUUID()
        )
        val newer = old.copy(
            timestamp = Instant.parse("2026-01-01T00:01:00Z")
        )

        whenever(repository.find(tenant, vehicle)).thenReturn(old)

        val service = VehicleStateService(repository)

        assertEquals(
            VehicleStateService.ProjectionResult.UPDATED,
            service.project(newer)
        )

        verify(repository).save(newer)
    }

    @Test
    fun `stale state does not overwrite current state`() {
        val repository = mock<VehicleStateRedisRepository>()
        val tenant = UUID.randomUUID()
        val vehicle = UUID.randomUUID()

        val current = VehicleState(
            tenant, vehicle, Instant.parse("2026-01-01T00:01:00Z"),
            null, null, null, null, null, null, UUID.randomUUID()
        )
        val stale = current.copy(
            timestamp = Instant.parse("2026-01-01T00:00:00Z")
        )

        whenever(repository.find(tenant, vehicle)).thenReturn(current)

        assertEquals(
            VehicleStateService.ProjectionResult.STALE,
            VehicleStateService(repository).project(stale)
        )

        verify(repository, never()).save(any())
    }
}