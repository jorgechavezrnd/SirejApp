package com.jorgechavezrnd.sirejapp.di

import com.jorgechavezrnd.sirejapp.presentation.viewmodel.CaseFormViewModel
import com.jorgechavezrnd.sirejapp.presentation.viewmodel.CaseListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::CaseListViewModel)
    // The case id comes from the screen as a parameter: koinViewModel { parametersOf(caseId) }.
    viewModel { params -> CaseFormViewModel(caseId = params.getOrNull(), repository = get()) }
}
