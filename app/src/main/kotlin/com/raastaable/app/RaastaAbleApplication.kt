package com.raastaable.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.raastaable.core.firebase.FirebaseClientProvider
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration as OsmConfiguration
import java.io.File
import javax.inject.Inject

@HiltAndroidApp
class RaastaAbleApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var firebaseClientProvider: FirebaseClientProvider

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // Configure OSMDroid tile cache in app-private storage (offline-friendly, no external storage permission needed)
        OsmConfiguration.getInstance().apply {
            userAgentValue = "RaastaAble/${BuildConfig.VERSION_NAME} (Android)"
            osmdroidBasePath = File(filesDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid_tiles")
        }
        firebaseClientProvider.initializeAppCheck(isDebugBuild = BuildConfig.DEBUG)
    }
}
