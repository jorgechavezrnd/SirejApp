package com.jorgechavezrnd.sirejapp.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import com.jorgechavezrnd.sirejapp.presentation.state.CaseFormUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.uuid.Uuid

/**
 * Handles creating, editing and deleting a case.
 *
 * @param caseId id of the case to edit, or null to create a new case.
 * @param today returns the current date as text; it can be replaced in tests.
 */
class CaseFormViewModel(
    private val caseId: String?,
    private val repository: CaseRepository,
    private val today: () -> String = ::currentDateText,
) : ViewModel() {

    // Compose state, like the search text of CaseListViewModel: TextFields read it synchronously.
    var uiState by mutableStateOf(
        CaseFormUiState(isEditMode = caseId != null, isLoading = caseId != null),
    )
        private set

    init {
        if (caseId != null) loadCase(caseId)
    }

    private fun loadCase(id: String) {
        viewModelScope.launch {
            val judicialCase = try {
                repository.getCaseById(id)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }

            uiState = if (judicialCase == null) {
                uiState.copy(isLoading = false, errorMessage = "No se encontró el caso solicitado")
            } else {
                uiState.copy(
                    isLoading = false,
                    caseNumber = judicialCase.caseNumber,
                    court = judicialCase.court,
                    matter = judicialCase.matter,
                    status = judicialCase.status,
                    summary = judicialCase.summary,
                    lastUpdate = judicialCase.lastUpdate,
                )
            }
        }
    }

    // Editing a field also clears its validation error.
    fun onCaseNumberChange(value: String) {
        uiState = uiState.copy(caseNumber = value, caseNumberError = null)
    }

    fun onCourtChange(value: String) {
        uiState = uiState.copy(court = value, courtError = null)
    }

    fun onMatterChange(value: String) {
        uiState = uiState.copy(matter = value)
    }

    fun onStatusChange(value: String) {
        uiState = uiState.copy(status = value)
    }

    fun onSummaryChange(value: String) {
        uiState = uiState.copy(summary = value, summaryError = null)
    }

    fun save() {
        if (uiState.isSaving || uiState.isLoading) return

        val caseNumber = uiState.caseNumber.trim().uppercase()
        val court = uiState.court.trim()
        val summary = uiState.summary.trim()

        val caseNumberError = if (caseNumber.isEmpty()) "El número de expediente es obligatorio" else null
        val courtError = if (court.isEmpty()) "El juzgado es obligatorio" else null
        val summaryError = if (summary.isEmpty()) "El resumen es obligatorio" else null

        uiState = uiState.copy(
            caseNumberError = caseNumberError,
            courtError = courtError,
            summaryError = summaryError,
            errorMessage = null,
        )
        if (caseNumberError != null || courtError != null || summaryError != null) return

        uiState = uiState.copy(isSaving = true)
        viewModelScope.launch {
            try {
                if (repository.isCaseNumberTaken(caseNumber, excludeId = caseId)) {
                    uiState = uiState.copy(
                        isSaving = false,
                        caseNumberError = "Ya existe un caso con este número de expediente",
                    )
                    return@launch
                }

                val judicialCase = JudicialCase(
                    id = caseId ?: newCaseId(),
                    caseNumber = caseNumber,
                    court = court,
                    matter = uiState.matter,
                    status = uiState.status,
                    summary = summary,
                    lastUpdate = today(),
                )

                if (caseId == null) {
                    repository.insertCase(judicialCase)
                } else {
                    repository.updateCase(judicialCase)
                }

                uiState = uiState.copy(
                    isSaving = false,
                    completedMessage = if (caseId == null) "Caso creado" else "Caso actualizado",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(isSaving = false, errorMessage = "No se pudo guardar el caso")
            }
        }
    }

    fun requestDelete() {
        if (caseId != null) uiState = uiState.copy(showDeleteConfirmation = true)
    }

    fun dismissDelete() {
        uiState = uiState.copy(showDeleteConfirmation = false)
    }

    fun confirmDelete() {
        val id = caseId ?: return
        uiState = uiState.copy(showDeleteConfirmation = false, isSaving = true)
        viewModelScope.launch {
            try {
                repository.deleteCase(id)
                uiState = uiState.copy(isSaving = false, completedMessage = "Caso eliminado")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(isSaving = false, errorMessage = "No se pudo eliminar el caso")
            }
        }
    }

    private fun newCaseId(): String = "CASE-${Uuid.random()}"
}

/** Day/month/year format used in the app, for example 09/12/2026. */
private val dateFormat = LocalDate.Format {
    day()
    char('/')
    monthNumber()
    char('/')
    year()
}

/** Today's date in the device time zone, formatted as dd/MM/yyyy. */
internal fun currentDateText(): String =
    Clock.System.todayIn(TimeZone.currentSystemDefault()).format(dateFormat)
