package com.raastaable.core.database

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.raastaable.core.database.entity.ObservationEntity
import com.raastaable.core.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseMigrationAndDaoTest {

    private lateinit var db: RaastaAbleDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, RaastaAbleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `observation persistence and soft delete preserve data integrity`() = runTest {
        val user = UserProfileEntity(
            id = "u-1",
            firebaseUid = null,
            email = null,
            displayName = "Guest",
            isGuest = true,
            emailVerified = false,
            createdAtUtc = 1000L,
            updatedAtUtc = 1000L
        )
        db.userProfileDao().upsert(user)

        val obs = ObservationEntity(
            id = "obs-1",
            userId = "u-1",
            barrierType = "blocked_footpath",
            accessibilityState = "REPORTED_BARRIER",
            description = "Construction debris",
            latitude = 28.63,
            longitude = 77.22,
            geohash = "ttnfv",
            localImagePath = null,
            remoteImageUrl = null,
            imageUploadConsented = false,
            isPublicSubmission = false,
            confidence = null,
            modelVersion = null,
            verificationStatus = "LOCAL_ONLY",
            syncStatus = "LOCAL_ONLY",
            createdAtUtc = 2000L,
            updatedAtUtc = 2000L
        )
        db.observationDao().upsert(obs)

        val loaded = db.observationDao().observeByUser("u-1").first()
        assertThat(loaded).hasSize(1)
        assertThat(loaded.first().description).isEqualTo("Construction debris")

        db.observationDao().softDelete("obs-1", 3000L)
        val afterDelete = db.observationDao().observeByUser("u-1").first()
        assertThat(afterDelete).isEmpty()
    }

    @Test
    fun `migration 1 to 2 adds surfaceConfidence and uncertaintyNote while preserving rows`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "migration_test_v1.db").apply { delete() }
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbFile.absolutePath)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE route_segments (
                                id TEXT NOT NULL PRIMARY KEY,
                                name TEXT NOT NULL,
                                startNodeId TEXT NOT NULL,
                                endNodeId TEXT NOT NULL,
                                startLat REAL NOT NULL,
                                startLon REAL NOT NULL,
                                endLat REAL NOT NULL,
                                endLon REAL NOT NULL,
                                distanceMeters REAL NOT NULL,
                                slopePercent REAL NOT NULL,
                                hasStairs INTEGER NOT NULL,
                                kerbHeightCm REAL NOT NULL,
                                hasRamp INTEGER NOT NULL,
                                rampUsable INTEGER NOT NULL,
                                surfaceQuality REAL NOT NULL,
                                accessibilityState TEXT NOT NULL,
                                activeBarrierCount INTEGER NOT NULL,
                                verificationConfidence REAL NOT NULL,
                                lastVerifiedUtcMillis INTEGER
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            INSERT INTO route_segments VALUES (
                                'seg-1', 'Test Path', 'A', 'B', 28.6, 77.2, 28.61, 77.21,
                                100.0, 2.0, 0, 1.0, 1, 1, 0.9, 'VERIFIED_ACCESSIBLE', 0, 0.9, 1000
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val sqliteDb = helper.writableDatabase
        RaastaAbleDatabase.MIGRATION_1_2.migrate(sqliteDb)

        sqliteDb.query("SELECT id, surfaceConfidence, uncertaintyNote FROM route_segments WHERE id = 'seg-1'").use { cursor ->
            assertThat(cursor.moveToFirst()).isTrue()
            assertThat(cursor.getString(0)).isEqualTo("seg-1")
            assertThat(cursor.getFloat(1)).isWithin(0.001f).of(0.5f)
            assertThat(cursor.isNull(2)).isTrue()
        }
        helper.close()
    }
}
