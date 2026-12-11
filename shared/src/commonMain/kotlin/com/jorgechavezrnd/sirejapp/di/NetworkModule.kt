package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.data.remote.OpenMeteoApi
import com.jorgechavezrnd.sirejapp.data.remote.createHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.koin.dsl.onClose

/** The HttpClientEngine is provided by [platformModule]. */
val networkModule = module {
    single<HttpClient> { createHttpClient(get<HttpClientEngine>()) } onClose { it?.close() }
    singleOf(::OpenMeteoApi)
}
