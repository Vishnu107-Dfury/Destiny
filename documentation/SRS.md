# DESTINY — Software Requirements Specification (SRS)

**Document Version:** 1.0.0  
**Target Systems:** Android (minSdk 26, targetSdk 35) & Web (Next.js 15, Modern Browsers)  
**Backend:** Firebase Serverless Architecture  

---

## 1. Introduction

### 1.1 Purpose
This document provides the authoritative technical specifications for DESTINY, detailing functional requirements (FRs), non-functional requirements (NFRs), interface constraints, error-handling protocols, and data integrity guarantees across native Android and Next.js web clients.

### 1.2 System Scope
DESTINY unifies group travel coordination across five core domains:
1. **Identity & Membership:** Role-based access control (RBAC), multi-factor auth, invite token generation.
2. **Financial Ledger:** Non-custodial expense tracking, multi-mode splitting, debt graph simplification, receipt OCR.
3. **Trip Planning & Discovery:** AI-generated multi-day itineraries, weather-adaptive suggestions, local culture carousels.
4. **Live Journey & Navigation:** Battery-conscious foreground location tracking, persistent ongoing notifications, Glance home-screen widgets.
5. **Brand Personality:** FINZO dynamic state machine, contextual reactions, and animated interactions.

---

## 2. Functional Requirements (FR)

### 2.1 Authentication & User Management
* **FR-1.1:** The system shall support authentication via Firebase Auth using Email/Password and Google OAuth 2.0 on both Android and Web.
* **FR-1.2:** Upon first successful authentication, a trigger shall create a corresponding `users/{userId}` record in Firestore with fields: `displayName`, `email`, `photoUrl`, `defaultCurrency` (ISO 4217), `createdAt`, and `updatedAt`.
* **FR-1.3:** The Android client shall securely store the current user session and auto-restore state upon cold start without flashing the login screen.
* **FR-1.4:** Session revocation or explicit sign-out shall immediately purge local cached secure credentials, stop running foreground services, and cancel all active Firestore listeners.

### 2.2 Trip Management & Access Control
* **FR-2.1:** Any authenticated user may create a trip specifying: `name` (1-60 chars), `destination`, `origin`, `startDate`, `endDate`, `budget` (> 0), `currency`, `category` (from 8 predefined categories), and optional `coverUrl`.
* **FR-2.2:** The creator is automatically assigned the `owner` role in `tripMembers/{tripMemberId}`.
* **FR-2.3:** The system supports four granular trip roles:
  * `owner`: Full control, member deletion, trip deletion, role assignments.
  * `admin`: Manage members (except owner), edit trip settings, manage financial records.
  * `editor`: Add/edit expenses, itineraries, checklists, documents, and messages.
  * `viewer`: Read-only access to all trip content; cannot record expenses or modify plans.
* **FR-2.4:** Invitation channels include cryptographically secure alphanumeric tokens, QR codes (encoding deep links `destiny://trip/join?code=...`), and direct email invitations.

### 2.3 Group Wallet & Expense Ledger
* **FR-3.1:** The Group Wallet operates strictly as an expense ledger; it shall **never** custody or transmit real fiat currency.
* **FR-3.2:** The wallet maintains:
  * `totalContributed`: Sum of all confirmed cash/UPI member contributions.
  * `totalSpent`: Sum of all non-deleted expenses.
  * `remainingBalance`: `totalContributed - totalSpent`.
  * `emergencyFund` & `reserveFund`: Earmarked ledger sub-balances.
* **FR-3.3:** Expense creation requires: `title`, `amount` (> 0), `category` (Food, Hotel, Transport, Petrol, Shopping, Entertainment, Tickets, Emergency, Other), `paidBy` (userId), `date`, `participants` (array of userIds), and `splitMode`.
* **FR-3.4:** The system shall support four split modes:
  1. *Equal:* Amount divided identically across all selected participants, handling rounding to the nearest cent/paise via remainder allocation to `paidBy`.
  2. *Percentage:* Custom percentages per participant, strictly enforced to sum to exactly $100.00\%$.
  3. *Exact Amount:* Fixed amounts per participant, strictly enforced to sum to the total expense amount.
  4. *Custom Shares:* Ratio-based split (e.g., Member A: 2 shares, Member B: 1 share).
* **FR-3.5:** Financial writes (creation, updates, deletions) shall trigger Cloud Function validation to verify ledger mathematical integrity before committing changes to Firestore.
* **FR-3.6:** Deleted expenses are soft-deleted (`deletedAt` timestamp populated) and recorded in `activityLogs` to maintain an immutable audit trail.

### 2.4 Debt Simplification & Settlement
* **FR-4.1:** The system shall compute a minimal cash settlement matrix using a Greedy Debt Simplification algorithm:
  $$\text{Net Balance } B_i = \sum \text{Paid}_i - \sum \text{Owed}_i$$
  Creditors ($B_i > 0$) and debtors ($B_j < 0$) are matched greedily to minimize total transaction count from $O(N^2)$ to at most $N-1$ transactions.
* **FR-4.2:** Settlement records are created with status `pending`.
* **FR-4.3:** For Indian Rupee ($\text{INR}$) settlements, the system shall generate standard NPCI UPI Intent URIs:
  `upi://pay?pa={upiId}&pn={name}&am={amount}&cu=INR&tn=Destiny%20Settlement`
  and render corresponding scannable QR codes.
* **FR-4.4:** Settlements cannot be transitioned to `confirmed` automatically; the recipient must explicitly acknowledge receipt in the UI.

### 2.5 AI Trip Planner & Travel Advisor
* **FR-5.1:** Users can request an AI itinerary by submitting: `destination`, `startDate`, `endDate`, `budgetLevel`, and `groupType`.
* **FR-5.2:** All AI requests are mediated via Firebase Cloud Functions using Google Gemini 2.5 Flash / Pro with structured JSON schema outputs. No API keys shall ever touch client code.
* **FR-5.3:** The AI output provides:
  * Day-by-day sequence of events (morning, afternoon, evening) with time, title, estimated cost, and category.
  * Weather contingency advice (e.g., indoor museum alternatives if rain is forecasted).
  * Auto-generated packing checklist suggestions.
* **FR-5.4:** Every generated itinerary item is fully editable, re-orderable, or deletable by trip editors.
* **FR-5.5:** AI Budget Advisor evaluates real-time expenditure against the trip budget and outputs:
  * Projected end-of-trip spend trajectory.
  * Overspend alerts if daily burn rate exceeds $\frac{\text{Budget}}{\text{Total Days}} \times 1.25$.
  * Concrete cost-saving recommendations based on destination metadata.

### 2.6 Destination Discovery Carousel
* **FR-6.1:** When a destination is selected, the client displays segmented carousels across 4 categories:
  1. *Famous Places* (Top landmarks, historical sites).
  2. *Famous Foods* (Local culinary delicacies, must-visit eateries).
  3. *Famous Shopping Items* (Local handicrafts, specialty products).
  4. *Local Experiences* (Seasonal activities, walking tours).
* **FR-6.2:** Each card contains: image URL, title, one-line explanation ("Why it's famous"), estimated cost range, and an "Add to Itinerary" action button.
* **FR-6.3:** Only one carousel category is active at a time via top scrollable tabs to adhere to low-clutter principles.

### 2.7 Live Journey Tracking & Foreground Service
* **FR-7.1:** Live tracking is strictly opt-in and triggered explicitly by the user tapping "Start Journey".
* **FR-7.2:** On Android, tracking is executed by a dedicated `ForegroundService` with notification type `location`.
* **FR-7.3:** The foreground service displays an ongoing persistent notification containing:
  * FINZO status icon reflecting speed/weather.
  * Destination name.
  * Remaining distance ($\text{km} / \text{miles}$) and real-time ETA.
  * Progress percentage bar.
  * Quick action buttons: "Pause" and "End Journey".
* **FR-7.4:** Location sampling uses Android `FusedLocationProviderClient` with balanced power consumption ($15\text{--}30\,\text{s}$ interval, $50\,\text{m}$ displacement filter). Raw second-by-second breadcrumb trails are discarded; only current coordinates and aggregated distance traveled are preserved.
* **FR-7.5:** When the user taps "End Journey", the foreground service is terminated immediately, the persistent notification is cancelled, and location hardware access stops.

### 2.8 FINZO Mascot Integration
* **FR-8.1:** FINZO represents a blue shark wearing a white astronaut suit with a transparent water-filled helmet and floating air bubbles.
* **FR-8.2:** The animation engine supports 12 discrete states: `IdleFloating`, `Walking`, `Swimming`, `Celebrating`, `Sleeping`, `Curious`, `Excited`, `Sunny`, `Rainy`, `Snowy`, `Windy`, `Hot`.
* **FR-8.3:** Weather-driven state mappings:
  * Precipitation $> 2.0\,\text{mm}$ or Weather Code `Rain` $\rightarrow$ `Rainy` (holds umbrella).
  * Temperature $> 35^\circ\text{C}$ $\rightarrow$ `Hot` (sweats, cooling fan).
  * Temperature $< 5^\circ\text{C}$ or Weather Code `Snow` $\rightarrow$ `Snowy` (frosty helmet, earmuffs).
  * Wind Speed $> 25\,\text{km/h}$ $\rightarrow$ `Windy` (tilts into wind).
  * Clear Sky & Temperature $18\text{--}28^\circ\text{C}$ $\rightarrow$ `Sunny` (sunglasses, swim ring).
* **FR-8.4:** Primary implementation uses Rive (`.riv` binary assets) with state machine transitions; an animated Compose Canvas / Vector fallback is rendered if Rive assets fail to load.

### 2.9 Home-Screen Widget (Glance)
* **FR-9.1:** Provides an Android Home-Screen Widget powered by Jetpack Glance.
* **FR-9.2:** The widget renders:
  * Circular FINZO mood illustration.
  * Current or next active trip name.
  * Countdown timer or live journey ETA.
  * Mini weather badge (temp + icon).
* **FR-9.3:** Updates are dispatched via `WorkManager` (periodic 30-minute interval) and FCM silent push events. No infinite high-frequency background loops are permitted.
* **FR-9.4:** Tapping the widget deep-links directly to `destiny://trip/{tripId}/journey`.

### 2.10 Receipt Scanner (OCR)
* **FR-10.1:** Integrates on-device Google ML Kit Text Recognition on Android and Cloud Vision OCR fallback on Web.
* **FR-10.2:** Extracted text is parsed using regex heuristics to auto-detect:
  * Total monetary amount (highest currency regex match).
  * Transaction date.
  * Merchant/Store name (top dominant line).
  * Suggested category based on keyword matching (e.g., "bistro" $\rightarrow$ Food, "fuel" $\rightarrow$ Petrol).
* **FR-10.3:** Extracted values are presented in a review dialog; the user must confirm or modify the values before saving.

---

## 3. Non-Functional Requirements (NFR)

### 3.1 Performance & Responsiveness
* **NFR-1 (Cold Start):** Android app cold start to interactive dashboard shall complete in $\le 1500\,\text{ms}$ on standard mid-range hardware ($4\,\text{GB}$ RAM, Snapdragon 680 equivalent).
* **NFR-2 (Frame Rate):** Compose UI transitions and FINZO animations shall maintain a smooth $60\,\text{fps}$ with zero jank frames exceeding $16\,\text{ms}$.
* **NFR-3 (Web Vital Metrics):** Next.js web application shall achieve Largest Contentful Paint (LCP) $\le 2.0\,\text{s}$, First Input Delay (FID) $\le 100\,\text{ms}$, and Cumulative Layout Shift (CLS) $\le 0.05$.

### 3.2 Security & Compliance
* **NFR-4 (App Check):** All requests to Firebase Cloud Storage, Firestore, and Cloud Functions must pass Firebase App Check tokens (Play Integrity on Android, reCAPTCHA Enterprise on Web).
* **NFR-5 (Data Isolation):** Firestore Security Rules must verify that `request.auth.uid` is a confirmed member of `trips/{tripId}` before granting read or write permissions.
* **NFR-6 (Credential Isolation):** Zero API keys, private certificates, or service account credentials shall be compiled into client binaries or public web assets.

### 3.3 Reliability & Offline Resilience
* **NFR-7 (Offline First):** Android app utilizes Room as the Single Source of Truth (SSOT). All trip itineraries, expense feeds, and checklist items must be readable offline.
* **NFR-8 (Sync Conflict Resolution):** Offline writes are queued locally. When network connectivity resumes, updates synchronize using Server Timestamps; financial writes are verified by Cloud Functions to resolve race conditions.

### 3.4 Power & Resource Conservation
* **NFR-9 (Battery Life):** Live Journey tracking shall not consume more than $4.5\%$ battery drain per hour of continuous highway tracking on modern Android devices.
* **NFR-10 (Payload Minimization):** Network payload for trip synchronizations shall be optimized with gRPC/Protobuf protocols native to Firestore SDK.
