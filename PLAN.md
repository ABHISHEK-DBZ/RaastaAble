# RaastaAble — Engineering Plan

1. Foundation: Multi-module Gradle setup (`:app`, `:core:common`, `:core:domain`, `:core:database`, `:core:firebase`, `:core:ai`, `:core:data`, `:core:designsystem`).
2. Domain & Database: Pure-Kotlin wheelchair route engine + Room v2 (8 entities, exported schemas, tested migrations).
3. UI & Accessibility: 21 Material 3 screens with dual visual encoding, >=48dp touch targets, and TalkBack semantics.
4. Camera & AI: CameraX + LiteRT `BarrierDetectionEngine` + Python 3.12 training/export pipeline.
5. Firebase & Offline Sync: WorkManager exponential-backoff queue, `firestore.rules`, Cloud Functions moderation, and Emulator tests.
6. QA & Release: Unit, DB, UI, lint, and debug/release APK verification.
