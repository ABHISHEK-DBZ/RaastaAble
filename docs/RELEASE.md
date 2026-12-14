# RaastaAble — Build & Release Guide

## Debug Build
```powershell
.\gradlew.bat clean assembleDebug
```
Output: `app\build\outputs\apk\debug\app-debug.apk`

## Release Build
```powershell
.\gradlew.bat assembleRelease
```
Output: `app\build\outputs\apk\release\app-release-unsigned.apk` (sign with your release keystore via `signingConfigs` or `apksigner` before Play Store distribution).
