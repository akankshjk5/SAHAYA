package com.sahaaya.feature.dashboard.caregiver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahaaya.core.result.Outcome
import com.sahaaya.domain.model.CaregiverProfile
import com.sahaaya.domain.model.Pairing
import com.sahaaya.domain.model.User
import com.sahaaya.domain.repository.AuthRepository
import com.sahaaya.domain.usecase.auth.SignOutUseCase
import com.sahaaya.domain.usecase.pairing.ObserveCaregiverPatientsUseCase
import com.sahaaya.domain.usecase.pairing.RevokePairingUseCase
import com.sahaaya.domain.usecase.profile.ObserveCaregiverProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CaregiverDashboardUiState(
    val user: User? = null,
    val profile: CaregiverProfile? = null,
    val patients: List<Pairing> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val unlinkingPairingId: String? = null,
) {
    val hasNoPatients: Boolean get() = patients.isEmpty()
}

@HiltViewModel
class CaregiverDashboardViewModel @Inject constructor(
    authRepository: AuthRepository,
    observeCaregiverProfile: ObserveCaregiverProfileUseCase,
    observePatients: ObserveCaregiverPatientsUseCase,
    private val revokePairingUseCase: RevokePairingUseCase,
    private val signOutUseCase: SignOutUseCase,
) : ViewModel() {

    private val uid = authRepository.currentUserId()

    private val transientError = MutableStateFlow<String?>(null)
    private val unlinking = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CaregiverDashboardUiState> =
        if (uid == null) {
            flowOf(
                CaregiverDashboardUiState(
                    isLoading = false,
                    errorMessage = "You are signed out. Please sign in again.",
                ),
            )
        } else {
            combine(
                observeCaregiverProfile(uid),
                observePatients(uid),
                transientError,
                unlinking,
            ) { snapshot, patients, error, unlinkingId ->
                CaregiverDashboardUiState(
                    user = snapshot.user,
                    profile = snapshot.profile,
                    patients = patients,
                    isLoading = false,
                    errorMessage = error,
                    unlinkingPairingId = unlinkingId,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CaregiverDashboardUiState(),
        )

    /**
     * Ends the link with a patient.
     *
     * No optimistic update: the list is driven by the Firestore listener, so the
     * row disappears only once the write has actually landed. For something that
     * decides who receives a fall alert, the screen must not claim a change that
     * has not happened.
     */
    fun unlinkPatient(pairingId: String) {
        if (unlinking.value != null) return
        unlinking.update { pairingId }

        viewModelScope.launch {
            when (val result = revokePairingUseCase(pairingId)) {
                is Outcome.Success -> transientError.update { null }
                is Outcome.Failure -> transientError.update { result.error.message }
            }
            unlinking.update { null }
        }
    }

    fun onErrorShown() {
        transientError.update { null }
    }

    fun signOut() {
        viewModelScope.launch {
            when (val result = signOutUseCase()) {
                is Outcome.Success -> transientError.update { null }
                is Outcome.Failure -> transientError.update { result.error.message }
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
