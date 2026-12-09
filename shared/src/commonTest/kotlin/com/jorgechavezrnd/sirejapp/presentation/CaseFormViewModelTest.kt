package com.jorgechavezrnd.sirejapp.presentation

import com.jorgechavezrnd.sirejapp.data.repository.InMemoryCaseRepository
import com.jorgechavezrnd.sirejapp.domain.model.CaseMatter
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.presentation.viewmodel.CaseFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class) // setMain, resetMain, UnconfinedTestDispatcher
class CaseFormViewModelTest {

    private lateinit var repository: InMemoryCaseRepository

    @BeforeTest
    fun setUp() {
        // viewModelScope runs on Dispatchers.Main, which does not exist in unit tests.
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = InMemoryCaseRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(caseId: String? = null) =
        CaseFormViewModel(caseId = caseId, repository = repository, today = { "09/12/2026" })

    @Test
    fun new_form_starts_empty_in_create_mode() {
        val state = createViewModel().uiState

        assertFalse(state.isEditMode)
        assertEquals("", state.caseNumber)
        assertNull(state.lastUpdate)
    }

    @Test
    fun saving_with_blank_fields_shows_errors() = runTest {
        val viewModel = createViewModel()

        viewModel.save()

        assertNotNull(viewModel.uiState.caseNumberError)
        assertNotNull(viewModel.uiState.courtError)
        assertNotNull(viewModel.uiState.summaryError)
        assertNull(viewModel.uiState.completedMessage)
        assertEquals(5, repository.getAllCases().first().size)
    }

    @Test
    fun duplicate_case_number_shows_error() = runTest {
        val viewModel = createViewModel()
        viewModel.onCaseNumberChange("exp-2026-lpz-012")
        viewModel.onCourtChange("Juzgado Público Civil 2º de La Paz")
        viewModel.onSummaryChange("Demanda duplicada.")

        viewModel.save()

        assertNotNull(viewModel.uiState.caseNumberError)
        assertNull(viewModel.uiState.completedMessage)
    }

    @Test
    fun create_case_saves_it_with_today_date() = runTest {
        val viewModel = createViewModel()
        viewModel.onCaseNumberChange(" exp-2026-tja-007 ")
        viewModel.onCourtChange("Juzgado Público Civil 1º de Tarija")
        viewModel.onMatterChange(CaseMatter.FAMILY)
        viewModel.onStatusChange(CaseStatus.ON_APPEAL)
        viewModel.onSummaryChange("Demanda de división y partición de bienes.")

        viewModel.save()

        assertEquals("Caso creado", viewModel.uiState.completedMessage)
        val saved = repository.getAllCases().first().last()
        assertEquals("EXP-2026-TJA-007", saved.caseNumber)
        assertEquals(CaseMatter.FAMILY, saved.matter)
        assertEquals(CaseStatus.ON_APPEAL, saved.status)
        assertEquals("09/12/2026", saved.lastUpdate)
        assertTrue(saved.id.startsWith("CASE-"))
    }

    @Test
    fun edit_mode_loads_the_existing_case() {
        val state = createViewModel(caseId = "CASE-102").uiState

        assertTrue(state.isEditMode)
        assertFalse(state.isLoading)
        assertEquals("EXP-2026-SCZ-104", state.caseNumber)
        assertEquals("02/12/2026", state.lastUpdate)
    }

    @Test
    fun edit_case_updates_it_and_keeps_its_case_number() = runTest {
        val viewModel = createViewModel(caseId = "CASE-102")
        viewModel.onStatusChange(CaseStatus.RESOLVED)

        viewModel.save()

        assertEquals("Caso actualizado", viewModel.uiState.completedMessage)
        val updated = repository.getCaseById("CASE-102")
        assertEquals(CaseStatus.RESOLVED, updated?.status)
        assertEquals("09/12/2026", updated?.lastUpdate)
        assertEquals(5, repository.getAllCases().first().size)
    }

    @Test
    fun unknown_case_shows_error() {
        val state = createViewModel(caseId = "CASE-999").uiState

        assertNotNull(state.errorMessage)
    }

    @Test
    fun delete_requires_confirmation() = runTest {
        val viewModel = createViewModel(caseId = "CASE-101")

        viewModel.requestDelete()
        assertTrue(viewModel.uiState.showDeleteConfirmation)

        viewModel.dismissDelete()
        assertFalse(viewModel.uiState.showDeleteConfirmation)
        assertNotNull(repository.getCaseById("CASE-101"))
    }

    @Test
    fun confirm_delete_removes_the_case() = runTest {
        val viewModel = createViewModel(caseId = "CASE-101")

        viewModel.requestDelete()
        viewModel.confirmDelete()

        assertEquals("Caso eliminado", viewModel.uiState.completedMessage)
        assertNull(repository.getCaseById("CASE-101"))
    }
}
