# Network Resilience Instrumented Tests

**Total tests:** 3 (3 instrumented resilience)

## 1. Functional Tests

[NetworkResilienceTest](../NetworkResilienceTest.kt) toggles device Wi-Fi and mobile data via `UiAutomation` shell commands (`svc wifi` / `svc data`) and launches `MainActivity` using `ActivityScenario` + `createEmptyComposeRule()`. An `@After` hook always re-enables both Wi-Fi and mobile data.

| Test | What is tested |
|---|---|
| `launchingOffline_displaysError` | Disables Wi-Fi and mobile data, launches `MainActivity`, waits up to `60_000 ms` for `home_error_message`, verifies the error is displayed, and asserts `home_loading_indicator` does not exist. |
| `restoringNetwork_relaunchDisplaysStudentList` | Launches `MainActivity` offline and verifies `home_error_message`, closes the activity, re-enables Wi-Fi and mobile data, waits up to `30_000 ms` via `waitForNetwork()` for TCP socket reachability on `Constants.STUDENT_SERVICE_BASE_URL`, relaunches `MainActivity`, and verifies `home_student_list` displays. |
| `restoringNetwork_clickingRetryDisplaysStudentList` | Launches `MainActivity` offline, waits for `home_retry_button`, re-enables Wi-Fi and mobile data, waits for `waitForNetwork()`, clicks `home_retry_button` without relaunching `MainActivity`, and verifies `home_student_list` displays. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Test framework | `AndroidJUnit4`, `ActivityScenario`, Compose UI Test (`createEmptyComposeRule()`) |
| Suite | [NetworkResilienceTestSuite](../../suite/NetworkResilienceTestSuite.kt) |
| Network control | `InstrumentationRegistry.getInstrumentation().uiAutomation` (`svc wifi` / `svc data`) |
| Network readiness check | TCP `Socket` connection to `Constants.STUDENT_SERVICE_BASE_URL` (`waitForNetwork()`, `30_000 ms` timeout) |
| UI wait timeout | `60_000 ms` |

## 3. Running Tests

From the project root in PowerShell (with a connected device or emulator):

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ironclad.brute.suite.NetworkResilienceTestSuite
```

## 4. Coverage Limitations

Tests require a device or emulator where `svc wifi` / `svc data` shell commands successfully toggle connectivity (Ethernet-only emulators without Wi-Fi/cellular interfaces behave differently), and omit offline handling on `SearchScreen` and `DetailsScreen` as well as airplane mode transitions.
