# End-to-End (E2E) Instrumented Tests

**Total tests:** 5 (5 instrumented E2E across 2 test classes)

## 1. Functional Tests

### HomeScreen E2E Tests

[HomeScreenE2ETest](../HomeScreenE2ETest.kt) launches `MainActivity` against the live backend (`Constants.STUDENT_SERVICE_BASE_URL`) on a connected Android device or emulator.

| Test | What is tested |
|---|---|
| `launchApp_displaysStudentList` | Launches `MainActivity`, waits up to `15_000 ms` for `home_student_list`, verifies it is displayed, and asserts `home_loading_indicator` does not exist. |
| `selectingStudent_displaysStudentDetails` | Launches `MainActivity`, waits for `home_student_list`, scrolls to and clicks `home_student_2`, waits up to `15_000 ms` for `detail_student_content`, and verifies student details are displayed. |

### SearchScreen E2E Tests

[SearchScreenE2ETest](../SearchScreenE2ETest.kt) launches `MainActivity`, navigates from Home into Search, and verifies end-to-end search and detail flows against the live backend.

| Test | What is tested |
|---|---|
| `searchingUnmatchedQuery_displaysNoResultFound` | Clicks `home_search_bar`, enters `"zzzxq987654321"` in `search_input`, waits up to `15_000 ms` for `"No result found"`, verifies it is displayed, and asserts `search_student_list` and `search_loading_indicator` do not exist. |
| `selectingSearchResult_displaysStudentDetails` | Clicks `home_search_bar`, enters `"kshitiz"`, waits for `search_student_list`, scrolls to and clicks `search_student_1`, waits up to `15_000 ms` for `detail_student_content`, and verifies student details are displayed. |
| `searchingStudent_displaysSearchResults` | Clicks `home_search_bar`, enters `"krish"`, waits up to `15_000 ms` for `search_student_list`, verifies results are displayed, and asserts `search_loading_indicator` does not exist. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Test framework | `AndroidJUnit4` + Compose UI Test (`createAndroidComposeRule<MainActivity>()`) |
| Suite | [E2ETestSuite](../../suite/E2ETestSuite.kt) |
| Target | Connected Android device or emulator with internet access to `Constants.STUDENT_SERVICE_BASE_URL` |
| Wait timeout | `15_000 ms` per async assertion |

## 3. Running Tests

From the project root in PowerShell (with a connected device or emulator):

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ironclad.brute.suite.E2ETestSuite
```

Or run an individual E2E class:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ironclad.brute.e2e.HomeScreenE2ETest
.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ironclad.brute.e2e.SearchScreenE2ETest
```

## 4. Coverage Limitations

Tests depend on live backend availability and specific student records (`id = 2`, `"kshitiz"` / `id = 1`, `"krish"`), and omit back-navigation verification (`Detail -> Search -> Home`), empty search reset on device, and landscape/configuration-change flows.
