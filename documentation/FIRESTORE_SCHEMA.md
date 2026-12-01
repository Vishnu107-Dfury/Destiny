# DESTINY — Firestore Data Models & Security Specifications

**Document Version:** 1.0.0  
**Backend Platform:** Cloud Firestore (Native Mode)  
**Indexes File:** `firebase/firestore.indexes.json`  
**Security Rules:** `firebase/firestore.rules`  

---

## 1. Data Schema Design Principles

1. **Scoped Documents:** Every trip-related entity contains a root-level `tripId` attribute to enable efficient querying, collection-group operations, and uniform security rule verification.
2. **Immutable Financial History:** Financial documents (expenses, settlements, contributions) are never hard-deleted; soft-deletions populate `deletedAt` timestamps with full audit logging in `activityLogs`.
3. **Optimistic Concurrency & Auditing:** Documents maintain `createdAt`, `updatedAt`, and `version` integers to handle concurrent multi-device updates safely.

---

## 2. Collection Schemas (17 Core Collections)

### 2.1 `users`
*Path:* `users/{userId}`  
*Description:* Primary user profiles and global preferences.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `userId` | `string` | Firebase Auth UID | Yes |
| `displayName` | `string` | User full name | Yes |
| `email` | `string` | User email address | Yes |
| `phoneNumber` | `string?` | User phone number (E.164) | No |
| `photoUrl` | `string?` | Avatar URL (Firebase Storage) | No |
| `defaultCurrency`| `string` | ISO 4217 code (default: "INR", "USD") | Yes |
| `fcmTokens` | `string[]`| Active device tokens for push | Yes |
| `preferences` | `map` | Theme, notification settings | Yes |
| `createdAt` | `timestamp`| Document creation time | Yes |
| `updatedAt` | `timestamp`| Document update time | Yes |

### 2.2 `trips`
*Path:* `trips/{tripId}`  
*Description:* Core trip metadata and status.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `tripId` | `string` | Unique trip identifier | Yes |
| `name` | `string` | Trip title (e.g., "Ooty Road Trip 2026") | Yes |
| `destination` | `string` | Primary destination name | Yes |
| `origin` | `string` | Starting city/location | Yes |
| `startDate` | `timestamp`| Scheduled departure date | Yes |
| `endDate` | `timestamp`| Scheduled return date | Yes |
| `budget` | `number` | Total target group budget | Yes |
| `currency` | `string` | ISO 4217 currency code | Yes |
| `category` | `string` | Enum: Friends, Family, College, Office, RoadTrip, Adventure, Vacation, Pilgrimage | Yes |
| `coverUrl` | `string?` | Cover image URL | No |
| `inviteCode` | `string` | Unique 8-character invite code | Yes |
| `ownerId` | `string` | UID of trip creator | Yes |
| `status` | `string` | Enum: `planning`, `active`, `completed`, `archived` | Yes |
| `createdAt` | `timestamp`| Creation timestamp | Yes |
| `updatedAt` | `timestamp`| Update timestamp | Yes |

### 2.3 `tripMembers`
*Path:* `tripMembers/{tripMemberId}` (Document ID: `{tripId}_{userId}`)  
*Description:* Association between trips and users with role-based access.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `tripId` | `string` | Reference to `trips` | Yes |
| `userId` | `string` | Reference to `users` | Yes |
| `displayName` | `string` | Member name snapshot | Yes |
| `photoUrl` | `string?` | Member avatar snapshot | No |
| `role` | `string` | Enum: `owner`, `admin`, `editor`, `viewer` | Yes |
| `joinedAt` | `timestamp`| Timestamp member joined | Yes |
| `status` | `string` | Enum: `invited`, `active`, `declined`, `left` | Yes |

### 2.4 `wallets`
*Path:* `wallets/{tripId}` (1:1 with Trip)  
*Description:* Non-custodial trip ledger financial summary.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `tripId` | `string` | Reference to `trips` | Yes |
| `totalContributed`| `number`| Sum of all recorded member contributions | Yes |
| `totalSpent` | `number` | Sum of all active recorded expenses | Yes |
| `emergencyFund` | `number` | Earmarked emergency balance | Yes |
| `reserveFund` | `number` | Earmarked contingency reserve | Yes |
| `currency` | `string` | Ledger currency | Yes |
| `updatedAt` | `timestamp`| Last calculation timestamp | Yes |

### 2.5 `contributions`
*Path:* `contributions/{contributionId}`  
*Description:* Individual member contributions to the trip kitty.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `contributionId`| `string` | Unique contribution identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `memberId` | `string` | UID of contributing member | Yes |
| `amount` | `number` | Contributed amount | Yes |
| `method` | `string` | Enum: `cash`, `upi`, `bank_transfer`, `other` | Yes |
| `notes` | `string?` | Optional notes | No |
| `createdAt` | `timestamp`| Timestamp of contribution | Yes |

### 2.6 `expenses`
*Path:* `expenses/{expenseId}`  
*Description:* Itemized expenditure records.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `expenseId` | `string` | Unique expense identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `title` | `string` | Expense description (e.g., "Dinner at Shinkows")| Yes |
| `amount` | `number` | Total transaction amount | Yes |
| `currency` | `string` | Transaction currency | Yes |
| `category` | `string` | Enum: Food, Hotel, Transport, Petrol, Shopping, Entertainment, Tickets, Emergency, Other | Yes |
| `paidBy` | `string` | UID of member who paid | Yes |
| `date` | `timestamp`| Transaction date/time | Yes |
| `splitMode` | `string` | Enum: `equal`, `percentage`, `exact`, `custom_shares` | Yes |
| `participants` | `string[]`| UIDs of members involved in split | Yes |
| `shares` | `map<string, number>` | Map of `userId` -> owed amount or percentage | Yes |
| `receiptUrl` | `string?` | Cloud Storage URL of scanned receipt | No |
| `location` | `map?` | `{ name: string, latitude: number, longitude: number }` | No |
| `deletedAt` | `timestamp?`| Soft-delete timestamp (null if active) | No |
| `createdAt` | `timestamp`| Created timestamp | Yes |
| `updatedAt` | `timestamp`| Last edited timestamp | Yes |

### 2.7 `settlements`
*Path:* `settlements/{settlementId}`  
*Description:* Debt resolution records generated via greedy simplification.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `settlementId` | `string` | Unique settlement identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `fromUser` | `string` | UID of debtor | Yes |
| `toUser` | `string` | UID of creditor | Yes |
| `amount` | `number` | Net owed amount to transfer | Yes |
| `currency` | `string` | Settlement currency | Yes |
| `status` | `string` | Enum: `pending`, `confirmed` | Yes |
| `paymentMethod` | `string?` | Enum: `upi`, `cash`, `bank` | No |
| `upiUri` | `string?` | Formatted NPCI UPI intent URI | No |
| `confirmedAt` | `timestamp?`| Timestamp when creditor approved | No |
| `createdAt` | `timestamp`| Generation timestamp | Yes |

### 2.8 `itineraries`
*Path:* `itineraries/{itineraryId}` (Document per Day)  
*Description:* Day-by-day travel schedule.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `itineraryId` | `string` | Unique identifier (or `{tripId}_day_{dayNumber}`) | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `dayNumber` | `number` | Sequence index (1, 2, 3...) | Yes |
| `date` | `timestamp`| Calendar date | Yes |
| `items` | `array<map>`| Array of scheduled activity objects | Yes |
| `items[].id` | `string` | Unique activity identifier | Yes |
| `items[].time` | `string` | Scheduled time (e.g., "09:30 AM") | Yes |
| `items[].title`| `string` | Activity name | Yes |
| `items[].placeId`| `string?` | Google Places ID | No |
| `items[].notes`| `string?` | Description / booking reference | No |
| `items[].cost` | `number?` | Estimated activity expense | No |

### 2.9 `destinations`
*Path:* `destinations/{destinationId}`  
*Description:* Curated local knowledge base for carousels.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `destinationId`| `string` | Normalized destination slug (e.g., "ooty-india") | Yes |
| `name` | `string` | Display name (e.g., "Ooty") | Yes |
| `country` | `string` | Country name | Yes |
| `famousPlaces` | `array<map>`| `{ name, description, whyFamous, imageUrl, approxCost }` | Yes |
| `famousFoods` | `array<map>`| `{ name, description, whyFamous, imageUrl, approxCost }` | Yes |
| `famousShopping`| `array<map>`| `{ name, description, whyFamous, imageUrl, approxCost }` | Yes |
| `experiences` | `array<map>`| `{ name, description, whyFamous, imageUrl, approxCost }` | Yes |

### 2.10 `savedPlaces`
*Path:* `savedPlaces/{savedPlaceId}`  
*Description:* Trip points of interest saved by members.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `savedPlaceId` | `string` | Unique identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `userId` | `string` | Member who bookmarked | Yes |
| `placeId` | `string` | Google Maps Place ID | Yes |
| `name` | `string` | Place display name | Yes |
| `category` | `string` | Food, Attraction, Hotel, GasStation | Yes |
| `coordinates` | `geopoint` | Latitude & Longitude | Yes |
| `createdAt` | `timestamp`| Save timestamp | Yes |

### 2.11 `messages`
*Path:* `messages/{messageId}`  
*Description:* Trip group chat stream.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `messageId` | `string` | Unique message identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `senderId` | `string` | UID of sender | Yes |
| `text` | `string` | Message content | Yes |
| `mediaUrl` | `string?` | Cloud Storage image URL | No |
| `replyToId` | `string?` | Parent message ID | No |
| `mentions` | `string[]`| Array of mentioned userIds | No |
| `pinned` | `boolean` | True if pinned by admin | Yes |
| `createdAt` | `timestamp`| Message post time | Yes |

### 2.12 `polls`
*Path:* `polls/{pollId}`  
*Description:* Quick group voting inside trip chat.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `pollId` | `string` | Unique poll identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `creatorId` | `string` | UID of poll creator | Yes |
| `question` | `string` | Poll inquiry | Yes |
| `options` | `array<map>`| `[{ id: "1", text: "Botanical Garden" }]` | Yes |
| `votes` | `map<string, string[]>` | Map of optionId -> array of voter userIds | Yes |
| `isClosed` | `boolean` | True if poll finished | Yes |
| `createdAt` | `timestamp`| Creation timestamp | Yes |

### 2.13 `notifications`
*Path:* `notifications/{notificationId}`  
*Description:* User activity notifications.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `notificationId`| `string`| Unique notification identifier | Yes |
| `userId` | `string` | Recipient user UID | Yes |
| `tripId` | `string?` | Associated trip ID | No |
| `title` | `string` | Notification title | Yes |
| `body` | `string` | Notification body | Yes |
| `type` | `string` | Enum: `expense_added`, `settlement_requested`, `trip_invite`, `alert` | Yes |
| `readAt` | `timestamp?`| Read timestamp (null if unread) | No |
| `createdAt` | `timestamp`| Creation timestamp | Yes |

### 2.14 `documents`
*Path:* `documents/{documentId}`  
*Description:* Trip document vault (tickets, vouchers, passes).

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `documentId` | `string` | Unique document identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `ownerId` | `string` | Member who uploaded | Yes |
| `title` | `string` | Document name | Yes |
| `storagePath` | `string` | Path in Firebase Storage | Yes |
| `type` | `string` | Enum: `ticket`, `hotel_voucher`, `insurance`, `id_pass`, `other` | Yes |
| `visibility` | `string` | Enum: `all_members`, `admins_only`, `owner_only` | Yes |
| `createdAt` | `timestamp`| Upload timestamp | Yes |

### 2.15 `journeys`
*Path:* `journeys/{journeyId}`  
*Description:* Live navigation tracking state and trip log.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `journeyId` | `string` | Unique journey identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `userId` | `string` | Driver / user transmitting telemetry | Yes |
| `status` | `string` | Enum: `active`, `paused`, `completed` | Yes |
| `currentLocation`| `geopoint`| Ephemeral current GPS coordinate | Yes |
| `remainingDistanceKm`| `number`| Distance to destination in km | Yes |
| `etaTimestamp`| `timestamp`| Estimated arrival time | Yes |
| `startedAt` | `timestamp`| Journey start timestamp | Yes |
| `endedAt` | `timestamp?`| Journey completion timestamp | No |

### 2.16 `weatherSnapshots`
*Path:* `weatherSnapshots/{snapshotId}`  
*Description:* Cached destination weather data driving FINZO and recommendations.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `snapshotId` | `string` | Slug: `{destination}_{date}` | Yes |
| `locationName` | `string` | Destination name | Yes |
| `tempCelsius` | `number` | Current temperature in °C | Yes |
| `condition` | `string` | Enum: `Sunny`, `Rainy`, `Snowy`, `Windy`, `Cloudy`, `Stormy` | Yes |
| `rainProbability`| `number` | Percentage (0-100) | Yes |
| `windSpeedKm` | `number` | Wind speed in km/h | Yes |
| `fetchedAt` | `timestamp`| Cache timestamp | Yes |

### 2.17 `activityLogs`
*Path:* `activityLogs/{logId}`  
*Description:* Immutable audit log of all trip modifications.

| Field | Type | Description | Required |
| :--- | :--- | :--- | :--- |
| `logId` | `string` | Unique log identifier | Yes |
| `tripId` | `string` | Reference to `trips` | Yes |
| `actorId` | `string` | UID of user who performed action | Yes |
| `action` | `string` | Enum: `CREATE_EXPENSE`, `DELETE_EXPENSE`, `SETTLE_DEBT`, `UPDATE_ROLE`, `EDIT_TRIP` | Yes |
| `targetId` | `string` | ID of altered entity | Yes |
| `details` | `map` | Delta summary / changed attributes | Yes |
| `timestamp` | `timestamp`| Event timestamp | Yes |

---

## 3. Firestore Indexes (`firestore.indexes.json`)

```json
{
  "indexes": [
    {
      "collectionGroup": "expenses",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "tripId", "order": "ASCENDING" },
        { "fieldPath": "deletedAt", "order": "ASCENDING" },
        { "fieldPath": "date", "order": "DESCENDING" }
      ]
    },
    {
      "collectionGroup": "tripMembers",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "userId", "order": "ASCENDING" },
        { "fieldPath": "status", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "messages",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "tripId", "order": "ASCENDING" },
        { "fieldPath": "createdAt", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "settlements",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "tripId", "order": "ASCENDING" },
        { "fieldPath": "status", "order": "ASCENDING" }
      ]
    }
  ]
}
```
