package com.raastaable.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.raastaable.core.common.AppResult
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.IdGenerator
import com.raastaable.core.data.mapper.toDomain
import com.raastaable.core.data.preferences.AppPreferencesDataStore
import com.raastaable.core.database.dao.MobilityProfileDao
import com.raastaable.core.database.dao.ObservationDao
import com.raastaable.core.database.dao.SyncQueueDao
import com.raastaable.core.database.dao.UserProfileDao
import com.raastaable.core.database.entity.SyncQueueEntity
import com.raastaable.core.domain.model.SyncQueueSummary
import com.raastaable.core.domain.model.SyncStatus
import com.raastaable.core.domain.repository.SyncRepository
import com.raastaable.core.firebase.FirebaseClientProvider
import com.raastaable.core.firebase.FirestoreSyncDataSource
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val syncRepository: SyncRepositoryImpl
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return when (syncRepository.processDueQueue()) {
            is AppResult.Success -> Result.success()
            is AppResult.Error -> Result.retry()
        }
    }
}

@Singleton
class SyncRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val syncQueueDao: SyncQueueDao,
    private val observationDao: ObservationDao,
    private val userProfileDao: UserProfileDao,
    private val mobilityProfileDao: MobilityProfileDao,
    private val firestoreSync: FirestoreSyncDataSource,
    private val firebaseProvider: FirebaseClientProvider,
    private val prefs: AppPreferencesDataStore,
    private val clock: ClockProvider
) : SyncRepository {

    override fun observeSyncSummary(): Flow<SyncQueueSummary> =
        combine(
            syncQueueDao.observeActiveQueue(),
            prefs.lastSyncUtc
        ) { items, lastSync ->
            SyncQueueSummary(
                pendingCount = items.count { it.status == "PENDING" },
                failedCount = items.count { it.status == "FAILED" },
                syncingCount = items.count { it.status == "SYNCING" },
                lastSyncedAtUtc = lastSync
            )
        }

    override suspend fun enqueueObservationSync(observationId: String) {
        val now = clock.nowUtcMillis()
        syncQueueDao.upsert(
            SyncQueueEntity(
                id = IdGenerator.newUuid(),
                entityType = "OBSERVATION",
                entityId = observationId,
                operation = "UPSERT",
                status = "PENDING",
                retryCount = 0,
                lastError = null,
                nextAttemptAtUtc = now,
                createdAtUtc = now,
                updatedAtUtc = now
            )
        )
        scheduleBackgroundSync()
    }

    override suspend fun enqueueProfileSync(userId: String) {
        val now = clock.nowUtcMillis()
        syncQueueDao.upsert(
            SyncQueueEntity(
                id = IdGenerator.newUuid(),
                entityType = "MOBILITY_PROFILE",
                entityId = userId,
                operation = "UPSERT",
                status = "PENDING",
                retryCount = 0,
                lastError = null,
                nextAttemptAtUtc = now,
                createdAtUtc = now,
                updatedAtUtc = now
            )
        )
        scheduleBackgroundSync()
    }

    override suspend fun triggerImmediateSync(): AppResult<Int> {
        if (!firebaseProvider.isConfigured) {
            return AppResult.Error("Firebase is not configured (missing app/google-services.json). Observations remain safely stored locally.")
        }
        return processDueQueue()
    }

    suspend fun processDueQueue(): AppResult<Int> {
        if (!firebaseProvider.isConfigured) {
            return AppResult.Error("Firebase not configured")
        }
        val now = clock.nowUtcMillis()
        val due = syncQueueDao.getDueItems(now)
        var syncedCount = 0
        val activeUser = userProfileDao.observeActiveUser().firstOrNull()
        val firebaseUid = activeUser?.firebaseUid

        for (item in due) {
            syncQueueDao.updateStatus(item.id, "SYNCING", item.retryCount, null, now, now)
            val result: AppResult<Unit> = when (item.entityType) {
                "OBSERVATION" -> {
                    val obs = observationDao.getById(item.entityId)?.toDomain()
                    if (obs == null) {
                        AppResult.Success(Unit)
                    } else {
                        firestoreSync.pushObservation(obs, firebaseUid).also { res ->
                            if (res is AppResult.Success) {
                                observationDao.updateSyncStatus(obs.id, SyncStatus.SYNCED.name, clock.nowUtcMillis())
                            }
                        }
                    }
                }
                "MOBILITY_PROFILE" -> {
                    val user = userProfileDao.getById(item.entityId)?.toDomain()
                    val mobility = mobilityProfileDao.getByUserId(item.entityId)?.toDomain()
                    if (user == null) AppResult.Success(Unit)
                    else firestoreSync.pushUserProfile(user, mobility)
                }
                else -> AppResult.Success(Unit)
            }

            when (result) {
                is AppResult.Success -> {
                    syncQueueDao.updateStatus(item.id, "DONE", item.retryCount, null, now, clock.nowUtcMillis())
                    syncedCount++
                }
                is AppResult.Error -> {
                    val nextRetry = item.retryCount + 1
                    val backoffMs = (15_000L * (1 shl nextRetry.coerceAtMost(5)))
                    syncQueueDao.updateStatus(
                        id = item.id,
                        status = "FAILED",
                        retryCount = nextRetry,
                        lastError = result.message,
                        nextAttemptAtUtc = clock.nowUtcMillis() + backoffMs,
                        updatedAtUtc = clock.nowUtcMillis()
                    )
                }
            }
        }

        if (syncedCount > 0) {
            prefs.setLastSyncUtc(clock.nowUtcMillis())
        }
        return AppResult.Success(syncedCount)
    }

    private fun scheduleBackgroundSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "raastaable_sync",
            ExistingWorkPolicy.KEEP,
            request
        )
    }
}
