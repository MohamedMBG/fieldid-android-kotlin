package com.mohamedmbg.fieldid.data.remote

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeIdentityRemoteTest {
    private val dto = EnrollmentDto("id-1", 0, "FIELD-1", "Demo Nova", null, "PASSPORT", "DEMO-1")

    @Test fun replayedPushIsIdempotent() = runTest {
        val remote = FakeIdentityRemote(latencyMs = 0)
        assertEquals(PushResult.Accepted(1), remote.push(dto))
        assertEquals(PushResult.Accepted(1), remote.push(dto)) // lost response, retried
    }

    @Test fun staleBaseRevisionConflicts() = runTest {
        val remote = FakeIdentityRemote(latencyMs = 0)
        remote.push(dto)
        remote.push(dto.copy(baseRevision = 1)) // server now at revision 2
        // A device still based on revision 0 is stale (resending base 1 would be a replay).
        assertEquals(PushResult.Conflict(2), remote.push(dto))
    }

    @Test fun changedPayloadWithAnAlreadyAppliedBaseIsAConflict() = runTest {
        val remote = FakeIdentityRemote(latencyMs = 0)
        remote.push(dto)
        assertEquals(PushResult.Conflict(1), remote.push(dto.copy(fullName = "Demo Comet")))
    }
}
