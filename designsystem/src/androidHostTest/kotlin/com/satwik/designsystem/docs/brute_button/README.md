# BruteButton Tests

**Total tests:** 15 (5 functional, 10 screenshot)

## 1. Functional Tests

| Test | Expected behaviour |
|---|---|
| Initial rendering | Callback is not invoked automatically. |
| Single click | Callback is invoked exactly once. |
| Multiple clicks | Three clicks invoke the callback exactly three times. |
| Click with icon | Button remains clickable when an icon is supplied. |
| Label rendering | The supplied text is displayed correctly. |

## 2. Screenshot Tests

[BruteButtonScreenshotTest](../../screenshotTests/BruteButtonScreenshotTest.kt) captures the labeled button node at 360 dp and 200 dp widths.

| Scenario | 360 dp | 200 dp | Expected visual behaviour |
|---|---|---|---|
| Default button with icon | [Baseline](../../screenshotTests/golden/brute_button/with_icon/360dp_default.png) | [Baseline](../../screenshotTests/golden/brute_button/with_icon/200dp_narrow.png) | Label and icon remain correctly aligned. |
| Long label with icon | [Baseline](../../screenshotTests/golden/brute_button/with_icon/360dp_long_text.png) | [Baseline](../../screenshotTests/golden/brute_button/with_icon/200dp_narrow_long_text.png) | Fits at 360 dp without overflowing; truncates with an ellipsis at 200 dp while preserving the icon. |
| Default button without icon | [Baseline](../../screenshotTests/golden/brute_button/without_icon/360dp_without_icon.png) | [Baseline](../../screenshotTests/golden/brute_button/without_icon/200dp_narrow_without_icon.png) | Label is centred without unnecessary icon spacing. |
| Long label without icon | [Baseline](../../screenshotTests/golden/brute_button/without_icon/360dp_long_text_without_icon.png) | [Baseline](../../screenshotTests/golden/brute_button/without_icon/200dp_narrow_long_text_without_icon.png) | Fits at 360 dp without overflowing; truncates with an ellipsis at 200 dp. |
| Empty label without icon | [Baseline](../../screenshotTests/golden/brute_button/without_icon/360dp_empty_without_icon.png) | [Baseline](../../screenshotTests/golden/brute_button/without_icon/200dp_narrow_empty_without_icon.png) | Displays `"-/-"` centred without unnecessary icon spacing. |

### Common visual expectations

- Consistent button height of 55 dp.
- Single-line text.
- Correct vertical alignment.
- No clipping or unintended overflow.

## 3. Test Environment

| Configuration | Value |
|---|---|
| Functional test framework | Shared `commonTest` scenarios (`UiTestRunner`) run via Robolectric (Android) / `runComposeUiTest` (iOS) |
| Screenshot framework | Roborazzi + Robolectric (Android host test) |
| Android API | 34 |
| Screen size | 412 × 915 dp |
| Density | mdpi |
| Orientation | Portrait |
| Theme | BruteTheme |
| Graphics mode | Native |
| Screenshot tolerance | 0.1% |

## 4. Running Tests

**Functional tests**

`.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteButtonFunctionalTest"`

**Screenshot verification**

`.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteButtonScreenshotTest" -Proborazzi.test.verify=true`

## 5. Baseline Update Policy

Regenerate screenshot baselines only for intentional visual changes. Review all modified images before committing and rerun screenshot verification.