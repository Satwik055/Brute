# Application testing

## Test suites

The JUnit 4 suite in `com.ironclad.brute.suite` groups local tests in `:app`:

| Suite | Responsibility |
|---|---|
| [ScreenshotTestSuite](src/test/java/com/ironclad/brute/suite/ScreenshotTestSuite.kt) | Screen-level visual regression using Roborazzi |

`ScreenshotTestSuite` currently registers:
- [HomeScreenScreenshotTest](src/test/java/com/ironclad/brute/features/home/screenshotTests/HomeScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [HomeScreen tests](src/test/java/com/ironclad/brute/features/home/docs/README.md).
- [DetailsScreenScreenshotTest](src/test/java/com/ironclad/brute/features/detail/screenshotTests/DetailsScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [DetailsScreen tests](src/test/java/com/ironclad/brute/features/detail/docs/README.md).

The module also includes a template instrumented test at [ExampleInstrumentedTest](src/androidTest/java/com/ironclad/brute/ExampleInstrumentedTest.kt). Local tests do not yet exist for `SearchScreen`, `SakshamPortalScreen`, or ViewModels.

## Running tests

From the repository root, to run the registered screenshot suite as CI does:

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.ScreenshotTestSuite' -Proborazzi.test.verify=true
```

To run all `:app` unit and screenshot verification tests directly:

```sh
./gradlew :app:verifyRoborazziDebug
```

To run instrumented tests on a connected device or emulator:

```sh
./gradlew :app:connectedDebugAndroidTest
```

## Reports and baselines

Local reports are under `build/reports/` and `build/test-results/` within this module. CI executes the `ScreenshotTestSuite` command above and uploads these together as `app-test-reports`, along with available actual/comparison images as `app-screenshot-differences`, retained for 14 days. See [CI strategy](../docs/ci.md).

Golden images are stored alongside each feature's screenshot tests under `src/test/java/com/ironclad/brute/features/<feature>/screenshotTests/golden/`. Review visual differences before intentionally updating baselines with `./gradlew :app:recordRoborazziDebug`; never regenerate baselines merely to hide failures.

## Adding tests

Place screen-level test documentation in `docs/README.md` alongside each feature's test files, register new test classes in the appropriate suite under `src/test/java/com/ironclad/brute/suite/`, and follow the repository's [agent guidelines](../AGENTS.md).
