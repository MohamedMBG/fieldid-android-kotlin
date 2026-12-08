package com.mohamedmbg.fieldid.data.remote

/** Transport model, kept apart from Room and domain types so the wire format can change alone. */
data class EnrollmentDto(
    val id: String, // idempotency key
    val baseRevision: Long, // last revision this device got from the server
    val referenceCode: String,
    val fullName: String,
    val dateOfBirth: String?,
    val documentType: String,
    val documentReference: String,
)

sealed interface PushResult {
    data class Accepted(val revision: Long) : PushResult
    data class Conflict(val remoteRevision: Long) : PushResult
    /** Transient: offline or server error. Safe to retry. */
    data class Unavailable(val reason: String) : PushResult
}

interface IdentityRemoteDataSource {
    suspend fun push(record: EnrollmentDto): PushResult
    fun resetDemo() = Unit
}
