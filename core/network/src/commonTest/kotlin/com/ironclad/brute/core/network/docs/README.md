# ErrorMapper Tests

**Total tests:** 8 (8 unit)

## 1. Unit Tests

[ErrorMapperTest](../unitTests/ErrorMapperTest.kt) verifies [NetworkErrorMapper.kt](../../../../../../../commonMain/kotlin/com/ironclad/brute/core/network/NetworkErrorMapper.kt) (`Throwable.toUserFriendlyMessage()`) maps timeout, IO, HTTP, serialization, cancellation, and unexpected exceptions to user-facing messages.

| Test | What is tested |
|---|---|
| `toUserFriendlyMessage_socketTimeoutException_returnsTimeoutMessage` | Verifies `SocketTimeoutException` returns `"Connection timed out. Please try again."`. |
| `toUserFriendlyMessage_ioException_returnsNetworkErrorMessage` | Verifies generic `IOException` returns `"Network error occurred. Please check your connection and try again."`. |
| `toUserFriendlyMessage_http404_returnsNotFoundMessage` | Verifies Ktor `ResponseException` with status `404` returns `"Requested data could not be found."`. |
| `toUserFriendlyMessage_http5xx_returnsServerUnavailableMessage` | Verifies Ktor `ResponseException` with status `500` and `503` returns `"Server is temporarily unavailable. Please try again later."`. |
| `toUserFriendlyMessage_httpOther_returnsGenericMessage` | Verifies Ktor `ResponseException` with other status codes (e.g. `400`) returns `"Something went wrong. Please try again."`. |
| `toUserFriendlyMessage_serializationException_returnsSerializationMessage` | Verifies `SerializationException` returns `"Unable to process server response. Please try again later."`. |
| `toUserFriendlyMessage_unknownException_returnsFallbackMessage` | Verifies unrecognized exceptions (e.g. `IllegalStateException`) return `"Something went wrong. Please try again."`. |
| `toUserFriendlyMessage_cancellationException_isRethrown` | Verifies `CancellationException` is rethrown instead of mapped to an error message. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Source set | Kotlin Multiplatform `commonTest` (`jvm` + `iosArm64` + `iosSimulatorArm64`) |
| Test framework | `kotlin.test` |
| Coroutines | `kotlinx-coroutines-test` (`runTest`) |
| HTTP exception construction | Ktor `HttpClient` with `MockEngine` (`expectSuccess = true`) |

## 3. Running Tests

From the project root in PowerShell:

```powershell
.\gradlew.bat :core:network:jvmTest --tests "*ErrorMapperTest"
```

## 4. Coverage Limitations

Platform-specific offline/no-internet exceptions (e.g., `UnknownHostException`, `ConnectException`, `NoRouteToHostException`), `HttpRequestTimeoutException` and `ConnectTimeoutException`, wrapped cause chains, and localized string resources are not covered.
