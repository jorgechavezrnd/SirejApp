package com.jorgechavezrnd.sirejapp.domain.repository

import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import kotlinx.coroutines.flow.Flow

interface CaseRepository {
    /** Emits the full list every time the data changes. */
    fun getAllCases(): Flow<List<JudicialCase>>

    /** Emits the cases matching [query] and, unless it is null or "Todos", [statusFilter]. */
    fun searchCases(query: String, statusFilter: String? = null): Flow<List<JudicialCase>>

    suspend fun getCaseById(id: String): JudicialCase?

    /** Inserts the case, or replaces it if one with the same id already exists. */
    suspend fun insertCase(judicialCase: JudicialCase)

    suspend fun deleteCase(id: String)
}
