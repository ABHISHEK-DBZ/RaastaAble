package com.raastaable.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.raastaable.core.database.entity.BarrierEntity
import com.raastaable.core.database.entity.ConsentEntity
import com.raastaable.core.database.entity.MobilityProfileEntity
import com.raastaable.core.database.entity.ModelMetadataEntity
import com.raastaable.core.database.entity.ObservationEntity
import com.raastaable.core.database.entity.RouteSegmentEntity
import com.raastaable.core.database.entity.SyncQueueEntity
import com.raastaable.core.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE isDeleted = 0 ORDER BY updatedAtUtc DESC LIMIT 1")
    fun observeActiveUser(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserProfileEntity)

    @Query("DELETE FROM user_profiles")
    suspend fun clearAll()
}

@Dao
interface MobilityProfileDao {
    @Query("SELECT * FROM mobility_profiles WHERE userId = :userId LIMIT 1")
    fun observeByUserId(userId: String): Flow<MobilityProfileEntity?>

    @Query("SELECT * FROM mobility_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: String): MobilityProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: MobilityProfileEntity)
}

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observations WHERE userId = :userId AND isDeleted = 0 ORDER BY createdAtUtc DESC")
    fun observeByUser(userId: String): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): ObservationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(observation: ObservationEntity)

    @Query("UPDATE observations SET syncStatus = :status, updatedAtUtc = :updatedAtUtc WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String, updatedAtUtc: Long)

    @Query("UPDATE observations SET isDeleted = 1, deletedAtUtc = :deletedAtUtc, updatedAtUtc = :deletedAtUtc WHERE id = :id")
    suspend fun softDelete(id: String, deletedAtUtc: Long)
}

@Dao
interface BarrierDao {
    @Query("SELECT * FROM barriers WHERE isDeleted = 0 ORDER BY updatedAtUtc DESC")
    fun observeAll(): Flow<List<BarrierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(barrier: BarrierEntity)

    @Query("UPDATE barriers SET isDeleted = 1, deletedAtUtc = :deletedAtUtc WHERE observationId = :observationId")
    suspend fun softDeleteByObservationId(observationId: String, deletedAtUtc: Long)
}

@Dao
interface RouteSegmentDao {
    @Query("SELECT * FROM route_segments ORDER BY name ASC")
    fun observeAll(): Flow<List<RouteSegmentEntity>>

    @Query("SELECT COUNT(*) FROM route_segments")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(segments: List<RouteSegmentEntity>)

    @Query("UPDATE route_segments SET accessibilityState = :state, lastVerifiedUtcMillis = :verifiedAtUtc WHERE id = :segmentId")
    suspend fun updateState(segmentId: String, state: String, verifiedAtUtc: Long)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue WHERE status != 'DONE' ORDER BY createdAtUtc ASC")
    fun observeActiveQueue(): Flow<List<SyncQueueEntity>>

    @Query("SELECT * FROM sync_queue WHERE status IN ('PENDING', 'FAILED') AND nextAttemptAtUtc <= :nowUtc ORDER BY createdAtUtc ASC")
    suspend fun getDueItems(nowUtc: Long): List<SyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SyncQueueEntity)

    @Query("UPDATE sync_queue SET status = :status, retryCount = :retryCount, lastError = :lastError, nextAttemptAtUtc = :nextAttemptAtUtc, updatedAtUtc = :updatedAtUtc WHERE id = :id")
    suspend fun updateStatus(
        id: String,
        status: String,
        retryCount: Int,
        lastError: String?,
        nextAttemptAtUtc: Long,
        updatedAtUtc: Long
    )
}

@Dao
interface ModelMetadataDao {
    @Query("SELECT * FROM model_metadata ORDER BY installedAtUtc DESC LIMIT 1")
    fun observeLatest(): Flow<ModelMetadataEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metadata: ModelMetadataEntity)
}

@Dao
interface ConsentDao {
    @Query("SELECT * FROM consents WHERE userId = :userId")
    fun observeByUser(userId: String): Flow<List<ConsentEntity>>

    @Query("SELECT * FROM consents WHERE userId = :userId AND consentType = :type LIMIT 1")
    suspend fun getConsent(userId: String, type: String): ConsentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(consent: ConsentEntity)
}
