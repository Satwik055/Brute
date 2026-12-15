# StudentRepository Tests

**Total tests:** 4 (4 integration)

## 1. Functional Tests

[StudentRepositoryIntegrationTest](integrationTest/StudentRepositoryIntegrationTest.kt) tests [RetrofitStudentRepositoryImpl](../../../../../../main/java/com/ironclad/brute/data/students/data/RetrofitStudentRepositoryImpl.kt) against a local `MockWebServer` instance using JSON fixtures loaded through [JsonFixtureLoader](../../support/fixture/JsonFixtureLoader.kt).

| Test | What is tested |
|---|---|
| `getAllStudent_returnsStudentList` | Enqueues [get_all_students_success.json](../../../../../resources/fixtures/students/get_all_students_success.json) (`HTTP 200`), verifies the deserialized list contains 1 student (`id = 1`, `studentName = "Rahul Kumar"`), and asserts a `GET /students?page=1&limit=100` request was sent. |
| `searchStudentByName_returnsMatchingStudents` | Enqueues [search_students_success.json](../../../../../resources/fixtures/students/search_students_success.json) (`HTTP 200`) for query `"Rahul"`, verifies the deserialized list contains 1 student (`id = 1`, `studentName = "Rahul Kumar"`), and asserts a `GET /students/search?q=Rahul` request was sent. |
| `getStudentById_returnsStudent` | Enqueues [get_student_by_id_success.json](../../../../../resources/fixtures/students/get_student_by_id_success.json) (`HTTP 200`) for `id = 1`, verifies the deserialized student (`id = 1`, `studentName = "Rahul Kumar"`), and asserts a `GET /students/1` request was sent. |
| `getAllStudent_onHttpError_throwsException` | Enqueues an `HTTP 500` response and verifies `getAllStudent()` throws `retrofit2.HttpException` with status code `500`. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Test framework | JUnit 4 |
| Coroutines | `kotlinx-coroutines-test` (`runTest`) |
| HTTP mock server | OkHttp `MockWebServer` (`4.12.0`) |
| Fixture loader | `JsonFixtureLoader` loading from `src/test/resources/fixtures/students/` |
| Serialization | Retrofit + `kotlinx.serialization` (`ignoreUnknownKeys = true`, `coerceInputValues = true`) |

## 3. Running Tests

From the project root in PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*StudentRepositoryIntegrationTest"
```

Or run the full `:app` integration suite (which includes `StudentRepositoryIntegrationTest`):

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.ironclad.brute.suite.IntegrationTestSuite"
```

## 4. Coverage Limitations

The suite omits unknown JSON field handling, missing/null field coercion, empty list responses, `4xx` HTTP errors for `searchStudentByName` and `getStudentById`, malformed JSON payloads, and network timeouts/IO failures.
