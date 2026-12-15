# Application testing

## Test suites

The JUnit 4 suite in `com.ironclad.brute.suite` groups local tests in `:app`:

| Suite | Responsibility |
|---|---|
| [UnitTestSuite](src/test/java/com/ironclad/brute/suite/UnitTestSuite.kt) | ViewModel unit tests |
| [IntegrationTestSuite](src/test/java/com/ironclad/brute/suite/IntegrationTestSuite.kt) | Route integration, navigation, scrolling, and repository integration tests |
| [ScreenshotTestSuite](src/test/java/com/ironclad/brute/suite/ScreenshotTestSuite.kt) | Screen-level visual regression using Roborazzi |
| [AppTestSuite](src/test/java/com/ironclad/brute/suite/AppTestSuite.kt) | Composite suite running `UnitTestSuite`, `IntegrationTestSuite`, and `ScreenshotTestSuite` |

`ScreenshotTestSuite` currently registers:
- [HomeScreenScreenshotTest](src/test/java/com/ironclad/brute/features/home/screenshotTests/HomeScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [HomeScreen tests](src/test/java/com/ironclad/brute/features/home/docs/README.md).
- [DetailsScreenScreenshotTest](src/test/java/com/ironclad/brute/features/detail/screenshotTests/DetailsScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [DetailsScreen tests](src/test/java/com/ironclad/brute/features/detail/docs/README.md).
- [SearchScreenScreenshotTest](src/test/java/com/ironclad/brute/features/search/screenshotTests/SearchScreenScreenshotTest.kt) (25 parameterized screenshot tests across 5 test scenarios and 5 screen sizes). See [SearchScreen tests](src/test/java/com/ironclad/brute/features/search/docs/README.md).

`UnitTestSuite` currently registers:
- `HomeScreen`: [HomeViewModelTest](src/test/java/com/ironclad/brute/features/home/unitTests/HomeViewModelTest.kt).
- `DetailsScreen`: [DetailScreenViewModelTest](src/test/java/com/ironclad/brute/features/detail/unitTests/DetailScreenViewModelTest.kt).
- `SearchScreen`: [SearchScreenViewModelTest](src/test/java/com/ironclad/brute/features/search/unitTests/SearchScreenViewModelTest.kt).

`IntegrationTestSuite` currently registers:
- `HomeScreen`: [HomeRouteIntegrationTest](src/test/java/com/ironclad/brute/features/home/integrationTests/HomeRouteIntegrationTest.kt), [HomeScreenNavigationTest](src/test/java/com/ironclad/brute/features/home/integrationTests/HomeScreenNavigationTest.kt), [HomeScreenScrollingTest](src/test/java/com/ironclad/brute/features/home/integrationTests/HomeScreenScrollingTest.kt).
- `DetailsScreen`: [DetailRouteIntegrationTest](src/test/java/com/ironclad/brute/features/detail/integrationTests/DetailRouteIntegrationTest.kt).
- `SearchScreen`: [SearchRouteIntegrationTest](src/test/java/com/ironclad/brute/features/search/integrationTests/SearchRouteIntegrationTest.kt), [SearchScreenNavigationTest](src/test/java/com/ironclad/brute/features/search/integrationTests/SearchScreenNavigationTest.kt), [SearchScreenScrollingTest](src/test/java/com/ironclad/brute/features/search/integrationTests/SearchScreenScrollingTest.kt).
- `Data`: [StudentRepositoryIntegrationTest](src/test/java/com/ironclad/brute/data/docs/integrationTest/StudentRepositoryIntegrationTest.kt) (4 `MockWebServer` tests using [JsonFixtureLoader](src/test/java/com/ironclad/brute/support/fixture/JsonFixtureLoader.kt) and JSON fixtures under `src/test/resources/fixtures/students/`). See [StudentRepository tests](src/test/java/com/ironclad/brute/data/docs/README.md).

All ViewModel and route tests use [FakeStudentRepository](src/test/java/com/ironclad/brute/support/fake/FakeStudentRepository.kt).

The module also includes a template instrumented test at [ExampleInstrumentedTest](src/androidTest/java/com/ironclad/brute/ExampleInstrumentedTest.kt).

## Running tests

From the repository root, to run all registered suites as CI does:

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.UnitTestSuite' --tests 'com.ironclad.brute.suite.IntegrationTestSuite' --tests 'com.ironclad.brute.suite.ScreenshotTestSuite' -Proborazzi.test.verify=true
```

To run only the unit suite:

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.UnitTestSuite'
```

To run only the integration suite:

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.IntegrationTestSuite'
```

To run the composite app suite (with Roborazzi verification):

```sh
./gradlew :app:testDebugUnitTest --tests 'com.ironclad.brute.suite.AppTestSuite' -Proborazzi.test.verify=true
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

Local reports are under `build/reports/` and `build/test-results/` within this module. CI executes the combined `UnitTestSuite`, `IntegrationTestSuite`, and `ScreenshotTestSuite` command above and uploads these together as `app-test-reports`, along with available actual/comparison images as `app-screenshot-differences`, retained for 14 days. See [CI strategy](../docs/ci.md).

Golden images are stored alongside each feature's screenshot tests under `src/test/java/com/ironclad/brute/features/<feature>/screenshotTests/golden/`. Review visual differences before intentionally updating baselines with `./gradlew :app:recordRoborazziDebug`; never regenerate baselines merely to hide failures.

## Adding tests

Place screen-level test documentation in `docs/README.md` alongside each feature's test files, register new test classes in the appropriate suite under `src/test/java/com/ironclad/brute/suite/`, and follow the repository's [agent guidelines](../AGENTS.md).
