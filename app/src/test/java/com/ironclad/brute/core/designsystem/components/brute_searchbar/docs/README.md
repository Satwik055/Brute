# BruteSearchbar Tests

**Total tests:** 10 (4 functional, 6 screenshot)

## 1. Functional Tests

[BruteSearchbarFunctionalTest](../BruteSearchbarFunctionalTest.kt) checks placeholder visibility and counts calls to `onClick` after Compose becomes idle. Because `BruteSearchbar` disables the underlying `TextField`, clicks are dispatched via touch input (`performTouchInput { click() }`).

| Test | Expected behaviour |
|---|---|
| Hint rendering | Displays `"Search"` placeholder text. |
| Initial rendering | No callback fires. |
| Single click | One callback fires. |
| Repeated clicks | Three clicks trigger three callbacks. |

## 2. Screenshot Tests

[BruteSearchbarScreenshotTest](../BruteSearchbarScreenshotTest.kt) captures the `BruteSearchbar` node at 360 dp and 200 dp widths.

| Scenario | 360 dp | 200 dp | Expected visual behaviour |
|---|---|---|---|
| Default hint | [Baseline](../../../../../../../../../screenshots/components/searchbar/360dp_default.png) | [Baseline](../../../../../../../../../screenshots/components/searchbar/200dp_default.png) | `"Search"` fits on one line with normal padding. |
| Long hint | [Baseline](../../../../../../../../../screenshots/components/searchbar/360dp_long_hint.png) | [Baseline](../../../../../../../../../screenshots/components/searchbar/200dp_long_hint.png) | Placeholder stays on a single line and truncates with an ellipsis at both widths. |
| Empty hint | [Baseline](../../../../../../../../../screenshots/components/searchbar/360dp_empty_hint.png) | [Baseline](../../../../../../../../../screenshots/components/searchbar/200dp_empty_hint.png) | Displays `"-/-"` placeholder on one line with normal padding. |

### Common visual expectations

Placeholder text stays on a single line (`Hint` color) on the `onSurface` disabled container with `1 dp` corner rounding and Material 3's disabled bottom indicator. Roborazzi compares images against approved baselines; check for unintended clipping, multi-line wrapping, or overflow.

## 3. Test Environment

| Configuration | Value |
|---|---|
| Test framework | Robolectric + Compose UI Test |
| Screenshot framework | Roborazzi |
| Android API | 34 |
| Screen size | 412 × 915 dp |
| Density | mdpi |
| Orientation | Portrait |
| Theme | BruteTheme |
| Graphics mode | Native |
| Screenshot tolerance | 0.1% (`0.001f`) |

## 4. Running Tests

From the project root in PowerShell, run the functional suite and then verify screenshots:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*BruteSearchbarFunctionalTest"
.\gradlew.bat :app:verifyRoborazziDebug --tests "*BruteSearchbarScreenshotTest"
```

## 5. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :app:recordRoborazziDebug --tests "*BruteSearchbarScreenshotTest"
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 6. Coverage Limitations

The suites omit non-editable input assertions, enlarged font scales, RTL layouts, navigation wiring, and device-specific rendering.
