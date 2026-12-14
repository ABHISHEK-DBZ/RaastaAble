package com.raastaable.core.data.mapper

import com.raastaable.core.database.entity.BarrierEntity
import com.raastaable.core.database.entity.ConsentEntity
import com.raastaable.core.database.entity.MobilityProfileEntity
import com.raastaable.core.database.entity.ModelMetadataEntity
import com.raastaable.core.database.entity.ObservationEntity
import com.raastaable.core.database.entity.RouteSegmentEntity
import com.raastaable.core.database.entity.UserProfileEntity
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.Barrier
import com.raastaable.core.domain.model.BarrierType
import com.raastaable.core.domain.model.ConsentRecord
import com.raastaable.core.domain.model.ConsentType
import com.raastaable.core.domain.model.MobilityAidType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.ModelMetadata
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.RouteSegment
import com.raastaable.core.domain.model.SyncStatus
import com.raastaable.core.domain.model.UserProfile
import com.raastaable.core.domain.model.VerificationStatus

fun UserProfileEntity.toDomain() = UserProfile(
    id = id,
    firebaseUid = firebaseUid,
    email = email,
    displayName = displayName,
    isGuest = isGuest,
    emailVerified = emailVerified,
    createdAtUtc = createdAtUtc,
    updatedAtUtc = updatedAtUtc
)

fun UserProfile.toEntity() = UserProfileEntity(
    id = id,
    firebaseUid = firebaseUid,
    email = email,
    displayName = displayName,
    isGuest = isGuest,
    emailVerified = emailVerified,
    createdAtUtc = createdAtUtc,
    updatedAtUtc = updatedAtUtc
)

fun MobilityProfileEntity.toDomain() = MobilityProfile(
    id = id,
    userId = userId,
    mobilityAidType = runCatching { MobilityAidType.valueOf(mobilityAidType) }.getOrDefault(MobilityAidType.MANUAL_WHEELCHAIR),
    maxAcceptableSlopePercent = maxAcceptableSlopePercent,
    preferRamps = preferRamps,
    avoidStairs = avoidStairs,
    avoidHighKerbs = avoidHighKerbs,
    maxKerbHeightCm = maxKerbHeightCm,
    maxDetourMeters = maxDetourMeters,
    simplifiedListMode = simplifiedListMode,
    emphasizeAccessibilityInfo = emphasizeAccessibilityInfo,
    updatedAtUtc = updatedAtUtc
)

fun MobilityProfile.toEntity() = MobilityProfileEntity(
    id = id,
    userId = userId,
    mobilityAidType = mobilityAidType.name,
    maxAcceptableSlopePercent = maxAcceptableSlopePercent,
    preferRamps = preferRamps,
    avoidStairs = avoidStairs,
    avoidHighKerbs = avoidHighKerbs,
    maxKerbHeightCm = maxKerbHeightCm,
    maxDetourMeters = maxDetourMeters,
    simplifiedListMode = simplifiedListMode,
    emphasizeAccessibilityInfo = emphasizeAccessibilityInfo,
    updatedAtUtc = updatedAtUtc
)

fun ObservationEntity.toDomain() = Observation(
    id = id,
    userId = userId,
    barrierType = BarrierType.fromWireName(barrierType),
    accessibilityState = runCatching { AccessibilityState.valueOf(accessibilityState) }.getOrDefault(AccessibilityState.REPORTED_BARRIER),
    description = description,
    latitude = latitude,
    longitude = longitude,
    geohash = geohash,
    localImagePath = localImagePath,
    remoteImageUrl = remoteImageUrl,
    imageUploadConsented = imageUploadConsented,
    isPublicSubmission = isPublicSubmission,
    confidence = confidence,
    modelVersion = modelVersion,
    verificationStatus = runCatching { VerificationStatus.valueOf(verificationStatus) }.getOrDefault(VerificationStatus.LOCAL_ONLY),
    syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.LOCAL_ONLY),
    createdAtUtc = createdAtUtc,
    updatedAtUtc = updatedAtUtc,
    isDeleted = isDeleted
)

fun Observation.toEntity() = ObservationEntity(
    id = id,
    userId = userId,
    barrierType = barrierType.wireName,
    accessibilityState = accessibilityState.name,
    description = description,
    latitude = latitude,
    longitude = longitude,
    geohash = geohash,
    localImagePath = localImagePath,
    remoteImageUrl = remoteImageUrl,
    imageUploadConsented = imageUploadConsented,
    isPublicSubmission = isPublicSubmission,
    confidence = confidence,
    modelVersion = modelVersion,
    verificationStatus = verificationStatus.name,
    syncStatus = syncStatus.name,
    createdAtUtc = createdAtUtc,
    updatedAtUtc = updatedAtUtc,
    isDeleted = isDeleted
)

fun BarrierEntity.toDomain() = Barrier(
    id = id,
    observationId = observationId,
    barrierType = BarrierType.fromWireName(barrierType),
    accessibilityState = runCatching { AccessibilityState.valueOf(accessibilityState) }.getOrDefault(AccessibilityState.REPORTED_BARRIER),
    title = title,
    notes = notes,
    latitude = latitude,
    longitude = longitude,
    geohash = geohash,
    confidence = confidence,
    lastVerifiedAtUtc = lastVerifiedAtUtc,
    updatedAtUtc = updatedAtUtc
)

fun RouteSegmentEntity.toDomain() = RouteSegment(
    id = id,
    name = name,
    startNodeId = startNodeId,
    endNodeId = endNodeId,
    startLat = startLat,
    startLon = startLon,
    endLat = endLat,
    endLon = endLon,
    distanceMeters = distanceMeters,
    slopePercent = slopePercent,
    hasStairs = hasStairs,
    kerbHeightCm = kerbHeightCm,
    hasRamp = hasRamp,
    rampUsable = rampUsable,
    surfaceQuality = surfaceQuality,
    accessibilityState = runCatching { AccessibilityState.valueOf(accessibilityState) }.getOrDefault(AccessibilityState.UNKNOWN),
    activeBarrierCount = activeBarrierCount,
    verificationConfidence = verificationConfidence,
    lastVerifiedUtcMillis = lastVerifiedUtcMillis
)

fun ConsentEntity.toDomain() = ConsentRecord(
    id = id,
    userId = userId,
    consentType = runCatching { ConsentType.valueOf(consentType) }.getOrDefault(ConsentType.LOCATION_PRECISE),
    granted = granted,
    policyVersion = policyVersion,
    updatedAtUtc = updatedAtUtc
)

fun ModelMetadataEntity.toDomain() = ModelMetadata(
    id = id,
    version = version,
    fileName = fileName,
    sha256Checksum = sha256Checksum,
    isInstalled = isInstalled,
    isReady = isReady,
    delegateUsed = delegateUsed,
    labelsCount = labelsCount,
    installedAtUtc = installedAtUtc
)
