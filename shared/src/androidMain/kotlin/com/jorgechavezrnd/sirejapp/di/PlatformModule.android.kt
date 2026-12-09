package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.data.local.DriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { DriverFactory(androidContext()) }
}
