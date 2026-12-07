package com.jorgechavezrnd.sirejapp.presentation.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import com.jorgechavezrnd.sirejapp.presentation.components.CaseCard
import com.jorgechavezrnd.sirejapp.presentation.state.CaseListUiState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import sirejapp.shared.generated.resources.Res
import sirejapp.shared.generated.resources.ic_close
import sirejapp.shared.generated.resources.ic_search

private const val INITIAL_LOAD_DELAY_MS = 600L

@Composable
fun CaseListScreen(repository: CaseRepository) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(CaseStatus.ALL) }
    var isLoading by remember { mutableStateOf(true) }

    // Simula la carga inicial de la fuente de datos.
    LaunchedEffect(repository) {
        delay(INITIAL_LOAD_DELAY_MS)
        isLoading = false
    }

    val uiState: CaseListUiState = remember(repository, query, selectedFilter, isLoading) {
        if (isLoading) {
            CaseListUiState.Loading
        } else {
            runCatching { repository.searchCases(query, selectedFilter) }.fold(
                onSuccess = { cases ->
                    if (cases.isEmpty()) CaseListUiState.Empty() else CaseListUiState.Success(cases)
                },
                onFailure = { error ->
                    CaseListUiState.Error(error.message ?: "Error desconocido al cargar las causas")
                },
            )
        }
    }

    val clearFilters = {
        query = ""
        selectedFilter = CaseStatus.ALL
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Header()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SearchField(
                        query = query,
                        onQueryChange = { query = it },
                        onClear = { query = "" },
                    )
                    StatusFilterRow(
                        selected = selectedFilter,
                        onSelect = { selectedFilter = it },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    when (val state = uiState) {
                        CaseListUiState.Loading -> LoadingContent()
                        is CaseListUiState.Empty -> EmptyContent(state.message, onClearFilters = clearFilters)
                        is CaseListUiState.Error -> ErrorContent(state.errorMessage, onRetry = clearFilters)
                        is CaseListUiState.Success -> CaseList(state.cases)
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                )
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = "SIREJ Móvil",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Consejo de la Magistratura",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        placeholder = { Text("Buscar por expediente, juzgado o materia") },
        leadingIcon = {
            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = "Buscar",
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = "Limpiar búsqueda",
                    )
                }
            }
        },
    )
}

@Composable
private fun StatusFilterRow(
    selected: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CaseStatus.filters.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(filter) },
            )
        }
    }
}

@Composable
private fun CaseList(cases: List<JudicialCase>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(cases, key = { it.id }) { judicialCase ->
            CaseCard(judicialCase = judicialCase)
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyContent(message: String, onClearFilters: () -> Unit) {
    CenteredMessage(
        title = message,
        description = "Prueba con otro término de búsqueda o cambia el filtro de estado.",
    ) {
        OutlinedButton(onClick = onClearFilters) {
            Text("Limpiar filtros")
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    CenteredMessage(
        title = "Ocurrió un error",
        description = message,
    ) {
        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun CenteredMessage(
    title: String,
    description: String,
    action: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_search),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        action()
    }
}
