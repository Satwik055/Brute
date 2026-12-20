# Observability Strategy

## 1. Overview

Brute uses **Firebase Crashlytics** and **Firebase Analytics** for production and debug crash observability, paired with a testable `CrashReporter` abstraction for non-fatal exceptions and local Logcat diagnostics.

## 2. Firebase Configuration

| Setting | Value | Source |
|---|---|---|
| Firebase project | `bruteit-c9a85` | [app/google-services.json](../app/google-services.json) |
| Release app ID | `com.ironclad.brute` | [app/build.gradle.kts](../app/build.gradle.kts) |
| Debug app ID | `com.ironclad.brute.debug` (`applicationIdSuffix = ".debug"`) | [app/build.gradle.kts](../app/build.gradle.kts) |
| Google Services plugin | `com.google.gms.google-services` (`4.6.0`) | [build.gradle.kts](../build.gradle.kts) |
| Crashlytics Gradle plugin | `com.google.firebase.crashlytics` (`3.0.8`) | [build.gradle.kts](../build.gradle.kts) |
| Firebase BoM | `com.google.firebase:firebase-bom:35.3.0` | [app/build.gradle.kts](../app/build.gradle.kts) |
| Libraries | `firebase-crashlytics`, `firebase-analytics` | [app/build.gradle.kts](../app/build.gradle.kts) |
| Kotlin version | `2.5.0` (required by `play-services-measurement-*` `24.0.0` metadata) | [gradle/libs.versions.toml](../gradle/libs.versions.toml) |

Both `com.ironclad.brute` and `com.ironclad.brute.debug` are registered in [app/google-services.json](../app/google-services.json) so debug and release builds report separately without interfering with each other.

### Slack Crash Alerts

Firebase Crashlytics is integrated with Slack so build-specific alerts route to separate channels:

| Build Variant | Application ID | Slack Channel |
|---|---|---|
| Debug | `com.ironclad.brute.debug` | `#debug-exception` |
| Release | `com.ironclad.brute` | `#release-exception` |

## 3. Crash & Exception Reporting

### Fatal crashes and ANRs

- Uncaught exceptions and Android 11+ ANRs are captured automatically by the Firebase Crashlytics SDK.
- In `release` builds (`isMinifyEnabled = true`), the Crashlytics Gradle plugin uploads R8 mapping files during release builds so stack traces appear deobfuscated in Firebase Console.

### Non-fatal (caught) exceptions

Because ViewModels catch repository/serialization exceptions to render UI error states, caught exceptions are explicitly forwarded through [CrashReporter](../core/logging/src/commonMain/kotlin/com/ironclad/brute/core/logging/CrashReporter.kt):

- **Interface:** [CrashReporter](../core/logging/src/commonMain/kotlin/com/ironclad/brute/core/logging/CrashReporter.kt) (`commonMain`: `log(message)`, `setCustomKey(key, value)`, `recordException(throwable)`).
- **Platform implementations:** Android [FirebaseCrashReporter](../core/logging/src/androidMain/kotlin/com/ironclad/brute/core/logging/FirebaseCrashReporter.kt) (`androidMain`, Logcat + `FirebaseCrashlytics.getInstance()`) and iOS [FirebaseCrashReporter](../core/logging/src/iosMain/kotlin/com/ironclad/brute/core/logging/FirebaseCrashReporter.kt) (`iosMain`, `NSLog` + CocoaPods `FIRCrashlytics`).
- **Breadcrumbs and custom keys:**
  - [SetupNavGraph](../app/src/main/java/com/ironclad/brute/navigation/SetupNavGraph.kt) records `current_screen` (`home`, `search`, `detail`), `student_id` (on detail), and screen-open log breadcrumbs.
  - ViewModels record action breadcrumbs and state keys (`home_student_count`, `student_id`, `search_query_length`, `search_result_count`) without logging student PII (names, emails, phone numbers, addresses, or passwords).
- **ViewModel boundaries:**
  - [HomeViewModel](../feature/home/src/main/java/com/ironclad/brute/feature/home/HomeViewModel.kt)
  - [DetailScreenViewModel](../feature/detail/src/main/java/com/ironclad/brute/feature/detail/DetailScreenViewModel.kt)
  - [SearchScreenViewModel](../feature/search/src/main/java/com/ironclad/brute/feature/search/SearchScreenViewModel.kt)
- **Filtering rules:**
  - `CancellationException` is always rethrown so coroutine cancellation is never swallowed or reported.
  - Expected `NoResultFound` errors in `SearchScreenViewModel` are not recorded as non-fatal crashes.

### User-friendly UI error mapping

ViewModels pass the **raw** exception to `crashReporter.recordException(e)` for diagnostics, then map it with [NetworkErrorMapper.kt](../core/network/src/commonMain/kotlin/com/ironclad/brute/core/network/NetworkErrorMapper.kt) (`Throwable.toUserFriendlyMessage()`) before exposing it to the UI:

| Exception Type | UI Message |
|---|---|
| `CancellationException` | Rethrown (never swallowed or mapped) |
| `HttpRequestTimeoutException`, `ConnectTimeoutException`, `SocketTimeoutException` | `"Connection timed out. Please try again."` |
| `ResponseException` (`404`) | `"Requested data could not be found."` |
| `ResponseException` (`500..599`) | `"Server is temporarily unavailable. Please try again later."` |
| `SerializationException` | `"Unable to process server response. Please try again later."` |
| `IOException` | `"Network error occurred. Please check your connection and try again."` |
| Other `ResponseException` / fallback | `"Something went wrong. Please try again."` |

`HomeRoute`, `DetailsScreen`, and `SearchScreen` render error messages in `Color.Red`, `RobotoMono` (`fontFamily`), `14.sp`, centered (`TextAlign.Center`).

## 4. Testing

Local JVM unit tests and Robolectric integration tests run without Android Firebase initialization. ViewModels accept `crashReporter: CrashReporter = FirebaseCrashReporter()` by constructor injection and use [FakeCrashReporter](../core/testing/src/main/java/com/ironclad/brute/support/fake/FakeCrashReporter.kt) in tests:

- **Unit tests** verify unexpected repository failures are recorded in `FakeCrashReporter.recordedExceptions`, while success states and `NoResultFound` are not.
- **Route integration tests** inject `FakeCrashReporter()` so failure scenarios do not invoke `FirebaseCrashlytics.getInstance()` under Robolectric.

## 5. Local Debugging & Console Links

- **Logcat (fatal crashes):** Filter by `AndroidRuntime` or `level:error`.
- **Logcat (non-fatal exceptions):** Filter by `FirebaseCrashReporter`.
- **Crashlytics SDK debug logs:**
  ```sh
  adb shell setprop log.tag.FirebaseCrashlytics DEBUG
  ```
  *(Filter Logcat by `FirebaseCrashlytics`.)*
- **Crash upload behavior:** Both fatal and non-fatal reports are persisted locally and uploaded on the next app launch.
- **Firebase Console:**
  - Debug (`com.ironclad.brute.debug`): `https://console.firebase.google.com/u/0/project/bruteit-c9a85/crashlytics/app/android:com.ironclad.brute.debug/issues`
  - Release (`com.ironclad.brute`): `https://console.firebase.google.com/u/0/project/bruteit-c9a85/crashlytics/app/android:com.ironclad.brute/issues`
