# RAASTAABLE — ANTIGRAVITY WORKSPACE RULES

## Core Mandate
RaastaAble (`com.raastaable.app`) is an offline-first, AI-powered accessibility intelligence and wheelchair-friendly navigation platform for Indian urban streets.

## Non-Negotiable Engineering Rules
1. **Native Android Only**: Kotlin, Jetpack Compose, Material 3, Clean Architecture, and MVVM. No Flutter, no WebView wrappers.
2. **Offline-First Source of Truth**: Room is the local source of truth. Firebase is an optional cloud synchronization layer. Never block core app functionality while waiting for network or Firebase.
3. **Database Integrity**: Export Room schemas, increment schema versions, write and test every migration, and **never** use destructive migrations in production. Use stable UUID identifiers and UTC timestamps.
4. **Honest AI & Metrics**:
   - Use LiteRT (`com.google.ai.edge.litert`) for on-device barrier detection via `BarrierDetectionEngine`.
   - **Never** fabricate AI detections, hardcode/randomize confidence scores, or publish fabricated model accuracy.
   - **Never** treat an unavailable model as a successful detection; surface an honest `ModelNotInstalled` / `ModelNotReady` state and provide a manual reporting fallback.
   - Track model versions, labels, and SHA-256 checksums.
5. **Honest Accessibility & Routing**:
   - Distinguish `UNKNOWN` / `UNVERIFIED` from `VERIFIED_ACCESSIBLE`. Never infer that an entire street is accessible from one isolated observation, and never promise a route is safe.
6. **Firebase & Security**:
   - Never commit `google-services.json`, service account credentials, private keys, or debug tokens.
   - Never upload camera images or precise location without explicit user consent.
   - Separate private observations from public reports; enforce strict ownership and server-side validation in `firestore.rules` and Cloud Functions.
7. **UI/UX Quality**:
   - Dual visual encoding (color + shape/icon + text label) for all accessibility states.
   - Minimum 48x48dp touch targets, >= 8dp spacing, TalkBack semantic labels, light/dark high-contrast themes, and zero placeholder/nonfunctional buttons.
8. **Verification Discipline**:
   - Compile and test after every meaningful stage. Report real command output honestly; never claim a test passed without executing it.
   - Keep `PRD.md`, `ARCHITECTURE.md`, `PLAN.md`, `SECURITY.md`, `PRIVACY.md`, `TESTING.md`, `CHANGELOG.md`, and `docs/*` in sync with code changes.
