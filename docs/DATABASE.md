# RaastaAble — Database Architecture (`RaastaAbleDatabase`)

- **Engine**: Room `2.6.1`, `version = 2`, `exportSchema = true` (`core/database/schemas/`).
- **Entities (8)**:
  1. `user_profiles` (`UserProfileEntity`) — UUID PK, `firebaseUid` index, soft-delete tombstone.
  2. `mobility_profiles` (`MobilityProfileEntity`) — FK `userId -> user_profiles.id` (CASCADE).
  3. `observations` (`ObservationEntity`) — FK `userId`, indexes on `userId`, `geohash`, `syncStatus`, `createdAtUtc`, soft-delete tombstone.
  4. `barriers` (`BarrierEntity`) — FK `observationId -> observations.id` (SET_NULL), indexes on `geohash`, `accessibilityState`.
  5. `route_segments` (`RouteSegmentEntity`) — Graph edges (`startNodeId`, `endNodeId`) + `index_route_segments_state`.
  6. `sync_queue` (`SyncQueueEntity`) — Unique `(entityType, entityId)` preventing duplicate uploads.
  7. `model_metadata` (`ModelMetadataEntity`) — Installed LiteRT version & SHA-256 checksum.
  8. `consents` (`ConsentEntity`) — Granular user consent records.
- **Migrations**: `MIGRATION_1_2` adds `surfaceConfidence` and `uncertaintyNote` columns + `index_route_segments_state` without destructive fallback.
