package com.mohamedmbg.fieldid.ui.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.data.remote.FakeIdentityRemote
import com.mohamedmbg.fieldid.data.remote.RemoteMode
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.domain.filterEnrollments
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecordsUiState(
    val query: String = "",
    val status: SyncStatus? = null,
    val records: List<Enrollment> = emptyList(),
    val loading: Boolean = true,
    /** PENDING records across the whole list, ignoring filters. */
    val queued: Int = 0,
    /** Unfiltered list, so a detail screen can find any record. */
    val all: List<Enrollment> = emptyList(),
    val syncing: Boolean = false,
    val demoServer: RemoteMode = RemoteMode.ONLINE,
)

class RecordsViewModel(
    private val repository: EnrollmentRepository,
    // shortcut: the UI talks to the fake directly for the demo switch; remove with a real backend.
    private val demoServer: FakeIdentityRemote,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val status = MutableStateFlow<SyncStatus?>(null)
    private val activeSyncs = MutableStateFlow(0)

    val uiState: StateFlow<RecordsUiState> = combine(
        repository.observeEnrollments(), query, status, activeSyncs, demoServer.mode,
    ) { records, text, selected, syncs, mode ->
        RecordsUiState(text, selected, filterEnrollments(records, text, selected), loading = false,
            queued = records.count { it.syncStatus == SyncStatus.PENDING }, all = records,
            syncing = syncs > 0, demoServer = mode)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsUiState())

    fun setQuery(value: String) { query.value = value }
    fun setStatus(value: SyncStatus?) { status.value = value }
    fun setDemoServer(mode: RemoteMode) { demoServer.mode.value = mode }
    fun sync() = launchSync { repository.syncPending() }
    fun retry(id: String) = launchSync { repository.retry(id) }

    private fun launchSync(block: suspend () -> Unit) {
        viewModelScope.launch {
            activeSyncs.update { it + 1 }
            try { block() } finally { activeSyncs.update { it - 1 } }
        }
    }
}
