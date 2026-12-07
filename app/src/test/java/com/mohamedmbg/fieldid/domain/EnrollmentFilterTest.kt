package com.mohamedmbg.fieldid.domain

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class EnrollmentFilterTest {
    private val atlas = record("FIELD-004", "Demo Atlas", SyncStatus.SYNCED)
    private val cedar = record("FIELD-003", "Demo Cedar", SyncStatus.PENDING)
    private val records = listOf(atlas, cedar)

    @Test fun blankSearchKeepsAllRecords() {
        assertEquals(records, filterEnrollments(records, "  ", null))
    }

    @Test fun searchMatchesNameOrReferenceIgnoringCase() {
        assertEquals(listOf(atlas), filterEnrollments(records, " atLas ", null))
        assertEquals(listOf(cedar), filterEnrollments(records, "field-003", null))
    }

    @Test fun statusAndSearchMustBothMatch() {
        assertEquals(listOf(cedar), filterEnrollments(records, "demo", SyncStatus.PENDING))
        assertEquals(emptyList<Enrollment>(), filterEnrollments(records, "atlas", SyncStatus.PENDING))
    }

    private fun record(ref: String, name: String, status: SyncStatus) = Enrollment(
        id = ref, referenceCode = ref, fullName = name, documentType = DocumentType.PASSPORT,
        documentReference = "DEMO-ONLY", createdAt = Instant.EPOCH, updatedAt = Instant.EPOCH,
        syncStatus = status,
    )
}
