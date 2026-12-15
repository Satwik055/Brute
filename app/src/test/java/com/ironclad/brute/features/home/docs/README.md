# HomeScreen Tests

**Total tests:** 25 (25 screenshot)

## 1. Screenshot Tests

[HomeScreenScreenshotTest](../HomeScreenScreenshotTest.kt) runs each parameterized test method across five portrait `mdpi` screen sizes (`320x640`, `360x800`, `412x915`, `600x960`, `800x1280` dp) and compares the captured root node against the approved baselines.

| Test | 320×640 | 360×800 | 412×915 | 600×960 | 800×1280 | What is tested |
|---|---|---|---|---|---|---|
| `homeScreen_shortListSuccess` | [Baseline](../../../../../../../golden/screens/home/short_list_success/320x640.png) | [Baseline](../../../../../../../golden/screens/home/short_list_success/360x800.png) | [Baseline](../../../../../../../golden/screens/home/short_list_success/412x915.png) | [Baseline](../../../../../../../golden/screens/home/short_list_success/600x960.png) | [Baseline](../../../../../../../golden/screens/home/short_list_success/800x1280.png) | Verifies the populated `HomeScreen` layout when `AllStudentState` contains `StudentFixtures.students` (header, search bar, and `AllStudentSection` student list with dividers). |
| `homeScreen_longListSuccess` | [Baseline](../../../../../../../golden/screens/home/long_list_success/320x640.png) | [Baseline](../../../../../../../golden/screens/home/long_list_success/360x800.png) | [Baseline](../../../../../../../golden/screens/home/long_list_success/412x915.png) | [Baseline](../../../../../../../golden/screens/home/long_list_success/600x960.png) | [Baseline](../../../../../../../golden/screens/home/long_list_success/800x1280.png) | Verifies the populated `HomeScreen` layout with `StudentFixtures.manyStudents` (24 entries), filling and overflowing the list viewport across all five screen sizes. |
| `homeScreen_loading` | [Baseline](../../../../../../../golden/screens/home/loading/320x640.png) | [Baseline](../../../../../../../golden/screens/home/loading/360x800.png) | [Baseline](../../../../../../../golden/screens/home/loading/412x915.png) | [Baseline](../../../../../../../golden/screens/home/loading/600x960.png) | [Baseline](../../../../../../../golden/screens/home/loading/800x1280.png) | Verifies the loading state layout (`isLoading = true`) with automatic clock advancement disabled and the progress indicator captured at `500 ms`. |
| `homeScreen_empty` | [Baseline](../../../../../../../golden/screens/home/empty/320x640.png) | [Baseline](../../../../../../../golden/screens/home/empty/360x800.png) | [Baseline](../../../../../../../golden/screens/home/empty/412x915.png) | [Baseline](../../../../../../../golden/screens/home/empty/600x960.png) | [Baseline](../../../../../../../golden/screens/home/empty/800x1280.png) | Verifies the empty state fallback (`student = emptyList()`) rendering the `"No students found"` message below the header and search bar. |
| `homeScreen_error` | [Baseline](../../../../../../../golden/screens/home/error/320x640.png) | [Baseline](../../../../../../../golden/screens/home/error/360x800.png) | [Baseline](../../../../../../../golden/screens/home/error/412x915.png) | [Baseline](../../../../../../../golden/screens/home/error/600x960.png) | [Baseline](../../../../../../../golden/screens/home/error/800x1280.png) | Verifies the error state (`error = "Failed to load students"`) rendering the error message below the header and search bar. |

### Common visual expectations

Roborazzi enforces root-level pixel comparison within a `0.1%` (`0.001f`) threshold against approved baselines. For manual visual review across all five screen sizes, verify `16 dp` top and horizontal outer padding, the `"Brute."` `31 sp` semi-bold white header, `28 dp` spacing above `BruteSearchbar`, `40 dp` spacing above the state content area, centered loading/empty/error content, and no unintended clipping or overlapping on narrow (`320×640`) or tablet (`600×960`, `800×1280`) layouts.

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

From the project root in PowerShell, verify `HomeScreen` screenshots:

```powershell
.\gradlew.bat :app:verifyRoborazziDebug --tests "*HomeScreenScreenshotTest"
```

## 4. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :app:recordRoborazziDebug --tests "*HomeScreenScreenshotTest"
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 5. Coverage Limitations

The suite omits functional/navigation tests (tapping `"Brute."`, `BruteSearchbar`, or student rows), `HomeRoute` / `HomeViewModel` state loading, interactive scrolling assertions, long student names or roll numbers, landscape orientation, enlarged font scales, RTL layouts, and physical device rendering.
