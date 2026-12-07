package com.mohamedmbg.fieldid.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class EnrollmentValidatorTest {
    private val today = LocalDate.of(2027, 1, 15)

    private val valid = EnrollmentDraft(
        fullName = "Demo Atlas",
        dateOfBirth = "1990-05-20",
        documentType = DocumentType.PASSPORT,
        documentReference = "DEMO-001",
    )

    private val noErrors = emptyMap<DraftField, DraftError>()

    private fun errorsFor(draft: EnrollmentDraft) = validateDraft(draft, today)

    @Test fun validDraftHasNoErrors() {
        assertEquals(noErrors, errorsFor(valid))
    }

    // Full name

    @Test fun blankNameIsRequired() {
        assertEquals(
            mapOf(DraftField.FULL_NAME to DraftError.REQUIRED),
            errorsFor(valid.copy(fullName = "")),
        )
    }

    @Test fun spacesOnlyNameIsRequired() {
        assertEquals(
            mapOf(DraftField.FULL_NAME to DraftError.REQUIRED),
            errorsFor(valid.copy(fullName = "   ")),
        )
    }

    @Test fun nameOverMaxLengthIsTooLong() {
        assertEquals(
            mapOf(DraftField.FULL_NAME to DraftError.TOO_LONG),
            errorsFor(valid.copy(fullName = "a".repeat(MAX_NAME_LENGTH + 1))),
        )
    }

    @Test fun nameAtMaxLengthIsValid() {
        assertEquals(noErrors, errorsFor(valid.copy(fullName = "a".repeat(MAX_NAME_LENGTH))))
    }

    // Document type

    @Test fun missingDocumentTypeIsRequired() {
        assertEquals(
            mapOf(DraftField.DOCUMENT_TYPE to DraftError.REQUIRED),
            errorsFor(valid.copy(documentType = null)),
        )
    }

    // Document reference

    @Test fun blankReferenceIsRequired() {
        assertEquals(
            mapOf(DraftField.DOCUMENT_REFERENCE to DraftError.REQUIRED),
            errorsFor(valid.copy(documentReference = "")),
        )
    }

    @Test fun referenceWithoutPrefixIsRejected() {
        assertEquals(
            mapOf(DraftField.DOCUMENT_REFERENCE to DraftError.MISSING_DEMO_PREFIX),
            errorsFor(valid.copy(documentReference = "ABC-1")),
        )
    }

    @Test fun prefixOnlyReferenceIsRejected() {
        assertEquals(
            mapOf(DraftField.DOCUMENT_REFERENCE to DraftError.MISSING_DEMO_PREFIX),
            errorsFor(valid.copy(documentReference = "DEMO-")),
        )
    }

    @Test fun lowercasePrefixIsRejected() {
        assertEquals(
            mapOf(DraftField.DOCUMENT_REFERENCE to DraftError.MISSING_DEMO_PREFIX),
            errorsFor(valid.copy(documentReference = "demo-001")),
        )
    }

    @Test fun referenceIsTrimmed() {
        assertEquals(noErrors, errorsFor(valid.copy(documentReference = "  DEMO-001  ")))
    }

    // Date of birth

    @Test fun blankDateOfBirthIsAllowed() {
        assertEquals(noErrors, errorsFor(valid.copy(dateOfBirth = "")))
    }

    @Test fun malformedDateIsInvalid() {
        assertEquals(
            mapOf(DraftField.DATE_OF_BIRTH to DraftError.INVALID_DATE),
            errorsFor(valid.copy(dateOfBirth = "2027-13-40")),
        )
    }

    @Test fun impossibleDateIsInvalid() {
        assertEquals(
            mapOf(DraftField.DATE_OF_BIRTH to DraftError.INVALID_DATE),
            errorsFor(valid.copy(dateOfBirth = "2027-02-30")),
        )
    }

    @Test fun futureDateIsRejected() {
        assertEquals(
            mapOf(DraftField.DATE_OF_BIRTH to DraftError.FUTURE_DATE),
            errorsFor(valid.copy(dateOfBirth = "2027-01-16")),
        )
    }

    @Test fun todayIsAllowed() {
        assertEquals(noErrors, errorsFor(valid.copy(dateOfBirth = "2027-01-15")))
    }

    // Whole draft

    @Test fun emptyDraftReportsAllRequiredFields() {
        assertEquals(
            mapOf(
                DraftField.FULL_NAME to DraftError.REQUIRED,
                DraftField.DOCUMENT_TYPE to DraftError.REQUIRED,
                DraftField.DOCUMENT_REFERENCE to DraftError.REQUIRED,
            ),
            errorsFor(EnrollmentDraft()),
        )
    }
}
