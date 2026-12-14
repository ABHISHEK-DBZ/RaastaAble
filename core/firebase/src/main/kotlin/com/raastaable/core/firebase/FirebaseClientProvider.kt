package com.raastaable.core.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseClientProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val isConfigured: Boolean by lazy {
        val existing = FirebaseApp.getApps(context)
        if (existing.isNotEmpty()) {
            true
        } else {
            val options = FirebaseOptions.fromResource(context)
            if (options != null) {
                FirebaseApp.initializeApp(context, options) != null
            } else {
                false
            }
        }
    }

    fun initializeAppCheck(isDebugBuild: Boolean) {
        if (!isConfigured) return
        val appCheck = FirebaseAppCheck.getInstance()
        val factory = if (isDebugBuild) {
            DebugAppCheckProviderFactory.getInstance()
        } else {
            PlayIntegrityAppCheckProviderFactory.getInstance()
        }
        appCheck.installAppCheckProviderFactory(factory)
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!isDebugBuild)
    }

    fun authOrNull(): FirebaseAuth? = if (isConfigured) FirebaseAuth.getInstance() else null
    fun firestoreOrNull(): FirebaseFirestore? = if (isConfigured) FirebaseFirestore.getInstance() else null
    fun storageOrNull(): FirebaseStorage? = if (isConfigured) FirebaseStorage.getInstance() else null
}
