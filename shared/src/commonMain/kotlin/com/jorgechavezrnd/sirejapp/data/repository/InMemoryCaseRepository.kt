package com.jorgechavezrnd.sirejapp.data.repository

import com.jorgechavezrnd.sirejapp.domain.model.CaseStatus
import com.jorgechavezrnd.sirejapp.domain.model.JudicialCase
import com.jorgechavezrnd.sirejapp.domain.repository.CaseRepository

class InMemoryCaseRepository : CaseRepository {

    private val cases: List<JudicialCase> = listOf(
        JudicialCase(
            id = "CASE-101",
            caseNumber = "EXP-2026-LPZ-012",
            court = "Juzgado Público Civil y Comercial 1º de La Paz",
            matter = "Civil",
            status = CaseStatus.IN_PROGRESS,
            summary = "Demanda de cumplimiento de contrato de compraventa de inmueble en la zona de Sopocachi.",
            lastUpdate = "04/12/2026",
        ),
        JudicialCase(
            id = "CASE-102",
            caseNumber = "EXP-2026-SCZ-104",
            court = "Tribunal de Sentencia Penal 2º de Santa Cruz",
            matter = "Penal",
            status = CaseStatus.ON_APPEAL,
            summary = "Proceso penal por estafa agravada; sentencia condenatoria recurrida en apelación restringida.",
            lastUpdate = "02/12/2026",
        ),
        JudicialCase(
            id = "CASE-103",
            caseNumber = "EXP-2026-CBB-088",
            court = "Juzgado Público de Familia 3º de Cochabamba",
            matter = "Familiar",
            status = CaseStatus.RESOLVED,
            summary = "Asistencia familiar y régimen de visitas; resolución homologando acuerdo de partes.",
            lastUpdate = "28/11/2026",
        ),
        JudicialCase(
            id = "CASE-104",
            caseNumber = "EXP-2026-ORU-045",
            court = "Juzgado de Trabajo y Seguridad Social 1º de Oruro",
            matter = "Laboral",
            status = CaseStatus.IN_PROGRESS,
            summary = "Demanda de pago de beneficios sociales e indemnización por despido injustificado.",
            lastUpdate = "01/12/2026",
        ),
        JudicialCase(
            id = "CASE-105",
            caseNumber = "EXP-2026-CHQ-023",
            court = "Juzgado Público Civil y Comercial 4º de Sucre",
            matter = "Civil",
            status = CaseStatus.RESOLVED,
            summary = "Acción de usucapión decenal sobre predio urbano; sentencia ejecutoriada.",
            lastUpdate = "25/11/2026",
        ),
    )

    override fun getAllCases(): List<JudicialCase> = cases

    override fun searchCases(query: String, statusFilter: String?): List<JudicialCase> {
        val normalizedQuery = query.trim()
        val applyStatus = statusFilter != null && statusFilter != CaseStatus.ALL

        return cases.filter { case ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                case.caseNumber.contains(normalizedQuery, ignoreCase = true) ||
                case.court.contains(normalizedQuery, ignoreCase = true) ||
                case.matter.contains(normalizedQuery, ignoreCase = true)
            val matchesStatus = !applyStatus || case.status.equals(statusFilter, ignoreCase = true)
            matchesQuery && matchesStatus
        }
    }
}
