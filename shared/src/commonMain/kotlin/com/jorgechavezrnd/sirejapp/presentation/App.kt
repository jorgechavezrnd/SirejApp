package com.jorgechavezrnd.sirejapp.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.jorgechavezrnd.sirejapp.presentation.navigation.AppNavigation

@Composable
fun App() {
    MaterialTheme {
        AppNavigation()
    }
}
