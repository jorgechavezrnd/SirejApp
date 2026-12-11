package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.data.local.DriverFactory
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { DriverFactory() }
    single<HttpClientEngine> { Darwin.create() }
}
