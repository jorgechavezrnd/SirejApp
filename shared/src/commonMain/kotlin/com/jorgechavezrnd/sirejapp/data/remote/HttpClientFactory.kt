package com.jorgechavezrnd.sirejapp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Builds the shared [HttpClient]. The [engine] comes from each platform
 * (OkHttp on Android, Darwin on iOS) or from a MockEngine in tests.
 */
fun createHttpClient(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
    // Non-2xx responses throw an exception instead of failing later while parsing.
    expectSuccess = true

    install(ContentNegotiation) {
        json(
            Json {
                // The API returns more fields than we use (units, elevation, winddirection...).
                ignoreUnknownKeys = true
            },
        )
    }

    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 15_000
    }
}
