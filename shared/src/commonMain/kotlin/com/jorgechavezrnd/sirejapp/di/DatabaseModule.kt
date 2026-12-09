package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.data.local.DriverFactory
import com.jorgechavezrnd.sirejapp.data.local.createDatabase
import com.jorgechavezrnd.sirejapp.database.SirejDatabase
import org.koin.dsl.module

val databaseModule = module {
    single<SirejDatabase> { createDatabase(get<DriverFactory>()) }
}
