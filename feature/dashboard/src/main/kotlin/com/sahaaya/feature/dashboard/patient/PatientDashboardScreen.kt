package com.sahaaya.feature.dashboard.patient

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahaaya.common.components.ActionCard
import com.sahaaya.common.components.Banner
import com.sahaaya.common.components.BannerTone
import com.sahaaya.common.components.LoadingState
import com.sahaaya.common.components.SahaayaCard
import com.sahaaya.common.components.SahaayaScreen
import com.sahaaya.common.components.StatusChip
import com.sahaaya.common.theme.Dimens
import com.sahaaya.common.theme.SahaayaTheme
import com.sahaaya.domain.model.PatientProfile
import com.sahaaya.domain.model.Role
import com.sahaaya.domain.model.User

@Composable
fun PatientDashboardScreen(
    onOpenProfile: () -> Unit,
    onOpenEmergencyContacts: () -> Unit,
    onOpenPairing: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PatientDashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PatientDashboardContent(
        state = state,
        onOpenProfile = onOpenProfile,
        onOpenEmergencyContacts = onOpenEmergencyContacts,
        onOpenPairing = onOpenPairing,
        onSignOut = viewModel::signOut,
        modifier = modifier,
    )
}

/**
 * The patient's home screen.
 *
 * Kept deliberately short. Someone with moderate dementia should be able to
 * look at this and understand two things: who is looking after them, and that
 * the app is working. Everything else is one tap away, not on this screen.
 */
@Composable
private fun PatientDashboardContent(
    state: PatientDashboardUiState,
    onOpenProfile: () -> Unit,
    onOpenEmergencyContacts: () -> Unit,
    onOpenPairing: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) {
        LoadingState(label = "Loading your details")
        return
    }

    SahaayaScreen(
        title = state.user?.firstName?.let { "Hello, $it" } ?: "Sahaaya",
        modifier = modifier,
        actions = {
            IconButton(onClick = onSignOut) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign out",
                )
            }
        },
    ) {
        if (state.errorMessage != null) {
            Banner(message = state.errorMessage)
        }

        // Who is watching over me. This is the single most reassuring fact the
        // screen can state, so it comes first and is stated in plain words.
        SahaayaCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Your care circle",
                    style = MaterialTheme.typography.titleMedium,
                )
                StatusChip(
                    label = if (state.hasNoCaregiver) "Not linked" else "Linked",
                    tone = if (state.hasNoCaregiver) BannerTone.Info else BannerTone.Success,
                )
            }

            if (state.hasNoCaregiver) {
                Text(
                    text = "No caregiver is linked yet. Tap \"Link a caregiver\" below " +
                        "and read out the code that appears.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                state.caregivers.forEach { pairing ->
                    Text(
                        text = pairing.caregiverName.ifBlank { "Caregiver" },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Text(
                    text = if (state.caregivers.size == 1) {
                        "1 caregiver can see your profile and will be alerted if you need help."
                    } else {
                        "${state.caregivers.size} caregivers can see your profile and " +
                            "will be alerted if you need help."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.needsProfileCompletion) {
            Banner(
                message = "Your profile is missing details a caregiver would need " +
                    "in an emergency. Tap \"My profile\" to finish it.",
                tone = BannerTone.Info,
            )
        }

        if (state.hasNoEmergencyContact) {
            Banner(
                message = "No emergency contact saved yet. Add at least one person " +
                    "who should be called first.",
                tone = BannerTone.Info,
            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpaceXs))

        ActionCard(
            title = "Link a caregiver",
            subtitle = "Show a code for someone to add you",
            icon = Icons.Filled.QrCode2,
            onClick = onOpenPairing,
        )

        ActionCard(
            title = "My profile",
            subtitle = "Name, contact details and medical information",
            icon = Icons.Filled.Person,
            onClick = onOpenProfile,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            iconBackground = MaterialTheme.colorScheme.secondaryContainer,
        )

        ActionCard(
            title = "Emergency contacts",
            subtitle = if (state.emergencyContacts.isEmpty()) {
                "None saved yet"
            } else {
                "${state.emergencyContacts.size} saved"
            },
            icon = Icons.Filled.ContactPhone,
            onClick = onOpenEmergencyContacts,
            iconTint = MaterialTheme.colorScheme.onErrorContainer,
            iconBackground = MaterialTheme.colorScheme.errorContainer,
        )

        Spacer(modifier = Modifier.height(Dimens.SpaceSm))

        Text(
            text = "Fall detection, safe-zone alerts and medication reminders " +
                "arrive in the next release. Your caregiver link and profile are " +
                "what those features will use.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PatientDashboardPreview() {
    SahaayaTheme {
        PatientDashboardContent(
            state = PatientDashboardUiState(
                user = User(
                    uid = "u1",
                    email = "ibbani@example.com",
                    displayName = "Ibbani H G",
                    role = Role.PATIENT,
                ),
                profile = PatientProfile(uid = "u1"),
                isLoading = false,
            ),
            onOpenProfile = {},
            onOpenEmergencyContacts = {},
            onOpenPairing = {},
            onSignOut = {},
        )
    }
}
