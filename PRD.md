# RaastaAble — Product Requirements Document (PRD)

## Mission
Help wheelchair users and people with mobility difficulties in India identify physical street barriers, verify footpath accessibility, and navigate safer routes—even without reliable internet connectivity.

## Target Users
- Manual & electric wheelchair users
- Walking-assistance & caregiver-assisted travelers
- Community contributors & accessibility auditors

## Core Functional Pillars
1. **Onboarding & Guest Mode**: Concise dual-encoded accessibility legend; full local functionality in Guest Mode without forced sign-up.
2. **Mobility Profile**: Configurable aid type, max slope (%), max kerb height (cm), ramp/stair/kerb preferences, and Simplified Step-by-Step view.
3. **AI Camera Scanner**: CameraX preview + LiteRT `BarrierDetectionEngine` with honest model-not-installed handling and manual report fallback.
4. **Offline-First Reporting**: Local Room persistence, GPS tagging, explicit image upload consent, private vs public moderation separation.
5. **Accessibility Map & Wheelchair Routing**: OSMDroid map with OpenStreetMap attribution, tap-to-cycle bottom sheet, and multi-option graph routing (*Most Accessible*, *Shortest*, *Alternative*) with uncertainty disclosures.
