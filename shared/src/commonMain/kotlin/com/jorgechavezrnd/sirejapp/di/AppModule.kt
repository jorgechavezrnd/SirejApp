package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.presentation.viewmodel.CaseListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::CaseListViewModel)
}
