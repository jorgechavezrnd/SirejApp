package com.jorgechavezrnd.sirejapp.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.includes

/**
 * Starts Koin with all the app modules.
 * Android calls it from SirejApplication (passing the Context) and iOS from iOSApp.swift.
 */
fun initKoin(configuration: KoinAppDeclaration? = null) {
    startKoin {
        includes(configuration)
        modules(platformModule, databaseModule, networkModule, repositoryModule, appModule)
    }
}
