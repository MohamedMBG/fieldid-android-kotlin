package com.mohamedmbg.fieldid.domain

import java.time.LocalDate
import java.time.format.DateTimeParseException

enum class DraftField { FULL_NAME, DATE_OF_BIRTH, DOCUMENT_TYPE, DOCUMENT_REFERENCE }
enum class DraftError { REQUIRED, TOO_LONG, INVALID_DATE, FUTURE_DATE, MISSING_DEMO_PREFIX }

const val MAX_NAME_LENGTH = 80
const val DEMO_PREFIX = "DEMO-"

/** Empty result = valid. `today` is a parameter so tests are deterministic. */
fun validateDraft(draft: EnrollmentDraft, today: LocalDate): Map<DraftField, DraftError> = buildMap {
    val name = draft.fullName.trim()
    when {
        name.isEmpty() -> put(DraftField.FULL_NAME, DraftError.REQUIRED)
        name.length > MAX_NAME_LENGTH -> put(DraftField.FULL_NAME, DraftError.TOO_LONG)
    }

    if (draft.documentType == null) put(DraftField.DOCUMENT_TYPE, DraftError.REQUIRED)

    val reference = draft.documentReference.trim()
    when {
        reference.isEmpty() -> put(DraftField.DOCUMENT_REFERENCE, DraftError.REQUIRED)
        // Case-sensitive on purpose: fictional references are always upper-case "DEMO-...".
        reference.removePrefix(DEMO_PREFIX).let { it == reference || it.isEmpty() } ->
            put(DraftField.DOCUMENT_REFERENCE, DraftError.MISSING_DEMO_PREFIX)
    }

    val dobText = draft.dateOfBirth.trim()
    if (dobText.isNotEmpty()) {
        val dob = try {
            LocalDate.parse(dobText)
        } catch (e: DateTimeParseException) {
            null
        }
        when {
            dob == null -> put(DraftField.DATE_OF_BIRTH, DraftError.INVALID_DATE)
            dob.isAfter(today) -> put(DraftField.DATE_OF_BIRTH, DraftError.FUTURE_DATE)
        }
    }
}
