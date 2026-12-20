# Performance Benchmark Tests

**Total benchmarks:** 3 (2 startup benchmarks across 1 class, 1 scroll/frame-timing benchmark across 1 class)

## 1. Benchmark Tests

### Startup Benchmarks

[StartupBenchmark](../StartupBenchmark.kt) launches `com.ironclad.brute` using `MacrobenchmarkRule.measureRepeated(...)` and records startup timing with `StartupTimingMetric()`.

| Test | Metrics | Compilation & Startup mode | Iterations | What is measured |
|---|---|---|---|---|
| `coldStartup` | `StartupTimingMetric` | `CompilationMode.None()`, `StartupMode.COLD` | 5 | Presses Home (`pressHome()`), launches `MainActivity` via `startActivityAndWait()` with no precompiled profile, and measures cold startup (`timeToInitialDisplayMs`). |
| `hotStartup` | `StartupTimingMetric` | Default, `StartupMode.HOT` | 5 | Presses Home in `setupBlock` (`pressHome()`), relaunches `MainActivity` via `startActivityAndWait()` while warm/hot, and measures hot startup timing. |

### Home Scroll Benchmarks

[HomeScrollBenchmark](../HomeScrollBenchmark.kt) launches `com.ironclad.brute`, waits for the home student list to render from the live backend, and measures frame timings with `FrameTimingMetric()` while flinging the list.

| Test | Metrics | Startup mode | Iterations | What is measured |
|---|---|---|---|---|
| `scrollHomeList` | `FrameTimingMetric` | Default | 5 | In `setupBlock`, terminates any existing process (`killProcess()`), presses Home, launches the app, and waits up to `10_000 ms` for UI resource ID `home_student_list` (`Until.hasObject(By.res("home_student_list"))`). During measurement, sets a horizontal gesture margin (`device.displayWidth / 5`) and performs `list.fling(Direction.DOWN)`. |

## 2. Test Environment

| Configuration | Value |
|---|---|
| Test framework | `AndroidJUnit4` + Jetpack Macrobenchmark (`androidx.benchmark:benchmark-macro-junit4:1.5.0`) + UIAutomator (`2.4.1`) |
| Test module configuration | [macrobenchmark/build.gradle.kts](../../../../../../../build.gradle.kts) (`com.android.test`, `targetProjectPath = ":app"`, `self-instrumenting = true`, `benchmark` variant only) |
| Target build variant | `:app` `benchmark` variant in [app/build.gradle.kts](../../../../../../../../app/build.gradle.kts) (`initWith(release)`, `isDebuggable = false`, debug signing, `matchingFallbacks = ["release"]`, [benchmark-rules.pro](../../../../../../../../app/benchmark-rules.pro)) |
| Profileability | `<profileable android:shell="true" />` in [AndroidManifest.xml](../../../../../../../../app/src/main/AndroidManifest.xml) |
| SDK configuration | `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37` |
| Instrumentation runner | `androidx.test.runner.AndroidJUnitRunner` with `androidx.benchmark.suppressErrors = "EMULATOR"` |
| Compose UI resource tag | `semantics { testTagsAsResourceId = true }` and `.testTag("home_student_list")` in [AllStudentSection.kt](../../../../../../../../feature/home/src/main/java/com/ironclad/brute/feature/home/sections/AllStudentSection.kt) |
| List wait timeout | `10_000 ms` (`Until.hasObject(By.res("home_student_list"))`) |

## 3. Running Tests

From the project root in PowerShell (with a connected physical device or emulator, and network access for `HomeScrollBenchmark`):

```powershell
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest
```

Or run an individual benchmark class:

```powershell
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.macrobenchmark.StartupBenchmark
.\gradlew.bat :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.macrobenchmark.HomeScrollBenchmark
```

When running directly from Android Studio, set `:app` and `:macrobenchmark` to the **`benchmark`** build variant (and `:designsystem` to **`release`**).

## 4. Reports and Traces

- **Benchmark metrics JSON and Perfetto traces:** written to `macrobenchmark/build/outputs/connected_android_test_additional_output/benchmark/connected/<device>/` (`com.satwik.macrobenchmark-benchmarkData.json`, `additionaltestoutput.benchmark.message_*.txt`, and per-iteration `.perfetto-trace` files).
- **Pass/fail HTML and XML test reports:** written to `macrobenchmark/build/reports/androidTests/connected/benchmark/index.html` and `macrobenchmark/build/outputs/androidTest-results/connected/benchmark/` (standard Gradle HTML reports record pass/fail status and duration rather than timing metrics).

## 5. Coverage Limitations

- Baseline Profile generation and explicit `CompilationMode.None()` vs `CompilationMode.Partial(BaselineProfileMode.Require)` comparison benchmarks are maintained separately in [baselineProfile testing](../../../../../../../../baselineProfile/TESTING.md) (`StartupBenchmarks`). Within `:macrobenchmark`, `coldStartup` forces `CompilationMode.None()`, whereas `hotStartup` and `HomeScrollBenchmark` use the default compilation mode (`CompilationMode.Partial()`).
- `HomeScrollBenchmark` only tests a downward fling on `home_student_list` and relies on live backend data returning within `10_000 ms`.
- Search input, search results scrolling, and navigation/transition frame timings to `DetailsScreen` are not benchmarked.
- Although `androidx.benchmark.suppressErrors = "EMULATOR"` permits running on emulators, representative performance measurements require a physical device (some OEM background process freezers, such as Vivo `fast_freezer`, may suspend `com.satwik.macrobenchmark` mid-run if background execution is restricted).
