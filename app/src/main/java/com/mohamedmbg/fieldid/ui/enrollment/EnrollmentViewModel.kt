package com.mohamedmbg.fieldid.ui.enrollment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.domain.DraftError
import com.mohamedmbg.fieldid.domain.DraftField
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.toDraft
import com.mohamedmbg.fieldid.domain.validateDraft
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EnrollmentFormState(
    val draft: EnrollmentDraft = EnrollmentDraft(),
    val errors: Map<DraftField, DraftError> = emptyMap(),
    val editing: Boolean = false,
    val dirty: Boolean = false,
    val showErrors: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val saveFailed: Boolean = false,
)

class EnrollmentViewModel(
    private val repository: EnrollmentRepository,
    private val record: Enrollment? = null,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {
    private val initialDraft = record?.toDraft() ?: EnrollmentDraft()
    private val _state = MutableStateFlow(EnrollmentFormState(draft = initialDraft, editing = record != null))
    val state: StateFlow<EnrollmentFormState> = _state.asStateFlow()

    fun edit(change: (EnrollmentDraft) -> EnrollmentDraft) = _state.update {
        val draft = change(it.draft)
        it.copy(draft = draft, errors = validateDraft(draft, today()), dirty = draft != initialDraft)
    }

    fun requestReview(): Boolean {
        _state.update { it.copy(errors = validateDraft(it.draft, today()), showErrors = true) }
        return _state.value.errors.isEmpty()
    }

    fun save() {
        val current = _state.value
        // Repository.save assumes a valid draft, so check again here.
        if (current.saving || current.saved || validateDraft(current.draft, today()).isNotEmpty()) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                repository.save(current.draft, record?.id)
                _state.update { it.copy(saving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.update { it.copy(saving = false, saveFailed = true) }
            }
        }
    }

}
