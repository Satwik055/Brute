# Application testing

## Test suites

The JUnit 4 suite in `com.ironclad.brute.suite` groups local tests in `:app`:

| Suite | Responsibility |
|---|---|
| [FunctionalTestSuite](src/test/java/com/ironclad/brute/suite/FunctionalTestSuite.kt) | Route integration, navigation, scrolling, ViewModel, and repository integration tests |
| [ScreenshotTestSuite](src/test/java/com/ironclad/brute/suite/ScreenshotTestSuite.kt) | Screen-level visual regression using Roborazzi |

`ScreenshotTestSuite` currently registers:
- [HomeScreenScreenshotTest](src/test/java/com/ironclad/brute/features/home/screenshotTests/HomeScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [HomeScreen tests](src/test/java/com/ironclad/brute/features/home/docs/README.md).
- [DetailsScreenScreenshotTest](src/test/java/com/ironclad/brute/features/detail/screenshotTests/DetailsScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [DetailsScreen tests](src/test/java/com/ironclad/brute/features/detail/docs/README.md).
- [SearchScreenScreenshotTest](src/test/java/com/ironclad/brute/features/search/screenshotTests/SearchScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [SearchScreen tests](src/test/java/com/ironclad/brute/features/search/docs/README.md).

`FunctionalTestSuite` currently registers:
- `HomeScreen`: [HomeRouteIntegrationTest](src/test/java/com/ironclad/brute/features/home/functionalTests/HomeRouteIntegrationTest.kt), [HomeScreenNavigationTest](src/test/java/com/ironclad/brute/features/home/functionalTests/HomeScreenNavigationTest.kt), [HomeScreenScrollingTest](src/test/java/com/ironclad/brute/features/home/functionalTests/HomeScreenScrollingTest.kt), [HomeViewModelTest](src/test/java/com/ironclad/brute/features/home/functionalTests/HomeViewModelTest.kt).
- `DetailsScreen`: [DetailRouteIntegrationTest](src/test/java/com/ironclad/brute/features/detail/functionalTests/DetailRouteIntegrationTest.kt), [DetailScreenViewModelTest](src/test/java/com/ironclad/brute/features/detail/functionalTests/DetailScreenViewModelTest.kt).
- `SearchScreen`: [SearchRouteIntegrationTest](src/test/java/com/ironclad/brute/features/search/functionalTests/SearchRouteIntegrationTest.kt), [SearchScreenNavigationTest](src/test/java/com/ironclad/brute/features/search/functionalTests/SearchScreenNavigationTest.kt), [SearchScreenScrollingTest](src/test/java/com/ironclad/brute/features/search/functionalTests/SearchScreenScrollingTest.kt), [SearchScreenViewModelTest](src/test/java/com/ironclad/brute/features/search/functionalTests/SearchScreenViewModelTest.kt).
- `Data`: [StudentRepositoryIntegrationTest](src/test/java/com/ironclad/brute/data/StudentRepositoryIntegrationTest.kt) (4 `MockWebServer` tests using [JsonFixtureLoader](src/test/java/com/ironclad/brute/fixture/JsonFixtureLoader.kt) and JSON fixtures under `src/test/resources/fixtures/students/`). See [StudentRepository tests](src/test/java/com/ironclad/brute/data/docs/README.md).

All ViewModel and route tests use [FakeStudentRepository](src/test/java/com/ironclad/brute/fake/FakeStudentRepository.kt).

The module also includes a template instrumented test at [ExampleInstrumentedTest](src/androidTest/java/com/ironclad/brute/ExampleInstrumentedTest.kt).

## Running tests

From the repository root, to run both registered suites as CI does:

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.FunctionalTestSuite' --tests 'com.ironclad.brute.suite.ScreenshotTestSuite' -Proborazzi.test.verify=true
```

To run only the functional suite:

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.FunctionalTestSuite'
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

Local reports are under `build/reports/` and `build/test-results/` within this module. CI executes the combined `FunctionalTestSuite` and `ScreenshotTestSuite` command above and uploads these together as `app-test-reports`, along with available actual/comparison images as `app-screenshot-differences`, retained for 14 days. See [CI strategy](../docs/ci.md).

Golden images are stored alongside each feature's screenshot tests under `src/test/java/com/ironclad/brute/features/<feature>/screenshotTests/golden/`. Review visual differences before intentionally updating baselines with `./gradlew :app:recordRoborazziDebug`; never regenerate baselines merely to hide failures.

## Adding tests

Place screen-level test documentation in `docs/README.md` alongside each feature's test files, register new test classes in the appropriate suite under `src/test/java/com/ironclad/brute/suite/`, and follow the repository's [agent guidelines](../AGENTS.md).
