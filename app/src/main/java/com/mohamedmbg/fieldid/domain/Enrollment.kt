package com.mohamedmbg.fieldid.domain

import java.time.Instant
import java.time.LocalDate

enum class SyncStatus { DRAFT, PENDING, SYNCED, FAILED }
enum class DocumentType { PASSPORT, NATIONAL_ID }

/** Fictional portfolio records only. No images, biometrics or real IDs. */
data class Enrollment(
    val id: String,
    val referenceCode: String,
    val fullName: String,
    val dateOfBirth: LocalDate? = null,
    val documentType: DocumentType,
    val documentReference: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val syncStatus: SyncStatus,
    val lastSyncError: String? = null,
    val revision: Long = 0,
    /** Server revision seen at the last conflict; null when there is no conflict. */
    val conflictRevision: Long? = null,
)

/** ANDs the status and search match; blank search matches all records. */
fun filterEnrollments(
    records: List<Enrollment>,
    query: String,
    status: SyncStatus?,
): List<Enrollment> {
    val term = query.trim()
    return records.filter { record ->
        (status == null || status == record.syncStatus) &&
            (term.isEmpty() || record.fullName.contains(term, ignoreCase = true) ||
                record.referenceCode.contains(term, ignoreCase = true))
    }
}
