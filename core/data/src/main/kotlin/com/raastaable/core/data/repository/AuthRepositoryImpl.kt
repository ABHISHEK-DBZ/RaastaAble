package com.raastaable.core.data.repository

import com.google.firebase.auth.UserProfileChangeRequest
import com.raastaable.core.common.AppResult
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.IdGenerator
import com.raastaable.core.data.mapper.toDomain
import com.raastaable.core.data.mapper.toEntity
import com.raastaable.core.database.dao.MobilityProfileDao
import com.raastaable.core.database.dao.UserProfileDao
import com.raastaable.core.database.entity.MobilityProfileEntity
import com.raastaable.core.database.entity.UserProfileEntity
import com.raastaable.core.domain.model.MobilityAidType
import com.raastaable.core.domain.model.UserProfile
import com.raastaable.core.domain.repository.AuthRepository
import com.raastaable.core.firebase.FirebaseClientProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val mobilityProfileDao: MobilityProfileDao,
    private val firebaseProvider: FirebaseClientProvider,
    private val clock: ClockProvider
) : AuthRepository {

    override val currentUser: Flow<UserProfile?> =
        userProfileDao.observeActiveUser().map { it?.toDomain() }

    override val isFirebaseConfigured: Boolean
        get() = firebaseProvider.isConfigured

    override suspend fun continueAsGuest(): AppResult<UserProfile> {
        val now = clock.nowUtcMillis()
        val guest = UserProfileEntity(
            id = IdGenerator.newUuid(),
            firebaseUid = null,
            email = null,
            displayName = "Guest Navigator",
            isGuest = true,
            emailVerified = false,
            createdAtUtc = now,
            updatedAtUtc = now
        )
        userProfileDao.upsert(guest)
        ensureDefaultMobilityProfile(guest.id, now)
        return AppResult.Success(guest.toDomain())
    }

    override suspend fun signIn(email: String, password: String): AppResult<UserProfile> {
        val auth = firebaseProvider.authOrNull()
            ?: return AppResult.Error("Firebase is not configured (missing app/google-services.json). Use Guest mode for offline access.")

        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: return AppResult.Error("Authentication succeeded but user is null.")
            val now = clock.nowUtcMillis()
            val entity = UserProfileEntity(
                id = IdGenerator.newUuid(),
                firebaseUid = fbUser.uid,
                email = fbUser.email,
                displayName = fbUser.displayName ?: email.substringBefore("@"),
                isGuest = false,
                emailVerified = fbUser.isEmailVerified,
                createdAtUtc = now,
                updatedAtUtc = now
            )
            userProfileDao.upsert(entity)
            ensureDefaultMobilityProfile(entity.id, now)
            AppResult.Success(entity.toDomain())
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Sign in failed.", t)
        }
    }

    override suspend fun register(email: String, password: String, displayName: String): AppResult<UserProfile> {
        val auth = firebaseProvider.authOrNull()
            ?: return AppResult.Error("Firebase is not configured (missing app/google-services.json). Use Guest mode for offline access.")

        return try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: return AppResult.Error("Registration succeeded but user is null.")
            val profileUpdate = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName.trim())
                .build()
            fbUser.updateProfile(profileUpdate).await()
            fbUser.sendEmailVerification().await()

            val now = clock.nowUtcMillis()
            val entity = UserProfileEntity(
                id = IdGenerator.newUuid(),
                firebaseUid = fbUser.uid,
                email = fbUser.email,
                displayName = displayName.trim().ifEmpty { "RaastaAble User" },
                isGuest = false,
                emailVerified = fbUser.isEmailVerified,
                createdAtUtc = now,
                updatedAtUtc = now
            )
            userProfileDao.upsert(entity)
            ensureDefaultMobilityProfile(entity.id, now)
            AppResult.Success(entity.toDomain())
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Registration failed.", t)
        }
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> {
        val auth = firebaseProvider.authOrNull()
            ?: return AppResult.Error("Firebase is not configured (missing app/google-services.json).")
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Failed to send reset email.", t)
        }
    }

    override suspend fun sendEmailVerification(): AppResult<Unit> {
        val auth = firebaseProvider.authOrNull()
            ?: return AppResult.Error("Firebase is not configured.")
        val user = auth.currentUser ?: return AppResult.Error("No authenticated Firebase user.")
        return try {
            user.sendEmailVerification().await()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Failed to send verification email.", t)
        }
    }

    override suspend fun signOut(): AppResult<Unit> {
        firebaseProvider.authOrNull()?.signOut()
        userProfileDao.clearAll()
        return AppResult.Success(Unit)
    }

    override suspend fun deleteLocalAccountAndData(): AppResult<Unit> {
        firebaseProvider.authOrNull()?.signOut()
        userProfileDao.clearAll()
        return AppResult.Success(Unit)
    }

    private suspend fun ensureDefaultMobilityProfile(userId: String, now: Long) {
        if (mobilityProfileDao.getByUserId(userId) == null) {
            mobilityProfileDao.upsert(
                MobilityProfileEntity(
                    id = IdGenerator.newUuid(),
                    userId = userId,
                    mobilityAidType = MobilityAidType.MANUAL_WHEELCHAIR.name,
                    maxAcceptableSlopePercent = 6.0f,
                    preferRamps = true,
                    avoidStairs = true,
                    avoidHighKerbs = true,
                    maxKerbHeightCm = 3.0f,
                    maxDetourMeters = 500,
                    simplifiedListMode = false,
                    emphasizeAccessibilityInfo = true,
                    updatedAtUtc = now
                )
            )
        }
    }
}
