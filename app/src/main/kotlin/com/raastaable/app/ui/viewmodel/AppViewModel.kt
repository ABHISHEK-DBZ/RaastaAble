package com.raastaable.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raastaable.core.common.AppResult
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.IdGenerator
import com.raastaable.core.data.preferences.AppPreferencesDataStore
import com.raastaable.core.data.preferences.ThemePreference
import com.raastaable.core.domain.model.ConsentRecord
import com.raastaable.core.domain.model.ConsentType
import com.raastaable.core.domain.model.MobilityAidType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.SyncQueueSummary
import com.raastaable.core.domain.model.UserProfile
import com.raastaable.core.domain.repository.AuthRepository
import com.raastaable.core.domain.repository.ConsentRepository
import com.raastaable.core.domain.repository.MapRepository
import com.raastaable.core.domain.repository.ProfileRepository
import com.raastaable.core.domain.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val consentRepository: ConsentRepository,
    private val syncRepository: SyncRepository,
    private val mapRepository: MapRepository,
    private val prefs: AppPreferencesDataStore,
    private val clock: ClockProvider
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val onboardingCompleted: StateFlow<Boolean> = prefs.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val themePreference: StateFlow<ThemePreference> = prefs.themePreference
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePreference.SYSTEM)

    val syncSummary: StateFlow<SyncQueueSummary> = syncRepository.observeSyncSummary()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SyncQueueSummary(0, 0, 0, null)
        )

    val mobilityProfile: StateFlow<MobilityProfile?> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(null) else profileRepository.observeMobilityProfile(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val consents: StateFlow<List<ConsentRecord>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else consentRepository.observeConsents(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isFirebaseConfigured: Boolean
        get() = authRepository.isFirebaseConfigured

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            mapRepository.seedInitialSegmentsIfEmpty()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(true)
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch {
            prefs.setThemePreference(theme)
        }
    }

    fun continueAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = authRepository.continueAsGuest()) {
                is AppResult.Success -> onSuccess()
                is AppResult.Error -> _statusMessage.value = res.message
            }
            _isBusy.value = false
        }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = authRepository.signIn(email, password)) {
                is AppResult.Success -> onSuccess()
                is AppResult.Error -> _statusMessage.value = res.message
            }
            _isBusy.value = false
        }
    }

    fun register(email: String, password: String, displayName: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = authRepository.register(email, password, displayName)) {
                is AppResult.Success -> {
                    _statusMessage.value = "Account created. Please verify your email."
                    onSuccess()
                }
                is AppResult.Error -> _statusMessage.value = res.message
            }
            _isBusy.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = authRepository.sendPasswordReset(email)) {
                is AppResult.Success -> _statusMessage.value = "Password reset link sent to $email."
                is AppResult.Error -> _statusMessage.value = res.message
            }
            _isBusy.value = false
        }
    }

    fun saveMobilityProfile(
        aidType: MobilityAidType,
        maxSlope: Float,
        preferRamps: Boolean,
        avoidStairs: Boolean,
        avoidHighKerbs: Boolean,
        maxKerbCm: Float,
        simplifiedMode: Boolean,
        emphasizeAccessibility: Boolean,
        onSaved: () -> Unit = {}
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val existing = mobilityProfile.value
            val profile = MobilityProfile(
                id = existing?.id ?: IdGenerator.newUuid(),
                userId = user.id,
                mobilityAidType = aidType,
                maxAcceptableSlopePercent = maxSlope,
                preferRamps = preferRamps,
                avoidStairs = avoidStairs,
                avoidHighKerbs = avoidHighKerbs,
                maxKerbHeightCm = maxKerbCm,
                maxDetourMeters = existing?.maxDetourMeters ?: 500,
                simplifiedListMode = simplifiedMode,
                emphasizeAccessibilityInfo = emphasizeAccessibility,
                updatedAtUtc = clock.nowUtcMillis()
            )
            profileRepository.saveMobilityProfile(profile)
            _statusMessage.value = "Mobility profile saved locally."
            onSaved()
        }
    }

    fun updateConsent(type: ConsentType, granted: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            consentRepository.setConsent(user.id, type, granted)
        }
    }

    fun triggerSyncNow() {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = syncRepository.triggerImmediateSync()) {
                is AppResult.Success -> _statusMessage.value = "Synced ${res.data} item(s)."
                is AppResult.Error -> _statusMessage.value = res.message
            }
            _isBusy.value = false
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSignedOut()
        }
    }

    fun deleteAllLocalData(onDeleted: () -> Unit) {
        viewModelScope.launch {
            authRepository.deleteLocalAccountAndData()
            _statusMessage.value = "All local user data deleted."
            onDeleted()
        }
    }
}
