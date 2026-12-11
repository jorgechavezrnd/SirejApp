package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.data.repository.OpenMeteoWeatherRepository
import com.jorgechavezrnd.sirejapp.data.repository.SqlDelightCaseRepository
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import com.jorgechavezrnd.sirejapp.domain.repository.WeatherRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::SqlDelightCaseRepository) bind CaseRepository::class
    singleOf(::OpenMeteoWeatherRepository) bind WeatherRepository::class
}
