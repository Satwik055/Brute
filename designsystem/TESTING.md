# Design system testing

## Test suites

The JUnit 4 suites in `com.satwik.suites` group local tests by purpose.

| Suite | Responsibility |
|---|---|
| [FunctionalTestSuite](src/test/java/com/satwik/suites/FunctionalTestSuite.kt) | Component behavior and interactions |
| [ScreenshotTestSuite](src/test/java/com/satwik/suites/ScreenshotTestSuite.kt) | Visual regression using Roborazzi |

Both suites currently register tests for BruteButton, BruteListItem, BruteSearchView and BruteSearchbar. Divider tests are not explicitly registered in these suites. See the component-level documentation under `src/test/java/com/satwik/designsystem/` for individual scenarios.

## Running tests

From the repository root:

```sh
./gradlew :designsystem:testDebugUnitTest --tests 'com.satwik.suites.FunctionalTestSuite'
./gradlew :designsystem:testDebugUnitTest --tests 'com.satwik.suites.ScreenshotTestSuite' -Proborazzi.test.verify=true
```

To run both suites together, as CI currently does:

```sh
./gradlew :designsystem:testDebugUnitTest --tests 'com.satwik.suites.FunctionalTestSuite' --tests 'com.satwik.suites.ScreenshotTestSuite' -Proborazzi.test.verify=true
```

A composite `DesignSystemTestSuite` is a proposed convenience for local execution; it is not present on the documented branch. If introduced, avoid running it alongside its child suites in the same invocation to prevent duplicate execution.

## Reports and baselines

Local reports are under `build/reports/` and `build/test-results/` within this module. CI uploads these together as `designsystem-test-reports`, and available actual/comparison images as `designsystem-screenshot-differences`, retained for 14 days. See [CI strategy](../docs/ci.md).

Golden images are stored alongside each component's screenshot tests under `src/test/java/com/satwik/designsystem/<component>/screenshotTests/golden/`. Review visual differences before intentionally updating baselines; never regenerate baselines merely to hide failures.

## Adding tests

Register new test classes in the relevant suite, keep component documentation synchronized, and use explicit suite filtering when selective execution is needed. Follow the repository's [agent guidelines](../AGENTS.md).
