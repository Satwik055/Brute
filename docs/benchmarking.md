# Performance Benchmarking Strategy

## 1. Overview

Brute uses **Jetpack Macrobenchmark** (`androidx.benchmark:benchmark-macro-junit4:1.5.0`) and **UIAutomator** (`2.4.1`) to measure release-like startup latency and UI scroll frame timing on a real device or emulator. For Baseline Profile generation, see [Baseline Profile strategy](baseline-profile.md).

## 2. Build & App Configuration

| Configuration | Value | Source |
|---|---|---|
| App `benchmark` build type | `initWith(release)`, `isDebuggable = false`, `signingConfig = debug`, `matchingFallbacks = ["release"]` | [app/build.gradle.kts](../app/build.gradle.kts) |
| Deobfuscation rules | `-dontobfuscate` via [benchmark-rules.pro](../app/benchmark-rules.pro) applied to `:app`'s `benchmark` variant | [app/build.gradle.kts](../app/build.gradle.kts) |
| Profileability | `<profileable android:shell="true" />` (`tools:targetApi="29"`) inside `<application>` | [AndroidManifest.xml](../app/src/main/AndroidManifest.xml) |
| Macrobenchmark module | `:macrobenchmark` (`com.android.test`, `targetProjectPath = ":app"`, `self-instrumenting = true`, `benchmark` variant only) | [macrobenchmark/build.gradle.kts](../macrobenchmark/build.gradle.kts) |
| Runner arguments | `androidx.benchmark.suppressErrors = "EMULATOR"` | [macrobenchmark/build.gradle.kts](../macrobenchmark/build.gradle.kts) |
| Scroll testability hook | `semantics { testTagsAsResourceId = true }` and `.testTag("home_student_list")` on Home's `LazyColumn` | [AllStudentSection.kt](../feature/home/src/main/java/com/ironclad/brute/feature/home/sections/AllStudentSection.kt) |

## 3. Benchmarks

### `:macrobenchmark` Benchmarks

See [`:macrobenchmark` testing](../macrobenchmark/TESTING.md) and [Macrobenchmark docs](../macrobenchmark/src/main/java/com/satwik/macrobenchmark/docs/README.md).

| Class | Test | Metrics | Mode & Iterations | Scenario |
|---|---|---|---|---|
| [StartupBenchmark](../macrobenchmark/src/main/java/com/satwik/macrobenchmark/StartupBenchmark.kt) | `coldStartup` | `StartupTimingMetric` | `CompilationMode.None()`, `StartupMode.COLD`, 5 | `pressHome()` then `startActivityAndWait()` to measure uncompiled cold startup (`timeToInitialDisplayMs`). |
| [StartupBenchmark](../macrobenchmark/src/main/java/com/satwik/macrobenchmark/StartupBenchmark.kt) | `hotStartup` | `StartupTimingMetric` | Default, `StartupMode.HOT`, 5 | `pressHome()` in `setupBlock` then `startActivityAndWait()` to measure hot startup. |
| [HomeScrollBenchmark](../macrobenchmark/src/main/java/com/satwik/macrobenchmark/HomeScrollBenchmark.kt) | `scrollHomeList` | `FrameTimingMetric` | Default, 5 | Kills process, launches app, waits `10_000 ms` for `By.res("home_student_list")`, sets horizontal margin `displayWidth / 5`, and runs `list.fling(Direction.DOWN)`. |

### `:baselineprofile` Startup Comparison Benchmarks

| Class | Test | Metrics | Mode & Iterations | Scenario |
|---|---|---|---|---|
| [StartupBenchmarks](../baselineProfile/src/main/java/com/satwik/baselineprofile/StartupBenchmarks.kt) | `startupCompilationNone` | `StartupTimingMetric` | `CompilationMode.None()`, `StartupMode.COLD`, 10 | Uncompiled cold startup baseline (`targetAppId` from instrumentation args). |
| [StartupBenchmarks](../baselineProfile/src/main/java/com/satwik/baselineprofile/StartupBenchmarks.kt) | `startupCompilationBaselineProfiles` | `StartupTimingMetric` | `CompilationMode.Partial(BaselineProfileMode.Require)`, `StartupMode.COLD`, 10 | Cold startup with Baseline Profiles applied. |

## 4. Running Benchmarks

From the project root in PowerShell (with a connected physical device or emulator):

```powershell
# Run all :macrobenchmark tests
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest

# Run a single :macrobenchmark class
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.macrobenchmark.StartupBenchmark
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.macrobenchmark.HomeScrollBenchmark

# Run :baselineprofile startup comparison benchmarks
.\gradlew.bat :baselineprofile:connectedBenchmarkReleaseAndroidTest
```

When running `:macrobenchmark` tests from Android Studio, select the **`benchmark`** variant for `:app` and `:macrobenchmark` (and **`release`** for `:designsystem`). Switch `:app` back to **`debug`** for normal app development.

## 5. Metrics, Reports & Device Notes

- **JSON metrics & Perfetto traces:** Gradle stores timing JSON (`*-benchmarkData.json`), summary text (`additionaltestoutput.benchmark.message_*.txt`), and `.perfetto-trace` files under `<module>/build/outputs/connected_android_test_additional_output/<variant>/connected/<device>/`.
- **HTML/XML test reports:** `<module>/build/reports/androidTests/connected/<variant>/index.html` records pass/fail status and duration (not timing metrics).
- **Physical device vs. emulator:** `EMULATOR` errors are suppressed to allow emulator runs, though physical devices are required for representative timings.
- **OEM background freezing:** On Vivo devices with `fast_freezer` enabled, Android instrumentation processes may be frozen mid-run after package reinstall if background execution is restricted.
- Benchmarks require a connected device or emulator and do not run in GitHub Actions CI (see [CI strategy](ci.md)).
