package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.data.repository.SqlDelightCaseRepository
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::SqlDelightCaseRepository) bind CaseRepository::class
}
