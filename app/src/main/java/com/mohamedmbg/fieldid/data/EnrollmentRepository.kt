package com.mohamedmbg.fieldid.data

import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import kotlinx.coroutines.flow.Flow

interface EnrollmentRepository {
    fun observeEnrollments(): Flow<List<Enrollment>>
    suspend fun save(draft: EnrollmentDraft, recordId: String? = null)
    /** Pushes every PENDING record to the remote source. */
    suspend fun syncPending()
    /** Puts a FAILED record back in the queue and syncs. */
    suspend fun retry(id: String)
    suspend fun resetDemo()
}
