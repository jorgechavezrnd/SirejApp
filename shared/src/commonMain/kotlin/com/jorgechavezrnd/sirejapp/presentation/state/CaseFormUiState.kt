package com.jorgechavezrnd.sirejapp.presentation.state

import com.jorgechavezrnd.sirejapp.domain.model.CaseMatter
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus

/**
 * State of the create/edit case form.
 *
 * @property isEditMode true when editing an existing case, false when creating a new one.
 * @property lastUpdate last update date of the case being edited; null for a new case.
 * @property completedMessage set when the case was saved or deleted; the screen then navigates back.
 */
data class CaseFormUiState(
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val caseNumber: String = "",
    val court: String = "",
    val matter: String = CaseMatter.CIVIL,
    val status: String = CaseStatus.IN_PROGRESS,
    val summary: String = "",
    val lastUpdate: String? = null,
    val caseNumberError: String? = null,
    val courtError: String? = null,
    val summaryError: String? = null,
    val errorMessage: String? = null,
    val showDeleteConfirmation: Boolean = false,
    val completedMessage: String? = null,
)
