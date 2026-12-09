package com.jorgechavezrnd.sirejapp.di

import org.koin.core.module.Module

/** Platform-specific dependencies (for example, the DriverFactory). */
expect val platformModule: Module
