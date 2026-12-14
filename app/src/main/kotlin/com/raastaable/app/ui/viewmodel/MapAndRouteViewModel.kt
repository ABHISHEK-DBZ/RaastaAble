package com.raastaable.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raastaable.core.common.AppResult
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.GeohashUtil
import com.raastaable.core.common.IdGenerator
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.Barrier
import com.raastaable.core.domain.model.BarrierType
import com.raastaable.core.domain.model.MobilityAidType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.RouteSegment
import com.raastaable.core.domain.model.SyncStatus
import com.raastaable.core.domain.model.VerificationStatus
import com.raastaable.core.domain.navigation.AccessibilityRouteEngine
import com.raastaable.core.domain.navigation.RouteOption
import com.raastaable.core.domain.repository.AuthRepository
import com.raastaable.core.domain.repository.MapRepository
import com.raastaable.core.domain.repository.ObservationRepository
import com.raastaable.core.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MapAndRouteViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val observationRepository: ObservationRepository,
    private val mapRepository: MapRepository,
    private val clock: ClockProvider
) : ViewModel() {

    private val routeEngine = AccessibilityRouteEngine()

    val barriers: StateFlow<List<Barrier>> = observationRepository.observeAllBarriers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routeSegments: StateFlow<List<RouteSegment>> = mapRepository.observeRouteSegments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userObservations: StateFlow<List<Observation>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else observationRepository.observeObservations(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _routeOptions = MutableStateFlow<List<RouteOption>>(emptyList())
    val routeOptions: StateFlow<List<RouteOption>> = _routeOptions.asStateFlow()

    private val _selectedRouteIndex = MutableStateFlow(0)
    val selectedRouteIndex: StateFlow<Int> = _selectedRouteIndex.asStateFlow()

    private val _reportFeedback = MutableStateFlow<String?>(null)
    val reportFeedback: StateFlow<String?> = _reportFeedback.asStateFlow()

    fun clearReportFeedback() {
        _reportFeedback.value = null
    }

    fun submitBarrierReport(
        barrierType: BarrierType,
        accessibilityState: AccessibilityState,
        description: String,
        latitude: Double,
        longitude: Double,
        localImagePath: String?,
        imageUploadConsented: Boolean,
        isPublicSubmission: Boolean,
        confidence: Float? = null,
        modelVersion: String? = null,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val user = authRepository.currentUser.firstOrNull()
                ?: (authRepository.continueAsGuest() as? AppResult.Success)?.data
                ?: return@launch

            val now = clock.nowUtcMillis()
            val obs = Observation(
                id = IdGenerator.newUuid(),
                userId = user.id,
                barrierType = barrierType,
                accessibilityState = accessibilityState,
                description = description.trim(),
                latitude = latitude,
                longitude = longitude,
                geohash = GeohashUtil.encode(latitude, longitude),
                localImagePath = localImagePath,
                remoteImageUrl = null,
                imageUploadConsented = imageUploadConsented,
                isPublicSubmission = isPublicSubmission,
                confidence = confidence,
                modelVersion = modelVersion,
                verificationStatus = if (isPublicSubmission) VerificationStatus.PENDING_MODERATION else VerificationStatus.LOCAL_ONLY,
                syncStatus = SyncStatus.LOCAL_ONLY,
                createdAtUtc = now,
                updatedAtUtc = now
            )
            when (val res = observationRepository.saveObservation(obs)) {
                is AppResult.Success -> {
                    _reportFeedback.value = if (isPublicSubmission) {
                        "Saved locally and queued for sync."
                    } else {
                        "Private observation saved locally."
                    }
                    onSaved()
                }
                is AppResult.Error -> _reportFeedback.value = res.message
            }
        }
    }

    fun deleteObservation(id: String) {
        viewModelScope.launch {
            observationRepository.softDeleteObservation(id)
            _reportFeedback.value = "Observation deleted."
        }
    }

    fun verifySegment(segmentId: String, state: AccessibilityState) {
        viewModelScope.launch {
            mapRepository.updateSegmentVerification(segmentId, state)
            _reportFeedback.value = "Segment updated to ${state.name.replace('_', ' ').lowercase()}."
        }
    }

    fun planRoutes(startNodeId: String, endNodeId: String) {
        viewModelScope.launch {
            val user = authRepository.currentUser.firstOrNull()
            val profile = user?.let { profileRepository.observeMobilityProfile(it.id).firstOrNull() }
                ?: MobilityProfile(
                    id = "default",
                    userId = user?.id ?: "guest",
                    mobilityAidType = MobilityAidType.MANUAL_WHEELCHAIR,
                    maxAcceptableSlopePercent = 6.0f,
                    preferRamps = true,
                    avoidStairs = true,
                    avoidHighKerbs = true,
                    maxKerbHeightCm = 3.0f,
                    maxDetourMeters = 500,
                    simplifiedListMode = false,
                    emphasizeAccessibilityInfo = true,
                    updatedAtUtc = clock.nowUtcMillis()
                )
            val segments = routeSegments.value
            val options = routeEngine.planRoutes(
                segments = segments,
                startNodeId = startNodeId,
                endNodeId = endNodeId,
                profile = profile,
                nowUtcMillis = clock.nowUtcMillis()
            )
            _routeOptions.value = options
            _selectedRouteIndex.value = 0
        }
    }

    fun selectRoute(index: Int) {
        _selectedRouteIndex.value = index
    }
}
