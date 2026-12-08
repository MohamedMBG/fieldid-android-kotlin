package com.mohamedmbg.fieldid.ui.enrollment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.domain.DraftError
import com.mohamedmbg.fieldid.domain.DraftField
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.validateDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EnrollmentFormState(
    val draft: EnrollmentDraft = EnrollmentDraft(),
    val errors: Map<DraftField , DraftError> = emptyMap(),
    val showErrors: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val saveFailed: Boolean = false,
)

class EnrollmentViewModel(
    private val repository: EnrollmentRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(EnrollmentFormState())
    val state: StateFlow<EnrollmentFormState> = _state.asStateFlow()

    fun edit(change: (EnrollmentDraft) -> EnrollmentDraft) = _state.update {
        val draft = change(it.draft)
        it.copy(draft = draft , errors = validateDraft(draft , today()))
    }

    /** returns true when the draft is valid and the review screen may open **/
    fun requestReview(): Boolean{
        _state.update { it.copy(errors = validateDraft(it.draft , today()) , showErrors = true) }
        return _state.value.errors.isEmpty()
    }

    fun save() {
        val current = _state.value
        // Repository.save assumes a valid draft, so check again here.
        if (current.saving || current.saved || validateDraft(current.draft, today()).isNotEmpty()) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val result = runCatching { repository.save(current.draft) }
            _state.update { it.copy(saving = false, saved = result.isSuccess, saveFailed = result.isFailure) }
        }
    }

}