package com.raastaable.core.data.repository

import com.raastaable.core.common.AppResult
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.IdGenerator
import com.raastaable.core.data.mapper.toDomain
import com.raastaable.core.data.mapper.toEntity
import com.raastaable.core.database.dao.BarrierDao
import com.raastaable.core.database.dao.ConsentDao
import com.raastaable.core.database.dao.MobilityProfileDao
import com.raastaable.core.database.dao.ModelMetadataDao
import com.raastaable.core.database.dao.ObservationDao
import com.raastaable.core.database.dao.RouteSegmentDao
import com.raastaable.core.database.entity.BarrierEntity
import com.raastaable.core.database.entity.ConsentEntity
import com.raastaable.core.database.entity.ModelMetadataEntity
import com.raastaable.core.database.entity.RouteSegmentEntity
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.Barrier
import com.raastaable.core.domain.model.ConsentRecord
import com.raastaable.core.domain.model.ConsentType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.ModelMetadata
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.RouteSegment
import com.raastaable.core.domain.model.SyncStatus
import com.raastaable.core.domain.repository.ConsentRepository
import com.raastaable.core.domain.repository.MapRepository
import com.raastaable.core.domain.repository.ModelRepository
import com.raastaable.core.domain.repository.ObservationRepository
import com.raastaable.core.domain.repository.ProfileRepository
import com.raastaable.core.domain.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val dao: MobilityProfileDao,
    private val syncRepository: SyncRepository
) : ProfileRepository {
    override fun observeMobilityProfile(userId: String): Flow<MobilityProfile?> =
        dao.observeByUserId(userId).map { it?.toDomain() }

    override suspend fun saveMobilityProfile(profile: MobilityProfile): AppResult<Unit> {
        dao.upsert(profile.toEntity())
        syncRepository.enqueueProfileSync(profile.userId)
        return AppResult.Success(Unit)
    }
}

@Singleton
class ObservationRepositoryImpl @Inject constructor(
    private val observationDao: ObservationDao,
    private val barrierDao: BarrierDao,
    private val syncRepository: SyncRepository,
    private val clock: ClockProvider
) : ObservationRepository {

    override fun observeObservations(userId: String): Flow<List<Observation>> =
        observationDao.observeByUser(userId).map { list -> list.map { it.toDomain() } }

    override fun observeAllBarriers(): Flow<List<Barrier>> =
        barrierDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getObservationById(id: String): Observation? =
        observationDao.getById(id)?.toDomain()

    override suspend fun saveObservation(observation: Observation): AppResult<Observation> {
        val now = clock.nowUtcMillis()
        val withStatus = observation.copy(
            syncStatus = if (observation.isPublicSubmission) SyncStatus.PENDING_UPLOAD else SyncStatus.LOCAL_ONLY,
            updatedAtUtc = now
        )
        observationDao.upsert(withStatus.toEntity())
        barrierDao.upsert(
            BarrierEntity(
                id = IdGenerator.newUuid(),
                observationId = withStatus.id,
                barrierType = withStatus.barrierType.wireName,
                accessibilityState = withStatus.accessibilityState.name,
                title = withStatus.barrierType.displayName,
                notes = withStatus.description,
                latitude = withStatus.latitude,
                longitude = withStatus.longitude,
                geohash = withStatus.geohash,
                confidence = withStatus.confidence ?: 1.0f,
                lastVerifiedAtUtc = now,
                updatedAtUtc = now
            )
        )
        if (withStatus.isPublicSubmission) {
            syncRepository.enqueueObservationSync(withStatus.id)
        }
        return AppResult.Success(withStatus)
    }

    override suspend fun updateObservation(observation: Observation): AppResult<Unit> {
        val now = clock.nowUtcMillis()
        observationDao.upsert(observation.copy(updatedAtUtc = now).toEntity())
        if (observation.isPublicSubmission) {
            syncRepository.enqueueObservationSync(observation.id)
        }
        return AppResult.Success(Unit)
    }

    override suspend fun softDeleteObservation(id: String): AppResult<Unit> {
        val now = clock.nowUtcMillis()
        observationDao.softDelete(id, now)
        barrierDao.softDeleteByObservationId(id, now)
        return AppResult.Success(Unit)
    }
}

@Singleton
class MapRepositoryImpl @Inject constructor(
    private val routeSegmentDao: RouteSegmentDao,
    private val clock: ClockProvider
) : MapRepository {

    override fun observeRouteSegments(): Flow<List<RouteSegment>> =
        routeSegmentDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun seedInitialSegmentsIfEmpty() {
        if (routeSegmentDao.count() > 0) return
        val now = clock.nowUtcMillis()
        // Sample Connaught Place / Janpath corridor baseline segments with explicit UNKNOWN & VERIFIED states
        val initial = listOf(
            RouteSegmentEntity(
                id = "seg-cp-inner-a",
                name = "Connaught Place Inner Circle (Ramp North)",
                startNodeId = "CP_GATE_1",
                endNodeId = "CP_BLOCK_A",
                startLat = 28.6328,
                startLon = 77.2197,
                endLat = 28.6335,
                endLon = 77.2212,
                distanceMeters = 165.0,
                slopePercent = 2.0f,
                hasStairs = false,
                kerbHeightCm = 1.5f,
                hasRamp = true,
                rampUsable = true,
                surfaceQuality = 0.92f,
                accessibilityState = AccessibilityState.VERIFIED_ACCESSIBLE.name,
                activeBarrierCount = 0,
                verificationConfidence = 0.90f,
                lastVerifiedUtcMillis = now - 3600_000L,
                surfaceConfidence = 0.90f,
                uncertaintyNote = null
            ),
            RouteSegmentEntity(
                id = "seg-cp-inner-b",
                name = "Janpath Pedestrian Crossing",
                startNodeId = "CP_BLOCK_A",
                endNodeId = "JANPATH_METRO",
                startLat = 28.6335,
                startLon = 77.2212,
                endLat = 28.6318,
                endLon = 77.2225,
                distanceMeters = 220.0,
                slopePercent = 3.0f,
                hasStairs = false,
                kerbHeightCm = 2.5f,
                hasRamp = true,
                rampUsable = true,
                surfaceQuality = 0.85f,
                accessibilityState = AccessibilityState.VERIFIED_ACCESSIBLE.name,
                activeBarrierCount = 0,
                verificationConfidence = 0.85f,
                lastVerifiedUtcMillis = now - 7200_000L,
                surfaceConfidence = 0.85f,
                uncertaintyNote = null
            ),
            RouteSegmentEntity(
                id = "seg-cp-subway-stairs",
                name = "Radial Road Subway (Stairs Only)",
                startNodeId = "CP_GATE_1",
                endNodeId = "JANPATH_METRO",
                startLat = 28.6328,
                startLon = 77.2197,
                endLat = 28.6318,
                endLon = 77.2225,
                distanceMeters = 190.0,
                slopePercent = 0.0f,
                hasStairs = true,
                kerbHeightCm = 16.0f,
                hasRamp = false,
                rampUsable = false,
                surfaceQuality = 0.70f,
                accessibilityState = AccessibilityState.REPORTED_BARRIER.name,
                activeBarrierCount = 1,
                verificationConfidence = 0.92f,
                lastVerifiedUtcMillis = now - 1800_000L,
                surfaceConfidence = 0.80f,
                uncertaintyNote = "Staircase reported; no functional lift."
            ),
            RouteSegmentEntity(
                id = "seg-cp-outer-unverified",
                name = "Outer Circle Service Lane",
                startNodeId = "CP_GATE_1",
                endNodeId = "BARAKHAMBA_CORNER",
                startLat = 28.6328,
                startLon = 77.2197,
                endLat = 28.6305,
                endLon = 77.2240,
                distanceMeters = 310.0,
                slopePercent = 4.0f,
                hasStairs = false,
                kerbHeightCm = 5.0f,
                hasRamp = false,
                rampUsable = false,
                surfaceQuality = 0.60f,
                accessibilityState = AccessibilityState.UNKNOWN.name,
                activeBarrierCount = 0,
                verificationConfidence = 0.0f,
                lastVerifiedUtcMillis = null,
                surfaceConfidence = 0.25f,
                uncertaintyNote = "Unverified footpath segment; field check needed."
            ),
            RouteSegmentEntity(
                id = "seg-barakhamba-janpath",
                name = "Barakhamba to Janpath Footpath",
                startNodeId = "BARAKHAMBA_CORNER",
                endNodeId = "JANPATH_METRO",
                startLat = 28.6305,
                startLon = 77.2240,
                endLat = 28.6318,
                endLon = 77.2225,
                distanceMeters = 180.0,
                slopePercent = 3.5f,
                hasStairs = false,
                kerbHeightCm = 3.0f,
                hasRamp = true,
                rampUsable = true,
                surfaceQuality = 0.78f,
                accessibilityState = AccessibilityState.NEEDS_REVERIFICATION.name,
                activeBarrierCount = 0,
                verificationConfidence = 0.60f,
                lastVerifiedUtcMillis = now - 12L * 86_400_000L,
                surfaceConfidence = 0.60f,
                uncertaintyNote = "Last verified 12 days ago."
            )
        )
        routeSegmentDao.insertAll(initial)
    }

    override suspend fun updateSegmentVerification(
        segmentId: String,
        state: AccessibilityState
    ): AppResult<Unit> {
        routeSegmentDao.updateState(segmentId, state.name, clock.nowUtcMillis())
        return AppResult.Success(Unit)
    }
}

@Singleton
class ConsentRepositoryImpl @Inject constructor(
    private val dao: ConsentDao,
    private val clock: ClockProvider
) : ConsentRepository {
    override fun observeConsents(userId: String): Flow<List<ConsentRecord>> =
        dao.observeByUser(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun setConsent(userId: String, type: ConsentType, granted: Boolean): AppResult<Unit> {
        val existing = dao.getConsent(userId, type.name)
        dao.upsert(
            ConsentEntity(
                id = existing?.id ?: IdGenerator.newUuid(),
                userId = userId,
                consentType = type.name,
                granted = granted,
                policyVersion = "1.0",
                updatedAtUtc = clock.nowUtcMillis()
            )
        )
        return AppResult.Success(Unit)
    }

    override suspend fun hasConsent(userId: String, type: ConsentType): Boolean =
        dao.getConsent(userId, type.name)?.granted ?: false
}

@Singleton
class ModelRepositoryImpl @Inject constructor(
    private val dao: ModelMetadataDao
) : ModelRepository {
    override fun observeModelMetadata(): Flow<ModelMetadata?> =
        dao.observeLatest().map { it?.toDomain() }

    override suspend fun saveModelMetadata(metadata: ModelMetadata) {
        dao.upsert(
            ModelMetadataEntity(
                id = metadata.id,
                version = metadata.version,
                fileName = metadata.fileName,
                sha256Checksum = metadata.sha256Checksum,
                isInstalled = metadata.isInstalled,
                isReady = metadata.isReady,
                delegateUsed = metadata.delegateUsed,
                labelsCount = metadata.labelsCount,
                installedAtUtc = metadata.installedAtUtc
            )
        )
    }
}
