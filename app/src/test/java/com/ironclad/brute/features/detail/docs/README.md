# DetailsScreen Tests

**Total tests:** 25 (25 screenshot)

## 1. Screenshot Tests

[DetailsScreenScreenshotTest](../screenshotTests/DetailsScreenScreenshotTest.kt) runs each parameterized test method across five portrait `mdpi` screen sizes (`320x640`, `360x800`, `412x915`, `600x960`, `800x1280` dp) and compares the captured root node against the approved baselines.

| Test | 320×640 | 360×800 | 412×915 | 600×960 | 800×1280 | What is tested |
|---|---|---|---|---|---|---|
| `detailScreen_shortContentSuccess` | [Baseline](../screenshotTests/golden/short_content_success/320x640.png) | [Baseline](../screenshotTests/golden/short_content_success/360x800.png) | [Baseline](../screenshotTests/golden/short_content_success/412x915.png) | [Baseline](../screenshotTests/golden/short_content_success/600x960.png) | [Baseline](../screenshotTests/golden/short_content_success/800x1280.png) | Verifies `DetailScreen` with `StudentFixtures.shortDetailStudent` (minimal-length values across all 14 fields), ensuring the header, divider, three detail groups, and bottom `"Portal"` button render cleanly without excess collapse. |
| `detailScreen_normalContentSuccess` | [Baseline](../screenshotTests/golden/normal_content_success/320x640.png) | [Baseline](../screenshotTests/golden/normal_content_success/360x800.png) | [Baseline](../screenshotTests/golden/normal_content_success/412x915.png) | [Baseline](../screenshotTests/golden/normal_content_success/600x960.png) | [Baseline](../screenshotTests/golden/normal_content_success/800x1280.png) | Verifies `DetailScreen` with `StudentFixtures.normalDetailStudent` (typical-length student values) across all five screen sizes. |
| `detailScreen_longContentSuccess` | [Baseline](../screenshotTests/golden/long_content_success/320x640.png) | [Baseline](../screenshotTests/golden/long_content_success/360x800.png) | [Baseline](../screenshotTests/golden/long_content_success/412x915.png) | [Baseline](../screenshotTests/golden/long_content_success/600x960.png) | [Baseline](../screenshotTests/golden/long_content_success/800x1280.png) | Verifies `DetailScreen` with `StudentFixtures.longDetailStudent` (very long student details), exposing multi-line text wrapping and potential vertical crowding or clipping of the bottom `"Portal"` button on smaller screens. |
| `detailScreen_loading` | [Baseline](../screenshotTests/golden/loading/320x640.png) | [Baseline](../screenshotTests/golden/loading/360x800.png) | [Baseline](../screenshotTests/golden/loading/412x915.png) | [Baseline](../screenshotTests/golden/loading/600x960.png) | [Baseline](../screenshotTests/golden/loading/800x1280.png) | Verifies the loading state layout (`isLoading = true`) with automatic clock advancement disabled and the progress indicator captured at `500 ms`. |
| `detailScreen_error` | [Baseline](../screenshotTests/golden/error/320x640.png) | [Baseline](../screenshotTests/golden/error/360x800.png) | [Baseline](../screenshotTests/golden/error/412x915.png) | [Baseline](../screenshotTests/golden/error/600x960.png) | [Baseline](../screenshotTests/golden/error/800x1280.png) | Verifies the error state (`error = "Failed to load student details"`) rendering the error text inside the `DetailScreen` container. |

### Common visual expectations

Roborazzi enforces root-level pixel comparison within a `0.1%` (`0.001f`) threshold against approved baselines. For manual visual review across all five screen sizes, verify `16 dp` outer padding, the uppercase `headlineLarge` student name above the white hairline `Divider`, `50 dp` vertical spacing between the three metadata groups (`4 dp` item spacing within each group), `BruteButton("Portal")` anchored at the bottom without overlapping or clipping, centered loading indicator, and readable red error text.

## 2. Test Environment

| Configuration | Value |
|---|---|
| Test framework | `ParameterizedRobolectricTestRunner` + Compose UI Test |
| Screenshot framework | Roborazzi |
| Android API | 34 |
| Screen sizes | 320×640, 360×800, 412×915, 600×960, 800×1280 dp |
| Density | mdpi |
| Orientation | Portrait |
| Theme | BruteTheme |
| Graphics mode | Native |
| Screenshot tolerance | 0.1% (`0.001f`) |
| Loading clock | `mainClock.autoAdvance = false`, advanced `500 ms` |

## 3. Running Tests

From the project root in PowerShell, verify `DetailsScreen` screenshots:

```powershell
.\gradlew.bat :app:verifyRoborazziDebug --tests "*DetailsScreenScreenshotTest"
```

## 4. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :app:recordRoborazziDebug --tests "*DetailsScreenScreenshotTest"
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 5. Coverage Limitations

The suite omits functional/navigation tests (clicking `BruteButton("Portal")` to navigate to `ScreenPortal`), `DetailRoute` / `DetailScreenViewModel` data fetching (`getStudentById`), `student == null` empty-state rendering, nullable field rendering (`null` values), landscape orientation, enlarged font scales, RTL layouts, and physical device rendering.
