package com.raastaable.core.firebase

import com.google.firebase.firestore.SetOptions
import com.raastaable.core.common.AppResult
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.UserProfile
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreSyncDataSource @Inject constructor(
    private val firebaseProvider: FirebaseClientProvider
) {
    suspend fun pushUserProfile(user: UserProfile, mobility: MobilityProfile?): AppResult<Unit> {
        val db = firebaseProvider.firestoreOrNull()
            ?: return AppResult.Error("Firebase is not configured (missing app/google-services.json).")
        val uid = user.firebaseUid
            ?: return AppResult.Error("Guest profiles are local-only and not synced to Firestore.")

        return try {
            val payload = hashMapOf<String, Any?>(
                "uid" to uid,
                "displayName" to user.displayName,
                "emailVerified" to user.emailVerified,
                "updatedAtUtc" to user.updatedAtUtc,
                "mobilityAidType" to mobility?.mobilityAidType?.name,
                "maxAcceptableSlopePercent" to mobility?.maxAcceptableSlopePercent,
                "preferRamps" to mobility?.preferRamps,
                "avoidStairs" to mobility?.avoidStairs,
                "avoidHighKerbs" to mobility?.avoidHighKerbs,
                "maxKerbHeightCm" to mobility?.maxKerbHeightCm
            )
            db.collection("users").document(uid).set(payload, SetOptions.merge()).await()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error("Failed to sync user profile: ${t.message}", t)
        }
    }

    suspend fun pushObservation(observation: Observation, firebaseUid: String?): AppResult<Unit> {
        val db = firebaseProvider.firestoreOrNull()
            ?: return AppResult.Error("Firebase is not configured (missing app/google-services.json).")
        if (firebaseUid.isNullOrBlank()) {
            return AppResult.Error("Sign in to sync observations to cloud.")
        }

        return try {
            val doc = hashMapOf<String, Any?>(
                "id" to observation.id,
                "ownerUid" to firebaseUid,
                "barrierType" to observation.barrierType.wireName,
                "accessibilityState" to observation.accessibilityState.name,
                "description" to observation.description,
                "latitude" to observation.latitude,
                "longitude" to observation.longitude,
                "geohash" to observation.geohash,
                "isPublicSubmission" to observation.isPublicSubmission,
                "imageUploadConsented" to observation.imageUploadConsented,
                "remoteImageUrl" to observation.remoteImageUrl,
                "confidence" to observation.confidence,
                "modelVersion" to observation.modelVersion,
                "verificationStatus" to observation.verificationStatus.name,
                "createdAtUtc" to observation.createdAtUtc,
                "updatedAtUtc" to observation.updatedAtUtc,
                "isDeleted" to observation.isDeleted
            )
            db.collection("observations").document(observation.id).set(doc, SetOptions.merge()).await()
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error("Failed to sync observation: ${t.message}", t)
        }
    }
}
