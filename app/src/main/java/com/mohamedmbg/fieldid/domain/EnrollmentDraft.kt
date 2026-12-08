package com.mohamedmbg.fieldid.domain

import java.time.Instant
import java.time.LocalDate

data class EnrollmentDraft(
    val fullName: String = "",
    val dateOfBirth: String = "",
    val documentType: DocumentType? = null,
    val documentReference: String = "",
)

fun Enrollment.toDraft() = EnrollmentDraft(
    fullName, dateOfBirth?.toString().orEmpty(), documentType, documentReference,
)

/** Call only with a draft that passed validateDraft. */
fun EnrollmentDraft.toEnrollment(id: String, now: Instant) = Enrollment(
    id = id,
    // Derived from the UUID, so it needs no counter. 8 hex chars: collisions are rare, not impossible.
    referenceCode = "FIELD-" + id.take(8).uppercase(),
    fullName = fullName.trim(),
    dateOfBirth = dateOfBirth.trim().takeIf { it.isNotEmpty() }?.let(LocalDate::parse),
    documentType = requireNotNull(documentType),
    documentReference = documentReference.trim(),
    createdAt = now,
    updatedAt = now,
    syncStatus = SyncStatus.PENDING,
)
