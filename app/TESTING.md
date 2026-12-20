# Application testing

## Local JVM tests

Local JVM tests remaining in `:app` live under `src/test/java/com/ironclad/brute/navigation/` and verify `NavHost` route wiring and passed arguments:

- [HomeScreenNavigationTest](src/test/java/com/ironclad/brute/navigation/HomeScreenNavigationTest.kt) (3 tests)
- [SearchScreenNavigationTest](src/test/java/com/ironclad/brute/navigation/SearchScreenNavigationTest.kt) (2 tests)

All other local tests have moved to their owning modules:
- **`:core:network`** — `ErrorMapperTest` (8 unit tests)
- **`:core:data`** — `StudentRepositoryIntegrationTest` (4 Ktor `MockEngine` integration tests)
- **`:feature:home`** — unit, integration, scrolling, and screenshot tests + `HomeTestSuite`
- **`:feature:detail`** — unit, integration, and screenshot tests + `DetailTestSuite`
- **`:feature:search`** — unit, integration, scrolling, and screenshot tests + `SearchTestSuite`

## Instrumented test suites

The JUnit 4 suites under `src/androidTest/java/com/ironclad/brute/suite/` group instrumented device tests:

| Suite | Scope | Responsibility |
|---|---|---|
| [E2ETestSuite](src/androidTest/java/com/ironclad/brute/suite/E2ETestSuite.kt) | Instrumented | Device end-to-end user flows against live backend |
| [NetworkResilienceTestSuite](src/androidTest/java/com/ironclad/brute/suite/NetworkResilienceTestSuite.kt) | Instrumented | Offline error handling and network recovery flows |

`E2ETestSuite` currently registers:
- `HomeScreen`: [HomeScreenE2ETest](src/androidTest/java/com/ironclad/brute/e2e/HomeScreenE2ETest.kt) (2 tests).
- `SearchScreen`: [SearchScreenE2ETest](src/androidTest/java/com/ironclad/brute/e2e/SearchScreenE2ETest.kt) (3 tests).
- See [E2E tests](src/androidTest/java/com/ironclad/brute/e2e/docs/README.md).

`NetworkResilienceTestSuite` currently registers:
- [NetworkResilienceTest](src/androidTest/java/com/ironclad/brute/resilience/NetworkResilienceTest.kt) (3 tests). See [Network resilience tests](src/androidTest/java/com/ironclad/brute/resilience/docs/README.md).

## Running tests

From the repository root, to run `:app` navigation tests as CI does:

```sh
./gradlew :app:testDebugUnitTest
```

To run unit tests across `:app`, `:core:network`, `:core:data`, and all feature modules:

```sh
./gradlew :app:testDebugUnitTest :core:network:jvmTest :core:data:jvmTest :feature:home:testDebugUnitTest :feature:detail:testDebugUnitTest :feature:search:testDebugUnitTest
```

To run all instrumented tests on a connected device or emulator:

```sh
./gradlew :app:connectedDebugAndroidTest
```

To run only the instrumented E2E or network resilience suite:

```sh
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ironclad.brute.suite.E2ETestSuite
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ironclad.brute.suite.NetworkResilienceTestSuite
```

## Reports and baselines

Local reports are under `build/reports/` and `build/test-results/` within each module. CI runs dedicated jobs for `:app`, `:core:network`, `:core:data`, `:feature:home`, `:feature:detail`, `:feature:search`, and `:designsystem`, uploading test reports and Roborazzi screenshot differences for 14 days. See [CI strategy](../docs/ci.md).

Golden images live alongside each feature module's screenshot tests under `feature/<feature>/src/test/java/com/ironclad/brute/feature/<feature>/screenshotTests/golden/`. Review visual differences before intentionally updating baselines with `:feature:<feature>:recordRoborazziDebug`; never regenerate baselines merely to hide failures.

## Adding tests

Place screen-level or component-level test documentation in `docs/README.md` alongside each module's test files, register new feature tests in the owning module's `suite/` package, and follow the repository's [agent guidelines](../AGENTS.md).
