# Product Analytics Strategy

## 1. Overview

Brute uses **Firebase Analytics** (`com.google.firebase:firebase-analytics` via `firebase-bom:35.3.0`) to measure product adoption and lookup behavior separately from crash reporting (see [Observability strategy](observability.md)).

Both `com.ironclad.brute` (release) and `com.ironclad.brute.debug` (debug) are configured in [app/google-services.json](../app/google-services.json).

## 2. Tracked Events

| Event | Trigger | Parameters | Deduplication & Guards |
|---|---|---|---|
| `profile_opened` | Logged once per successful profile visit after details load (`!isLoading && error.isEmpty() && student != null`) in [DetailRoute](../feature/detail/src/main/java/com/ironclad/brute/feature/detail/DetailsScreen.kt) | `source`: `home`, `search`, or `unknown` | Guarded by `rememberSaveable(id, normalizedSource)` to prevent duplicate logs on recomposition or configuration changes |
| `student_search_completed` | Logged once per completed search whose results are displayed (including `"No result found"` as `0`) in [SearchRoute](../feature/search/src/main/java/com/ironclad/brute/feature/search/SearchScreen.kt) | `result_count_bucket`: `0`, `1_5`, or `6_plus` | Skips cancelled (`collectLatest`), stale (`input != _searchText.value`), blank, and failed searches; guarded by `completedSearchId` + `rememberSaveable` across recomposition and back navigation |

### Privacy Rules

Student names, student IDs, raw search queries, and API response bodies are never sent to analytics. Navigation routes pass only the destination `source` (`home` / `search` / `unknown`) to `DetailRoute` for event attribution.

## 3. Architecture & Testing

- **Constants & interface:** [AnalyticsConstants.kt](../core/analytics/src/commonMain/kotlin/com/ironclad/brute/core/analytics/AnalyticsConstants.kt) and [AnalyticsTracker.kt](../core/analytics/src/commonMain/kotlin/com/ironclad/brute/core/analytics/AnalyticsTracker.kt) (`commonMain`).
- **Platform implementations:** Android [FirebaseAnalyticsTracker.kt](../core/analytics/src/androidMain/kotlin/com/ironclad/brute/core/analytics/FirebaseAnalyticsTracker.kt) (`androidMain`, uses `FirebaseAnalytics.getInstance(context.applicationContext)`) and iOS [FirebaseAnalyticsTracker.kt](../core/analytics/src/iosMain/kotlin/com/ironclad/brute/core/analytics/FirebaseAnalyticsTracker.kt) (`iosMain`, uses CocoaPods `FIRAnalytics`).
- **Navigation wiring:** [AllStudentSection.kt](../feature/home/src/main/java/com/ironclad/brute/feature/home/sections/AllStudentSection.kt) passes `source = "home"`, [SearchResultsSection.kt](../feature/search/src/main/java/com/ironclad/brute/feature/search/SearchResultsSection.kt) passes `source = "search"`, and [SetupNavGraph.kt](../app/src/main/java/com/ironclad/brute/navigation/SetupNavGraph.kt) defaults unspecified callers to `"unknown"`.
- **Local tests:** [FakeAnalyticsTracker.kt](../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeAnalyticsTracker.kt) is injected into `DetailRoute` and `SearchRoute` during Robolectric integration tests so tests run without initializing Firebase.

## 4. Verification in Firebase DebugView

Normally, Firebase Analytics batches events on the device and uploads them roughly every hour, while standard reports can take hours to update. **DebugView** bypasses that delay for a single test device so you can see events (`profile_opened`, `student_search_completed`) and inspect their parameters (`source`, `result_count_bucket`) within seconds during development.

1. Enable Analytics Debug mode on a connected device or emulator:
   ```sh
   adb shell setprop debug.firebase.analytics.app com.ironclad.brute.debug
   ```
2. Open **Analytics > DebugView** in Firebase Console:
   `https://console.firebase.google.com/u/0/project/bruteit-c9a85/analytics/debugview`
3. Trigger flows in the debug app:
   - Open a profile from Home → `profile_opened` (`source = home`)
   - Search and view results → `student_search_completed` (`result_count_bucket = 1_5` / `6_plus` / `0`)
   - Open a profile from Search → `profile_opened` (`source = search`)
4. Disable Debug mode after verifying:
   ```sh
   adb shell setprop debug.firebase.analytics.app .none.
   ```

## 5. Product Metrics

- **First-session activation:** Build a Funnel Exploration in Firebase/GA4 from `first_open` (automatic) → `profile_opened` within the first session, segmented by `source` (`home` vs. `search`).
- **Repeat profile visits:** Track users with `profile_opened` count `>= 2` across sessions, or retention cohorts starting from `first_open` returning to trigger `profile_opened` or `student_search_completed`.
