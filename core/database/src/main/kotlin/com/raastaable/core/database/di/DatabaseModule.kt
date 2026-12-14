package com.raastaable.core.database.di

import android.content.Context
import androidx.room.Room
import com.raastaable.core.database.RaastaAbleDatabase
import com.raastaable.core.database.dao.BarrierDao
import com.raastaable.core.database.dao.ConsentDao
import com.raastaable.core.database.dao.MobilityProfileDao
import com.raastaable.core.database.dao.ModelMetadataDao
import com.raastaable.core.database.dao.ObservationDao
import com.raastaable.core.database.dao.RouteSegmentDao
import com.raastaable.core.database.dao.SyncQueueDao
import com.raastaable.core.database.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RaastaAbleDatabase {
        return Room.databaseBuilder(
            context,
            RaastaAbleDatabase::class.java,
            RaastaAbleDatabase.DATABASE_NAME
        )
            .addMigrations(RaastaAbleDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides fun provideUserProfileDao(db: RaastaAbleDatabase): UserProfileDao = db.userProfileDao()
    @Provides fun provideMobilityProfileDao(db: RaastaAbleDatabase): MobilityProfileDao = db.mobilityProfileDao()
    @Provides fun provideObservationDao(db: RaastaAbleDatabase): ObservationDao = db.observationDao()
    @Provides fun provideBarrierDao(db: RaastaAbleDatabase): BarrierDao = db.barrierDao()
    @Provides fun provideRouteSegmentDao(db: RaastaAbleDatabase): RouteSegmentDao = db.routeSegmentDao()
    @Provides fun provideSyncQueueDao(db: RaastaAbleDatabase): SyncQueueDao = db.syncQueueDao()
    @Provides fun provideModelMetadataDao(db: RaastaAbleDatabase): ModelMetadataDao = db.modelMetadataDao()
    @Provides fun provideConsentDao(db: RaastaAbleDatabase): ConsentDao = db.consentDao()
}
