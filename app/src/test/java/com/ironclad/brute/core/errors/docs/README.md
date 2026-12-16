# ErrorMapper Tests

**Total tests:** 8 (8 unit)

## 1. Unit Tests

[ErrorMapperTest](../unitTests/ErrorMapperTest.kt) verifies [ErrorMapper.kt](../../../../../../main/java/com/ironclad/brute/core/errors/ErrorMapper.kt) (`Throwable.toUserFriendlyMessage()`) maps network, timeout, HTTP, serialization, and unexpected exceptions to user-facing messages.

| Test | What is tested |
|---|---|
| `toUserFriendlyMessage_noInternetExceptions_returnsNoInternetMessage` | Verifies `UnknownHostException`, `ConnectException`, and `NoRouteToHostException` return `"No internet connection"`. |
| `toUserFriendlyMessage_socketTimeoutException_returnsTimeoutMessage` | Verifies `SocketTimeoutException` returns `"Connection timed out. Please try again."`. |
| `toUserFriendlyMessage_ioException_returnsNetworkErrorMessage` | Verifies generic `IOException` returns `"Network error occurred. Please check your connection and try again."`. |
| `toUserFriendlyMessage_http404_returnsNotFoundMessage` | Verifies `HttpException` with status `404` returns `"Requested data could not be found."`. |
| `toUserFriendlyMessage_http5xx_returnsServerUnavailableMessage` | Verifies `HttpException` with status `500` and `503` returns `"Server is temporarily unavailable. Please try again later."`. |
| `toUserFriendlyMessage_httpOther_returnsGenericMessage` | Verifies `HttpException` with other status codes (e.g. `400`) returns `"Something went wrong. Please try again."`. |
| `toUserFriendlyMessage_serializationException_returnsSerializationMessage` | Verifies `SerializationException` returns `"Unable to process server response. Please try again later."`. |
| `toUserFriendlyMessage_unknownException_returnsFallbackMessage` | Verifies unrecognized exceptions (e.g. `IllegalStateException`) return `"Something went wrong. Please try again."`. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Test framework | JUnit 4 (pure JVM, no Robolectric) |
| HTTP exception construction | `retrofit2.Response.error` + `okhttp3.ResponseBody` |

## 3. Running Tests

From the project root in PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*ErrorMapperTest"
```

Or run the full `:app` unit suite (which includes `ErrorMapperTest`):

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.ironclad.brute.suite.UnitTestSuite"
```

## 4. Coverage Limitations

Wrapped cause chains (e.g., an `IOException` wrapping a `SocketTimeoutException`) and localized string resources are not covered.
