package com.mohamedmbg.fieldid.ui.enrollment

import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.DraftError
import com.mohamedmbg.fieldid.domain.DraftField
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class EnrollmentViewModelTest {
    private val saved = mutableListOf<EnrollmentDraft>()
    private var failSave = false
    private val repository = object : EnrollmentRepository {
        override fun observeEnrollments() = flowOf(emptyList<Enrollment>())
        override suspend fun save(draft: EnrollmentDraft, recordId: String?) {
            if (failSave) error("disk full")
            saved += draft
        }
        override suspend fun syncPending() {}
        override suspend fun retry(id: String) {}
        override suspend fun resetDemo() {}
    }
    private val today = LocalDate.parse("2026-12-08")
    private val valid = EnrollmentDraft(
        fullName = "Demo Nova",
        documentType = DocumentType.PASSPORT,
        documentReference = "DEMO-42",
    )

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun model() = EnrollmentViewModel(repository) { today }

    @Test fun invalidDraftBlocksReviewAndShowsErrors() {
        val model = model()
        assertFalse(model.state.value.showErrors)
        assertFalse(model.requestReview())
        assertTrue(model.state.value.showErrors)
        assertEquals(DraftError.REQUIRED, model.state.value.errors[DraftField.FULL_NAME])
    }

    @Test fun editRevalidatesSoFixedErrorsDisappear() {
        val model = model()
        model.requestReview()
        model.edit { valid }
        assertTrue(model.state.value.errors.isEmpty())
    }

    @Test fun validDraftSavesOnlyOnce() {
        val model = model()
        model.edit { valid }
        assertTrue(model.requestReview())
        model.save()
        model.save() // a double tap must not create a second record
        assertEquals(listOf(valid), saved)
        assertTrue(model.state.value.saved)
    }

    @Test fun invalidDraftIsNeverSaved() {
        val model = model()
        model.save()
        assertTrue(saved.isEmpty())
        assertFalse(model.state.value.saved)
    }

    @Test fun failedSaveKeepsDraftAndAllowsRetry() {
        val model = model()
        model.edit { valid }
        failSave = true
        model.save()
        assertTrue(model.state.value.saveFailed)
        assertFalse(model.state.value.saving)
        assertEquals(valid, model.state.value.draft)

        failSave = false
        model.save()
        assertEquals(listOf(valid), saved)
        assertTrue(model.state.value.saved)
    }
}
