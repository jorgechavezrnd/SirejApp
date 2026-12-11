package com.jorgechavezrnd.sirejapp.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import com.jorgechavezrnd.sirejapp.presentation.components.AppHeader
import com.jorgechavezrnd.sirejapp.presentation.components.CaseCard
import com.jorgechavezrnd.sirejapp.presentation.components.OptionChipRow
import com.jorgechavezrnd.sirejapp.presentation.components.WeatherCard
import com.jorgechavezrnd.sirejapp.presentation.state.CaseListUiState
import com.jorgechavezrnd.sirejapp.presentation.state.WeatherUiState
import com.jorgechavezrnd.sirejapp.presentation.viewmodel.CaseListViewModel
import com.jorgechavezrnd.sirejapp.presentation.viewmodel.WeatherViewModel
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import sirejapp.shared.generated.resources.Res
import sirejapp.shared.generated.resources.ic_add
import sirejapp.shared.generated.resources.ic_close
import sirejapp.shared.generated.resources.ic_search

/**
 * Stateful screen: gets the ViewModel from Koin and passes its data to [CaseListContent].
 *
 * @param onAddCase opens the form to create a case.
 * @param onCaseClick opens the form to edit the case with the given id.
 * @param snackbarHostState shows the messages sent back by the form (created, updated, deleted).
 */
@Composable
fun CaseListScreen(
    onAddCase: () -> Unit,
    onCaseClick: (String) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    viewModel: CaseListViewModel = koinViewModel(),
    weatherViewModel: WeatherViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val weatherState by weatherViewModel.uiState.collectAsStateWithLifecycle()

    CaseListContent(
        uiState = uiState,
        weatherState = weatherState,
        query = viewModel.query,
        selectedFilter = viewModel.statusFilter,
        snackbarHostState = snackbarHostState,
        onQueryChange = viewModel::onQueryChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onClearFilters = viewModel::clearFilters,
        onRetry = viewModel::retry,
        onRetryWeather = weatherViewModel::loadWeather,
        onAddCase = onAddCase,
        onCaseClick = onCaseClick,
    )
}

/**
 * Stateless UI: it only draws what it receives and reports events.
 * It can be used in previews by passing sample data.
 */
@Composable
fun CaseListContent(
    uiState: CaseListUiState,
    weatherState: WeatherUiState,
    query: String,
    selectedFilter: String,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onRetryWeather: () -> Unit,
    onAddCase: () -> Unit,
    onCaseClick: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            AppHeader(
                title = "SIREJ Móvil",
                subtitle = "Consejo de la Magistratura",
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddCase,
                icon = { Icon(painterResource(Res.drawable.ic_add), contentDescription = null) },
                text = { Text("Nuevo caso") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // The header handles the top inset; the content padding covers the rest (bottom, sides, keyboard).
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WeatherCard(state = weatherState, onRetry = onRetryWeather)
                SearchField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onClear = { onQueryChange("") },
                )
                OptionChipRow(
                    options = CaseStatus.filters,
                    selected = selectedFilter,
                    onSelect = onStatusFilterChange,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when (val state = uiState) {
                    CaseListUiState.Loading -> LoadingContent()
                    is CaseListUiState.Empty -> EmptyContent(state.message, onClearFilters = onClearFilters)
                    is CaseListUiState.Error -> ErrorContent(state.errorMessage, onRetry = onRetry)
                    is CaseListUiState.Success -> CaseList(state.cases, onCaseClick = onCaseClick)
                }
            }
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
private fun CaseList(
    cases: List<JudicialCase>,
    onCaseClick: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Extra bottom space so the floating button does not cover the last card.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(cases, key = { it.id }) { judicialCase ->
            CaseCard(
                judicialCase = judicialCase,
                onClick = { onCaseClick(judicialCase.id) },
            )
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
