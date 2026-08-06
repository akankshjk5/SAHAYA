package com.sahaaya.feature.dashboard

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sahaaya.feature.dashboard.caregiver.CaregiverDashboardScreen
import com.sahaaya.feature.dashboard.patient.PatientDashboardScreen

/**
 * Dashboard routes.
 *
 * The callbacks are passed in from `:app` rather than resolved here, because a
 * dashboard links to screens owned by *other* feature modules (profile,
 * pairing). Keeping the wiring in the app module is what stops the feature
 * modules depending on each other.
 */
object DashboardRoutes {
    const val PATIENT = "dashboard/patient"
    const val CAREGIVER = "dashboard/caregiver"
}

fun NavGraphBuilder.patientDashboard(
    onOpenProfile: () -> Unit,
    onOpenEmergencyContacts: () -> Unit,
    onOpenPairing: () -> Unit,
) {
    composable(DashboardRoutes.PATIENT) {
        PatientDashboardScreen(
            onOpenProfile = onOpenProfile,
            onOpenEmergencyContacts = onOpenEmergencyContacts,
            onOpenPairing = onOpenPairing,
        )
    }
}

fun NavGraphBuilder.caregiverDashboard(
    onOpenProfile: () -> Unit,
    onAddPatient: () -> Unit,
    onOpenPatient: (patientId: String) -> Unit,
) {
    composable(DashboardRoutes.CAREGIVER) {
        CaregiverDashboardScreen(
            onOpenProfile = onOpenProfile,
            onAddPatient = onAddPatient,
            onOpenPatient = onOpenPatient,
        )
    }
}
