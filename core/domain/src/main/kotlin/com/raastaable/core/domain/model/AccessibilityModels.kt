package com.raastaable.core.domain.model

enum class AccessibilityState {
    VERIFIED_ACCESSIBLE,
    REPORTED_BARRIER,
    TEMPORARILY_BLOCKED,
    UNKNOWN,
    NEEDS_REVERIFICATION
}

enum class BarrierType(val wireName: String, val displayName: String) {
    BLOCKED_FOOTPATH("blocked_footpath", "Blocked Footpath"),
    BROKEN_SURFACE("broken_surface", "Broken Surface"),
    STAIRS_OR_HIGH_KERB("stairs_or_high_kerb", "Stairs or High Kerb"),
    MISSING_OR_UNUSABLE_RAMP("missing_or_unusable_ramp", "Missing or Unusable Ramp"),
    CONSTRUCTION_OBSTRUCTION("construction_obstruction", "Construction Obstruction"),
    OTHER("other", "Other Barrier");

    companion object {
        fun fromWireName(value: String): BarrierType =
            entries.firstOrNull { it.wireName == value } ?: OTHER
    }
}

enum class MobilityAidType(val displayName: String) {
    MANUAL_WHEELCHAIR("Manual Wheelchair"),
    ELECTRIC_WHEELCHAIR("Electric Wheelchair"),
    WALKING_ASSISTANCE("Walking Assistance"),
    CAREGIVER_ASSISTED("Caregiver Assisted"),
    GENERAL_ACCESSIBILITY("Step-Free Preference")
}

enum class VerificationStatus {
    LOCAL_ONLY,
    PENDING_MODERATION,
    COMMUNITY_VERIFIED,
    REJECTED
}

enum class SyncStatus {
    LOCAL_ONLY,
    PENDING_UPLOAD,
    SYNCING,
    SYNCED,
    FAILED
}

enum class ConsentType {
    LOCATION_PRECISE,
    CAMERA_CAPTURE,
    IMAGE_CLOUD_UPLOAD,
    ANALYTICS_CRASHLYTICS,
    ACCOUNT_CLOUD_SYNC
}

data class UserProfile(
    val id: String,
    val firebaseUid: String?,
    val email: String?,
    val displayName: String,
    val isGuest: Boolean,
    val emailVerified: Boolean,
    val createdAtUtc: Long,
    val updatedAtUtc: Long
)

data class MobilityProfile(
    val id: String,
    val userId: String,
    val mobilityAidType: MobilityAidType,
    val maxAcceptableSlopePercent: Float,
    val preferRamps: Boolean,
    val avoidStairs: Boolean,
    val avoidHighKerbs: Boolean,
    val maxKerbHeightCm: Float,
    val maxDetourMeters: Int,
    val simplifiedListMode: Boolean,
    val emphasizeAccessibilityInfo: Boolean,
    val updatedAtUtc: Long
)

data class Observation(
    val id: String,
    val userId: String,
    val barrierType: BarrierType,
    val accessibilityState: AccessibilityState,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val geohash: String,
    val localImagePath: String?,
    val remoteImageUrl: String?,
    val imageUploadConsented: Boolean,
    val isPublicSubmission: Boolean,
    val confidence: Float?,
    val modelVersion: String?,
    val verificationStatus: VerificationStatus,
    val syncStatus: SyncStatus,
    val createdAtUtc: Long,
    val updatedAtUtc: Long,
    val isDeleted: Boolean = false
)

data class Barrier(
    val id: String,
    val observationId: String?,
    val barrierType: BarrierType,
    val accessibilityState: AccessibilityState,
    val title: String,
    val notes: String,
    val latitude: Double,
    val longitude: Double,
    val geohash: String,
    val confidence: Float,
    val lastVerifiedAtUtc: Long?,
    val updatedAtUtc: Long
)

data class RouteSegment(
    val id: String,
    val name: String,
    val startNodeId: String,
    val endNodeId: String,
    val startLat: Double,
    val startLon: Double,
    val endLat: Double,
    val endLon: Double,
    val distanceMeters: Double,
    val slopePercent: Float,
    val hasStairs: Boolean,
    val kerbHeightCm: Float,
    val hasRamp: Boolean,
    val rampUsable: Boolean,
    val surfaceQuality: Float, // 0.0 (severe damage) to 1.0 (smooth)
    val accessibilityState: AccessibilityState,
    val activeBarrierCount: Int,
    val verificationConfidence: Float,
    val lastVerifiedUtcMillis: Long?
)

data class ConsentRecord(
    val id: String,
    val userId: String,
    val consentType: ConsentType,
    val granted: Boolean,
    val policyVersion: String,
    val updatedAtUtc: Long
)

data class ModelMetadata(
    val id: String,
    val version: String,
    val fileName: String,
    val sha256Checksum: String,
    val isInstalled: Boolean,
    val isReady: Boolean,
    val delegateUsed: String,
    val labelsCount: Int,
    val installedAtUtc: Long
)

data class SyncQueueSummary(
    val pendingCount: Int,
    val failedCount: Int,
    val syncingCount: Int,
    val lastSyncedAtUtc: Long?
)
