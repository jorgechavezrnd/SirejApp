package com.jorgechavezrnd.sirejapp.domain.model

/**
 * Judicial case registered in SIREJ.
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
 * Procedural status values recognized by the system.
 */
object CaseStatus {
    const val ALL = "Todos"
    const val IN_PROGRESS = "En Trámite"
    const val RESOLVED = "Resuelto"
    const val ON_APPEAL = "En Apelación"

    /** Statuses a case can have. */
    val values: List<String> = listOf(IN_PROGRESS, RESOLVED, ON_APPEAL)

    /** Options for the list filter: every status plus "Todos". */
    val filters: List<String> = listOf(ALL) + values
}

/**
 * Legal matters recognized by the system.
 */
object CaseMatter {
    const val CIVIL = "Civil"
    const val CRIMINAL = "Penal"
    const val FAMILY = "Familiar"
    const val LABOR = "Laboral"

    val values: List<String> = listOf(CIVIL, CRIMINAL, FAMILY, LABOR)
}
