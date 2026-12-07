package com.jorgechavezrnd.sirejapp.presentation.state

import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase

sealed interface CaseListUiState {
    data object Loading : CaseListUiState
    data class Success(val cases: List<JudicialCase>) : CaseListUiState
    data class Empty(val message: String = "No se encontraron causas judiciales") : CaseListUiState
    data class Error(val errorMessage: String) : CaseListUiState
}
