<div align="center">

# RaastaAble

**AI-Powered Accessibility Intelligence & Wheelchair-Friendly Navigation for Indian Urban Streets**

[![Platform](https://img.shields.io/badge/Platform-Native%20Android%20(API%2026%2B)-006B66?style=for-the-badge&logo=android&logoColor=white)](app/)
[![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose%20%2B%20M3-17232D?style=for-the-badge&logo=kotlin&logoColor=white)](app/)
[![AI Engine](https://img.shields.io/badge/On--Device%20AI-LiteRT%201.08%20MB-00875A?style=for-the-badge)](ml/)
[![Architecture](https://img.shields.io/badge/Offline--First-Room%20v2%20%2B%20WorkManager-006B66?style=for-the-badge)](core/database/)
[![Backend](https://img.shields.io/badge/Cloud%20Sync-Firebase%20%2B%20Strict%20Rules-D99735?style=for-the-badge&logo=firebase&logoColor=white)](firebase/)

*iQOO Builders Cup — India Edition · Package: `com.raastaable.app`*

[Product Demo Video (90s MP4)](web/assets/raastaable-promo.mp4) · [Web Showcase](web/index.html) · [Architecture](docs/ARCHITECTURE.md) · [AI Model](docs/AI_MODEL.md) · [Firebase Setup](docs/FIREBASE_SETUP.md)

</div>

---

## Why RaastaAble Exists

Standard navigation apps answer *"How far is it?"* — they rarely answer *"Can I actually roll there?"*

On Indian urban streets, a single **missing kerb ramp**, **broken footpath**, **staircase**, or **construction obstruction** can turn a 300-meter trip into an impassable detour. **RaastaAble** combines on-device computer vision, offline-first local persistence, community observations, and an honest accessibility-aware route scorer so wheelchair users and people with mobility challenges can navigate with clarity and confidence.

---

## 90-Second Product Demo & Web Showcase

- **90-Second Hackathon Demo Film (1080p, 30 FPS, H.264 + AAC)**:
  - Source Composition: [`video/index.html`](video/index.html) (HyperFrames + GSAP)
  - Rendered Master MP4: [`video/raastaable-explainer.mp4`](video/raastaable-explainer.mp4)
  - Web-Ready MP4: [`web/assets/raastaable-promo.mp4`](web/assets/raastaable-promo.mp4)
- **Editorial Product Website**: [`web/index.html`](web/index.html) (Warm Ivory `#F8F8F5` & Deep Teal `#006B66` design system, scroll-driven animations, embedded 90s demo video).

---

## System Architecture

RaastaAble enforces **Room as the single local source of truth**. Core scanning, reporting, and route scoring never block on network connectivity or Firebase availability.

```mermaid
flowchart LR
    Cam["CameraX Viewfinder"] --> Pre["Image Preprocessing"]
    Pre --> AI["LiteRT BarrierDetectionEngine\n(1.08 MB · 12.72 ms CPU)"]
    AI -->|"Candidate Barrier + Confidence"| Obs["Room SQLite v2\n(Local Source of Truth)"]
    User["Manual Barrier Report + Consent"] --> Obs
    Obs --> Map["OSMDroid Accessibility Map\n(Verified / Reported / Unknown)"]
    Obs --> Scorer["AccessibilityRouteEngine\n(Most Accessible vs Shortest vs Alt)"]
    Obs --> Queue["WorkManager SyncQueue\n(UUID Deduplicated Retries)"]
    Queue -->|"When Online + Consented"| FB["Firebase Firestore + Functions\n(Owner-Scoped & Moderated)"]
```

### Route Scoring & Honesty Guarantees

```mermaid
flowchart TD
    Seg["Street Segment"] --> Check{"Verification State"}
    Check -->|"VERIFIED_ACCESSIBLE"| Good["Apply Ramp, Slope & Surface Score"]
    Check -->|"REPORTED_BARRIER / TEMPORARILY_BLOCKED"| Warn["Penalize or Exclude per Mobility Profile"]
    Check -->|"UNKNOWN / UNVERIFIED"| Unk["Apply Uncertainty Penalty\n(Never Marked Safe)"]
```

---

## Core Modules & Project Structure

| Module / Directory | Responsibility |
| :--- | :--- |
| [`app/`](app/) | Jetpack Compose Material 3 UI (21 screens), Navigation Compose, Hilt DI, CameraX scanner, WorkManager sync workers |
| [`core/common/`](core/common/) | Shared result wrappers, dispatchers, UTC timestamps, UUID utilities |
| [`core/domain/`](core/domain/) | Pure-Kotlin domain models, repository contracts, `AccessibilityRouteEngine`, `RouteScorer` |
| [`core/database/`](core/database/) | Room database (`version = 2`), 8 entities (`UserProfile`, `MobilityProfile`, `Observation`, `Barrier`, `RouteSegment`, `SyncQueue`, `ModelMetadata`, `Consent`), exported schemas, tested migrations |
| [`core/ai/`](core/ai/) | `BarrierDetectionEngine` interface, LiteRT inference runner, CPU fallback, `ModelNotInstalled` / `ModelNotReady` honest states |
| [`core/data/`](core/data/) | Offline-first repository implementations, Room-to-Domain mappers, WorkManager sync orchestration |
| [`core/firebase/`](core/firebase/) | Firebase Auth, Firestore, App Check, Crashlytics, and owner-scoped sync adapters |
| [`core/designsystem/`](core/designsystem/) | Accessible M3 color tokens, dual-encoded badges (color + icon + text), `>= 48dp` touch targets |
| [`ml/`](ml/) | Reproducible Python 3.12 training, splitting, evaluation, confusion matrix, and LiteRT export pipeline |
| [`firebase/`](firebase/) | `firestore.rules`, `firestore.indexes.json`, Cloud Functions moderation, and emulator security tests |
| [`video/`](video/) | 90-second HyperFrames + GSAP hackathon demo film & voiceover pipeline |
| [`web/`](web/) | Editorial product showcase website |

---

## On-Device AI & Verified Benchmarks

RaastaAble uses a quantized **MobileNetV3Small** LiteRT classifier (`app/src/main/assets/ml/raastaable_barriers.tflite`) trained on **599 MIT-licensed Project Sidewalk images** across 5 barrier classes:

1. `blocked_footpath`
2. `broken_surface`
3. `stairs_or_high_kerb`
4. `missing_or_unusable_ramp`
5. `construction_obstruction`

| Metric | Verified Measurement |
| :--- | :--- |
| **Model Artifact** | `app/src/main/assets/ml/raastaable_barriers.tflite` (`1,135,968` bytes / `1.08 MB`) |
| **Mean CPU Inference Latency** | `12.72 ms` |
| **Test Set Accuracy** | `0.590` (honestly reported; never fabricated) |
| **Fallback Behavior** | Surfaces `ModelNotInstalled` / `ModelNotReady` if model is absent and provides manual barrier reporting |

> **Honesty Rule**: RaastaAble never fabricates detections, randomizes confidence scores, or treats a single image as proof that an entire street is accessible.

---

## 21 Implemented Android Screens

- **Onboarding & Auth**: Splash, Onboarding Carousel, Welcome, Login, Registration, Forgot Password, Guest Mode
- **Core Accessibility**: Home Dashboard, Accessibility Profile, CameraX AI Scanner, Detection Results, Report Barrier
- **Maps & Routing**: Accessibility Map (OSMDroid), Route Planner, Route Details (Most Accessible / Shortest / Alternative)
- **Data, Sync & Trust**: Observation History, Offline & Sync Status, Model Information, Privacy & Permissions, Notifications, Settings, Profile

Every accessibility state uses **dual visual encoding** (color + geometric icon + text label) with `>= 4.5:1` contrast, `>= 48dp` touch targets, TalkBack semantics, and light/dark high-contrast themes.

---

## Build, Test & Run Commands (Windows PowerShell)

### 1. Android App Build & Verification
```powershell
.\gradlew.bat clean
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleRelease
```

### 2. Python ML Pipeline
```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r ml\requirements.txt
```
See [`ml/README.md`](ml/README.md) for dataset validation, leakage-free splitting, evaluation reports, and LiteRT export.

### 3. Firebase Backend & Security Rules
- Project ID: `raastaable-app-2026` (`firestore.rules` and `firestore.indexes.json` configured).
- Place your own `app/google-services.json` locally (gitignored — never commit credentials).
- Full setup & emulator test instructions: [`docs/FIREBASE_SETUP.md`](docs/FIREBASE_SETUP.md).

---

## Documentation Index

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — Clean Architecture, MVVM, and offline-first data flow
- [`docs/DATABASE.md`](docs/DATABASE.md) — Room schema v2, entities, indexes, and non-destructive migrations
- [`docs/FIREBASE_SETUP.md`](docs/FIREBASE_SETUP.md) — Firebase Auth, Firestore rules, App Check, and emulator suite
- [`docs/AI_MODEL.md`](docs/AI_MODEL.md) — LiteRT model contract, tensor shapes, and real benchmark evaluation
- [`docs/PRIVACY.md`](docs/PRIVACY.md) — Camera/location consent, private vs. public report separation
- [`docs/TESTING.md`](docs/TESTING.md) — Unit, Room migration, Firestore rules, and UI test coverage
- [`docs/RELEASE.md`](docs/RELEASE.md) — Debug & release APK build guide
- [`docs/KNOWN_LIMITATIONS.md`](docs/KNOWN_LIMITATIONS.md) — Honest scope, dataset constraints, and hardware notes
