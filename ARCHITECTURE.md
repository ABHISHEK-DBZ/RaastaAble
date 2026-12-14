# RaastaAble — Architecture Overview

## Multi-Module Clean Architecture
- `:core:common` (JVM): UUID generation, UTC `ClockProvider`, `AppResult`, `GeohashUtil`.
- `:core:domain` (JVM): Pure-Kotlin domain models, repository interfaces, `RouteScorer`, and `AccessibilityRouteEngine` (zero Android UI dependencies).
- `:core:database` (Android): Room v2 database (`RaastaAbleDatabase`), 8 entities, DAOs, exported schemas (`core/database/schemas/`), and tested `MIGRATION_1_2`.
- `:core:firebase` (Android): `FirebaseClientProvider` (safe runtime check for `google-services.json`), `FirestoreSyncDataSource`, App Check & Crashlytics wiring.
- `:core:ai` (Android): `BarrierDetectionEngine`, `LiteRtBarrierDetectionEngine` (SHA-256 verification, tensor shape validation, CPU XNNPACK execution), `ImagePreprocessor`, `DetectionOutputParser`.
- `:core:data` (Android): Offline-first repository implementations, `AppPreferencesDataStore`, and `SyncWorker` (`WorkManager` + exponential backoff).
- `:core:designsystem` (Android): Material 3 light/dark high-contrast themes, dual-encoded `AccessibilityStatusBadge`, `RaastaCard`, `RaastaStatusBanner`.
- `:app` (Android): Hilt DI, 21 Compose screens, Navigation Compose, CameraX, OSMDroid, and FusedLocationProvider.
