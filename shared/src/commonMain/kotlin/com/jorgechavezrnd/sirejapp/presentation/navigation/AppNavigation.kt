package com.jorgechavezrnd.sirejapp.presentation.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.jorgechavezrnd.sirejapp.presentation.screens.CaseFormScreen
import com.jorgechavezrnd.sirejapp.presentation.screens.CaseListScreen

/**
 * Navigation 3 host. The back stack is a plain list of keys that we own:
 * add() opens a screen and removeLastOrNull() goes back.
 */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(navSavedStateConfiguration, CaseListRoute)

    // Opens a screen only from the list, so a double tap cannot open the form twice.
    fun openFromList(route: CaseFormRoute) {
        if (backStack.lastOrNull() == CaseListRoute) backStack.add(route)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            // Keeps rememberSaveable state of each screen.
            rememberSaveableStateHolderNavEntryDecorator(),
            // Gives each screen its own ViewModels, cleared when the screen is popped.
            rememberViewModelStoreNavEntryDecorator(),
            // Lets a screen send a result to the previous one.
            rememberResultEventBusNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<CaseListRoute> {
                val snackbarHostState = remember { SnackbarHostState() }
                ResultEffect<CaseFormResult> { result ->
                    snackbarHostState.showSnackbar(result.message)
                }
                CaseListScreen(
                    onAddCase = { openFromList(CaseFormRoute()) },
                    onCaseClick = { caseId -> openFromList(CaseFormRoute(caseId)) },
                    snackbarHostState = snackbarHostState,
                )
            }
            entry<CaseFormRoute> { route ->
                val resultEventBus = LocalResultEventBus.current
                CaseFormScreen(
                    caseId = route.caseId,
                    onBack = { backStack.removeLastOrNull() },
                    onFinished = { message ->
                        resultEventBus.sendResult(CaseFormResult(message))
                        backStack.removeLastOrNull()
                    },
                )
            }
        },
    )
}
