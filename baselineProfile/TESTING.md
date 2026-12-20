# Baseline Profile Generation & Verification

## Overview

The `:baselineprofile` module (`com.android.test`, `androidx.baselineprofile`) generates Android ART Baseline Profiles and Startup Profiles for `:app` (`com.ironclad.brute`) and verifies their startup impact. See [Baseline Profile strategy](../docs/baseline-profile.md) and [Benchmarking strategy](../docs/benchmarking.md) for the high-level guides.

- **App configuration:** [app/build.gradle.kts](../app/build.gradle.kts) applies `androidx.baselineprofile` (`1.5.0-beta01`), adds `androidx.profileinstaller:profileinstaller` (`1.3.1`), and declares `"baselineProfile"(project(":baselineprofile"))`.
- **Module configuration:** [baselineProfile/build.gradle.kts](build.gradle.kts) configures `minSdk = 28`, `targetProjectPath = ":app"`, `baselineProfile { useConnectedDevices = true }`, and passes the dynamic `targetAppId` instrumentation argument per tested app variant.
- **Generated release profiles:** `:app:generateReleaseBaselineProfile` outputs [baseline-prof.txt](../app/src/release/generated/baselineProfiles/baseline-prof.txt) and [startup-prof.txt](../app/src/release/generated/baselineProfiles/startup-prof.txt) under `app/src/release/generated/baselineProfiles/`.

## Generators and benchmarks

| Class | Type | Scenarios | Documentation |
|---|---|---|---|
| [BaselineProfileGenerator](src/main/java/com/satwik/baselineprofile/BaselineProfileGenerator.kt) | Profile generator (`BaselineProfileRule`) | `generate` (collects cold startup & startup profile with `includeInStartupProfile = true`) | [Baseline profile docs](src/main/java/com/satwik/baselineprofile/docs/README.md) |
| [StartupBenchmarks](src/main/java/com/satwik/baselineprofile/StartupBenchmarks.kt) | Startup verification (`MacrobenchmarkRule`) | `startupCompilationNone` (`CompilationMode.None()`), `startupCompilationBaselineProfiles` (`CompilationMode.Partial(BaselineProfileMode.Require)`), 10 iterations each | [Baseline profile docs](src/main/java/com/satwik/baselineprofile/docs/README.md) |

## Running profile generation and benchmarks

From the repository root (with a connected physical device or emulator running API 33+, or rooted API 28+ for generation):

```powershell
.\gradlew.bat :app:generateReleaseBaselineProfile
```

In Android Studio, use the **Generate Baseline Profile for app** run configuration.

To run the baseline profile verification benchmarks:

```powershell
.\gradlew.bat :baselineprofile:connectedBenchmarkReleaseAndroidTest
```

For general startup and scroll frame-timing benchmarks without baseline-profile generation, see [`:macrobenchmark` testing](../macrobenchmark/TESTING.md).

## Reports and outputs

- **Generated profiles:** `app/src/release/generated/baselineProfiles/baseline-prof.txt` and `startup-prof.txt`.
- **Benchmark JSON metrics & Perfetto traces:** `build/outputs/connected_android_test_additional_output/<variant>/connected/<device>/` within this module.
- **Test pass/fail reports:** `build/reports/androidTests/connected/<variant>/index.html` and `build/outputs/androidTest-results/connected/<variant>/`.
- Baseline profile generation and verification require a connected device/emulator and are not executed in the GitHub Actions CI workflow (see [CI strategy](../docs/ci.md)).

## Updating profiles and tests

Update user journeys in [BaselineProfileGenerator](src/main/java/com/satwik/baselineprofile/BaselineProfileGenerator.kt), regenerate profiles on a physical/API 33+ device, keep [Baseline profile docs](src/main/java/com/satwik/baselineprofile/docs/README.md) synchronized, and follow the repository's [agent guidelines](../AGENTS.md).
