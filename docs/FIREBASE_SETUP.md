# RaastaAble — Firebase Setup Guide

`app/google-services.json` is intentionally not committed to this repository.

## Steps to Connect Your Firebase Project
1. Create a Firebase project in the Firebase Console and register an Android app with package name `com.raastaable.app` (and `com.raastaable.app.debug` if testing debug builds).
2. Download `google-services.json` and place it at `app/google-services.json`.
3. Enable **Authentication** (Email/Password), **Cloud Firestore**, **Firebase App Check** (Play Integrity for release, Debug provider for development), and **Crashlytics**.
4. Deploy Firestore rules, indexes, and moderation function:
```powershell
cd firebase
firebase deploy --only firestore:rules
firebase deploy --only firestore:indexes
firebase deploy --only functions
```
5. Rebuild the Android app (`.\gradlew.bat assembleDebug`). `app/build.gradle.kts` automatically applies `com.google.gms.google-services` when `app/google-services.json` is present.
