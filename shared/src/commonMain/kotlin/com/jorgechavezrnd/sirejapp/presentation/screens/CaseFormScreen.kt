package com.jorgechavezrnd.sirejapp.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.jorgechavezrnd.sirejapp.domain.model.CaseMatter
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.presentation.components.AppHeader
import com.jorgechavezrnd.sirejapp.presentation.components.OptionChipRow
import com.jorgechavezrnd.sirejapp.presentation.state.CaseFormUiState
import com.jorgechavezrnd.sirejapp.presentation.viewmodel.CaseFormViewModel
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import sirejapp.shared.generated.resources.Res
import sirejapp.shared.generated.resources.ic_delete

/**
 * Stateful screen to create (caseId = null) or edit a case.
 *
 * @param onBack navigates back without saving.
 * @param onFinished called with a confirmation message after saving or deleting.
 */
@Composable
fun CaseFormScreen(
    caseId: String?,
    onBack: () -> Unit,
    onFinished: (message: String) -> Unit,
    viewModel: CaseFormViewModel = koinViewModel { parametersOf(caseId) },
) {
    val uiState = viewModel.uiState

    // When the ViewModel reports that the operation finished, leave the screen once.
    LaunchedEffect(uiState.completedMessage) {
        uiState.completedMessage?.let(onFinished)
    }

    CaseFormContent(
        uiState = uiState,
        onBack = onBack,
        onCaseNumberChange = viewModel::onCaseNumberChange,
        onCourtChange = viewModel::onCourtChange,
        onMatterChange = viewModel::onMatterChange,
        onStatusChange = viewModel::onStatusChange,
        onSummaryChange = viewModel::onSummaryChange,
        onSave = viewModel::save,
        onDeleteClick = viewModel::requestDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onDismissDelete = viewModel::dismissDelete,
    )
}

/**
 * Stateless form UI: it only draws [uiState] and reports events.
 */
@Composable
fun CaseFormContent(
    uiState: CaseFormUiState,
    onBack: () -> Unit,
    onCaseNumberChange: (String) -> Unit,
    onCourtChange: (String) -> Unit,
    onMatterChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSummaryChange: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppHeader(
                title = if (uiState.isEditMode) "Editar caso" else "Nuevo caso",
                subtitle = "SIREJ Móvil",
                onBack = onBack,
                actions = {
                    if (uiState.isEditMode && !uiState.isLoading) {
                        IconButton(onClick = onDeleteClick, enabled = !uiState.isSaving) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_delete),
                                contentDescription = "Eliminar caso",
                            )
                        }
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            FormFields(
                uiState = uiState,
                onCaseNumberChange = onCaseNumberChange,
                onCourtChange = onCourtChange,
                onMatterChange = onMatterChange,
                onStatusChange = onStatusChange,
                onSummaryChange = onSummaryChange,
                onSave = onSave,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        }
    }

    if (uiState.showDeleteConfirmation) {
        DeleteConfirmationDialog(
            caseNumber = uiState.caseNumber,
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDelete,
        )
    }
}

@Composable
private fun FormFields(
    uiState: CaseFormUiState,
    onCaseNumberChange: (String) -> Unit,
    onCourtChange: (String) -> Unit,
    onMatterChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSummaryChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        OutlinedTextField(
            value = uiState.caseNumber,
            onValueChange = onCaseNumberChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Número de expediente") },
            placeholder = { Text("EXP-2026-LPZ-012") },
            isError = uiState.caseNumberError != null,
            supportingText = { Text(uiState.caseNumberError ?: "Formato: EXP-AAAA-DEP-NNN") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Next,
            ),
        )

        OutlinedTextField(
            value = uiState.court,
            onValueChange = onCourtChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Juzgado") },
            isError = uiState.courtError != null,
            supportingText = uiState.courtError?.let { error -> { Text(error) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )

        FieldLabel("Materia")
        OptionChipRow(
            options = CaseMatter.values,
            selected = uiState.matter,
            onSelect = onMatterChange,
        )

        FieldLabel("Estado")
        OptionChipRow(
            options = CaseStatus.values,
            selected = uiState.status,
            onSelect = onStatusChange,
        )

        OutlinedTextField(
            value = uiState.summary,
            onValueChange = onSummaryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Resumen") },
            isError = uiState.summaryError != null,
            supportingText = uiState.summaryError?.let { error -> { Text(error) } },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )

        Text(
            text = uiState.lastUpdate?.let { "Última actualización: $it" }
                ?: "La fecha de última actualización se asigna automáticamente al guardar.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text(if (uiState.isEditMode) "Guardar cambios" else "Crear caso")
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun DeleteConfirmationDialog(
    caseNumber: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(Res.drawable.ic_delete), contentDescription = null) },
        title = { Text("Eliminar caso") },
        text = { Text("¿Seguro que deseas eliminar el caso $caseNumber? Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}
