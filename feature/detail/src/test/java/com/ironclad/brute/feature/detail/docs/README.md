# DetailsScreen Tests

**Total tests:** 34 (4 integration, 5 ViewModel, 25 screenshot)

## 1. Functional & Unit Tests

### Route Integration Tests

[DetailRouteIntegrationTest](../integrationTests/DetailRouteIntegrationTest.kt) hosts `DetailRoute` with an injected `DetailScreenViewModel` backed by [FakeStudentRepository](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt) and [FakeAnalyticsTracker](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeAnalyticsTracker.kt).

| Test | What is tested |
|---|---|
| `fetchingStudent_displaysStudentDetailsOnScreen` | Verifies `DetailRoute` triggers `getStudentById(id)` via `LaunchedEffect` and renders the student's uppercase name and roll number. |
| `fetchingStudent_onFailure_displaysError` | Configures `FakeStudentRepository` to throw `"Network error"` and verifies the mapped fallback error message (`"Something went wrong. Please try again."`) is displayed. |
| `fetchingStudent_displaysLoadingIndicator` | Configures `delayMillis = 60_000L` on `FakeStudentRepository` and verifies `detail_loading_indicator` is displayed while loading. |
| `clickingRetryButton_afterFailure_displaysStudentDetails` | Simulates an initial failure, clears the exception, clicks `detail_retry_button`, and verifies student details are displayed. |

### ViewModel Tests

[DetailScreenViewModelTest](../unitTests/DetailScreenViewModelTest.kt) tests [DetailScreenViewModel](../../../../../../../main/java/com/ironclad/brute/feature/detail/DetailScreenViewModel.kt) against [FakeStudentRepository](../../../../../../../../../../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt) using `StandardTestDispatcher`.

| Test | What is tested |
|---|---|
| `getStudentById_onSuccess_updatesStudentState` | Populates `FakeStudentRepository` with `StudentFixtures.normalDetailStudent`, calls `getStudentById`, and verifies `student` matches with `isLoading = false`, an empty `error`, and no recorded exceptions in `FakeCrashReporter`. |
| `getStudentById_onFailure_updatesErrorState` | Configures `FakeStudentRepository` to throw `"Network error"` and verifies `error == "Something went wrong. Please try again."`, `isLoading = false`, `student == null`, and `FakeCrashReporter` records the exception. |
| `getStudentById_onNullMessageException_usesFallbackError` | Configures `FakeStudentRepository` to throw `Exception()` and verifies the fallback error `"Something went wrong. Please try again."` is set. |
| `getStudentById_setsLoadingState` | Configures `delayMillis = 1000` on `FakeStudentRepository`, runs pending work via `runCurrent()`, and verifies `isLoading` is `true` before completion. |
| `retry_afterFailure_fetchesStudentAndClearsError` | Simulates an initial failure, clears the exception, calls `retry()`, and verifies `detailScreenState` updates with the student and clears `error`. |

## 2. Screenshot Tests

[DetailsScreenScreenshotTest](../screenshotTests/DetailsScreenScreenshotTest.kt) runs each parameterized test method across five portrait `mdpi` screen sizes (`320x640`, `360x800`, `412x915`, `600x960`, `800x1280` dp) and compares the captured root node against the approved baselines.

| Test | 320×640 | 360×800 | 412×915 | 600×960 | 800×1280 | What is tested |
|---|---|---|---|---|---|---|
| `detailScreen_shortContentSuccess` | [Baseline](../screenshotTests/golden/short_content_success/320x640.png) | [Baseline](../screenshotTests/golden/short_content_success/360x800.png) | [Baseline](../screenshotTests/golden/short_content_success/412x915.png) | [Baseline](../screenshotTests/golden/short_content_success/600x960.png) | [Baseline](../screenshotTests/golden/short_content_success/800x1280.png) | Verifies `DetailScreen` with `StudentFixtures.shortDetailStudent` (minimal-length values across all 14 fields), ensuring the header, divider, and three detail groups render cleanly. |
| `detailScreen_normalContentSuccess` | [Baseline](../screenshotTests/golden/normal_content_success/320x640.png) | [Baseline](../screenshotTests/golden/normal_content_success/360x800.png) | [Baseline](../screenshotTests/golden/normal_content_success/412x915.png) | [Baseline](../screenshotTests/golden/normal_content_success/600x960.png) | [Baseline](../screenshotTests/golden/normal_content_success/800x1280.png) | Verifies `DetailScreen` with `StudentFixtures.normalDetailStudent` (typical-length student values) across all five screen sizes. |
| `detailScreen_longContentSuccess` | [Baseline](../screenshotTests/golden/long_content_success/320x640.png) | [Baseline](../screenshotTests/golden/long_content_success/360x800.png) | [Baseline](../screenshotTests/golden/long_content_success/412x915.png) | [Baseline](../screenshotTests/golden/long_content_success/600x960.png) | [Baseline](../screenshotTests/golden/long_content_success/800x1280.png) | Verifies `DetailScreen` with `StudentFixtures.longDetailStudent` (very long student details), exposing multi-line text wrapping across all five screen sizes. |
| `detailScreen_loading` | [Baseline](../screenshotTests/golden/loading/320x640.png) | [Baseline](../screenshotTests/golden/loading/360x800.png) | [Baseline](../screenshotTests/golden/loading/412x915.png) | [Baseline](../screenshotTests/golden/loading/600x960.png) | [Baseline](../screenshotTests/golden/loading/800x1280.png) | Verifies the loading state layout (`isLoading = true`) with automatic clock advancement disabled and the progress indicator captured at `500 ms`. |
| `detailScreen_error` | [Baseline](../screenshotTests/golden/error/320x640.png) | [Baseline](../screenshotTests/golden/error/360x800.png) | [Baseline](../screenshotTests/golden/error/412x915.png) | [Baseline](../screenshotTests/golden/error/600x960.png) | [Baseline](../screenshotTests/golden/error/800x1280.png) | Verifies the error state (`error = "Failed to load student details"`) rendering the error text and `RETRY` button inside the `DetailScreen` container. |

### Common visual expectations

Roborazzi enforces root-level pixel comparison within a `0.1%` (`0.001f`) threshold against approved baselines. For manual visual review across all five screen sizes, verify the `Black` screen background, `16 dp` outer padding, the uppercase `headlineLarge` student name above the white hairline `HorizontalDivider`, `50 dp` vertical spacing between the three metadata groups (`4 dp` item spacing within each group), centered loading indicator, and readable red error text.

## 3. Test Environment

| Configuration | Value |
|---|---|
| Route integration | `RobolectricTestRunner`, Compose UI Test, `FakeStudentRepository`, API 34, `BruteTheme` |
| ViewModel unit tests | JUnit 4, `kotlinx-coroutines-test` (`StandardTestDispatcher`), `FakeStudentRepository` |
| Screenshot framework | `ParameterizedRobolectricTestRunner`, Roborazzi, Native graphics |
| Screenshot viewport | `320×640`, `360×800`, `412×915`, `600×960`, `800×1280` dp, portrait `mdpi` |
| Screenshot tolerance | 0.1% (`0.001f`) |
| Loading clock | `mainClock.autoAdvance = false`, advanced `500 ms` |

## 4. Running Tests

From the project root in PowerShell:

```powershell
.\gradlew.bat :feature:detail:testDebugUnitTest --tests "*DetailRouteIntegrationTest"
.\gradlew.bat :feature:detail:testDebugUnitTest --tests "*DetailScreenViewModelTest"
.\gradlew.bat :feature:detail:verifyRoborazziDebug --tests "*DetailsScreenScreenshotTest"
```

## 5. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :feature:detail:recordRoborazziDebug --tests "*DetailsScreenScreenshotTest"
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 6. Coverage Limitations

The suites omit `student == null` empty-state rendering, nullable field rendering (`null` values), `DetailRoute` default `ViewModel` instantiation, landscape orientation, enlarged font scales, RTL layouts, and physical device rendering.
