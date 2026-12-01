# DESTINY — System Architecture & Technical Design

**Document Version:** 1.0.0  
**Authors:** Senior System Architect, Kotlin/Compose Specialist, Next.js/Web Specialist, Firebase Cloud Engineer  

---

## 1. High-Level System Architecture

```mermaid
graph TD
    subgraph Clients["DESTINY Clients"]
        Android["Destiny Android App<br/>(Kotlin + Jetpack Compose<br/>MVVM + Clean Architecture)"]
        Web["Destiny Web App<br/>(Next.js 15 App Router<br/>TypeScript + Tailwind CSS)"]
    end

    subgraph FirebaseSecurity["Security & Edge Gateway"]
        AppCheck["Firebase App Check<br/>(Play Integrity / reCAPTCHA Enterprise)"]
        FirebaseAuth["Firebase Authentication<br/>(Email/Password, Google OAuth)"]
    end

    subgraph Backend["Shared Firebase Backend Services"]
        Firestore["Cloud Firestore<br/>(17 Core Scoped Collections)"]
        Storage["Cloud Storage<br/>(Receipts, Avatars, Documents)"]
        FCM["Firebase Cloud Messaging<br/>(Push Notifications & Silent Wakeups)"]
        Functions["Firebase Cloud Functions (Node 20 / TypeScript)<br/>• validateFinancials<br/>• generateItineraryAI<br/>• calculateSettlement<br/>• processReceiptOCR<br/>• sendTripNotifications"]
    end

    subgraph ExternalAPIs["Protected External Services (Server-Side Only)"]
        GeminiAI["Google Gemini 2.5 Flash / Pro API<br/>(AI Itineraries & Budget Advisor)"]
        GoogleMaps["Google Maps Platform<br/>(Routes API, Places API)"]
        WeatherAPI["OpenWeather API<br/>(Forecasts & Weather Alerts)"]
        VisionOCR["Google Cloud Vision API<br/>(Receipt OCR Web Fallback)"]
    end

    Android -->|App Check Token + JWT| AppCheck
    Web -->|App Check Token + JWT| AppCheck
    AppCheck --> FirebaseAuth
    FirebaseAuth --> Firestore
    FirebaseAuth --> Storage

    Android <-->|Realtime Sync & Offline Cache| Firestore
    Web <-->|Snapshot Listeners & REST| Firestore

    Android -->|Direct Secure Upload| Storage
    Web -->|Direct Secure Upload| Storage

    Android -->|Callable Functions| Functions
    Web -->|Callable Functions & Server Actions| Functions

    Functions -->|Admin SDK| Firestore
    Functions -->|Admin SDK| Storage
    Functions -->|Push Trigger| FCM
    FCM -->|Push Payloads| Android

    Functions -->|Secure Server-to-Server| GeminiAI
    Functions -->|Server-to-Server Routes/Matrix| GoogleMaps
    Functions -->|Secret-Managed Key| WeatherAPI
    Functions -->|Fallback Analysis| VisionOCR
```

---

## 2. Android Architecture (MVVM + Clean Architecture)

The Destiny Android client is architected following Google's modern Android architecture guidelines, leveraging Clean Architecture principles, unidirectional data flow (UDF), and full Jetpack Compose declarative UI.

### 2.1 Layer Breakdown

```mermaid
graph TB
    subgraph PresentationLayer["Presentation Layer (Jetpack Compose)"]
        Screens["UI Screens (Composable functions)"]
        Components["Design System Components (Buttons, Cards, Modals)"]
        ViewModels["Jetpack ViewModels (StateFlow holders)"]
        UiStates["Sealed UI State Models (Loading, Success, Empty, Error)"]
    end

    subgraph DomainLayer["Domain Layer (Pure Kotlin - No Android Dependencies)"]
        UseCases["Business Use Cases<br/>(e.g., CalculateSplitUseCase, AddExpenseUseCase)"]
        DomainModels["Domain Entities<br/>(Trip, Expense, Member, Settlement, FinzoState)"]
        RepositoryInterfaces["Repository Interfaces<br/>(TripRepository, ExpenseRepository)"]
    end

    subgraph DataLayer["Data Layer"]
        Repositories["Repository Implementations"]
        subgraph LocalSource["Local Source (Room Database)"]
            RoomDB["DestinyDatabase"]
            DAOs["TripDao, ExpenseDao, MemberDao"]
            Entities["Room Cache Entities"]
        end
        subgraph RemoteSource["Remote Source (Firebase SDK)"]
            FirestoreSource["Firestore Data Sources"]
            StorageSource["Firebase Storage Client"]
            FunctionsSource["Callable Functions Client"]
        end
        SyncManager["Offline Sync Manager (WorkManager)"]
    end

    Screens --> ViewModels
    Components --> Screens
    ViewModels --> UiStates
    ViewModels --> UseCases
    UseCases --> RepositoryInterfaces
    Repositories -.-> RepositoryInterfaces
    Repositories --> DAOs
    Repositories --> FirestoreSource
    Repositories --> StorageSource
    SyncManager --> Repositories
```

### 2.2 Module Layout

```
android/
  ├── app/                             # Application module, Hilt Application, navigation host
  ├── core/
  │   ├── designsystem/                # Material 3 tokens, Theme, Typography, Shapes, Colors
  │   ├── common/                      # Result monad, Dispatcher providers, Extensions
  │   ├── network/                     # Firebase clients, Network monitoring, Interceptors
  │   └── database/                    # Room DB, TypeConverters, Migration schemes
  ├── domain/
  │   ├── model/                       # Core business models
  │   ├── repository/                  # Abstract repository contracts
  │   └── usecase/                     # Pure domain logic use cases
  ├── data/
  │   ├── repository/                  # Offline-first repository implementations
  │   ├── local/                       # Room DAOs, entities, and data stores
  │   └── remote/                      # Firebase Firestore, Storage, and Functions sources
  ├── feature/
  │   ├── auth/                        # Login, Registration, Password Recovery, Profile Setup
  │   ├── trips/                       # Dashboard, Trips List, Trip Hub, Wizard
  │   ├── wallet/                      # Wallet Ledger, Add Expense, Timeline, Settlement
  │   ├── planner/                     # AI Planner, Itinerary by day, Checklists
  │   ├── discovery/                   # Destination carousels, Places map
  │   ├── journey/                     # Live journey screen, controls, route display
  │   ├── finzo/                       # FINZO mascot views, Rive runtime, Canvas fallback
  │   └── chat/                        # Group messaging, Polls, Document vault
  ├── services/
  │   ├── location/                    # JourneyLocationService (Foreground Service)
  │   ├── notification/                # FCM Service, Notification Channels & Builders
  │   └── widget/                      # Jetpack Glance Home-Screen Widget Provider
  └── navigation/                      # Navigation graph, destinations, deep-link router
```

### 2.3 UI State Modeling & Unidirectional Data Flow (UDF)

Every ViewModel exposes a single, immutable `StateFlow<UiState<T>>` to the Compose UI:

```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Empty(val message: String? = null) : UiState<Nothing>
    data class Error(val throwable: Throwable, val userMessage: String) : UiState<Nothing>
}
```

User interactions dispatch discrete intent events (e.g., `ExpenseEvent.SubmitExpense`, `ExpenseEvent.ChangeSplitMode`) to the ViewModel, which handles execution via Coroutines and updates the state.

---

## 3. Website Architecture (Next.js 15 App Router)

The Destiny web application is built with Next.js 15, TypeScript, React 19, and Tailwind CSS, sharing identical Firestore models and business rules with the Android application.

### 3.1 App Router Structure

```
destiny-web/
  ├── app/
  │   ├── (marketing)/                 # Public marketing routes (Static / ISR)
  │   │   ├── page.tsx                 # Premium Landing Page with FINZO hero
  │   │   ├── about/page.tsx           # Mission & Brand Story
  │   │   ├── features/page.tsx        # Features Deep-Dive
  │   │   ├── finzo/page.tsx           # Meet FINZO Mascot Interactive Page
  │   │   ├── how-it-works/page.tsx    # 3-Step Walkthrough
  │   │   └── previews/page.tsx        # Screenshot & Video Gallery
  │   ├── (auth)/                      # Authentication routes
  │   │   ├── login/page.tsx           # Login / Register with Google & Email
  │   │   └── forgot-password/page.tsx # Password Reset
  │   ├── (dashboard)/                 # Protected App routes (Authenticated Layout)
  │   │   ├── layout.tsx               # Sidebar navigation (Max 7 top-level items)
  │   │   ├── dashboard/page.tsx       # Trips overview & active trip hero
  │   │   ├── trips/
  │   │   │   ├── page.tsx             # Trips list with status filters
  │   │   │   ├── new/page.tsx         # Multi-step Trip Creation Wizard
  │   │   │   └── [tripId]/
  │   │   │       ├── layout.tsx       # Trip Header & Tab Navigation
  │   │   │       ├── overview/page.tsx# Trip Hub summary
  │   │   │       ├── expenses/page.tsx# Expense Table, Filters & Add Modal
  │   │   │       ├── wallet/page.tsx  # Shared Ledger & Contributions
  │   │   │       ├── planner/page.tsx # AI Day-by-Day Itinerary Builder
  │   │   │       ├── analytics/page.tsx# Spending Charts (Pie, Bar, Line)
  │   │   │       ├── members/page.tsx # Role management & invite link generator
  │   │   │       └── settings/page.tsx# Trip configuration & danger zone
  │   │   └── settings/page.tsx        # Global user profile & preferences
  │   └── api/                         # Edge API Routes (Webhooks, proxy helpers)
  ├── components/
  │   ├── ui/                          # Design System Tokens (Buttons, Inputs, Dialogs)
  │   ├── finzo/                       # FINZO Rive/Canvas Web Component
  │   └── layout/                      # Navbar, Sidebar, Footer, Breadcrumbs
  ├── lib/
  │   ├── firebase.ts                  # Firebase Client SDK initialization & App Check
  │   ├── auth-context.tsx             # Auth State Provider
  │   └── utils.ts                     # Formatting, debt simplification, currency
  └── types/                           # Shared TypeScript Interfaces (Trip, Expense, User)
```

### 3.2 Design Token Parity (M3 and Tailwind CSS)

Color tokens, font sizes, and elevations match precisely between Android Material 3 and Web Tailwind CSS:

| Token Name | Compose Token | Tailwind CSS Variable | Light Hex | Dark Hex |
| :--- | :--- | :--- | :--- | :--- |
| Primary | `MaterialTheme.colorScheme.primary` | `var(--color-primary)` | `#1D64EC` | `#5B93FF` |
| Primary Container | `colorScheme.primaryContainer` | `var(--color-primary-container)` | `#DDE6FF` | `#003B94` |
| Secondary | `colorScheme.secondary` | `var(--color-secondary)` | `#00A896` | `#35D3B8` |
| Surface | `colorScheme.surface` | `var(--color-surface)` | `#F8FAFC` | `#0F172A` |
| Surface Variant | `colorScheme.surfaceVariant` | `var(--color-surface-variant)` | `#E2E8F0` | `#1E293B` |
| Outline | `colorScheme.outline` | `var(--color-outline)` | `#94A3B8` | `#475569` |
| Semantic Success | `DestinyTheme.colors.success` | `var(--color-success)` | `#10B981` | `#34D399` |
| Semantic Error | `colorScheme.error` | `var(--color-error)` | `#EF4444` | `#F87171` |

---

## 4. Firebase Serverless Architecture

```mermaid
sequenceDiagram
    autonumber
    actor User as Android / Web User
    participant App as Destiny Client
    participant AppCheck as Firebase App Check
    participant Auth as Firebase Auth
    participant CF as Cloud Functions
    participant FS as Cloud Firestore
    participant Storage as Cloud Storage

    User->>App: Creates Expense (Split details)
    App->>AppCheck: Generate Attestation Token
    App->>CF: call("createExpense", payload, token)
    CF->>Auth: Verify Caller UID & Trip Membership
    CF->>CF: Validate Mathematical Integrity (Sum == Total, Split Rules)
    CF->>FS: Atomic Write (expenses doc + update wallet totalSpent)
    CF-->>App: Return Validated Expense Document
    App->>User: Update UI with Synced Status
```

### 4.1 Cloud Functions Responsibilities
1. `validateFinancials`: Validates split integrity, prevents negative balances, and performs atomic updates on `wallets/{tripId}`.
2. `generateItineraryAI`: Secure gateway to Google Gemini API with system instructions and JSON response schema enforcement.
3. `calculateSettlement`: Server-side execution of Greedy Debt Simplification to ensure consistent debt matching across clients.
4. `processReceiptOCR`: Processes image uploads via Cloud Vision API for web clients or as verification for mobile OCR.
5. `sendTripNotifications`: Listens to `expenses`, `messages`, and `settlements` Firestore events and triggers targeted FCM pushes.

---

## 5. FINZO Mascot Animation Architecture

### 5.1 Character Design Specification
* **Creature:** Compact, friendly blue shark with soft rounded fins and bright eyes.
* **Costume:** Retro-futuristic matte white astronaut spacesuit with gold accents.
* **Helmet:** Oversized, transparent spherical dome filled with crystal-clear water, floating miniature bubbles that react to movement physics.

### 5.2 State Machine Graph

```mermaid
stateDiagram-v2
    [*] --> IdleFloating
    IdleFloating --> Walking: User Navigating / Moving
    IdleFloating --> Swimming: Journey In Transit (>25 km/h)
    IdleFloating --> Celebrating: Milestone / Debt Settled
    IdleFloating --> Curious: Tap / Interaction
    IdleFloating --> Sleeping: Inactive / Night (>22:00)

    state WeatherConditions {
        IdleFloating --> Sunny: Weather Clear & Warm
        IdleFloating --> Rainy: Rain / Storm Detected
        IdleFloating --> Snowy: Temp < 5°C / Snow
        IdleFloating --> Windy: Wind > 25 km/h
        IdleFloating --> Hot: Temp > 35°C
    }

    Sunny --> IdleFloating: Weather Normalizes
    Rainy --> IdleFloating: Weather Normalizes
    Snowy --> IdleFloating: Weather Normalizes
    Windy --> IdleFloating: Weather Normalizes
    Hot --> IdleFloating: Weather Normalizes
    Walking --> IdleFloating: Stop Movement
    Swimming --> IdleFloating: Journey Paused/Ended
    Celebrating --> IdleFloating: Animation Completes
```

### 5.3 Implementation Pipeline
1. **Primary Runtime:** Rive Android Runtime (`app.rive:rive-android`) consuming `finzo.riv` state machine.
2. **Fallback Architecture:** A pure Jetpack Compose `Canvas` and `AnimatedVectorDrawable` fallback that paints FINZO's water helmet, bubble physics, and eyes programmatically if the Rive asset is unavailable or fails to initialize.
3. **Web Parity:** `@rive-app/react-canvas` renders the identical `.riv` asset on the landing page and dashboard.

---

## 6. Live Location & Foreground Service Architecture

### 6.1 Privacy & Consent Lifecycle
* Live tracking is strictly **opt-in**.
* Location requests display a prominent in-app rational dialog before requesting Android `ACCESS_FINE_LOCATION` and `ACCESS_BACKGROUND_LOCATION`.
* Raw GPS location breadcrumbs are **never** stored permanently on servers. The system calculates distance, updates real-time coordinates in ephemeral session state, and discards points when the journey concludes.

### 6.2 Android Foreground Service Implementation

```
[User taps "Start Journey"]
            │
            ▼
┌────────────────────────────────────────────────────────┐
│              JourneyLocationService                     │
│  (Service Type: FOREGROUND_SERVICE_TYPE_LOCATION)      │
├────────────────────────────────────────────────────────┤
│ • Notification Channel: "destiny_journey_tracking"     │
│ • Ongoing Notification with:                           │
│     - FINZO Dynamic Icon (driving/swimming)            │
│     - Destination & ETA Countdown                      │
│     - Remaining Distance (km) & Progress Bar           │
│     - Action Buttons: [Pause] [End Journey]            │
│ • FusedLocationProviderClient:                         │
│     - Priority: PRIORITY_HIGH_ACCURACY                 │
│     - Interval: 15s (highway) / 30s (urban)            │
│     - Displacement Filter: 50 meters                   │
└────────────────────────────────────────────────────────┘
            │
            ▼
[User taps "End Journey" OR arrives at destination]
            │
            ▼
┌────────────────────────────────────────────────────────┐
│ Service calls stopForeground(STOP_FOREGROUND_REMOVE),  │
│ cancels notification, writes summary to Firestore,     │
│ releases wake locks, and stops self.                   │
└────────────────────────────────────────────────────────┘
```

---

## 7. Home-Screen Widget Architecture (Jetpack Glance)

### 7.1 Lifecycle & Battery Conservation
* Implemented using **Jetpack Glance** (`androidx.glance:glance-appwidget`).
* **Active State:** Appears whenever a user has an ongoing or upcoming trip within 48 hours.
* **Idle/Expired State:** Displays a gentle "Plan your next journey" empty state with FINZO floating.
* **Update Policy:**
  * No unrestricted infinite loops.
  * Dispatches updates via `WorkManager` (periodic 30-minute refresh).
  * Event-driven updates triggered when an expense is added, itinerary changed, or live journey milestone reached.

---

## 8. Navigation Flows

### 8.1 Android Navigation Graph

```mermaid
flowchart TD
    Splash[1. Splash Screen] --> CheckAuth{Session Active?}
    CheckAuth -- No --> Onboarding[2. Onboarding Carousel]
    Onboarding --> Welcome[3. Welcome Screen]
    Welcome --> Auth[4. Sign In / Sign Up]
    Auth --> ProfileSetup[7. Profile Setup]
    ProfileSetup --> Home[8. Home Dashboard]
    CheckAuth -- Yes --> Home

    Home --> TripsList[9. Trips List]
    Home --> CreateTrip[10. Create Trip Wizard]
    Home --> ActiveTrip[12. Trip Overview Hub]
    Home --> Notifications[32. Notifications]
    Home --> Settings[33. Settings]

    ActiveTrip --> Wallet[13. Group Wallet]
    ActiveTrip --> Itinerary[19. Itinerary by Day]
    ActiveTrip --> Discovery[20. Destination Carousel]
    ActiveTrip --> MapView[21. Map & Places]
    ActiveTrip --> LiveJourney[23. Live Journey]
    ActiveTrip --> Chat[27. Group Chat]
    ActiveTrip --> Checklists[28. Shared Checklists]
    ActiveTrip --> Vault[29. Document Vault]

    Wallet --> AddExpense[14. Add Expense Wizard]
    Wallet --> Timeline[15. Expense Timeline]
    Wallet --> Settlement[17. Settlement Hub]
    Timeline --> ExpenseDetail[16. Expense Detail]
    AddExpense --> ReceiptScanner[26. Receipt Scanner OCR]

    Itinerary --> AIPlanner[18. AI Trip Planner Studio]
    ActiveTrip --> Weather[22. Weather Forecast & Alerts]
    LiveJourney --> JourneyControls[24. Journey Controls Modal]
    Wallet --> BudgetAdvisor[25. AI Budget Advisor]
    ActiveTrip --> MemberMgmt[31. Member Management]
    ActiveTrip --> Analytics[30. Spending Analytics]
```

### 8.2 Web Navigation Hierarchy

```mermaid
flowchart TD
    Landing[1. Landing Page] --> About[2. About]
    Landing --> Features[3. Features]
    Landing --> Finzo[4. Meet FINZO]
    Landing --> HowItWorks[5. How It Works]
    Landing --> Previews[6. Product Previews]
    Landing --> WebAuth[7. Web Auth]

    WebAuth --> Dashboard[8. Web Dashboard]
    Dashboard --> WebTrips[9. Trips List]
    Dashboard --> WebTripHub[10. Trip Detail Hub]
    
    WebTripHub --> WebExpenses[11. Expenses Table]
    WebTripHub --> WebWallet[12. Shared Wallet]
    WebTripHub --> WebAIPlanner[13. AI Planner Studio]
    WebTripHub --> WebAnalytics[14. Analytics Hub]
    WebTripHub --> WebMembers[15. Member Directory]
    Dashboard --> WebSettings[16. Web Settings]
```
