package com.sahaaya.feature.dashboard.patient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahaaya.core.result.Outcome
import com.sahaaya.domain.model.EmergencyContact
import com.sahaaya.domain.model.Pairing
import com.sahaaya.domain.model.PatientProfile
import com.sahaaya.domain.model.User
import com.sahaaya.domain.repository.AuthRepository
import com.sahaaya.domain.usecase.auth.SignOutUseCase
import com.sahaaya.domain.usecase.pairing.ObservePatientCaregiversUseCase
import com.sahaaya.domain.usecase.profile.ObserveEmergencyContactsUseCase
import com.sahaaya.domain.usecase.profile.ObservePatientProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientDashboardUiState(
    val user: User? = null,
    val profile: PatientProfile? = null,
    val caregivers: List<Pairing> = emptyList(),
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
) {
    /** Drives the "finish setting up" prompt. */
    val needsProfileCompletion: Boolean
        get() = profile?.isSufficientForCare == false

    val hasNoCaregiver: Boolean get() = caregivers.isEmpty()

    val hasNoEmergencyContact: Boolean get() = emergencyContacts.isEmpty()
}

@HiltViewModel
class PatientDashboardViewModel @Inject constructor(
    authRepository: AuthRepository,
    observePatientProfile: ObservePatientProfileUseCase,
    observeCaregivers: ObservePatientCaregiversUseCase,
    observeEmergencyContacts: ObserveEmergencyContactsUseCase,
    private val signOutUseCase: SignOutUseCase,
) : ViewModel() {

    private val uid = authRepository.currentUserId()

    private val signOutError = MutableStateFlow<String?>(null)

    /**
     * One state stream built from three live Firestore listeners.
     *
     * [SharingStarted.WhileSubscribed] with a 5-second grace period keeps the
     * listeners attached across a configuration change but tears them down when
     * the user actually leaves - Firestore listeners cost battery, and this app
     * is expected to sit on a phone all day.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<PatientDashboardUiState> =
        if (uid == null) {
            flowOf(
                PatientDashboardUiState(
                    isLoading = false,
                    errorMessage = "You are signed out. Please sign in again.",
                ),
            )
        } else {
            combine(
                observePatientProfile(uid),
                observeCaregivers(uid),
                observeEmergencyContacts(uid),
                signOutError,
            ) { snapshot, caregivers, contacts, error ->
                PatientDashboardUiState(
                    user = snapshot.user,
                    profile = snapshot.profile,
                    caregivers = caregivers,
                    emergencyContacts = contacts,
                    isLoading = false,
                    errorMessage = error,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PatientDashboardUiState(),
        )

    fun signOut() {
        viewModelScope.launch {
            when (val result = signOutUseCase()) {
                is Outcome.Success -> signOutError.update { null }
                is Outcome.Failure -> signOutError.update { result.error.message }
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
