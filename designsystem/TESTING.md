# Design system testing

## Test layout

`:designsystem` is a Kotlin Multiplatform module (`com.android.kotlin.multiplatform.library`):

- **`src/commonTest/kotlin/com/satwik/designsystem/functionalTests/`** — Shared Compose UI functional scenarios (`abstract class ... : UiTestRunner`) defining every behavior test once:
  - [UiTestRunner](src/commonTest/kotlin/com/satwik/designsystem/functionalTests/UiTestRunner.kt)
  - [BruteButtonFunctionalScenarios](src/commonTest/kotlin/com/satwik/designsystem/functionalTests/BruteButtonFunctionalScenarios.kt) (5 tests)
  - [BruteListItemFunctionalScenarios](src/commonTest/kotlin/com/satwik/designsystem/functionalTests/BruteListItemFunctionalScenarios.kt) (2 tests)
  - [BruteSearchViewFunctionalScenarios](src/commonTest/kotlin/com/satwik/designsystem/functionalTests/BruteSearchViewFunctionalScenarios.kt) (4 tests)
  - [BruteSearchbarFunctionalScenarios](src/commonTest/kotlin/com/satwik/designsystem/functionalTests/BruteSearchbarFunctionalScenarios.kt) (4 tests)
- **`src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/`** — Shared screenshot scenarios (`abstract class ... : ScreenshotCapture`) defining every visual test case once:
  - [ScreenshotCapture](src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/ScreenshotCapture.kt)
  - [BruteButtonScreenshotScenarios](src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/BruteButtonScreenshotScenarios.kt) (10 tests)
  - [BruteListItemScreenshotScenarios](src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/BruteListItemScreenshotScenarios.kt) (6 tests)
  - [BruteSearchViewScreenshotScenarios](src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/BruteSearchViewScreenshotScenarios.kt) (8 tests)
  - [BruteSearchbarScreenshotScenarios](src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/BruteSearchbarScreenshotScenarios.kt) (6 tests)
- **`src/androidHostTest/kotlin/com/satwik/designsystem/`** — Thin Android host Robolectric runners grouped by [AndroidFunctionalTestSuite](src/androidHostTest/kotlin/com/satwik/suites/AndroidFunctionalTestSuite.kt) and [AndroidScreenshotTestSuite](src/androidHostTest/kotlin/com/satwik/suites/AndroidScreenshotTestSuite.kt):
  - Functional tests via [AndroidUiTestHelper](src/androidHostTest/kotlin/com/satwik/designsystem/functionalTests/AndroidUiTestHelper.kt): `BruteButtonFunctionalTest`, `BruteListItemFunctionalTest`, `BruteSearchViewFunctionalTest`, `BruteSearchbarFunctionalTest`
  - Screenshot tests via [AndroidScreenshotHelper](src/androidHostTest/kotlin/com/satwik/designsystem/screenshotTests/AndroidScreenshotHelper.kt): `BruteButtonScreenshotTest`, `BruteListItemScreenshotTest`, `BruteSearchViewScreenshotTest`, `BruteSearchbarScreenshotTest`
- **`src/iosTest/kotlin/com/satwik/designsystem/`** — Thin iOS Simulator runners (`runComposeUiTest` + `roborazzi-compose-ios`, requires macOS/Xcode):
  - Functional tests via [IosUiTestHelper](src/iosTest/kotlin/com/satwik/designsystem/functionalTests/IosUiTestHelper.kt): [BruteButtonIosFunctionalTest](src/iosTest/kotlin/com/satwik/designsystem/functionalTests/BruteButtonIosFunctionalTest.kt), [BruteListItemIosFunctionalTest](src/iosTest/kotlin/com/satwik/designsystem/functionalTests/BruteListItemIosFunctionalTest.kt), [BruteSearchViewIosFunctionalTest](src/iosTest/kotlin/com/satwik/designsystem/functionalTests/BruteSearchViewIosFunctionalTest.kt), [BruteSearchbarIosFunctionalTest](src/iosTest/kotlin/com/satwik/designsystem/functionalTests/BruteSearchbarIosFunctionalTest.kt)
  - Screenshot tests via [IosScreenshotHelper](src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/IosScreenshotHelper.kt): [BruteButtonIosScreenshotTest](src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/BruteButtonIosScreenshotTest.kt), [BruteListItemIosScreenshotTest](src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/BruteListItemIosScreenshotTest.kt), [BruteSearchViewIosScreenshotTest](src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/BruteSearchViewIosScreenshotTest.kt), [BruteSearchbarIosScreenshotTest](src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/BruteSearchbarIosScreenshotTest.kt)

See each component's `docs/<component>/README.md` under `src/androidHostTest/kotlin/com/satwik/designsystem/docs/` for individual scenarios.

## Running tests

From the repository root:

```powershell
# Run both Android host suites (exact CI command)
.\gradlew.bat :designsystem:testAndroidHostTest --tests "com.satwik.suites.AndroidFunctionalTestSuite" --tests "com.satwik.suites.AndroidScreenshotTestSuite" -Proborazzi.test.verify=true

# Run only functional tests
.\gradlew.bat :designsystem:testAndroidHostTest --tests "com.satwik.suites.AndroidFunctionalTestSuite"

# Run only screenshot tests
.\gradlew.bat :designsystem:testAndroidHostTest --tests "com.satwik.suites.AndroidScreenshotTestSuite" -Proborazzi.test.verify=true

# Record intentional screenshot baseline updates
.\gradlew.bat :designsystem:testAndroidHostTest --tests "com.satwik.suites.AndroidScreenshotTestSuite" -Proborazzi.test.record=true
```

On macOS (iOS Simulator tests):

```bash
# Run all iOS functional tests
./gradlew :designsystem:iosSimulatorArm64Test --tests "com.satwik.designsystem.functionalTests.*"

# Record initial or updated iOS baselines
./gradlew :designsystem:recordRoborazziIosSimulatorArm64

# Verify iOS screenshots against baselines
./gradlew :designsystem:verifyRoborazziIosSimulatorArm64

# Generate diff images without failing
./gradlew :designsystem:compareRoborazziIosSimulatorArm64
```

## Reports and baselines

Local reports are under `build/reports/` and `build/test-results/` within this module. Golden images are stored separately per platform:
- Android: `src/androidHostTest/kotlin/com/satwik/designsystem/screenshotTests/golden/<component>/`
- iOS: `src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/golden/<component>/` (configured via `roborazzi.outputDir`; generated on macOS)

Review visual differences before intentionally updating baselines; never regenerate baselines merely to hide failures.

## Adding tests

Place shared functional UI scenarios under `src/commonTest/kotlin/com/satwik/designsystem/functionalTests/` and shared screenshot scenarios under `src/commonTest/kotlin/com/satwik/designsystem/screenshotTests/`. Register new Android test classes in [AndroidFunctionalTestSuite](src/androidHostTest/kotlin/com/satwik/suites/AndroidFunctionalTestSuite.kt) or [AndroidScreenshotTestSuite](src/androidHostTest/kotlin/com/satwik/suites/AndroidScreenshotTestSuite.kt), keep component documentation synchronized, and follow the repository's [agent guidelines](../AGENTS.md). Note: Kotlin/Native (`iosTest`) does not support JUnit `@RunWith(Suite::class)`, so iOS tests are discovered directly by `kotlin.test` and filtered by package.
