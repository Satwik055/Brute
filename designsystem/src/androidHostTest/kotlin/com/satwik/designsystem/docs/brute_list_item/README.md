# BruteListItem Tests

**Total tests:** 8 (2 functional, 6 screenshot)

## 1. Functional Tests

[BruteListItemFunctionalScenarios](../../../../../../../commonTest/kotlin/com/satwik/designsystem/functionalTests/BruteListItemFunctionalScenarios.kt) (run via [BruteListItemFunctionalTest](../../functionalTests/BruteListItemFunctionalTest.kt) on Android) invokes the row's Compose click action and counts calls to `onClick` after Compose becomes idle.

| Test | Expected behaviour |
|---|---|
| Single click | One callback fires. |
| Repeated clicks | Three clicks trigger three callbacks. |

## 2. Screenshot Tests

[BruteListItemScreenshotTest](../../screenshotTests/BruteListItemScreenshotTest.kt) captures the full row, including padding. Each scenario runs at two row widths on the same device.

| Content | 360 dp | 200 dp | Expected visual behaviour |
|---|---|---|---|
| Default | [Baseline](../../screenshotTests/golden/brute_list_item/360dp_default.png) | [Baseline](../../screenshotTests/golden/brute_list_item/200dp_default.png) | Each field fits on one line with no truncation. |
| Long name and roll | [Baseline](../../screenshotTests/golden/brute_list_item/360dp_long_name_and_roll.png) | [Baseline](../../screenshotTests/golden/brute_list_item/200dp_long_name_and_roll.png) | Each field stays on a single line and truncates with an ellipsis when it exceeds the row width. |
| Empty name and roll | [Baseline](../../screenshotTests/golden/brute_list_item/360dp_empty_name_and_roll.png) | [Baseline](../../screenshotTests/golden/brute_list_item/200dp_empty_name_and_roll.png) | Both name and roll display `"-/-"` with normal typography and padding. |

### Common visual expectations

At both 360 dp and 200 dp, the name and roll are capped at one line with trailing ellipsis when overflowing. Check that neither field wraps onto a second line or clips abruptly without an ellipsis.

Review white text on the production `onSurface` background, a 16 sp medium name above a 10 sp roll, 2 dp spacing and 16 dp horizontal / 12 dp vertical padding. Check for clipping and overlap. Roborazzi compares images against approved baselines. These measurements are visual review criteria.

## 3. Test Environment

Functional test scenarios live in `commonTest` (`UiTestRunner`) and run via Robolectric on Android host (`androidHostTest`) and `runComposeUiTest` on iOS Simulator (`iosTest`) with `BruteTheme`. Screenshots use Robolectric API 34, native graphics, a 412 × 915 dp portrait device at mdpi and a Roborazzi change threshold of 0.001 (0.1%).

## 4. Running Tests

From the project root in PowerShell, run the functional suite and then verify screenshots.

```powershell
.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteListItemFunctionalTest"
.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteListItemScreenshotTest" -Proborazzi.test.verify=true
```

## 5. Baseline Update Policy

Only record intentional visual changes.

```powershell
.\gradlew.bat :designsystem:testAndroidHostTest --tests "*BruteListItemScreenshotTest" -Proborazzi.test.record=true
```

Review every changed PNG against the expectations above, resolve unexpected differences and rerun verification before committing.

## 6. Coverage Limitations

The suites omit parent-level null handling, navigation, dividers, RTL layouts, enlarged font scales and device-specific rendering.
