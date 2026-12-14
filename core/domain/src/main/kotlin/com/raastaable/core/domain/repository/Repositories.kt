package com.raastaable.core.domain.repository

import com.raastaable.core.common.AppResult
import com.raastaable.core.domain.model.Barrier
import com.raastaable.core.domain.model.ConsentRecord
import com.raastaable.core.domain.model.ConsentType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.ModelMetadata
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.RouteSegment
import com.raastaable.core.domain.model.SyncQueueSummary
import com.raastaable.core.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<UserProfile?>
    val isFirebaseConfigured: Boolean

    suspend fun continueAsGuest(): AppResult<UserProfile>
    suspend fun signIn(email: String, password: String): AppResult<UserProfile>
    suspend fun register(email: String, password: String, displayName: String): AppResult<UserProfile>
    suspend fun sendPasswordReset(email: String): AppResult<Unit>
    suspend fun sendEmailVerification(): AppResult<Unit>
    suspend fun signOut(): AppResult<Unit>
    suspend fun deleteLocalAccountAndData(): AppResult<Unit>
}

interface ProfileRepository {
    fun observeMobilityProfile(userId: String): Flow<MobilityProfile?>
    suspend fun saveMobilityProfile(profile: MobilityProfile): AppResult<Unit>
}

interface ObservationRepository {
    fun observeObservations(userId: String): Flow<List<Observation>>
    fun observeAllBarriers(): Flow<List<Barrier>>
    suspend fun getObservationById(id: String): Observation?
    suspend fun saveObservation(observation: Observation): AppResult<Observation>
    suspend fun updateObservation(observation: Observation): AppResult<Unit>
    suspend fun softDeleteObservation(id: String): AppResult<Unit>
}

interface MapRepository {
    fun observeRouteSegments(): Flow<List<RouteSegment>>
    suspend fun seedInitialSegmentsIfEmpty(): Unit
    suspend fun updateSegmentVerification(segmentId: String, state: com.raastaable.core.domain.model.AccessibilityState): AppResult<Unit>
}

interface SyncRepository {
    fun observeSyncSummary(): Flow<SyncQueueSummary>
    suspend fun enqueueObservationSync(observationId: String): Unit
    suspend fun enqueueProfileSync(userId: String): Unit
    suspend fun triggerImmediateSync(): AppResult<Int>
}

interface ConsentRepository {
    fun observeConsents(userId: String): Flow<List<ConsentRecord>>
    suspend fun setConsent(userId: String, type: ConsentType, granted: Boolean): AppResult<Unit>
    suspend fun hasConsent(userId: String, type: ConsentType): Boolean
}

interface ModelRepository {
    fun observeModelMetadata(): Flow<ModelMetadata?>
    suspend fun saveModelMetadata(metadata: ModelMetadata): Unit
}
