<div align="center">

<img src="docs/assets/banner.png" alt="DESTINY — AI-Powered Group Travel Ecosystem Banner" width="100%" />

<br /><br />

# DESTINY — AI-Powered Group Travel Ecosystem

**Plan smarter group journeys with FINZO AI, split expenses with $O(N)$ greedy debt simplification, settle in 1 tap via UPI, and explore destinations with opt-in live GPS telemetry.**

<p>
  <a href="https://github.com/Vishnu107-Dfury/Destiny/releases"><img src="https://img.shields.io/badge/Release-v1.0.0-D65A31?style=for-the-badge&logo=github" alt="Release v1.0.0" /></a>
  <img src="https://img.shields.io/badge/Android-Kotlin%202.0%20%7C%20Compose-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android Kotlin Compose" />
  <img src="https://img.shields.io/badge/Web-Next.js%2015%20%7C%20React%2019-000000?style=for-the-badge&logo=nextdotjs" alt="Next.js 15" />
  <img src="https://img.shields.io/badge/Backend-Firebase%20%2B%20MongoDB-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase and MongoDB" />
  <img src="https://img.shields.io/badge/AI-Gemini%202.5%20Flash-8B5CF6?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Gemini 2.5 AI" />
  <img src="https://img.shields.io/badge/Mascot-FINZO%20(12%20Moods)-E8789F?style=for-the-badge" alt="FINZO Mascot" />
</p>

<p>
  <a href="#phone-screenshots">Screenshots</a> &bull;
  <a href="#key-features">Features</a> &bull;
  <a href="#system-architecture">Architecture</a> &bull;
  <a href="#configuration--all-options">Configuration Options</a> &bull;
  <a href="#installation--setup-guide">Installation</a> &bull;
  <a href="#release-package--publishing">Release &amp; Publishing</a>
</p>

</div>

---

## Table of Contents

1. [Overview](#overview)
2. [Phone Screenshots](#phone-screenshots)
3. [Key Features](#key-features)
4. [System Architecture](#system-architecture)
5. [Tech Stack](#tech-stack)
6. [Project Structure](#project-structure)
7. [Configuration & All Options](#configuration--all-options)
8. [Installation & Setup Guide](#installation--setup-guide)
9. [Running Tests & Verification](#running-tests--verification)
10. [Release Package & Publishing](#release-package--publishing)
11. [API & Cloud Functions Reference](#api--cloud-functions-reference)
12. [Documentation Index](#documentation-index)
13. [Troubleshooting](#troubleshooting)
14. [Credits & License](#credits--license)

---

## Overview

**DESTINY** is a full-stack, cross-platform group travel platform built with a **Native Android** app (Kotlin + Jetpack Compose), a **Responsive Web Hub** (Next.js 15 + React 19 + TypeScript), and a **Hybrid Cloud Backend** (Firebase Auth, Cloud Firestore, Cloud Storage, Firebase Cloud Functions v2, MongoDB Atlas, and Google Gemini AI).

Unlike single-purpose expense splitters, DESTINY unifies the complete travel lifecycle in one synchronized workspace:
- **Pre-Trip Planning:** Private, Public, and 1-Day AI trip planners, QR-code group invitations, collaborative checkpoints, and packing/to-do checklists.
- **Financial Command Center:** Private **My Wallet (CashBook)** live ledger alongside **Shared Expenses** with 4 split modes, $O(N)$ greedy debt simplification, and 1-tap NPCI-compliant UPI settlements.
- **In-Transit Companion:** Opt-in Foreground GPS Journey Telemetry, atmospheric hourly/multi-day Weather Studio, India-focused Destination Discovery, Group Chat with camera/gallery media sharing, Emergency SOS, and the 12-mood **FINZO** AI companion.

---

## Phone Screenshots

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/01-home-dashboard.png" alt="Home Dashboard & FINZO" width="240" /><br />
      <strong>Home Dashboard &amp; FINZO</strong><br />
      <sub>Flamingo pin brand, quick-action pills, FINZO Flamingo &amp; rolling wheel nav</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/02-wallet-ledger.png" alt="My Wallet & Shared Expenses" width="240" /><br />
      <strong>My Wallet &amp; CashBook</strong><br />
      <sub>Live CashBook table, Green/Red Cash In/Out, O(N) debt &amp; 1-tap UPI Pay</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/03-discovery-india.png" alt="Discovery & Explore India" width="240" /><br />
      <strong>Discovery &amp; Explore India</strong><br />
      <sub>Curated Places, Food, Shopping &amp; Experiences with itinerary add</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/04-weather-adaptive.png" alt="Atmospheric Weather Studio" width="240" /><br />
      <strong>Atmospheric Weather UI</strong><br />
      <sub>Hourly &amp; 5-day forecasts with weather-reactive FINZO mood guidance</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/05-ai-itinerary.png" alt="AI Itinerary & Trip Hub" width="240" /><br />
      <strong>AI Itinerary &amp; Trip Hub</strong><br />
      <sub>Gemini day-by-day schedule, checkpoints, group chat &amp; QR invites</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/06-live-journey.png" alt="Live Journey Telemetry & SOS" width="240" /><br />
      <strong>Live Journey &amp; SOS</strong><br />
      <sub>Opt-in Foreground GPS speedometer, dynamic ETA &amp; 1-tap Emergency SOS</sub>
    </td>
  </tr>
</table>

---

## Key Features

### 1. Dual Financial Ledger (My Wallet + Shared Expenses)
- **Private My Wallet (CashBook):** Personal trip cashflow tracking (`Cash In`, `Cash Out`, and `Own Expense`) locked to the authenticated user with real-time net balance calculation.
- **Shared Expenses & Group Kitty:**
  - **4 Split Modes:** `Equal` (with exact cent/paise remainder allocation), `Percentage` (100% validation), `Exact Amounts`, and `Custom Shares`.
  - **Creditor-Aware Settlement Tracking:** Visual status badges (`Credited`, `Pending`, `Settled`) and receipt/bill records (`BillsRecordsScreen`).
- **$O(N)$ Greedy Debt Simplification:**
  - Collapses $O(N^2)$ cross-member debts into at most $N - 1$ optimal transfers.
  - Generates **NPCI-compliant UPI Intent URIs** (`upi://pay?pa=...&pn=...&am=...&cu=INR&tn=...`) for 1-tap payments via GPay, PhonePe, Paytm, or BHIM.

### 2. Brand Identity & FINZO — 12-Mood Pink Flamingo Mascot
- **Redesigned App Logo (`DestinyBirdLogo`):** Crimson-to-rose circular emblem (`#FE1256` &rarr; `#DF196C`) framing a white compass/map-pin ring with a standing flamingo silhouette, paired with the calligraphic `Destiny` signature wordmark (`destiny_signature.ttf`) and flying `MonoPinkFlamingoMark`.
- **Pink Flamingo FINZO (`FinzoMascot.kt` &amp; `FlamingoLoadingScreen.kt`):** Native Compose Vector `Canvas` pink flamingo wearing a violet cap with a 5-petal emerald &amp; gold flower, plus top-down soaring flamingo formations on launch/loading screens.
- **12 Distinct Mood States:** `NORMAL`, `EXCITED`, `CELEBRATING`, `CURIOUS`, `SLEEPING`, `SUNNY`, `RAINY`, `SNOWY`, `WINDY`, `HOT`, `ALERT`, `FOCUSED`.
- Contextual AI chat backed by `/api/finzo-chat` and Gemini 2.5 Flash for route swaps, budget advice, and local tips.

### 3. AI Trip Planners & Collaborative Trip Hub
- **3 Planning Modes:** `PrivateTripPlannerScreen`, `PublicTripPlannerScreen`, and `OneDayTripPlannerScreen`.
- **Day-Wise Itinerary Studio:** Scheduled activities, realistic transit buffers, estimated costs, and weather-adaptive slot swapping.
- **Instant Group Onboarding:** Shareable trip invite codes and ZXing QR Code scanning/generation (`QrCodeGenerator.kt`, `JoinTripScreen`).
- **Group Chat & Checkpoints:** WhatsApp-style single-line expanding message input, grouped `+` camera/gallery media picker, shared photo stream, and live member-joined alerts.

### 4. Destination Discovery & Explore India
- Curated local culture across 4 categories: **Places**, **Food**, **Shopping**, and **Experiences** (`DiscoveryCarouselScreen`, `ExploreIndiaScreen`).
- Strict India-focused place and image validation with live `personalizeDestination` and `surpriseMeDestination` backend personalization.

### 5. Atmospheric Weather Studio & Jetpack Glance Widget
- Hourly and multi-day weather UI (`WeatherScreen`) paired with FINZO weather mood synchronization.
- **Jetpack Glance Home-Screen Widget** (`DestinyWidgetReceiver`) displaying active trip countdown, FINZO mood avatar, weather badge, and kitty progress with periodic 30-minute WorkManager updates.

### 6. Opt-In Live Journey Telemetry & Emergency SOS
- **Rule 2.8 Compliant Foreground Service:** `JourneyLocationService` (`foregroundServiceType="location"`) runs strictly opt-in with a persistent notification, speedometer, ETA, distance remaining, and immediate **Pause / Resume / End Journey** controls.
- **Emergency SOS (`EmergencySosScreen`):** Uses safe system intents (`ACTION_DIAL` / `ACTION_SENDTO`) without risky background call/SMS permissions.

### 7. Adaptive Dual-Theme & Rolling Wheel Navigation
- **Android Design System (`Color.kt`):** Warm Sand (`#FAF5EC`), Sunset Terracotta (`#D65A31`), Ocean Cobalt (`#1E5F8A`), and FINZO Pink (`#E8789F`) in Light mode; Deep Slate (`#13171B`), Warm Coral (`#F29979`), and Ocean Sky (`#8EC5EA`) in Dark mode.
- **Web Design System:** High-contrast Obsidian Violet (`#09090b` / `#a78bfa`) across 30+ marketing, dashboard, and API routes.
- **Animated Rolling Wheel Bottom Bar (`DestinyBottomNav`):** Custom bottom-left steering/travel wheel button (`#FE1256` hub accent) that smoothly unrolls the 4 primary tabs (`Home`, `Chat`, `My Wallet`, `Map`).

---

## System Architecture

```mermaid
flowchart TB
    subgraph Clients["Client Applications"]
        AND["Native Android App<br/>Kotlin 2.0 + Jetpack Compose<br/>MVVM + Clean Architecture<br/>Glance Widget + Foreground GPS"]
        WEB["Responsive Web Hub<br/>Next.js 15.2 + React 19<br/>Tailwind CSS + App Router<br/>Marketing + Trip Dashboard"]
    end

    subgraph Backend["Cloud & API Layer"]
        NEXTAPI["Next.js Route Handlers<br/>/api/trips, /api/sync, /api/finzo-chat"]
        FCF["Firebase Cloud Functions v2<br/>Node 20 + TypeScript + Zod"]
        GEMINI["Google Gemini 2.5 AI<br/>Itineraries, Discovery & FINZO Chat"]
    end

    subgraph Data["Persistence & Security"]
        FBAUTH["Firebase Authentication<br/>Email + Google Credential Manager"]
        FS["Cloud Firestore + Storage<br/>firestore.rules & storage.rules"]
        MDB["MongoDB Atlas<br/>destiny database sync & users"]
    end

    AND --> FBAUTH
    AND --> FS
    AND --> FCF
    AND --> NEXTAPI
    WEB --> FBAUTH
    WEB --> NEXTAPI
    NEXTAPI --> MDB
    NEXTAPI --> GEMINI
    FCF --> FS
    FCF --> MDB
    FCF --> GEMINI
```

---

## Tech Stack

| Layer | Technologies & Versions |
| :--- | :--- |
| **Android Native** | Kotlin `2.0.0`, AGP `9.4.1`, Gradle `9.6.0`, Jetpack Compose BOM `2024.06.00`, Material 3, Navigation Compose `2.7.7`, Glance `1.1.0`, WorkManager `2.9.0`, Play Services Location `21.3.0`, Credential Manager `1.3.0`, Coil `2.7.0`, ZXing `3.5.3`, DataStore `1.1.1` |
| **Android SDK Targets** | `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26` (Android 8.0+), Java 1.8 target / JDK 17–25 |
| **Web Application** | Next.js `15.2.1`, React `19`, TypeScript `5.8.2`, Tailwind CSS `3.4.17`, Lucide React `0.477.0`, Firebase Web SDK `11.4.0`, MongoDB Driver `6.22.0` |
| **Cloud Functions** | Node.js `20`, TypeScript `5.8.2`, `firebase-functions` `6.3.0`, `firebase-admin` `13.1.0`, `@google/genai` `3.6.1`, `zod` `3.24.2`, `mongodb` `6.15.0`, Jest `29.7.0` |
| **Databases & Auth** | Firebase Auth (Email/Password + Google Sign-In), Cloud Firestore, Firebase Storage, MongoDB Atlas (`destiny`) |
| **Hosting & CI/CD** | Render (`render.yaml` for `destiny-mani`), Firebase Hosting/Functions, GitHub Actions (`.github/workflows/release.yml`) |

---

## Project Structure

```text
D:\Destiny\
├── .github/workflows/
│   └── release.yml                     # CI/CD: tests, APK builds, SHA256 & GitHub Release publish
├── android/                            # Native Android Application (package: com.viznu.destiny)
│   ├── app/
│   │   ├── build.gradle.kts            # App module config, BuildConfig fields, dependencies
│   │   ├── google-services.json        # Firebase Android app config
│   │   └── src/
│   │       ├── main/java/com/viznu/destiny/
│   │       │   ├── data/               # ai/, auth/, remote/, repository/
│   │       │   ├── domain/             # model/, repository/, usecase/, validation/
│   │       │   ├── feature/            # auth, bills, discovery, home, journey, map, onboarding,
│   │       │   │                       # permissions, planner, settings, sos, todo, trips, wallet, weather
│   │       │   ├── navigation/         # DestinyNavHost.kt (35+ routes + floating FINZO)
│   │       │   ├── permissions/        # PermissionsViewModel & runtime guards
│   │       │   ├── services/           # location/JourneyLocationService, widget/Glance, worker/
│   │       │   └── ui/                 # components/ (FinzoMascot, QR, Brand) & theme/ (Color, Type, Shape)
│   │       └── test/java/com/viznu/destiny/
│   │           ├── ExampleUnitTest.kt
│   │           ├── FeatureEnhancement02Test.kt
│   │           └── domain/usecase/     # CalculateSplitUseCaseTest & SimplifyDebtsUseCaseTest
│   ├── gradle/libs.versions.toml       # Version catalog
│   └── gradle.properties               # JVM memory & Gradle settings
├── destiny-web/                        # Responsive Web Application (Next.js 15 App Router)
│   ├── app/
│   │   ├── (marketing)/                # /, /about, /auth, /features, /finzo, /how-it-works, /login, /previews
│   │   ├── (dashboard)/                # /dashboard, /settings, /trips/[tripId]/{analytics,expenses,itinerary,members,settlement}
│   │   ├── api/                        # /api/{auth/session,finzo-chat,health,sync,trips,trips/*,users}
│   │   └── expenses|itinerary|navigation|planner|profile|trips|wallet/
│   ├── components/                     # FinzoFloatingWidget.tsx & modular UI components
│   ├── lib/                            # firebase.ts, firebaseAuthVerify.ts, mongodb.ts, settlement.ts
│   └── public/stitch/                  # Brand logos & FINZO mascot assets
├── functions/                          # Firebase Cloud Functions (Node.js 20 + TypeScript)
│   └── src/                            # index.ts, ai.ts, destination.ts, expenses.ts, mongodb.ts, settlements.ts, users.ts
├── firebase/                           # Firebase security rules & composite indexes
│   ├── firestore.rules
│   ├── firestore.indexes.json
│   └── storage.rules
├── docs/assets/                        # README hero banner & phone UI screenshots
├── documentation/                      # Phase 0 architecture & specification documents (7 guides)
├── PROGRESS.md                         # Milestone tracker (Phases 0–10)
├── RELEASE_NOTES.md                    # Release changelog & sideload notes
├── render.yaml                         # Render deployment blueprint for destiny-web
└── README.md                           # Full project manual (this file)
```

---

## Configuration & All Options

> **Security Note:** Real credentials (`local.properties`, `.env`, `.env.local`, `functions/.env`, `*.jks`, `*.keystore`) are strictly git-ignored in `.gitignore`. Never commit secrets or signing keystores to Git.

### 1. Android Configuration (`android/local.properties`)

Create `android/local.properties` before building locally. All supported properties read by `android/app/build.gradle.kts`:

| Property | Required | Default | Description |
| :--- | :--- | :--- | :--- |
| `sdk.dir` | Yes (local) | — | Absolute path to your local Android SDK (e.g., `C:\\Users\\<User>\\AppData\\Local\\Android\\Sdk`). |
| `BACKEND_BASE_URL` | Optional | `https://destiny-mani.onrender.com` | Base URL for the Next.js / MongoDB backend sync API (`BuildConfig.BACKEND_BASE_URL`). |
| `GEMINI_API_KEY` | Recommended | `""` | Google Gemini API key injected into `BuildConfig.GEMINI_API_KEY` for direct/fallback AI features. |
| `OPENAI_API_KEY` | Optional | `""` | Optional OpenAI API key injected into `BuildConfig.OPENAI_API_KEY`. |
| `MAPS_API_KEY` | Optional | — | Restricted Google Maps Android SDK key (restrict to `com.viznu.destiny` + SHA-1). |
| `GOOGLE_WEB_CLIENT_ID` | Recommended | — | OAuth 2.0 Web Client ID for native Google Credential Manager sign-in. |

**Example `android/local.properties`:**
```properties
sdk.dir=C:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
BACKEND_BASE_URL=https://destiny-mani.onrender.com
GEMINI_API_KEY=your_gemini_api_key_here
OPENAI_API_KEY=
MAPS_API_KEY=your_restricted_maps_key_here
GOOGLE_WEB_CLIENT_ID=your_client_id.apps.googleusercontent.com
```

### 2. Android Gradle Build & JVM Options (`android/gradle.properties`)

| Option | Value / Behavior |
| :--- | :--- |
| `org.gradle.jvmargs` | `-Xmx2048m -Dfile.encoding=UTF-8` (increase to `-Xmx4096m` on large RAM machines). |
| `org.gradle.configuration-cache` | Set to `false` for compatibility with current AGP/Google Services tasks. |
| `kotlin.code.style` | `official` |
| `org.gradle.java.home` | Local JDK/JBR path override (automatically stripped on Linux CI by `.github/workflows/release.yml`). |

### 3. Destiny Web Configuration (`destiny-web/.env.local`)

All environment variables read across `destiny-web/app/api/**` and `destiny-web/lib/**`:

| Variable | Scope | Required | Description |
| :--- | :--- | :--- | :--- |
| `NEXT_PUBLIC_FIREBASE_API_KEY` | Client | Yes | Firebase Web App public API key. |
| `NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN` | Client | Yes | Firebase Auth domain (e.g., `destiny-a2f1a.firebaseapp.com`). |
| `NEXT_PUBLIC_FIREBASE_PROJECT_ID` | Client | Yes | Firebase project ID (e.g., `destiny-a2f1a`). |
| `NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET` | Client | Yes | Firebase Cloud Storage bucket URL. |
| `NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID` | Client | Yes | Firebase Cloud Messaging sender ID. |
| `NEXT_PUBLIC_FIREBASE_APP_ID` | Client | Yes | Firebase Web App ID. |
| `MONGODB_URI` | Server | Yes | MongoDB Atlas connection URI used by `/api/*` routes. |
| `MONGODB_DB_NAME` | Server | Yes | Target database name (default: `destiny`). |
| `FIREBASE_PROJECT_ID` | Server | Yes | Firebase project ID for server-side ID token verification (`firebaseAuthVerify.ts`). |
| `GEMINI_API_KEY` | Server | Yes | Google Gemini API key powering `/api/finzo-chat`. |

**Example `destiny-web/.env.local`:**
```env
NEXT_PUBLIC_FIREBASE_API_KEY=AIzaSy...
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=destiny-a2f1a.firebaseapp.com
NEXT_PUBLIC_FIREBASE_PROJECT_ID=destiny-a2f1a
NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET=destiny-a2f1a.firebasestorage.app
NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=1234567890
NEXT_PUBLIC_FIREBASE_APP_ID=1:1234567890:web:abcdef

MONGODB_URI=mongodb+srv://<user>:<password>@cluster.mongodb.net/?retryWrites=true&w=majority
MONGODB_DB_NAME=destiny
FIREBASE_PROJECT_ID=destiny-a2f1a
GEMINI_API_KEY=your_gemini_api_key_here
```

### 4. Firebase Cloud Functions Configuration (`functions/.env` & Secret Manager)

| Variable | Storage | Purpose |
| :--- | :--- | :--- |
| `GEMINI_API_KEY` | `functions/.env` or Firebase Secret Manager | Used by `ai.ts` (`generateTripItineraryAI`) and `destination.ts`. |
| `MONGODB_URI` | `functions/.env` or Firebase Secret Manager | Used by `mongodb.ts` and `users.ts` to sync profiles to MongoDB. |
| `MONGODB_DB_NAME` | `functions/.env` | MongoDB database name (`destiny`). |
| `OPENWEATHER_API_KEY` | Firebase Secret Manager (optional) | Weather forecast & FINZO trigger integrations. |
| `GOOGLE_ROUTES_API_KEY` | Firebase Secret Manager (optional) | Server-side route & ETA calculations. |

### 5. Render Cloud Deployment Options (`render.yaml`)

The included `render.yaml` deploys `destiny-web` as a Render Node web service (`destiny-mani`):
- **Root Directory:** `destiny-web`
- **Build Command:** `npm install && npm run build`
- **Start Command:** `npm run start`
- **Health Check Path:** `/api/health`
- **Environment Variables:** `MONGODB_URI` (secret), `MONGODB_DB_NAME=destiny`, `FIREBASE_PROJECT_ID=destiny-a2f1a`, `GEMINI_API_KEY` (secret), plus `NEXT_PUBLIC_FIREBASE_*` keys in Render dashboard.

---

## Installation & Setup Guide

### Prerequisites
- **Git** (`2.40+`)
- **JDK 17 / 21 / 25** (or Android Studio's bundled `jbr`)
- **Android Studio** + **Android SDK 35** (`compileSdk = 35`, `minSdk = 26`)
- **Node.js `20+`** & **npm `10+`**
- **Firebase CLI** (`npm install -g firebase-tools`) for deploying functions and security rules
- **MongoDB Atlas** cluster & **Google AI Studio** Gemini API key

### Step 1: Clone the Repository
```powershell
git clone https://github.com/Vishnu107-Dfury/Destiny.git
cd Destiny
```

### Step 2: Build & Run the Android App
1. Ensure `android/app/google-services.json` matches your Firebase project (`com.viznu.destiny`).
2. Create `android/local.properties` using the template in [Android Configuration](#1-android-configuration-androidlocalproperties).
3. Set `JAVA_HOME` (if not already on PATH, e.g., Android Studio's JBR) and build:

```powershell
cd android
$env:JAVA_HOME = "D:\Anddroid Studio\jbr"   # adjust to your JDK/JBR path

# Build Debug APK (installable immediately)
.\gradlew assembleDebug --no-configuration-cache

# Build Release APK (unsigned by default; see Release section for signing)
.\gradlew assembleRelease --no-configuration-cache

# Build Android App Bundle (for Google Play)
.\gradlew bundleRelease --no-configuration-cache
```

**Build Output Locations:**
- Debug APK: `android/app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `android/app/build/outputs/apk/release/app-release-unsigned.apk`
- Release AAB: `android/app/build/outputs/bundle/release/app-release.aab`

To install directly onto a USB-connected Android device (Android 8.0+ / API 26+):
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### Step 3: Install & Run Destiny Web (`destiny-web`)
1. Create `destiny-web/.env.local` using the template in [Destiny Web Configuration](#3-destiny-web-configuration-destiny-webenvlocal).
2. Install dependencies and start the server:

```powershell
cd destiny-web
npm install

# Development server (hot reload)
npm run dev

# Production build & start
npm run build
npm run start
```
Open `http://localhost:3000` (health check available at `http://localhost:3000/api/health`).

### Step 4: Build & Deploy Firebase Cloud Functions & Rules
1. Configure `functions/.env` (for local emulator) or Firebase Secret Manager (for production):
   ```powershell
   firebase login
   firebase functions:secrets:set GEMINI_API_KEY
   firebase functions:secrets:set MONGODB_URI
   ```
2. Install, compile, and run/deploy:
   ```powershell
   cd functions
   npm install
   npm run build

   # Local Firebase Emulator
   npm run serve

   # Deploy functions & security rules to Firebase
   firebase deploy --only functions,firestore:rules,storage:rules
   ```

---

## Running Tests & Verification

### Android JUnit4 Unit Tests
Runs expense split math (`CalculateSplitUseCaseTest`), $O(N)$ greedy debt simplification (`SimplifyDebtsUseCaseTest`), and feature validation tests (`FeatureEnhancement02Test`, `ExampleUnitTest`):
```powershell
cd android
.\gradlew testDebugUnitTest --no-configuration-cache
```
- Verified **15/15 unit tests passing** (0 failures, 0 errors, 0 skipped).
- HTML report generated at: `android/app/build/reports/tests/testDebugUnitTest/index.html`.

### Web TypeScript & Next.js Production Build
```powershell
cd destiny-web
npm run lint
npm run build
```
- Verified **30 Next.js App Router pages & API routes** compile with zero TypeScript errors.

### Cloud Functions TypeScript Compilation
```powershell
cd functions
npm run build
npm test
```

---

## Release Package & Publishing

DESTINY includes an automated release pipeline at [`.github/workflows/release.yml`](.github/workflows/release.yml) and release changelog in [`RELEASE_NOTES.md`](RELEASE_NOTES.md).

### Option A: Automated GitHub Release (Recommended)
Pushing any semver tag matching `v*` (e.g., `v1.0.0`) automatically triggers GitHub Actions to:
1. Install & build `functions` and `destiny-web`.
2. Run all Android JUnit4 unit tests (`testDebugUnitTest`).
3. Build `assembleDebug` and `assembleRelease` APKs.
4. Generate `SHA256SUMS.txt` and publish the **GitHub Release** with attached APK packages and `RELEASE_NOTES.md`.

```powershell
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0
```
You can also trigger a release manually from **GitHub &rarr; Actions &rarr; Build & Publish Destiny Release &rarr; Run workflow**.

### Option B: Sign a Production Release APK Locally
To sign the release APK with your upload keystore (e.g., `new-upload-keystore.jks`, kept strictly outside Git):
```powershell
# Using Android SDK build-tools apksigner
apksigner sign --ks new-upload-keystore.jks --out Destiny-v1.0.0-release-signed.apk android\app\build\outputs\apk\release\app-release-unsigned.apk
apksigner verify --verbose Destiny-v1.0.0-release-signed.apk
```

### Option C: Manual Publish via GitHub CLI (`gh`)
```powershell
gh release create v1.0.0 `
  android\app\build\outputs\apk\release\app-release-unsigned.apk `
  android\app\build\outputs\apk\debug\app-debug.apk `
  --title "DESTINY v1.0.0" `
  --notes-file RELEASE_NOTES.md
```

---

## API & Cloud Functions Reference

### Next.js App Router API Endpoints (`destiny-web/app/api/`)
| Endpoint | Purpose |
| :--- | :--- |
| `GET /api/health` | Service & environment health check (used by Render `healthCheckPath`). |
| `POST /api/auth/session` | Verifies Firebase ID token and manages authenticated web session. |
| `POST /api/finzo-chat` | Conversational FINZO travel assistant powered by Gemini API. |
| `GET / POST /api/trips` | Fetch or create trips synced with MongoDB. |
| `GET / POST /api/trips/data` | Trip expenses, itinerary items, and ledger data sync. |
| `POST /api/trips/invite` | Generate trip invitation links/codes. |
| `POST /api/trips/join` | Join an existing trip via invite or QR code. |
| `GET / POST /api/trips/participants` | Manage group trip members. |
| `POST /api/sync` | Synchronize Android/Web trip state with MongoDB. |
| `GET / POST /api/users` | User profile lookup and updates. |

### Firebase Cloud Functions (`functions/src/index.ts`)
| Exported Function | Module | Purpose |
| :--- | :--- | :--- |
| `createExpense` | `expenses.ts` | Validated server-side expense creation & split computation. |
| `calculateTripSettlements` | `settlements.ts` | $O(N)$ greedy debt simplification across trip members. |
| `generateTripItineraryAI` | `ai.ts` | Gemini 2.5 day-wise itinerary generation with transit buffers. |
| `syncUserToMongoDB` | `users.ts` | Mirrors Firebase user profiles to MongoDB Atlas. |
| `getUserProfileFromMongoDB` | `users.ts` | Fetches persisted user profile data from MongoDB. |
| `personalizeDestination` | `destination.ts` | Tailors destination highlights & recommendations. |
| `surpriseMeDestination` | `destination.ts` | Curated surprise destination generator. |

---

## Documentation Index

Detailed engineering specs live in [`documentation/`](documentation/):
- [Product Requirements Document (PRD)](documentation/PRD.md)
- [Software Requirements Specification (SRS)](documentation/SRS.md)
- [System & Module Architecture](documentation/ARCHITECTURE.md)
- [Firestore Schema (17 Collections)](documentation/FIRESTORE_SCHEMA.md)
- [Credentials & External APIs Setup](documentation/CREDENTIALS_SETUP.md)
- [Testing & QA Strategy](documentation/TESTING.md)
- [Roadmap & Complexity Breakdown](documentation/ROADMAP_AND_COMPLEXITY.md)

---

## Troubleshooting

| Issue | Solution |
| :--- | :--- |
| **`JAVA_HOME is not set`** when running `.\gradlew` | Point `$env:JAVA_HOME` to JDK 17/21/25 or Android Studio's JBR (`D:\Anddroid Studio\jbr`), or verify `org.gradle.java.home` in `android/gradle.properties`. |
| **Gradle configuration cache errors** | Always pass `--no-configuration-cache` or keep `org.gradle.configuration-cache=false` in `android/gradle.properties`. |
| **Android Google Sign-In fails locally** | Add your debug/release SHA-1 and SHA-256 fingerprints (`.\gradlew signingReport`) in the Firebase Console and set `GOOGLE_WEB_CLIENT_ID` in `android/local.properties`. |
| **`/api/finzo-chat` or MongoDB routes fail on Web** | Verify `GEMINI_API_KEY`, `MONGODB_URI`, `MONGODB_DB_NAME`, and `FIREBASE_PROJECT_ID` are set in `destiny-web/.env.local`. |
| **Unsigned release APK won't install on Android** | Install `app-debug.apk` for testing, or sign `app-release-unsigned.apk` using `apksigner` and a keystore before sideloading. |

---

## Credits & License

Built for **DESTINY** by [Vishnu107-Dfury](https://github.com/Vishnu107-Dfury).  
Mascot: **FINZO** &bull; Design Systems: **Warm Sand / Sunset Terracotta** (Android) &amp; **Obsidian Violet** (Web).  
All rights reserved.
