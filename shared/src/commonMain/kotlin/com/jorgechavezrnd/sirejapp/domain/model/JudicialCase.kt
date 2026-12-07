package com.jorgechavezrnd.sirejapp.domain.model

/**
 * Causa judicial registrada en SIREJ.
 */
data class JudicialCase(
    val id: String,
    val caseNumber: String,
    val court: String,
    val matter: String,
    val status: String,
    val summary: String,
    val lastUpdate: String,
)

/**
 * Valores de estado procesal reconocidos por el sistema.
 */
object CaseStatus {
    const val ALL = "Todos"
    const val IN_PROGRESS = "En Trámite"
    const val RESOLVED = "Resuelto"
    const val ON_APPEAL = "En Apelación"

    val filters: List<String> = listOf(ALL, IN_PROGRESS, RESOLVED, ON_APPEAL)
}
