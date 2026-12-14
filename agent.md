
# RAASTAABLE — ENGINEERING RULES

## Product
RaastaAble is an offline-first Android accessibility intelligence
application for wheelchair users in Indian urban environments.

## Platform
- Kotlin and native Android only.
- Jetpack Compose and Material 3.
- CameraX for camera operations.
- Room as the local source of truth.
- Firebase as optional cloud infrastructure.
- LiteRT for on-device machine learning.
- WorkManager for reliable background synchronisation.

## Architecture
- Clean Architecture.
- MVVM presentation.
- Domain layer must not depend on Android UI.
- Repository pattern.
- Dependency injection.
- Coroutines and Flow.
- Modular Gradle project.
- Explicit interfaces for external services.

## UI/UX
- Premium, consistent, accessible UI.
- Light and dark themes.
- No generic AI-generated dashboard appearance.
- Support TalkBack and font scaling.
- Never leave buttons without functionality.
- Implement loading, empty, error and offline states.

## AI
- Never fabricate detections.
- Never hardcode confidence scores.
- Use real model inference.
- Keep model execution independent of UI.
- Provide CPU fallback.
- Track model versions and checksums.
- Distinguish unknown from accessible.
- Never promise a route is safe.

## Database
- Room is the local source of truth.
- Export Room schemas.
- Increment schema versions.
- Write and test every migration.
- Never use destructive migrations in production.
- Use stable UUID identifiers.
- Implement idempotent synchronisation.
- Preserve offline observations.

## Firebase
- Firebase Auth for optional accounts.
- Firestore for cloud synchronisation.
- App Check for backend abuse protection.
- Strict Firestore Security Rules.
- Use the Firebase Emulator Suite.
- Never store service account credentials in Android.
- Never commit private keys or debug tokens.
- Do not upload images without explicit consent.

## Security and Privacy
- Request minimum Android permissions.
- Use Android Keystore for sensitive local secrets.
- Never log credentials, tokens or precise location.
- Validate inputs on client and server.
- Enforce document ownership.
- Implement account and data deletion.
- Separate private observations from public reports.
- No public writes to verified reports.

## Quality
- Compile after every meaningful implementation step.
- Run unit and integration tests.
- Test database migrations.
- Test offline mode.
- Test permissions and camera lifecycle.
- Run lint and static analysis.
- Report real command output.
- Never claim a test passed without executing it.
- Never hide build errors.

## Delivery
Maintain:
- PRD.md
- ARCHITECTURE.md
- PLAN.md
- SECURITY.md
- PRIVACY.md
- TESTING.md
- CHANGELOG.md

At the end of every task, report:
1. Implemented features.
2. Modified files.
3. Build status.
4. Test results.
5. Known limitations.
6. Next implementation task.
