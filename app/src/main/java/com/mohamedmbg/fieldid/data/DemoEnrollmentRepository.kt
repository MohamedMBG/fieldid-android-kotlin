package com.mohamedmbg.fieldid.data

import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import kotlinx.coroutines.flow.flowOf
import java.time.Instant

class DemoEnrollmentRepository : EnrollmentRepository {
    override fun observeEnrollments() = flowOf(
        listOf(
            sample(4, "Demo Atlas", SyncStatus.SYNCED),
            sample(3, "Demo Cedar", SyncStatus.PENDING),
            sample(2, "Demo Dune", SyncStatus.FAILED, "Sample conflict: review the local record."),
            sample(1, "Demo Oasis", SyncStatus.DRAFT),
        )
    )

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
