# SearchScreen Tests

**Total tests in `:feature:search`:** 46 (5 integration, 2 scrolling, 9 ViewModel, 30 screenshot). Route-level navigation tests (2) remain in `:app`.

## 1. Functional & Unit Tests

### Route Integration Tests

[SearchRouteIntegrationTest](../integrationTests/SearchRouteIntegrationTest.kt) hosts `SearchRoute` with an injected `SearchScreenViewModel` backed by [FakeStudentRepository](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt) and [FakeAnalyticsTracker](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeAnalyticsTracker.kt).

| Test | What is tested |
|---|---|
| `typingQuery_displaysMatchingStudentsOnSearchScreen` | Types `"Aarav"` into `search_input`, waits through the `500 ms` debounce, and verifies the matching student's uppercase name renders in `search_student_1`. |
| `typingUnmatchedQuery_displaysNoResultFoundError` | Types `"Unknown"` into `search_input`, verifies `"No result found"` is displayed after the debounce completes, and asserts `search_retry_button` does not exist. |
| `searchingStudents_onFailure_displaysError` | Configures `FakeStudentRepository` to throw `"Network error"`, types `"Aarav"`, and verifies the mapped fallback error message (`"Something went wrong. Please try again."`) is displayed. |
| `searchingStudents_displaysLoadingIndicator` | Configures `delayMillis = 60_000L` on `FakeStudentRepository`, types `"Aarav"`, and verifies `search_loading_indicator` is displayed while searching. |
| `clickingRetryButton_afterFailure_displaysSearchResults` | Simulates an initial failure, clears the exception, clicks `search_retry_button`, and verifies matching search results are displayed. |

### Navigation Tests (`:app`)

[SearchScreenNavigationTest](../../../../../../../../../../app/src/test/java/com/ironclad/brute/navigation/SearchScreenNavigationTest.kt) remains in `:app` and hosts `SearchScreen` inside a `NavHost` with `TestNavHostController` and `StudentFixtures.students` to verify route transitions and arguments.

| Test | What is tested |
|---|---|
| `clickingStudent_navigatesToDetails` | Clicks `search_student_1` and verifies the current destination matches `ScreenDetail`. |
| `clickingStudent_passesCorrectStudentId` | Clicks `search_student_2` and verifies the `ScreenDetail` back-stack route receives `id = 2`. |

### Scrolling Tests

[SearchScreenScrollingTest](../integrationTests/SearchScreenScrollingTest.kt) renders `SearchScreen` with `StudentFixtures.manyStudents` (24 entries) and verifies `LazyColumn` (`search_student_list`) scrolling.

| Test | What is tested |
|---|---|
| `scrollingDown_displaysMoreStudents` | Verifies the last student (`search_student_24`) is initially not displayed, scrolls `search_student_list` to the last index, and verifies it becomes displayed. |
| `scrollingToTop_displaysInitialStudents` | Scrolls `search_student_list` to the last index, verifies `search_student_1` is not displayed, scrolls back to index `0`, and verifies `search_student_1` is displayed again. |

### ViewModel Tests

[SearchScreenViewModelTest](../unitTests/SearchScreenViewModelTest.kt) tests [SearchScreenViewModel](../../../../../../../main/java/com/ironclad/brute/feature/search/SearchScreenViewModel.kt) against [FakeStudentRepository](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt) using `StandardTestDispatcher`.

| Test | What is tested |
|---|---|
| `initialState_isEmptyAndIdle` | Verifies initial `searchText` is empty and `searchResultState` starts with an empty list, `isLoading = false`, and an empty `error`. |
| `onSearchTextChange_updatesTextAndDebouncesSearch` | Verifies `searchText` updates immediately, no repository search fires at `499 ms`, and matching results populate after the `500 ms` debounce completes. |
| `onSearchTextChange_rapidTyping_usesLatestQuery` | Emits two queries within `300 ms` and verifies only the latest query executes once its `500 ms` debounce window completes. |
| `onSearchTextChange_onNoResults_setsNoResultFoundError` | Verifies an empty repository result sets `error = "No result found"`, `isLoading = false`, `canRetry = false`, an empty `student` list, and does not record `NoResultFound` in `FakeCrashReporter`. |
| `onSearchTextChange_onBlankQuery_resetsStateToEmpty` | Populates search results, passes a blank query `"   "`, and verifies `searchResultState` resets to the idle empty state. |
| `onSearchTextChange_onFailure_updatesErrorState` | Configures `FakeStudentRepository` to throw `"Network error"` and verifies `error = "Something went wrong. Please try again."`, `isLoading = false`, `canRetry = true`, an empty `student` list, and `FakeCrashReporter` records the exception. |
| `onSearchTextChange_onNullMessageException_usesFallbackError` | Configures `FakeStudentRepository` to throw `Exception()` and verifies the fallback error `"Something went wrong. Please try again."` is set. |
| `onSearchTextChange_setsLoadingStateWhileFetching` | Configures `delayMillis = 1000`, advances past the `500 ms` debounce, verifies `isLoading` is `true`, and verifies `isLoading` returns to `false` on completion. |
| `retry_afterFailure_retriesLatestQueryWithoutDebounce` | Simulates an initial failure, clears the exception, calls `retry()`, and verifies the latest query executes immediately without waiting for the `500 ms` debounce. |

## 2. Screenshot Tests

[SearchScreenScreenshotTest](../screenshotTests/SearchScreenScreenshotTest.kt) runs each parameterized test method across five portrait `mdpi` screen sizes (`320x640`, `360x800`, `412x915`, `600x960`, `800x1280` dp) with `autoFocus = false` and compares the captured root node against the approved baselines.

| Test | 320×640 | 360×800 | 412×915 | 600×960 | 800×1280 | What is tested |
|---|---|---|---|---|---|---|
| `searchScreen_initial` | [Baseline](../screenshotTests/golden/initial/320x640.png) | [Baseline](../screenshotTests/golden/initial/360x800.png) | [Baseline](../screenshotTests/golden/initial/412x915.png) | [Baseline](../screenshotTests/golden/initial/600x960.png) | [Baseline](../screenshotTests/golden/initial/800x1280.png) | Verifies the initial state (`searchText = ""`, default `SearchResultState()`) showing the `"Search students"` placeholder in `BruteSearchView` above an empty `Black` results area. |
| `searchScreen_shortListSuccess` | [Baseline](../screenshotTests/golden/short_list_success/320x640.png) | [Baseline](../screenshotTests/golden/short_list_success/360x800.png) | [Baseline](../screenshotTests/golden/short_list_success/412x915.png) | [Baseline](../screenshotTests/golden/short_list_success/600x960.png) | [Baseline](../screenshotTests/golden/short_list_success/800x1280.png) | Verifies the populated results layout (`searchText = "Aarav"`, `StudentFixtures.students`) rendering `SearchResultsSection` with four `BruteListItem` rows and dividers on `onSurface`. |
| `searchScreen_longListSuccess` | [Baseline](../screenshotTests/golden/long_list_success/320x640.png) | [Baseline](../screenshotTests/golden/long_list_success/360x800.png) | [Baseline](../screenshotTests/golden/long_list_success/412x915.png) | [Baseline](../screenshotTests/golden/long_list_success/600x960.png) | [Baseline](../screenshotTests/golden/long_list_success/800x1280.png) | Verifies the populated results layout (`searchText = "a"`, `StudentFixtures.manyStudents`) filling and overflowing the list viewport across all five screen sizes. |
| `searchScreen_loading` | [Baseline](../screenshotTests/golden/loading/320x640.png) | [Baseline](../screenshotTests/golden/loading/360x800.png) | [Baseline](../screenshotTests/golden/loading/412x915.png) | [Baseline](../screenshotTests/golden/loading/600x960.png) | [Baseline](../screenshotTests/golden/loading/800x1280.png) | Verifies the loading state layout (`searchText = "Aarav"`, `isLoading = true`) with automatic clock advancement disabled and the progress indicator captured at `500 ms`. |
| `searchScreen_error` | [Baseline](../screenshotTests/golden/error/320x640.png) | [Baseline](../screenshotTests/golden/error/360x800.png) | [Baseline](../screenshotTests/golden/error/412x915.png) | [Baseline](../screenshotTests/golden/error/600x960.png) | [Baseline](../screenshotTests/golden/error/800x1280.png) | Verifies the error/no-results state (`searchText = "Unknown"`, `error = "No result found"`, `canRetry = false`) rendering centered red text in the results container without a `RETRY` button. |
| `searchScreen_retryableError` | [Baseline](../screenshotTests/golden/retryable_error/320x640.png) | [Baseline](../screenshotTests/golden/retryable_error/360x800.png) | [Baseline](../screenshotTests/golden/retryable_error/412x915.png) | [Baseline](../screenshotTests/golden/retryable_error/600x960.png) | [Baseline](../screenshotTests/golden/retryable_error/800x1280.png) | Verifies the retryable error state (`searchText = "Aarav"`, `error = "No internet connection"`, `canRetry = true`) rendering centered red text above the `RETRY` button. |

### Common visual expectations

Roborazzi enforces root-level pixel comparison within a `0.1%` (`0.001f`) threshold against approved baselines. For manual visual review across all five screen sizes, verify the `Black` screen background, full-width `BruteSearchView` at the top with its white bottom indicator line, `onSurface` list container for search results, centered loading indicator, and centered red error text without unintended clipping or overlap.

## 3. Test Environment

| Configuration | Value |
|---|---|
| UI / navigation / scrolling | `RobolectricTestRunner`, Compose UI Test, `TestNavHostController`, API 34, `BruteTheme` |
| ViewModel unit tests | JUnit 4, `kotlinx-coroutines-test` (`StandardTestDispatcher`), `FakeStudentRepository` |
| Screenshot framework | `ParameterizedRobolectricTestRunner`, Roborazzi, Native graphics |
| Screenshot viewport | `320×640`, `360×800`, `412×915`, `600×960`, `800×1280` dp, portrait `mdpi` |
| Screenshot tolerance | 0.1% (`0.001f`) |
| Loading clock | `mainClock.autoAdvance = false`, advanced `500 ms` |

## 4. Running Tests

From the project root in PowerShell:

```powershell
.\gradlew.bat :feature:search:testDebugUnitTest --tests "*SearchRouteIntegrationTest"
.\gradlew.bat :feature:search:testDebugUnitTest --tests "*SearchScreenScrollingTest"
.\gradlew.bat :feature:search:testDebugUnitTest --tests "*SearchScreenViewModelTest"
.\gradlew.bat :feature:search:verifyRoborazziDebug --tests "*SearchScreenScreenshotTest"
.\gradlew.bat :app:testDebugUnitTest --tests "*SearchScreenNavigationTest"
```

## 5. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :feature:search:recordRoborazziDebug --tests "*SearchScreenScreenshotTest"
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 6. Coverage Limitations

The suites omit `autoFocus = true` focused cursor visuals, long search queries, `SearchRoute` default `ViewModel` instantiation, landscape orientation, enlarged font scales, RTL layouts, and physical device rendering.
