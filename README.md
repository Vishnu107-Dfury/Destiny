# DESTINY — AI-Powered Group Travel Platform

![Destiny Brand](https://img.shields.io/badge/Brand-Destiny-1D64EC?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-Kotlin%20%7C%20Jetpack%20Compose-3DDC84?style=for-the-badge&logo=android)
![Next.js](https://img.shields.io/badge/Web-Next.js%2015%20%7C%20React%2019%20%7C%20TypeScript-000000?style=for-the-badge&logo=nextdotjs)
![Firebase](https://img.shields.io/badge/Backend-Firebase%20Auth%2C%20Firestore%2C%20Functions-FFCA28?style=for-the-badge&logo=firebase)
![Mascot](https://img.shields.io/badge/Mascot-FINZO-0284C7?style=for-the-badge)

Destiny is a premium, modular, and secure group-travel platform. More than an expense splitter, Destiny is an AI-powered travel companion combining shared money management, day-wise itinerary planning, live GPS journey telemetry, local destination discovery, and the animated mascot **FINZO**.

---

## Architecture Overview

```
                               ┌────────────────────────────────┐
                               │       DESTINY ECOSYSTEM        │
                               └──────────────┬─────────────────┘
                                              │
              ┌───────────────────────────────┴──────────────────────────────┐
              ▼                                                              ▼
   ┌───────────────────────┐                                      ┌───────────────────────┐
   │      NATIVE ANDROID   │                                      │     RESPONSIVE WEB    │
   │  Kotlin 2.2 + Compose │                                      │   Next.js 15 + React  │
   │  MVVM + Clean Arch    │                                      │   Tailwind + Lucide   │
   │  Glance Home Widget   │                                      │   Full Dashboard Hub  │
   │  Location Foreground  │                                      │   Settlement & QR     │
   └──────────┬────────────┘                                      └───────────┬───────────┘
              │                                                               │
              └───────────────────────────────┬───────────────────────────────┘
                                              │
                                              ▼
                               ┌────────────────────────────────┐
                               │        FIREBASE BACKEND        │
                               │   Auth • Firestore • Storage   │
                               │   Cloud Functions • Security   │
                               │      Gemini 2.5 AI Gateway     │
                               └────────────────────────────────┘
```

---

## Project Structure

```
d:/Destiny/
├── android/                   # Native Android application
│   ├── app/src/main/java/com/Destiny/app/
│   │   ├── data/              # Repositories & StateFlow state storage
│   │   ├── domain/            # Models, UseCases (Split & Debt engines)
│   │   ├── feature/           # 16 Compose Screens (Auth, Trips, Wallet, Itinerary, etc.)
│   │   ├── navigation/        # Type-safe DestinyNavHost (16 routes)
│   │   ├── services/          # Glance Widget & Foreground Location Service
│   │   └── ui/                # Theme, Design System tokens, FINZO Vector Mascot
│   └── app/src/test/          # JUnit4 Unit test suite (100% passing)
│
├── destiny-web/               # Responsive Web Application
│   ├── app/(marketing)/       # Landing, About, Features, Meet FINZO, How It Works, Previews, Auth
│   ├── app/(dashboard)/       # Dashboard, Expenses, Settlement, Itinerary, Analytics, Members, Settings
│   ├── components/            # FinzoHero SVG and modular widgets
│   ├── lib/                   # Greedy debt simplification engine
│   └── types/                 # Shared data contract models
│
├── functions/                 # Firebase Cloud Functions (Node.js + TypeScript)
│   └── src/                   # Expenses, Settlements, and Gemini AI itinerary gateway
│
├── firebase/                  # Backend security configurations
│   ├── firestore.rules        # Role-based read/write security policies
│   ├── firestore.indexes.json # Composite indexes for trip queries
│   └── storage.rules          # Strict MIME and 10MB receipt upload rules
│
└── documentation/             # Phase 0 Architecture & Specification Deliverables
    ├── PRD.md                 # Product Requirements Document
    ├── SRS.md                 # Software Requirements Specification
    ├── ARCHITECTURE.md        # Complete system & module architecture
    ├── FIRESTORE_SCHEMA.md    # 17 collections data dictionary
    ├── CREDENTIALS_SETUP.md   # External API matrix & onboarding guide
    ├── TESTING.md             # Quality assurance pyramid strategy
    └── ROADMAP_AND_COMPLEXITY.md # 10-phase milestone breakdown
```

---

## Key Features

1. **Multi-Mode Financial Ledger:**
   - 4 split modes: Equal (with exact cent/paise remainder allocation), Percentage (100% check), Exact, and Custom Shares.
   - Emergency & Reserve fund earmarked sub-wallets.
   - Group Kitty balance health bar.

2. **Greedy Debt Simplification ($O(N)$):**
   - Automatically collapses $O(N^2)$ cross-member debts into at most $N-1$ optimal transfers.
   - Generates NPCI-compliant UPI Intent URIs (`upi://pay?...`) for 1-tap settlement via GPay, PhonePe, and Paytm.

3. **FINZO Mascot (12 Moods):**
   - Pure Vector Canvas component on Android + pure animated SVG on Web.
   - Moods: Normal, Excited, Celebrating, Curious, Sleeping, Sunny, Rainy, Snowy, Windy, Hot, Alert, Focused.
   - Animated water-filled astronaut helmet with floating oscillating bubbles and ambient hover.

4. **Jetpack Glance Home-Screen Widget:**
   - Android home screen companion showing active trip countdown, FINZO mood avatar, weather badge, and wallet progress.
   - Background periodic refresh every 30 minutes via Android WorkManager.

5. **Opt-In Live Journey Telemetry (Rule 2.8 Compliant):**
   - Android Foreground Service (`FOREGROUND_SERVICE_TYPE_LOCATION`) with persistent notification.
   - Real-time speedometer, dynamic ETA, and distance remaining.
   - Zero hidden tracking: 100% opt-in with immediate termination controls (Pause, Resume, End Journey).

6. **Gemini AI Itinerary Studio:**
   - Day-wise scheduled activities with realistic driving buffers and weather-optimized recommendations.

7. **Destination Discovery:**
   - Curated local highlights: Famous Places, Foods, Shopping souvenirs, and Cultural Experiences.

---

## Getting Started

### 1. Android Native App
* **Prerequisites**: Android Studio, JDK 17+ or 21+ (`jbr`), Android SDK 35/37.
* **Build & Run**:
  ```powershell
  cd android
  .\gradlew assembleDebug --no-configuration-cache
  ```
* Output APK: `android/app/build/outputs/apk/debug/app-debug.apk` (22.1 MB)

### 2. Destiny Web App
* **Prerequisites**: Node.js 18+, npm 10+.
* **Install & Run**:
  ```powershell
  cd destiny-web
  npm install
  npm run dev
  ```
* Open `http://localhost:3000` to view the landing page and dashboard.

### 3. Unit Tests
* **Android**:
  ```powershell
  cd android
  .\gradlew testDebugUnitTest
  ```
  Test report generated at `android/app/build/reports/tests/testDebugUnitTest/index.html`.

---

## License & Credits
Built for **DESTINY**. All rights reserved. Mascot: FINZO.
