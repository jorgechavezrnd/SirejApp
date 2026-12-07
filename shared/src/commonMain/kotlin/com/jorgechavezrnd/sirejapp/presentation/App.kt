package com.jorgechavezrnd.sirejapp.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.jorgechavezrnd.sirejapp.data.repository.InMemoryCaseRepository
import com.jorgechavezrnd.sirejapp.presentation.screens.CaseListScreen

@Composable
@Preview
fun App() {
    val repository = remember { InMemoryCaseRepository() }
    MaterialTheme {
        CaseListScreen(repository)
    }
}
