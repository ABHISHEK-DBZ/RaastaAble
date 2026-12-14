package com.raastaable.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_profiles",
    indices = [Index(value = ["firebaseUid"], unique = false)]
)
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val firebaseUid: String?,
    val email: String?,
    val displayName: String,
    val isGuest: Boolean,
    val emailVerified: Boolean,
    val createdAtUtc: Long,
    val updatedAtUtc: Long,
    val isDeleted: Boolean = false,
    val deletedAtUtc: Long? = null
)

@Entity(
    tableName = "mobility_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class MobilityProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val mobilityAidType: String,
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

@Entity(
    tableName = "observations",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["geohash"]),
        Index(value = ["syncStatus"]),
        Index(value = ["createdAtUtc"])
    ]
)
data class ObservationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val barrierType: String,
    val accessibilityState: String,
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
    val verificationStatus: String,
    val syncStatus: String,
    val createdAtUtc: Long,
    val updatedAtUtc: Long,
    val isDeleted: Boolean = false,
    val deletedAtUtc: Long? = null
)

@Entity(
    tableName = "barriers",
    foreignKeys = [
        ForeignKey(
            entity = ObservationEntity::class,
            parentColumns = ["id"],
            childColumns = ["observationId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["observationId"]),
        Index(value = ["geohash"]),
        Index(value = ["accessibilityState"])
    ]
)
data class BarrierEntity(
    @PrimaryKey val id: String,
    val observationId: String?,
    val barrierType: String,
    val accessibilityState: String,
    val title: String,
    val notes: String,
    val latitude: Double,
    val longitude: Double,
    val geohash: String,
    val confidence: Float,
    val lastVerifiedAtUtc: Long?,
    val updatedAtUtc: Long,
    val isDeleted: Boolean = false,
    val deletedAtUtc: Long? = null
)

@Entity(
    tableName = "route_segments",
    indices = [
        Index(value = ["startNodeId", "endNodeId"]),
        Index(value = ["accessibilityState"], name = "index_route_segments_state")
    ]
)
data class RouteSegmentEntity(
    @PrimaryKey val id: String,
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
    val surfaceQuality: Float,
    val accessibilityState: String,
    val activeBarrierCount: Int,
    val verificationConfidence: Float,
    val lastVerifiedUtcMillis: Long?,
    val surfaceConfidence: Float = 0.5f,
    val uncertaintyNote: String? = null
)

@Entity(
    tableName = "sync_queue",
    indices = [
        Index(value = ["entityType", "entityId"], unique = true),
        Index(value = ["status", "nextAttemptAtUtc"])
    ]
)
data class SyncQueueEntity(
    @PrimaryKey val id: String,
    val entityType: String, // "OBSERVATION", "MOBILITY_PROFILE"
    val entityId: String,
    val operation: String,  // "UPSERT", "DELETE"
    val status: String,     // "PENDING", "SYNCING", "FAILED", "DONE"
    val retryCount: Int,
    val lastError: String?,
    val nextAttemptAtUtc: Long,
    val createdAtUtc: Long,
    val updatedAtUtc: Long
)

@Entity(tableName = "model_metadata")
data class ModelMetadataEntity(
    @PrimaryKey val id: String,
    val version: String,
    val fileName: String,
    val sha256Checksum: String,
    val isInstalled: Boolean,
    val isReady: Boolean,
    val delegateUsed: String,
    val labelsCount: Int,
    val installedAtUtc: Long
)

@Entity(
    tableName = "consents",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "consentType"], unique = true)]
)
data class ConsentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val consentType: String,
    val granted: Boolean,
    val policyVersion: String,
    val updatedAtUtc: Long
)
