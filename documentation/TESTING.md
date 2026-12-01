# DESTINY — Comprehensive Testing Strategy

**Document Version:** 1.0.0  
**Testing Frameworks:** JUnit 5, MockK, Turbine, Compose UI Test, Firebase Rules Testing, Vitest, Playwright  

---

## 1. Testing Pyramid Overview

```
             / \
            / E2E \           Playwright (Web), Android UI Automator
           /-------\
          /  Integ  \         Compose UI Tests, Firestore Emulator, Room DAOs
         /-----------\
        /  Unit Tests \       JUnit 5, MockK, Turbine, Vitest, Functions Test
       /---------------\
```

---

## 2. Android Testing Strategy

### 2.1 Unit Testing (Domain & ViewModels)
* **Tools:** JUnit 5, MockK, Kotlinx Coroutines Test, Turbine.
* **Scope:**
  * Use Cases: Verify debt simplification algorithm, split math calculations (equal, percentage, exact, custom shares), and input validation.
  * ViewModels: Test state transitions with Turbine:
    ```kotlin
    @Test
    fun `when submit expense succeeds, state transitions from Loading to Success`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Loading, awaitItem())
            viewModel.onEvent(ExpenseEvent.Submit)
            val successState = awaitItem() as UiState.Success
            assertEquals(expectedExpenseId, successState.data.id)
        }
    }
    ```

### 2.2 Local Database Testing (Room)
* **Tools:** AndroidX Test, Room In-Memory Database.
* **Scope:**
  * Validate DAO operations (CRUD for trips, expenses, members).
  * Validate database migrations and schema integrity.
  * Verify offline query performance and sorting orders.

### 2.3 Compose UI Testing
* **Tools:** `androidx.compose.ui:ui-test-junit4`, `createComposeRule()`.
* **Scope:**
  * Validate presence of maximum 4 content blocks above the fold.
  * Test user interactions: adding expenses, selecting categories, switching tabs.
  * Verify UI states: Loading skeleton, Empty state with FINZO illustration, Error snackbar/banner, Success view.
  * Validate Light and Dark mode rendering.

### 2.4 Foreground Service & Location Testing
* **Tools:** Robolectric + Mock FusedLocationProviderClient.
* **Scope:**
  * Verify service start/stop lifecycle triggers with correct foreground service types.
  * Validate ongoing notification builder updates (ETA, distance, FINZO mood).
  * Verify location sampling intervals and displacement filters.

---

## 3. Firebase Security Rules & Backend Testing

### 3.1 Firestore Security Rules Testing
* **Tools:** `@firebase/rules-unit-testing`, Jest, Firebase Local Emulator Suite.
* **Coverage Matrix:**
  * Unauthenticated users cannot read or write any documents.
  * Non-members cannot read trip details, expenses, or chat messages.
  * Viewers cannot create or edit expenses.
  * Only `owner` and `admin` can invite or change member roles.
  * Financial updates cannot modify immutable fields (e.g., `tripId`, `createdAt`).

```typescript
test("Viewer cannot create an expense", async () => {
  const viewerDb = testEnv.authenticatedContext("viewer_uid", { email: "viewer@destiny.app" }).firestore();
  const expenseRef = viewerDb.doc("expenses/exp_123");
  await assertFails(expenseRef.set({
    tripId: "trip_abc",
    amount: 1500,
    paidBy: "viewer_uid"
  }));
});
```

### 3.2 Cloud Functions Unit & Integration Testing
* **Tools:** `firebase-functions-test`, Jest.
* **Scope:**
  * `validateFinancials`: Test edge cases in split arithmetic (e.g., rounding remainder handling, sum mismatch rejection).
  * `calculateSettlement`: Verify greedy debt simplification produces minimal transactions without financial leakage.
  * `generateItineraryAI`: Test schema validation on Gemini JSON outputs.

---

## 4. Web Application Testing (Next.js)

### 4.1 Component & Hook Testing
* **Tools:** Vitest, React Testing Library, jsdom.
* **Scope:**
  * Test responsive layouts across mobile ($375\,\text{px}$) and desktop ($1440\,\text{px}$).
  * Verify Form state validation (trip wizard, expense split inputs).
  * Test accessibility compliance (WCAG 2.1 AA) using `axe-core`.

### 4.2 End-to-End Testing (E2E)
* **Tools:** Playwright.
* **Key User Journeys Tested:**
  1. User registers $\rightarrow$ completes profile setup $\rightarrow$ creates a trip.
  2. User generates an AI itinerary $\rightarrow$ modifies activity $\rightarrow$ saves.
  3. User records expense $\rightarrow$ splits 50/50 $\rightarrow$ audits wallet balance $\rightarrow$ generates settlement QR.

---

## 5. Offline & Network Resilience Testing

* **Offline Scenario 1:** Android app creates 5 expenses while device is in Airplane Mode. Verify all appear with "pending sync" badges. Re-enable network; verify atomic commit to Firestore and transition to "synced" status.
* **Offline Scenario 2:** Concurrent edit of an itinerary item on web and offline Android client. Verify server timestamp conflict resolution and activity log generation.

---

## 6. Acceptance Criteria for Phase Gates

Every phase must satisfy:
1. 100% pass rate on all unit and integration tests.
2. Zero build warnings on Android (`./gradlew assembleDebug -Werror`) and Web (`pnpm build`).
3. Passing lint checks: Android Detekt / Ktlint, Web ESLint + Prettier.
4. Screen checklist verified: 1 purpose, $\le 4$ blocks above fold, loading/empty/error states implemented, 360dp/375px usable.
