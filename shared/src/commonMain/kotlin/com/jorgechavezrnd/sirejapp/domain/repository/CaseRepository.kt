package com.jorgechavezrnd.sirejapp.domain.repository

import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase

interface CaseRepository {
    fun getAllCases(): List<JudicialCase>
    fun searchCases(query: String, statusFilter: String? = null): List<JudicialCase>
}
