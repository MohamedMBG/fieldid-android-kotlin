package com.mohamedmbg.fieldid.ui.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.domain.filterEnrollments
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RecordsUiState(
    val query: String = "",
    val status: SyncStatus? = null,
    val records: List<Enrollment> = emptyList(),
    val loading: Boolean = true,
    /** PENDING records across the whole list, ignoring filters. */
    val queued: Int = 0,
    /** Unfiltered list, so a detail screen can find any record. */
    val all: List<Enrollment> = emptyList(),
)

class RecordsViewModel(repository: EnrollmentRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val status = MutableStateFlow<SyncStatus?>(null)

    val uiState: StateFlow<RecordsUiState> = combine(
        repository.observeEnrollments(), query, status,
    ) { records, text, selected ->
        RecordsUiState(text, selected, filterEnrollments(records, text, selected), loading = false,
            queued = records.count { it.syncStatus == SyncStatus.PENDING }, all = records)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsUiState())

    fun setQuery(value: String) { query.value = value }
    fun setStatus(value: SyncStatus?) { status.value = value }
}
