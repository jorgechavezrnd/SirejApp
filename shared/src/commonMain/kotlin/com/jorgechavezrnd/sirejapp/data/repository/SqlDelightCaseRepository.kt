package com.jorgechavezrnd.sirejapp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.jorgechavezrnd.sirejapp.database.JudicialCaseEntity
import com.jorgechavezrnd.sirejapp.database.SirejDatabase
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightCaseRepository(database: SirejDatabase) : CaseRepository {

    private val queries = database.judicialCaseQueries

    override fun getAllCases(): Flow<List<JudicialCase>> =
        queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map { it.toDomain() } }

    override fun searchCases(query: String, statusFilter: String?): Flow<List<JudicialCase>> =
        queries.searchCases(
            query = query.trim(),
            status = statusFilter?.takeUnless { it == CaseStatus.ALL },
        )
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun getCaseById(id: String): JudicialCase? =
        withContext(Dispatchers.IO) {
            queries.selectById(id).executeAsOneOrNull()?.toDomain()
        }

    override suspend fun insertCase(judicialCase: JudicialCase) {
        withContext(Dispatchers.IO) {
            queries.insertCase(
                id = judicialCase.id,
                caseNumber = judicialCase.caseNumber,
                court = judicialCase.court,
                matter = judicialCase.matter,
                status = judicialCase.status,
                summary = judicialCase.summary,
                lastUpdate = judicialCase.lastUpdate,
            )
        }
    }

    override suspend fun updateCase(judicialCase: JudicialCase) {
        withContext(Dispatchers.IO) {
            queries.updateCase(
                caseNumber = judicialCase.caseNumber,
                court = judicialCase.court,
                matter = judicialCase.matter,
                status = judicialCase.status,
                summary = judicialCase.summary,
                lastUpdate = judicialCase.lastUpdate,
                id = judicialCase.id,
            )
        }
    }

    override suspend fun deleteCase(id: String) {
        withContext(Dispatchers.IO) {
            queries.deleteCase(id)
        }
    }

    override suspend fun isCaseNumberTaken(caseNumber: String, excludeId: String?): Boolean =
        withContext(Dispatchers.IO) {
            queries.countByCaseNumber(caseNumber = caseNumber.trim(), excludeId = excludeId)
                .executeAsOne() > 0
        }
}

/** Maps a database row to the domain model. */
private fun JudicialCaseEntity.toDomain(): JudicialCase = JudicialCase(
    id = id,
    caseNumber = caseNumber,
    court = court,
    matter = matter,
    status = status,
    summary = summary,
    lastUpdate = lastUpdate,
)
