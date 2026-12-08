package com.mohamedmbg.fieldid.data

import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class DemoEnrollmentRepository : EnrollmentRepository {
    private val records = MutableStateFlow(
        listOf(
            sample(4, "Demo Atlas", SyncStatus.SYNCED),
            sample(3, "Demo Cedar", SyncStatus.PENDING),
            sample(2, "Demo Dune", SyncStatus.FAILED, "Sample conflict: review the local record."),
            sample(1, "Demo Oasis", SyncStatus.DRAFT),
        )
    )

    override fun observeEnrollments(): Flow<List<Enrollment>> = records.asStateFlow()

    override suspend fun save(draft: EnrollmentDraft) {
        val now = Instant.now()
         records.update { current ->
             listOf(
                 Enrollment(
                     id = UUID.randomUUID().toString(),
                     referenceCode = "FIELD-%03d".format(current.size + 1),
                     fullName = draft.fullName.trim(),
                     dateOfBirth = draft.dateOfBirth.trim().takeIf { it.isNotEmpty() }?.let(LocalDate::parse),
                     documentType = requireNotNull(draft.documentType),
                     documentReference = draft.documentReference.trim(),
                     createdAt = now,
                     updatedAt = now,
                     syncStatus = SyncStatus.PENDING,
                 )
             ) + current
         }
    }
    private fun sample(number: Int, name: String, status: SyncStatus, error: String? = null): Enrollment {
        val day = Instant.parse("2027-02-0" + number + "T12:00:00Z")
        return Enrollment(
            id = "75a44c78-e21a-4c1d-b8c1-218cad93500" + number,
            referenceCode = "FIELD-00" + number,
            fullName = name,
            documentType = if (number % 2 == 0) DocumentType.NATIONAL_ID else DocumentType.PASSPORT,
            documentReference = "DEMO-ONLY-00" + number,
            createdAt = day,
            updatedAt = day,
            syncStatus = status,
            lastSyncError = error,
        )
    }
}
