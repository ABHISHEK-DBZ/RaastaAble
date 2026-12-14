<div align="center">

# RaastaAble

**Offline-First, AI-Powered Accessibility Intelligence & Wheelchair-Friendly Navigation for Indian Urban Streets**

[![Platform](https://img.shields.io/badge/Android-API%2026%2B-00875A?style=for-the-badge&logo=android&logoColor=white)](app/)
[![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose%20%2B%20M3-17232D?style=for-the-badge&logo=kotlin&logoColor=white)](app/)
[![On-Device AI](https://img.shields.io/badge/LiteRT-1.08%20MB%20%7C%2012.72%20ms-006B66?style=for-the-badge)](core/ai/)
[![Local DB](https://img.shields.io/badge/Room%20SQLite-v2%20Offline--First-00875A?style=for-the-badge)](core/database/)
[![Cloud Sync](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-D99735?style=for-the-badge&logo=firebase&logoColor=white)](core/firebase/)

*Native Android (`com.raastaable.app`) · Clean Architecture · MVVM · iQOO Builders Cup — India Edition*

</div>

---

## Introduction

**RaastaAble** is a native Android accessibility intelligence platform designed to help wheelchair users and people with mobility challenges evaluate street accessibility, detect physical barriers on-device, and choose safer, step-free routes.

Unlike generic map applications that optimize only for distance or driving time, RaastaAble treats **Room SQLite** as the single offline-first source of truth and combines **CameraX + Google AI Edge LiteRT**, **OSMDroid mapping**, **wheelchair-aware route scoring**, and **optional Firebase cloud synchronization**.

---

## The Problem I Solve

Standard navigation apps answer *"How fast can I get there?"* — they rarely answer *"Can a wheelchair actually pass through?"*

On Indian urban streets, a short trip can be blocked without warning by:
- **Missing or unusable kerb ramps** at road crossings
- **High kerbs and staircases** without step-free alternatives
- **Broken or uneven footpaths**
- **Blocked footpaths and construction obstructions**

Because street conditions change frequently and many areas have patchy connectivity, relying purely on cloud-dependent maps or assuming unverified streets are safe creates real mobility risks.

---

## The Solution

RaastaAble bridges this gap with four core capabilities built directly into the Android app:

1. **On-Device AI Barrier Scanner (`CameraX` + `LiteRT`)**
   - Captures street frames locally via CameraX and runs a quantized `MobileNetV3Small` `.tflite` model (`1.08 MB`, `12.72 ms` mean CPU latency) across 5 classes:
     `blocked_footpath`, `broken_surface`, `stairs_or_high_kerb`, `missing_or_unusable_ramp`, and `construction_obstruction`.
   - Surfaces an honest `ModelNotInstalled` / `ModelNotReady` state with a manual reporting fallback whenever a model is unavailable — never fabricating detections or confidence scores.
2. **Honest Accessibility Map (`OSMDroid`)**
   - Separates street states clearly with **dual visual encoding** (color + geometric icon + text label):
     `VERIFIED_ACCESSIBLE`, `REPORTED_BARRIER`, `TEMPORARILY_BLOCKED`, `UNKNOWN / UNVERIFIED`, and `NEEDS_REVERIFICATION`.
   - Never assumes an entire street is accessible from a single isolated image.
3. **Wheelchair-Aware Route Scoring (`AccessibilityRouteEngine`)**
   - Pure-Kotlin graph scoring engine that evaluates routes against the user's **Mobility Profile** (wheelchair type, maximum slope, stair/kerb avoidance, ramp preference), surface condition, and observation freshness.
   - Returns **Most Accessible**, **Shortest**, and **Alternative** options while explicitly penalizing `UNKNOWN` segments.
4. **Offline-First Persistence & Resilient Sync (`Room v2` + `WorkManager` + `Firebase`)**
   - All observations, mobility profiles, and consent flags save locally to Room first (`version = 2`, exported schemas, tested non-destructive migrations).
   - A UUID-deduplicated `sync_queue` powered by WorkManager retries uploads automatically when connectivity returns, protected by owner-scoped Firestore Security Rules and Cloud Functions moderation.

---

## How I Built It

### Clean Architecture & Modularity

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(21 M3 Screens · MVVM)"] --> Domain["core:domain\n(UseCases & RouteScorer)"]
    Cam["CameraX Viewfinder"] --> AI["core:ai\n(LiteRT BarrierDetectionEngine)"]
    AI --> Data["core:data\n(Offline-First Repositories)"]
    Domain --> Data
    Data --> Room["core:database\n(Room v2 Local Source of Truth)"]
    Data --> Sync["WorkManager SyncQueue"]
    Sync -->|"When Online + Consented"| FB["core:firebase\n(Auth · Firestore · App Check)"]
```

### Route Honesty Flow

```mermaid
flowchart TD
    Seg["Street Segment"] --> State{"Accessibility State"}
    State -->|"VERIFIED_ACCESSIBLE"| Score["Score by Slope, Ramps & Freshness"]
    State -->|"REPORTED_BARRIER / BLOCKED"| Penalize["Penalize or Exclude per Mobility Profile"]
    State -->|"UNKNOWN / UNVERIFIED"| Unknown["Apply Uncertainty Penalty\n(Never Marked Safe)"]
```

### Verified On-Device ML Benchmarks

| Metric | Verified Result |
| :--- | :--- |
| **Architecture** | Quantized `MobileNetV3Small` (Google AI Edge LiteRT) |
| **Dataset** | `599` MIT-licensed Project Sidewalk images (leakage-free split) |
| **Model Artifact** | `app/src/main/assets/ml/raastaable_barriers.tflite` (`1,135,968` bytes / `1.08 MB`) |
| **Mean CPU Latency** | `12.72 ms` |
| **Test Accuracy** | `0.590` (honestly reported; never fabricated) |

---

## Tech Stack, Frameworks & Languages

| Layer | Technologies & Frameworks | Language |
| :--- | :--- | :--- |
| **Android UI** | Jetpack Compose, Material 3, Navigation Compose, Dual-Encoded Accessibility Components (`>= 48dp` targets, TalkBack) | Kotlin |
| **Architecture & DI** | Clean Architecture, MVVM, Hilt, Kotlin Coroutines & Flow | Kotlin |
| **Local Storage & Sync** | Room Database (`v2`, exported schemas, tested migrations), DataStore Preferences, WorkManager | Kotlin / SQL |
| **Camera & On-Device AI** | CameraX, Google AI Edge LiteRT (`com.google.ai.edge.litert`) | Kotlin |
| **Maps & Location** | OSMDroid (OpenStreetMap), Fused Location Provider | Kotlin |
| **Backend & Security** | Firebase Auth, Cloud Firestore, App Check, Crashlytics, Cloud Functions, Strict `firestore.rules` | Kotlin / TypeScript |
| **ML Training & Export** | TensorFlow / LiteRT Export, OpenCV, NumPy, Pandas, Scikit-learn | Python 3.12 |

### Module Structure

- `app/` — 21 Compose screens, Navigation Compose, Hilt app setup, CameraX scanner, ViewModels
- `core/common/` — Dispatchers, UTC timestamps, UUID & geohash utilities
- `core/designsystem/` — High-contrast light/dark Material 3 theme & dual-encoded badges
- `core/domain/` — Domain models, repository interfaces, `AccessibilityRouteEngine`
- `core/database/` — Room `v2` entities, DAOs, exported schemas, migration tests
- `core/ai/` — `BarrierDetectionEngine`, LiteRT runner, model metadata & output parser
- `core/data/` — Offline-first repositories, mappers, WorkManager sync manager
- `core/firebase/` — Firebase Auth, Firestore sync source, App Check provider
- `firebase/` — `firestore.rules`, `firestore.indexes.json`, Cloud Functions, emulator tests
- `ml/` — Dataset validation, leakage-free splitting, training, evaluation & LiteRT export scripts

---

## Setup & Installation

### 1. Clone the Repository
```bash
git clone https://github.com/ABHISHEK-DBZ/RaastaAble.git
cd RaastaAble
```

### 2. Firebase Configuration (Local Only — Never Commit Secrets)
1. Create or select a Firebase project and register Android package `com.raastaable.app`.
2. Download your `google-services.json` and place it at `app/google-services.json` (already excluded in `.gitignore`).
3. Deploy rules and indexes from `firebase/` if using your own Firebase backend.

### 3. Build & Test Android App (Windows PowerShell)
```powershell
.\gradlew.bat clean
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleRelease
```

### 4. Python ML Training Pipeline (Optional)
```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r ml\requirements.txt
```

---

## Thank You

Thank you for exploring **RaastaAble**! Every contribution, barrier report, and accessibility check brings us closer to **accessible routes and an inclusive India**.
