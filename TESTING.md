# RaastaAble — Testing & Verification Guide

## Test Suites
- **Unit Tests (`:core:common`, `:core:domain`, `:core:ai`, `:core:data`)**:
  - `AccessibilityRouteEngineTest`: Verifies `UNKNOWN` segments never outrank verified segments, and stairs are avoided in `MOST_ACCESSIBLE` mode.
  - `ModelOutputParserTest`: Verifies confidence threshold filtering and uncertainty calculation.
  - `ObservationAndSyncTest`: Verifies private observations do not enqueue cloud sync while public submissions do.
  - `GeohashUtilTest`: Verifies deterministic 7-char geohash encoding.
- **Database & Migration Tests (`:core:database`)**:
  - `DatabaseMigrationAndDaoTest` (Robolectric + Room): Verifies observation persistence, soft-delete, and `MIGRATION_1_2` preserving existing `route_segments` rows.
- **UI Instrumentation Tests (`:app`)**:
  - `RaastaAbleUiTest`: Verifies onboarding -> Guest Mode -> Home Dashboard flow.
- **Firebase Rules Tests (`firebase/tests/`)**:
  - `firestore.rules.test.mjs`: Verifies owner read/write, cross-user denial, invalid `barrierType` rejection, and `publicReports` client write denial.
