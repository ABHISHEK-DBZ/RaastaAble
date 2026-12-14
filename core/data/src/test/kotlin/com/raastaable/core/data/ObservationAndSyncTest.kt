package com.raastaable.core.data

import com.google.common.truth.Truth.assertThat
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.data.repository.ObservationRepositoryImpl
import com.raastaable.core.database.dao.BarrierDao
import com.raastaable.core.database.dao.ObservationDao
import com.raastaable.core.database.entity.ObservationEntity
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.BarrierType
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.SyncStatus
import com.raastaable.core.domain.model.VerificationStatus
import com.raastaable.core.domain.repository.SyncRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ObservationAndSyncTest {

    @Test
    fun `private observation stays local and does not enqueue public sync`() = runTest {
        val obsDao = mockk<ObservationDao>(relaxed = true)
        val barrierDao = mockk<BarrierDao>(relaxed = true)
        val syncRepo = mockk<SyncRepository>(relaxed = true)
        val clock = object : ClockProvider { override fun nowUtcMillis() = 5000L }

        val repo = ObservationRepositoryImpl(obsDao, barrierDao, syncRepo, clock)
        val obs = Observation(
            id = "obs-priv",
            userId = "u-1",
            barrierType = BarrierType.BROKEN_SURFACE,
            accessibilityState = AccessibilityState.REPORTED_BARRIER,
            description = "Cracked tiles",
            latitude = 28.63,
            longitude = 77.22,
            geohash = "ttnfv",
            localImagePath = null,
            remoteImageUrl = null,
            imageUploadConsented = false,
            isPublicSubmission = false,
            confidence = null,
            modelVersion = null,
            verificationStatus = VerificationStatus.LOCAL_ONLY,
            syncStatus = SyncStatus.LOCAL_ONLY,
            createdAtUtc = 5000L,
            updatedAtUtc = 5000L
        )

        val res = repo.saveObservation(obs)
        assertThat(res).isInstanceOf(com.raastaable.core.common.AppResult.Success::class.java)
        coVerify(exactly = 1) { obsDao.upsert(any<ObservationEntity>()) }
        coVerify(exactly = 0) { syncRepo.enqueueObservationSync(any()) }
    }

    @Test
    fun `public observation enqueues sync queue item`() = runTest {
        val obsDao = mockk<ObservationDao>(relaxed = true)
        val barrierDao = mockk<BarrierDao>(relaxed = true)
        val syncRepo = mockk<SyncRepository>(relaxed = true)
        coEvery { syncRepo.enqueueObservationSync(any()) } returns Unit
        val clock = object : ClockProvider { override fun nowUtcMillis() = 6000L }

        val repo = ObservationRepositoryImpl(obsDao, barrierDao, syncRepo, clock)
        val obs = Observation(
            id = "obs-pub",
            userId = "u-1",
            barrierType = BarrierType.STAIRS_OR_HIGH_KERB,
            accessibilityState = AccessibilityState.REPORTED_BARRIER,
            description = "High kerb with no ramp",
            latitude = 28.63,
            longitude = 77.22,
            geohash = "ttnfv",
            localImagePath = null,
            remoteImageUrl = null,
            imageUploadConsented = false,
            isPublicSubmission = true,
            confidence = null,
            modelVersion = null,
            verificationStatus = VerificationStatus.PENDING_MODERATION,
            syncStatus = SyncStatus.PENDING_UPLOAD,
            createdAtUtc = 6000L,
            updatedAtUtc = 6000L
        )

        repo.saveObservation(obs)
        coVerify(exactly = 1) { syncRepo.enqueueObservationSync("obs-pub") }
    }
}
