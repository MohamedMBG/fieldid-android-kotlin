package com.mohamedmbg.fieldid.data.remote

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

enum class RemoteMode { ONLINE, OFFLINE, SERVER_ERROR, CONFLICT }

/**
 * Deterministic in-memory server for the demo. The repository serializes calls, so the map needs no lock.
 * shortcut: state is lost when the app process dies; a real backend replaces this class.
 */
class FakeIdentityRemote(private val latencyMs: Long = 600) : IdentityRemoteDataSource {
    val mode = MutableStateFlow(RemoteMode.ONLINE)

    private data class Applied(val baseRevision: Long, val revision: Long)
    private val store = mutableMapOf<String, Applied>()

    override suspend fun push(record: EnrollmentDto): PushResult {
        delay(latencyMs)
        return when (mode.value) {
            RemoteMode.OFFLINE -> PushResult.Unavailable("No connection")
            RemoteMode.SERVER_ERROR -> PushResult.Unavailable("Demo server error")
            RemoteMode.CONFLICT -> {
                // Simulates another device changing this record after our base revision.
                val newer = maxOf(store[record.id]?.revision ?: 0, record.baseRevision) + 1
                store[record.id] = Applied(baseRevision = -1, revision = newer)
                PushResult.Conflict(newer)
            }
            RemoteMode.ONLINE -> apply(record)
        }
    }

    private fun apply(record: EnrollmentDto): PushResult {
        val existing = store[record.id]
        return when {
            existing == null || existing.revision == record.baseRevision -> {
                val revision = record.baseRevision + 1
                store[record.id] = Applied(record.baseRevision, revision)
                PushResult.Accepted(revision)
            }
            // Same request replayed after a lost response: answer again, change nothing.
            existing.baseRevision == record.baseRevision -> PushResult.Accepted(existing.revision)
            else -> PushResult.Conflict(existing.revision)
        }
    }
}