# RaastaAble — Security & Privacy

## Security Controls
- **No Secrets in Git**: `app/google-services.json`, `.jks`, `.keystore`, and service-account keys are excluded via `.gitignore`.
- **Firestore Security Rules (`firebase/firestore.rules`)**: Default-deny; `users/{uid}` and `observations/{observationId}` enforce `request.auth.uid` ownership and strict field/type validation; `publicReports/{reportId}` is read-only for clients and written only by the `moderateObservation` Cloud Function.
- **App Check**: `PlayIntegrityAppCheckProviderFactory` in release builds and `DebugAppCheckProviderFactory` in debug builds.

## Privacy Controls (`PRIVACY.md` Summary)
- **Private by Default**: Observations stay local in Room unless the user explicitly enables public submission.
- **Granular Consents**: `ConsentEntity` tracks explicit user consent for precise location, camera capture, image cloud upload, crashlytics, and account cloud sync.
- **User-Controlled Deletion**: Users can soft-delete individual observations or wipe all local user data from `PrivacyPermissionsScreen`.
