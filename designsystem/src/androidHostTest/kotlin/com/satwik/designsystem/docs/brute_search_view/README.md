# BruteSearchView Tests

**Total tests:** 12 (4 functional, 8 screenshot)

## 1. Functional Tests

[BruteSearchViewFunctionalScenarios](../../../../../../../commonTest/kotlin/com/satwik/designsystem/functionalTests/BruteSearchViewFunctionalScenarios.kt) (run via [BruteSearchViewFunctionalTest](../../functionalTests/BruteSearchViewFunctionalTest.kt) on Android) verifies placeholder visibility, initial value rendering without spurious callbacks, and focus requests driven by `autoFocus`.

| Test | Expected behaviour |
|---|---|
| Hint rendering | Displays `"Search students"` placeholder when `value` is empty. |
| Initial value | Displays `"Aarav"` without invoking `onValueChange` during initial composition. |
| Auto-focus enabled | Setting `autoFocus = true` focuses the text field after composition. |
| Auto-focus disabled | Setting `autoFocus = false` leaves the text field unfocused. |

## 2. Screenshot Tests

[BruteSearchViewScreenshotTest](../../screenshotTests/BruteSearchViewScreenshotTest.kt) captures `BruteSearchView` in an unfocused state (`autoFocus = false`) on a `Black` background at `360 dp` and `200 dp` widths.

| Scenario | 360 dp | 200 dp | Expected visual behaviour |
|---|---|---|---|
| Default hint | [Baseline](../../screenshotTests/golden/brute_search_view/360dp_default_hint.png) | [Baseline](../../screenshotTests/golden/brute_search_view/200dp_default_hint.png) | `"Search students"` placeholder fits on one line above the white indicator line. |
| Default value | [Baseline](../../screenshotTests/golden/brute_search_view/360dp_default_value.png) | [Baseline](../../screenshotTests/golden/brute_search_view/200dp_default_value.png) | `"Aarav Sharma"` renders in white `16 sp` text with the placeholder hidden. |
| Long value | [Baseline](../../screenshotTests/golden/brute_search_view/360dp_long_value.png) | [Baseline](../../screenshotTests/golden/brute_search_view/200dp_long_value.png) | Text stays on a single horizontal line (`singleLine = true`) and clips at the field boundary without wrapping. |
| Long hint | [Baseline](../../screenshotTests/golden/brute_search_view/360dp_long_hint.png) | [Baseline](../../screenshotTests/golden/brute_search_view/200dp_long_hint.png) | Placeholder stays on a single line and truncates with an ellipsis at both widths. |

### Common visual expectations

Transparent container over a `Black` background, white `16 sp` typed text, `Hint`-colored placeholder text, and a white bottom indicator line. Roborazzi compares rendered images against approved baselines; check for unintended clipping of short values, indicator misalignment, or unexpected vertical expansion.

## 3. Test Environment

| Configuration | Value |
|---|---|
| Functional test framework | Shared `commonTest` scenarios (`UiTestRunner`) run via Robolectric (Android) / `runComposeUiTest` (iOS) |
| Screenshot framework | Roborazzi + Robolectric |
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
.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteSearchViewFunctionalTest"
.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteSearchViewScreenshotTest" -Proborazzi.test.verify=true
```

## 5. Baseline Update Policy

Only record intentional visual changes:

```powershell
.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteSearchViewScreenshotTest" -Proborazzi.test.record=true
```

Review every changed PNG against the expectations above, resolve unexpected differences, and rerun verification before committing.

## 6. Coverage Limitations

The suites omit `autoFocus = true` visual states, empty hint rendering, live text entry and clearing, single-line Enter handling, IME action callbacks, enlarged font scales, RTL layouts, and device-specific rendering.
