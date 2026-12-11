package com.jorgechavezrnd.sirejapp.di

import org.koin.core.module.Module

/** Platform-specific dependencies (the DriverFactory and the Ktor HttpClientEngine). */
expect val platformModule: Module
