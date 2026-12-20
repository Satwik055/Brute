# StudentRepository Tests

**Total tests:** 4 (4 integration)

## 1. Functional Tests

[StudentRepositoryIntegrationTest](../integrationTests/StudentRepositoryIntegrationTest.kt) tests [RetrofitStudentRepositoryImpl](../../../../../../../commonMain/kotlin/com/ironclad/brute/core/data/RetrofitStudentRepositoryImpl.kt) wired to `StudentApiFactory` (`KtorStudentApi`) using Ktor's `MockEngine` and multiplatform JSON fixtures from [StudentJsonFixtures](../fixture/StudentJsonFixtures.kt).

| Test | What is tested |
|---|---|
| `getAllStudent_returnsStudentList` | Returns `StudentJsonFixtures.GET_ALL_STUDENTS_SUCCESS` (`HTTP 200`, 1 student: `id = 1`, `studentName = "Rahul Kumar"`), verifies deserialization, and asserts a `GET /students` request with query parameters `page=1` and `limit=100`. |
| `searchStudentByName_returnsMatchingStudents` | Returns `StudentJsonFixtures.SEARCH_STUDENTS_SUCCESS` (`HTTP 200`) for query `"Rahul"`, verifies deserialization of 1 student (`id = 1`, `studentName = "Rahul Kumar"`), and asserts a `GET /students/search` request with query parameter `q=Rahul`. |
| `getStudentById_returnsStudent` | Returns `StudentJsonFixtures.GET_STUDENT_BY_ID_SUCCESS` (`HTTP 200`) for `id = 1`, verifies deserialization (`id = 1`, `studentName = "Rahul Kumar"`), and asserts a `GET /students/1` request. |
| `getAllStudent_onHttpError_throwsException` | Returns an `HTTP 500` response and verifies `getAllStudent()` throws Ktor `ResponseException` with status code `500`. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Source set | Kotlin Multiplatform `commonTest` (`jvm` + `iosArm64` + `iosSimulatorArm64`) |
| Test framework | `kotlin.test` |
| Coroutines | `kotlinx-coroutines-test` (`runTest`) |
| HTTP mock engine | Ktor `MockEngine` (`expectSuccess = true`) |
| Fixtures | [StudentJsonFixtures](../fixture/StudentJsonFixtures.kt) (`commonTest` Kotlin constants, no JVM `ClassLoader`) |
| Serialization | Ktor `ContentNegotiation` + `kotlinx.serialization` (`ignoreUnknownKeys = true`, `coerceInputValues = true`) |

## 3. Running Tests

From the project root in PowerShell:

```powershell
.\gradlew.bat :core:data:jvmTest --tests "*StudentRepositoryIntegrationTest"
```

## 4. Coverage Limitations

Unknown JSON field handling, missing/null field coercion, empty list responses, `4xx` HTTP errors for `searchStudentByName` and `getStudentById`, malformed JSON payloads, and network timeouts/IO failures are not covered.
