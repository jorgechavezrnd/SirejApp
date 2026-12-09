package com.jorgechavezrnd.sirejapp.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import com.jorgechavezrnd.sirejapp.presentation.state.CaseListUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class CaseListViewModel(
    private val repository: CaseRepository,
) : ViewModel() {

    // Search text and status filter. Compose state (mutableStateOf) is used instead of
    // StateFlow because it is the recommended approach for TextField text: it updates
    // synchronously and prevents the cursor from jumping while typing.
    var query by mutableStateOf("")
        private set

    var statusFilter by mutableStateOf(CaseStatus.ALL)
        private set

    // Each increment re-runs the query ("Reintentar" button).
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
    val uiState: StateFlow<CaseListUiState> =
        combine(
            snapshotFlow { query },
            snapshotFlow { statusFilter },
            retryTrigger,
        ) { query, status, _ -> query to status }
            .flatMapLatest { (query, status) ->
                // flatMapLatest cancels the previous search when the text or the filter changes.
                repository.searchCases(query, status)
                    .map { cases ->
                        if (cases.isEmpty()) CaseListUiState.Empty() else CaseListUiState.Success(cases)
                    }
                    .catch { error ->
                        emit(CaseListUiState.Error(error.message ?: "Error desconocido al cargar las causas"))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CaseListUiState.Loading,
            )

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun onStatusFilterChange(newStatus: String) {
        statusFilter = newStatus
    }

    fun clearFilters() {
        query = ""
        statusFilter = CaseStatus.ALL
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }
}
