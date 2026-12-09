package com.jorgechavezrnd.sirejapp.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jorgechavezrnd.sirejapp.data.repository.SqlDelightCaseRepository
import com.jorgechavezrnd.sirejapp.database.SirejDatabase
import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SqlDelightCaseRepositoryTest {

    private lateinit var driver: SqlDriver
    private lateinit var repository: SqlDelightCaseRepository

    @BeforeTest
    fun setUp() {
        // In-memory SQLite database: each test starts with a fresh database
        // that already contains the 5 sample cases from the INSERT in JudicialCase.sq.
        driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        SirejDatabase.Schema.create(driver)
        repository = SqlDelightCaseRepository(SirejDatabase(driver))
    }

    @AfterTest
    fun tearDown() {
        driver.close()
    }

    @Test
    fun database_contains_sample_cases() = runBlocking {
        val cases = repository.getAllCases().first()

        assertEquals(5, cases.size)
    }

    @Test
    fun search_by_case_number_ignores_case() = runBlocking {
        val cases = repository.searchCases("scz").first()

        assertEquals(listOf("EXP-2026-SCZ-104"), cases.map { it.caseNumber })
    }

    @Test
    fun search_by_matter() = runBlocking {
        val cases = repository.searchCases("civil").first()

        assertEquals(listOf("CASE-101", "CASE-105"), cases.map { it.id })
    }

    @Test
    fun filter_by_status() = runBlocking {
        val cases = repository.searchCases("", CaseStatus.RESOLVED).first()

        assertEquals(listOf("CASE-103", "CASE-105"), cases.map { it.id })
    }

    @Test
    fun status_all_does_not_filter() = runBlocking {
        val cases = repository.searchCases("", CaseStatus.ALL).first()

        assertEquals(5, cases.size)
    }

    @Test
    fun query_and_status_are_combined() = runBlocking {
        val cases = repository.searchCases("civil", CaseStatus.RESOLVED).first()

        assertEquals(listOf("EXP-2026-CHQ-023"), cases.map { it.caseNumber })
    }

    @Test
    fun insert_new_case() = runBlocking {
        val newCase = JudicialCase(
            id = "CASE-106",
            caseNumber = "EXP-2026-TJA-007",
            court = "Juzgado Público Civil 1º de Tarija",
            matter = "Civil",
            status = CaseStatus.IN_PROGRESS,
            summary = "Demanda de división y partición de bienes.",
            lastUpdate = "05/12/2026",
        )

        repository.insertCase(newCase)

        assertEquals(6, repository.getAllCases().first().size)
        assertEquals(newCase, repository.getCaseById("CASE-106"))
    }

    @Test
    fun insert_with_existing_id_replaces_case() = runBlocking {
        val updated = repository.getCaseById("CASE-101")!!.copy(status = CaseStatus.RESOLVED)

        repository.insertCase(updated)

        assertEquals(5, repository.getAllCases().first().size)
        assertEquals(CaseStatus.RESOLVED, repository.getCaseById("CASE-101")?.status)
    }

    @Test
    fun delete_case() = runBlocking {
        repository.deleteCase("CASE-101")

        assertEquals(4, repository.getAllCases().first().size)
        assertNull(repository.getCaseById("CASE-101"))
    }
}
