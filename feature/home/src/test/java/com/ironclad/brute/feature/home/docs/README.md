# HomeScreen Tests

**Total tests in `:feature:home`:** 35 (4 integration, 2 scrolling, 4 ViewModel, 25 screenshot). Route-level navigation tests (3) remain in `:app`.

## 1. Functional & Unit Tests

### Route Integration Tests

[HomeRouteIntegrationTest](../integrationTests/HomeRouteIntegrationTest.kt) hosts `HomeRoute` with an injected `HomeViewModel` backed by [FakeStudentRepository](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt).

| Test | What is tested |
|---|---|
| `fetchingStudents_displaysStudentsOnHomeScreen` | Populates `FakeStudentRepository` with `StudentFixtures.students` and verifies the first student's uppercase name renders in `home_student_1`. |
| `fetchingStudents_onFailure_displaysError` | Configures `FakeStudentRepository` to throw `"Network error"` and verifies the mapped fallback error message (`"Something went wrong. Please try again."`) is displayed. |
| `fetchingStudents_displaysLoadingIndicator` | Configures `delayMillis = 60_000L` on `FakeStudentRepository` and verifies `home_loading_indicator` is displayed while loading. |
| `clickingRetryButton_afterFailure_displaysStudents` | Simulates an initial failure, clears the exception, clicks `home_retry_button`, and verifies the student list is displayed. |

### Navigation Tests (`:app`)

[HomeScreenNavigationTest](../../../../../../../../../../app/src/test/java/com/ironclad/brute/navigation/HomeScreenNavigationTest.kt) remains in `:app` and hosts `HomeScreen` inside a `NavHost` with `TestNavHostController` and `StudentFixtures.students` to verify route transitions and arguments.

| Test | What is tested |
|---|---|
| `clickingSearchBar_navigatesToSearch` | Clicks `home_search_bar` and verifies the current destination matches `ScreenSearch`. |
| `clickingStudent_navigatesToDetails` | Clicks `home_student_1` and verifies the current destination matches `ScreenDetail`. |
| `clickingStudent_passesCorrectStudentId` | Clicks `home_student_2` and verifies the `ScreenDetail` back-stack route receives `id = 2`. |

### Scrolling Tests

[HomeScreenScrollingTest](../integrationTests/HomeScreenScrollingTest.kt) renders `HomeScreen` with `StudentFixtures.manyStudents` (24 entries) and verifies `LazyColumn` (`home_student_list`) scrolling.

| Test | What is tested |
|---|---|
| `scrollingDown_displaysMoreStudents` | Verifies the last student (`home_student_24`) is initially not displayed, scrolls `home_student_list` to the last index, and verifies it becomes displayed. |
| `scrollingToTop_displaysInitialStudents` | Scrolls `home_student_list` to the last index, verifies `home_student_1` is not displayed, scrolls back to index `0`, and verifies `home_student_1` is displayed again. |

### ViewModel Tests

[HomeViewModelTest](../unitTests/HomeViewModelTest.kt) tests [HomeViewModel](../../../../../../../main/java/com/ironclad/brute/feature/home/HomeViewModel.kt) against [FakeStudentRepository](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt) using `StandardTestDispatcher`.

| Test | What is tested |
|---|---|
| `fetchStudents_onSuccess_updatesStudentList` | Populates `FakeStudentRepository` with `StudentFixtures.students` and verifies `allStudentState` holds the list with `isLoading = false`, an empty `error`, and no recorded exceptions in `FakeCrashReporter`. |
| `fetchStudents_onFailure_updatesErrorState` | Configures `FakeStudentRepository` to throw `"Network error"` and verifies `allStudentState` exposes `error = "Something went wrong. Please try again."`, `isLoading = false`, an empty `student` list, and `FakeCrashReporter` records the exception. |
| `fetchStudents_setsLoadingState` | Configures `delayMillis = 1000` on `FakeStudentRepository`, runs pending work via `runCurrent()`, and verifies `allStudentState.value.isLoading` is `true` before completion. |
| `retry_afterFailure_fetchesStudentsAndClearsError` | Simulates an initial failure, clears the exception, calls `retry()`, and verifies `allStudentState` updates with students and clears `error`. |

## 2. Screenshot Tests

[HomeScreenScreenshotTest](../screenshotTests/HomeScreenScreenshotTest.kt) runs each parameterized test method across five portrait `mdpi` screen sizes (`320x640`, `360x800`, `412x915`, `600x960`, `800x1280` dp) and compares the captured root node against the approved baselines.

| Test | 320×640 | 360×800 | 412×915 | 600×960 | 800×1280 | What is tested |
|---|---|---|---|---|---|---|
| `homeScreen_shortListSuccess` | [Baseline](../screenshotTests/golden/short_list_success/320x640.png) | [Baseline](../screenshotTests/golden/short_list_success/360x800.png) | [Baseline](../screenshotTests/golden/short_list_success/412x915.png) | [Baseline](../screenshotTests/golden/short_list_success/600x960.png) | [Baseline](../screenshotTests/golden/short_list_success/800x1280.png) | Verifies the populated `HomeScreen` layout when `AllStudentState` contains `StudentFixtures.students` (header, search bar, and `AllStudentSection` student list with dividers). |
| `homeScreen_longListSuccess` | [Baseline](../screenshotTests/golden/long_list_success/320x640.png) | [Baseline](../screenshotTests/golden/long_list_success/360x800.png) | [Baseline](../screenshotTests/golden/long_list_success/412x915.png) | [Baseline](../screenshotTests/golden/long_list_success/600x960.png) | [Baseline](../screenshotTests/golden/long_list_success/800x1280.png) | Verifies the populated `HomeScreen` layout with `StudentFixtures.manyStudents` (24 entries), filling and overflowing the list viewport across all five screen sizes. |
| `homeScreen_loading` | [Baseline](../screenshotTests/golden/loading/320x640.png) | [Baseline](../screenshotTests/golden/loading/360x800.png) | [Baseline](../screenshotTests/golden/loading/412x915.png) | [Baseline](../screenshotTests/golden/loading/600x960.png) | [Baseline](../screenshotTests/golden/loading/800x1280.png) | Verifies the loading state layout (`isLoading = true`) with automatic clock advancement disabled and the progress indicator captured at `500 ms`. |
| `homeScreen_empty` | [Baseline](../screenshotTests/golden/empty/320x640.png) | [Baseline](../screenshotTests/golden/empty/360x800.png) | [Baseline](../screenshotTests/golden/empty/412x915.png) | [Baseline](../screenshotTests/golden/empty/600x960.png) | [Baseline](../screenshotTests/golden/empty/800x1280.png) | Verifies the empty state fallback (`student = emptyList()`) rendering the `"No students found"` message below the header and search bar. |
| `homeScreen_error` | [Baseline](../screenshotTests/golden/error/320x640.png) | [Baseline](../screenshotTests/golden/error/360x800.png) | [Baseline](../screenshotTests/golden/error/412x915.png) | [Baseline](../screenshotTests/golden/error/600x960.png) | [Baseline](../screenshotTests/golden/error/800x1280.png) | Verifies the error state (`error = "Failed to load students"`) rendering the error message and `RETRY` button below the header and search bar. |

### Common visual expectations

Roborazzi enforces root-level pixel comparison within a `0.1%` (`0.001f`) threshold against approved baselines. For manual visual review across all five screen sizes, verify the `Black` screen background, `16 dp` top and horizontal outer padding, the `"Brute."` `31 sp` semi-bold white header, `28 dp` spacing above `BruteSearchbar`, `40 dp` spacing above the state content area, centered loading/empty/error content, and no unintended clipping or overlapping on narrow (`320×640`) or tablet (`600×960`, `800×1280`) layouts.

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
.\gradlew.bat :feature:home:testDebugUnitTest --tests "*HomeRouteIntegrationTest"
.\gradlew.bat :feature:home:testDebugUnitTest --tests "*HomeScreenScrollingTest"
.\gradlew.bat :feature:home:testDebugUnitTest --tests "*HomeViewModelTest"
.\gradlew.bat :feature:home:verifyRoborazziDebug --tests "*HomeScreenScreenshotTest"
.\gradlew.bat :app:testDebugUnitTest --tests "*HomeScreenNavigationTest"
```

## 5. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :feature:home:recordRoborazziDebug --tests "*HomeScreenScreenshotTest"
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 6. Coverage Limitations

The suites omit tapping the `"Brute."` header text, `HomeRoute` default `ViewModel` instantiation, long student names or roll numbers on `HomeScreen`, landscape orientation, enlarged font scales, RTL layouts, and physical device rendering.
