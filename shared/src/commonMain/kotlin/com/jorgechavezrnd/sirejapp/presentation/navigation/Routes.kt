package com.jorgechavezrnd.sirejapp.presentation.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/** Destination: list of cases (start screen). */
@Serializable
data object CaseListRoute : NavKey

/** Destination: form to create a case (caseId = null) or edit an existing one. */
@Serializable
data class CaseFormRoute(val caseId: String? = null) : NavKey

/**
 * Lets the back stack be saved and restored (rotation, process death) on every platform.
 * Outside Android there is no reflection, so every NavKey subtype must be registered here.
 */
val navSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(CaseListRoute::class, CaseListRoute.serializer())
            subclass(CaseFormRoute::class, CaseFormRoute.serializer())
        }
    }
}

/** Result sent from the form back to the list, shown there in a Snackbar. */
data class CaseFormResult(val message: String)
