# Macrobenchmark Performance Testing

## Overview

The `:macrobenchmark` module (`com.android.test`, self-instrumenting) measures startup latency and UI scroll frame timing against the `:app` **`benchmark`** build type (`com.ironclad.brute`).

- **App benchmark configuration:** [app/build.gradle.kts](../app/build.gradle.kts) defines the `benchmark` build type initialized from `release` (minified and resource-shrunk, `isDebuggable = false`, debug signing, `matchingFallbacks = ["release"]`) with `-dontobfuscate` from [benchmark-rules.pro](../app/benchmark-rules.pro) and `<profileable android:shell="true" />` in [AndroidManifest.xml](../app/src/main/AndroidManifest.xml).
- **Benchmark module configuration:** [macrobenchmark/build.gradle.kts](build.gradle.kts) enables only the `benchmark` variant, targets `:app`, includes `benchmark-macro-junit4` and `uiautomator`, and sets `androidx.benchmark.suppressErrors = "EMULATOR"`.
- **UI testability hook:** [AllStudentSection.kt](../feature/home/src/main/java/com/ironclad/brute/feature/home/sections/AllStudentSection.kt) exposes `home_student_list` via `semantics { testTagsAsResourceId = true }` for UIAutomator `By.res("home_student_list")` lookup during scroll benchmarks.

- **Related guides:** See [Benchmarking strategy](../docs/benchmarking.md), [Baseline Profile strategy](../docs/baseline-profile.md), and [`:baselineprofile` testing](../baselineProfile/TESTING.md).

## Benchmark classes

| Class | Metrics | Scenarios | Documentation |
|---|---|---|---|
| [StartupBenchmark](src/main/java/com/satwik/macrobenchmark/StartupBenchmark.kt) | `StartupTimingMetric` | `coldStartup` (`StartupMode.COLD`, `CompilationMode.None()`), `hotStartup` (`StartupMode.HOT`), 5 iterations each | [Benchmark tests](src/main/java/com/satwik/macrobenchmark/docs/README.md) |
| [HomeScrollBenchmark](src/main/java/com/satwik/macrobenchmark/HomeScrollBenchmark.kt) | `FrameTimingMetric` | `scrollHomeList` (flings `home_student_list` downward across 5 iterations) | [Benchmark tests](src/main/java/com/satwik/macrobenchmark/docs/README.md) |

## Running benchmarks

From the repository root (with a connected Android device or emulator):

```sh
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest
```

On Windows PowerShell:

```powershell
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest
```

To run a single benchmark class:

```powershell
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.macrobenchmark.StartupBenchmark
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.macrobenchmark.HomeScrollBenchmark
```

In Android Studio, select the **`benchmark`** variant for `:app` and `:macrobenchmark` (and **`release`** for `:designsystem`) before running a benchmark class from the editor. Switch `:app` back to **`debug`** for normal app development.

## Reports and traces

- **Timing metrics & Perfetto traces:** `build/outputs/connected_android_test_additional_output/benchmark/connected/<device>/` within this module (`com.satwik.macrobenchmark-benchmarkData.json` and `.perfetto-trace` files).
- **Test pass/fail report:** `build/reports/androidTests/connected/benchmark/index.html` and `build/outputs/androidTest-results/connected/benchmark/`.
- Macrobenchmarks require a connected device/emulator and are not executed in the GitHub Actions CI workflow (see [CI strategy](../docs/ci.md)).

## Adding benchmarks

Place additional benchmark classes under `src/main/java/com/satwik/macrobenchmark/`, update [Benchmark tests](src/main/java/com/satwik/macrobenchmark/docs/README.md), and follow the repository's [agent guidelines](../AGENTS.md).
