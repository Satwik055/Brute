# Baseline Profile Generator & Benchmarks

**Total tests:** 3 (1 profile generator in 1 class, 2 startup verification benchmarks in 1 class)

## 1. Profile Generation Tests

[BaselineProfileGenerator](../BaselineProfileGenerator.kt) uses `BaselineProfileRule().collect(...)` to record hot classes and methods into `:app`'s baseline and startup profiles.

| Test | Rule & options | Target app arg | What is collected |
|---|---|---|---|
| `generate` | `BaselineProfileRule`, `includeInStartupProfile = true` | `targetAppId` instrumentation arg | Presses Home (`pressHome()`), launches `MainActivity` via `startActivityAndWait()`, and generates [baseline-prof.txt](../../../../../../../../app/src/release/generated/baselineProfiles/baseline-prof.txt) and [startup-prof.txt](../../../../../../../../app/src/release/generated/baselineProfiles/startup-prof.txt) for DEX/AOT optimization. |

## 2. Verification Benchmark Tests

[StartupBenchmarks](../StartupBenchmarks.kt) compares cold startup latency with no compilation against Baseline Profile precompilation using `MacrobenchmarkRule.measureRepeated(...)` (`StartupMode.COLD`, `iterations = 10`, `StartupTimingMetric()`).

| Test | Compilation mode | Startup mode | Iterations | What is measured |
|---|---|---|---|---|
| `startupCompilationNone` | `CompilationMode.None()` | `StartupMode.COLD` | 10 | Presses Home in `setupBlock` (`pressHome()`), launches the default activity via `startActivityAndWait()`, and measures uncompiled cold startup timing. |
| `startupCompilationBaselineProfiles` | `CompilationMode.Partial(BaselineProfileMode.Require)` | `StartupMode.COLD` | 10 | Presses Home in `setupBlock` (`pressHome()`), launches the default activity via `startActivityAndWait()`, and verifies cold startup timing with Baseline Profiles applied. |

## 3. Test Environment

| Configuration | Value |
|---|---|
| Frameworks | `AndroidJUnit4`, Jetpack Macrobenchmark (`androidx.benchmark:benchmark-macro-junit4:1.5.0`), UIAutomator (`2.4.1`), Baseline Profile Gradle Plugin (`androidx.baselineprofile:1.5.0-beta01`), `androidx.profileinstaller:profileinstaller:1.3.1` |
| Generator module configuration | [baselineProfile/build.gradle.kts](../../../../../../../build.gradle.kts) (`com.android.test`, `androidx.baselineprofile`, `targetProjectPath = ":app"`, `useConnectedDevices = true`) |
| App wiring | [app/build.gradle.kts](../../../../../../../../app/build.gradle.kts) (`androidx.baselineprofile` plugin, `profileinstaller`, `"baselineProfile"(project(":baselineprofile"))`) |
| Target package argument | `targetAppId` populated dynamically per tested variant (`artifactsLoader.load(it)?.applicationId`) |
| SDK configuration | `minSdk = 28`, `compileSdk = 37`, `targetSdk = 37` (profile collection requires API 33+ or rooted API 28+) |
| Instrumentation runner | `androidx.test.runner.AndroidJUnitRunner` (`@LargeTest`) |
| Gradle configuration | `org.gradle.configuration-cache=true` in [gradle.properties](../../../../../../../../gradle.properties) |

## 4. Running Tests

From the project root in PowerShell (with a connected device or emulator running API 33+, or rooted API 28+):

**Generate release Baseline & Startup Profiles:**

```powershell
.\gradlew.bat :app:generateReleaseBaselineProfile
```

**Run Baseline Profile startup verification benchmarks:**

```powershell
.\gradlew.bat :baselineprofile:connectedBenchmarkReleaseAndroidTest
```

**Run a specific class directly:**

```powershell
.\gradlew.bat :baselineprofile:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.satwik.baselineprofile.StartupBenchmarks
```

## 5. Generated Profiles and Reports

- **Generated profile files:** [baseline-prof.txt](../../../../../../../../app/src/release/generated/baselineProfiles/baseline-prof.txt) and [startup-prof.txt](../../../../../../../../app/src/release/generated/baselineProfiles/startup-prof.txt) under `app/src/release/generated/baselineProfiles/`.
- **Verification benchmark JSON metrics and Perfetto traces:** `baselineProfile/build/outputs/connected_android_test_additional_output/<variant>/connected/<device>/`.
- **Pass/fail HTML and XML test reports:** `baselineProfile/build/reports/androidTests/connected/<variant>/index.html` and `baselineProfile/build/outputs/androidTest-results/connected/<variant>/`.

## 6. Coverage Limitations

- [BaselineProfileGenerator](../BaselineProfileGenerator.kt) currently captures only initial launch (`pressHome()` + `startActivityAndWait()`); waiting for async student list loading, scrolling the student list, and navigating to `DetailsScreen` are marked as `TODO`s.
- [StartupBenchmarks](../StartupBenchmarks.kt) calls `startActivityAndWait()` without waiting on `reportFullyDrawn()` for asynchronous content completion (`TODO`).
- Note on path casing: [settings.gradle.kts](../../../../../../../../settings.gradle.kts) includes `:baselineprofile` while the module folder on disk is named `baselineProfile/` (case-insensitive on Windows, but would require matching directory casing if built on Linux/CI).
