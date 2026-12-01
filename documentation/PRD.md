# DESTINY — Product Requirements Document (PRD)

**Product Name:** DESTINY  
**Clients:** Native Android Application (Destiny) & Responsive Web Application (Destiny)  
**Mascot:** FINZO (Astronaut Shark)  
**Shared Backend:** Firebase (Auth, Firestore, Cloud Storage, Cloud Functions, FCM, App Check)  
**Document Version:** 1.0.0  
**Status:** Approved for Architecture Phase  

---

## 1. Executive Summary & Vision

DESTINY is a premium, AI-powered group travel companion platform engineered to transform how groups plan, finance, navigate, and experience journeys together. 

Unlike traditional bill-splitting utilities that only record transactions after the trip has concluded, DESTINY acts as an intelligent, real-time operating system throughout the entire trip lifecycle:
1. **Pre-trip:** Collaborative itinerary planning, AI-generated schedules, packing/medical checklists, document vault, and initial budget pooling.
2. **During trip:** Real-time shared expense ledger, multi-mode splitting, live convoy navigation with battery-optimized foreground tracking, ongoing notification status updates, local destination carousels, and proactive AI budget alerts.
3. **Post-trip:** Greedy debt simplification settlements, payment QR links, expense analytics, and photo/document archiving.

The mascot, **FINZO** (a curious blue shark in a water-filled astronaut helmet), serves as the interactive personality of the product—reacting to weather, journey progress, and financial milestones.

---

## 2. Core Personas

| Persona | Primary Goals | Key Pain Points | DESTINY Solution |
| :--- | :--- | :--- | :--- |
| **The Group Organizer** ("The Trip Captain") | Coordinated schedule, member accountability, collective agreement. | Endless WhatsApp group debates, lost PDFs, last-minute cancellations. | Step-based trip creation, invite links/QR, shared checklists, day-by-day itinerary with polls. |
| **The Financial Tracker** ("The Accountant") | Accurate spending tracking, fair splits, zero friction settlement. | Collecting money after trip, unequal contributions, lost paper bills. | Group wallet ledger, multi-currency support, OCR receipt scanner, greedy debt minimization. |
| **The Navigator** ("The Driver") | Smooth road-trip travel, real-time ETA, route updates. | Juggling multiple navigation apps, missing convoys, unsafe phone handling while driving. | Live Journey mode, ongoing foreground notification with ETA, Glance home-screen widget. |
| **The Casual Traveler** ("The Passenger") | Stress-free participation, knowing what to pack and wear. | Feeling out of the loop, forgetting essential gear or medicines. | FINZO weather reactions, curated destination carousels, automated packing checklists. |

---

## 3. UI/UX Philosophy: Clean and Uncluttered

DESTINY enforces strict visual discipline to eliminate cognitive overload during travel:
* **One Primary Purpose per Screen:** Every screen answers exactly one question or performs one atomic action.
* **Above-the-Fold Constraint:** Maximum 3 to 4 content blocks visible without scrolling at $360\,\text{dp}$ / $375\,\text{px}$.
* **Progressive Disclosure:** High-level summaries first (e.g., remaining budget); details exposed via tap, tab, or bottom sheet.
* **Single Primary Action:** One prominent filled button per screen. Secondary actions are subtle text or icon buttons.
* **Strict Navigation Bounds:** Maximum 5 bottom navigation tabs on Android; maximum 7 top-level sidebar items on Web.
* **List Limits:** Maximum 4 to 5 cards per section before requiring an explicit "See All" tap.
* **8-Point Spacing Grid:** Standard paddings ($16\,\text{dp}$ screen edges, $24\,\text{dp}$ section dividers).
* **Color Hierarchy:** 1 Primary brand accent, 1 Secondary accent, neutral surfaces, and semantic colors (Success, Warning, Error).
* **FINZO Integration:** Friendly, non-intrusive empty states and mood indicators that never block critical interactions.

---

## 4. Screen Inventory & Specifications

### 4.1 Android Application (33 Screens)

| # | Screen Name | Single Primary Purpose | Top-Fold Content Blocks (Max 4) | Primary Action |
|---|-------------|------------------------|---------------------------------|----------------|
| 1 | **Splash** | Brand identity & auth session routing | Brand logo, FINZO animated intro, Version info | Auto-routes (None) |
| 2 | **Onboarding (1-5)** | Educate user on core value propositions | FINZO slide visual, Headline, 1-line description, Page indicator | "Next" / "Get Started" |
| 3 | **Welcome** | Choice of entry pathway | Logo header, FINZO welcome graphic, Value slogan | "Sign Up" (Filled) |
| 4 | **Sign In / Sign Up** | User authentication | Tab switcher (Login/Signup), Input fields, Social login buttons | "Continue" |
| 5 | **Password Recovery**| Trigger password reset email | Header info, Email input, Instructions note | "Send Reset Link" |
| 6 | **OTP Verification** | Verify phone / email token | Title & recipient badge, 6-digit PIN input, Resend countdown timer | "Verify Code" |
| 7 | **Profile Setup** | Set up identity & base currency | Avatar picker, Full name input, Default currency dropdown | "Complete Profile" |
| 8 | **Home (Dashboard)** | Overview of active trip & quick actions | User greeting & avatar, Active trip countdown card, Wallet progress bar, Quick action row | "Resume Journey" or "Create Trip" |
| 9 | **Trips List** | Browse and filter trips | Filter tabs (Active, Upcoming, Past), Search bar, Trip card list | "New Trip" (FAB) |
| 10| **Create Trip (Wizard)**| Step-based trip creation (1 step/screen)| Progress step indicator, Step-specific input (Name, Dates, Budget, Category), Tips card | "Next Step" / "Create Trip" |
| 11| **Invite Members** | Add travel companions | Trip mini header, Shareable link box with copy button, QR Code preview, Contacts button | "Share Invite Link" |
| 12| **Trip Overview Hub**| Central navigation hub for a specific trip | Cover banner & countdown, Quick stats strip (Days, Members, Budget), Section tabs (Itinerary, Wallet, Docs, Chat) | "Open Active Tab" |
| 13| **Group Wallet** | Ledger summary & fund status | Total contributions vs spent hero card, Emergency/Reserve fund card, Member contribution list (top 4) | "Add Contribution" |
| 14| **Add Expense (Wizard)**| Step-based expense entry | Amount keypad input, Category pill picker, Paid-by selector, Split mode toggle | "Save Expense" |
| 15| **Expense Timeline** | Chronological feed of expenditures | Filter/Search bar, Month/Day section header, Expense item cards | "Add Expense" (FAB) |
| 16| **Expense Detail** | Inspect, audit, or edit single expense | Hero amount & category icon, Paid-by & split participant breakdown, Receipt thumbnail, Audit log | "Edit Expense" |
| 17| **Settlement Hub** | Resolve debts via greedy simplification | Debt summary banner, Optimized settlement transaction cards, UPI QR preview | "Record Settlement" |
| 18| **AI Trip Planner** | Generate custom itinerary | Destination & dates summary, Vibe/Pace selectors, Budget constraint input | "Generate Itinerary" |
| 19| **Itinerary (By Day)**| Day-wise schedule management | Day selector pill row, Weather forecast summary badge, Timeline event cards | "Add Activity" |
| 20| **Destination Carousel**| Discover curated local highlights | Category tabs (Places, Food, Shopping, Local items), Horizontal carousel of cards, "Why it's famous" highlight | "Add to Itinerary" |
| 21| **Map & Places** | Spatial visualization of trip stops | Full-screen MapView, Category filter chips (Food, Hotel, Fuel), Place preview card | "View Details" |
| 22| **Weather Forecast** | Real-time weather & travel alerts | Current conditions card, FINZO weather reaction badge, 5-day forecast strip, Severe alerts card | "Refresh Forecast" |
| 23| **Live Journey** | Live route & convoy navigation status | Map showing route & location, ETA & remaining distance card, Convoy member bubbles, Traffic status | "Journey Controls" |
| 24| **Journey Controls** | Manage live tracking lifecycle | Current status banner (Active/Paused), Duration & distance odometer, Action button matrix | "End Journey" |
| 25| **Budget Advisor** | AI-driven financial health guidance | Spending forecast vs budget meter, Overspending risk alert, Cost-saving suggestions list | "Apply Suggestion" |
| 26| **Receipt Scanner** | OCR camera capture & field review | Camera viewfinder / Image preview, Extracted merchant & amount cards, Review checklist | "Use in Expense" |
| 27| **Group Chat** | Team communication & quick polls | Message stream, Pinned announcement card, Quick poll card, Message input bar | "Send Message" |
| 28| **Shared Checklists**| Packing & preparation tracking | Category tabs (Packing, Medical, Documents), Progress percentage bar, Checklist item rows | "Add Item" |
| 29| **Document Vault** | Secure travel document repository | Category filter (Tickets, IDs, Insurance), Member document grid, Upload status badge | "Upload Document" |
| 30| **Analytics** | Graphical spending breakdown | Tab selector (Category, Member, Daily), Single focused chart, Summary metric card | "Export Report" |
| 31| **Member Management**| Manage roles & trip permissions | Member count header, Member role list (Owner, Admin, Editor, Viewer), Pending invites | "Invite More" |
| 32| **Notifications** | Activity updates & alerts | Unread filter toggle, Notification cards with timestamp, Clear all option | "Mark All Read" |
| 33| **Settings** | Account, privacy, & application settings| Profile summary card, Privacy & location toggles, Appearance/Theme selector, Log out | "Save Changes" |

---

### 4.2 Web Application (16 Screens)

| # | Screen Name | Single Primary Purpose | Top-Fold Content Blocks | Primary Action |
|---|-------------|------------------------|-------------------------|----------------|
| 1 | **Landing Page** | Convert visitors & introduce DESTINY | Hero value proposition + FINZO animation, 3-step feature strip, Social proof / testimonials, CTA banner | "Get Started Free" |
| 2 | **About Page** | Brand mission & background | Mission headline, Story narrative block, Core values cards, Team intro | "Explore Features" |
| 3 | **Features Page** | Deep dive into capabilities | Interactive feature tabs, Animated UI screenshot cards, Security highlights | "Try Destiny Now" |
| 4 | **Meet FINZO** | Character story & personality showcase| Interactive FINZO avatar with mood selector, Lore story block, Wallpaper/sticker downloads | "Download App" |
| 5 | **How It Works** | 3-step onboarding walkthrough | Step 1 (Create), Step 2 (Collaborate), Step 3 (Travel & Settle), Interactive demo | "Start a Trip" |
| 6 | **Product Previews**| High-resolution interface showcase | Device mockup carousel (Android + Web), Interactive feature highlights | "Join Destiny" |
| 7 | **Auth (Login/Reg)** | Secure portal authentication | Auth card (Email/Pass + Google), Session options, Terms link | "Sign In" |
| 8 | **Web Dashboard** | Web user trip command center | Active trip hero card, Upcoming trips grid, Quick stats summary, Quick action toolbar | "Create New Trip" |
| 9 | **Trips List** | Filter & manage all trips | Search & status filters, Grid/List view toggle, Trip summary cards | "New Trip" |
| 10| **Trip Detail Hub** | Central web trip workspace | Trip header with cover image, Sub-navigation tab bar, Selected tab content pane | "Share Trip" |
| 11| **Expenses Table** | Desktop-optimized expense ledger | Financial summary KPIs, Search & category filters, Data table with sorting/pagination | "Add Expense" |
| 12| **Shared Wallet** | Desktop fund ledger | Fund breakdown cards, Contribution timeline table, Emergency reserve status | "Record Contribution"|
| 13| **AI Planner Studio**| Large-screen itinerary builder | Input control panel, Generated day-by-day Kanban columns, Map preview pane | "Save to Trip" |
| 14| **Analytics Hub** | Comprehensive financial charts | KPI metric cards, Category breakdown donut chart, Member balance bar chart | "Export CSV/PDF" |
| 15| **Member Directory** | Access control & invitations | Role permission guide, Member table with role dropdowns, Pending invitation links | "Invite Members" |
| 16| **Web Settings** | Account & security management | Profile details form, Notification preferences, App Check & session management | "Update Profile" |

---

## 5. Non-Negotiable Rules & Compliance Matrix

1. **No Cross-Platform Mobile Frameworks:** Pure Native Android (Kotlin + Jetpack Compose) and Web (Next.js 15+ App Router, React 19, TypeScript, Tailwind CSS).
2. **Single Firebase Backend:** One shared project housing Firestore, Storage, Functions, and Authentication for both clients.
3. **Zero Secrets in Clients:** Google Maps, Gemini AI, OpenWeather, and Firebase Admin credentials reside exclusively in Cloud Functions or Android `local.properties` / `.env.local` (all git-ignored).
4. **No Synthetic Confirmations:** Payments remain marked as `pending` until verified via manual confirmation or authorized payment provider webhooks.
5. **Opt-in, Transparent Location Tracking:** Foreground service with visible sticky notification; tracking automatically terminates on journey completion.
6. **Cloud-Validated Financial Ledger:** All expense creations, edits, splits, and settlements are validated server-side in Cloud Functions.
