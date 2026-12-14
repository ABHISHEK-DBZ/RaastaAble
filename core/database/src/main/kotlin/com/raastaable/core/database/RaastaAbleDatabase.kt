package com.raastaable.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.raastaable.core.database.dao.BarrierDao
import com.raastaable.core.database.dao.ConsentDao
import com.raastaable.core.database.dao.MobilityProfileDao
import com.raastaable.core.database.dao.ModelMetadataDao
import com.raastaable.core.database.dao.ObservationDao
import com.raastaable.core.database.dao.RouteSegmentDao
import com.raastaable.core.database.dao.SyncQueueDao
import com.raastaable.core.database.dao.UserProfileDao
import com.raastaable.core.database.entity.BarrierEntity
import com.raastaable.core.database.entity.ConsentEntity
import com.raastaable.core.database.entity.MobilityProfileEntity
import com.raastaable.core.database.entity.ModelMetadataEntity
import com.raastaable.core.database.entity.ObservationEntity
import com.raastaable.core.database.entity.RouteSegmentEntity
import com.raastaable.core.database.entity.SyncQueueEntity
import com.raastaable.core.database.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        MobilityProfileEntity::class,
        ObservationEntity::class,
        BarrierEntity::class,
        RouteSegmentEntity::class,
        SyncQueueEntity::class,
        ModelMetadataEntity::class,
        ConsentEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class RaastaAbleDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun mobilityProfileDao(): MobilityProfileDao
    abstract fun observationDao(): ObservationDao
    abstract fun barrierDao(): BarrierDao
    abstract fun routeSegmentDao(): RouteSegmentDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun modelMetadataDao(): ModelMetadataDao
    abstract fun consentDao(): ConsentDao

    companion object {
        const val DATABASE_NAME = "raastaable.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE route_segments ADD COLUMN surfaceConfidence REAL NOT NULL DEFAULT 0.5"
                )
                db.execSQL(
                    "ALTER TABLE route_segments ADD COLUMN uncertaintyNote TEXT"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_route_segments_state ON route_segments(accessibilityState)"
                )
            }
        }
    }
}
