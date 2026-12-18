# Baseline Profile Strategy

## 1. Overview

Brute uses **Android Baseline Profiles** and **Startup Profiles** to precompile critical startup code paths with ART and optimize DEX layout for release builds. Verification benchmarks comparing uncompiled startup against Baseline Profile startup are documented separately in [Benchmarking strategy](benchmarking.md).

## 2. Configuration

| Setting | Value | Source |
|---|---|---|
| Baseline Profile plugin | `androidx.baselineprofile` (`1.5.0-beta01`) | [libs.versions.toml](../gradle/libs.versions.toml), [build.gradle.kts](../build.gradle.kts) |
| Profile Installer library | `androidx.profileinstaller:profileinstaller` (`1.3.1`) | [app/build.gradle.kts](../app/build.gradle.kts) |
| Generator module wiring | `"baselineProfile"(project(":baselineprofile"))` | [app/build.gradle.kts](../app/build.gradle.kts) |
| Module inclusion | `include(":baselineprofile")` (folder `baselineProfile/`) | [settings.gradle.kts](../settings.gradle.kts) |
| Generator module plugins | `com.android.test`, `androidx.baselineprofile` | [baselineProfile/build.gradle.kts](../baselineProfile/build.gradle.kts) |
| Execution target | `baselineProfile { useConnectedDevices = true }` | [baselineProfile/build.gradle.kts](../baselineProfile/build.gradle.kts) |
| Dynamic target app ID | `targetAppId` populated from `v.testedApks` | [baselineProfile/build.gradle.kts](../baselineProfile/build.gradle.kts) |
| SDK configuration | `minSdk = 28`, `compileSdk = 37`, `targetSdk = 37` (collection requires API 33+ or rooted API 28+) | [baselineProfile/build.gradle.kts](../baselineProfile/build.gradle.kts) |
| Configuration cache | `org.gradle.configuration-cache=true` | [gradle.properties](../gradle.properties) |

## 3. Profile Generation

[BaselineProfileGenerator](../baselineProfile/src/main/java/com/satwik/baselineprofile/BaselineProfileGenerator.kt) collects rules using `BaselineProfileRule().collect(...)` with `includeInStartupProfile = true`:

- Reads `targetAppId` from instrumentation arguments.
- Executes `pressHome()` and `startActivityAndWait()` to capture the initial startup path.
- Writes generated release profile artifacts into `:app`:
  - [baseline-prof.txt](../app/src/release/generated/baselineProfiles/baseline-prof.txt)
  - [startup-prof.txt](../app/src/release/generated/baselineProfiles/startup-prof.txt)

For module-level test registration and scenario tables, see [`:baselineprofile` testing](../baselineProfile/TESTING.md) and [Baseline profile docs](../baselineProfile/src/main/java/com/satwik/baselineprofile/docs/README.md).

## 4. Generating & Verifying Profiles

From the repository root in PowerShell (with a connected Android device or emulator on API 33+, or rooted API 28+):

```powershell
.\gradlew.bat :app:generateReleaseBaselineProfile
```

In Android Studio, run the **Generate Baseline Profile for app** configuration.

To run the startup verification comparison benchmarks after generating profiles:

```powershell
.\gradlew.bat :baselineprofile:connectedBenchmarkReleaseAndroidTest
```

## 5. Known Limitations

- [BaselineProfileGenerator](../baselineProfile/src/main/java/com/satwik/baselineprofile/BaselineProfileGenerator.kt) currently captures only initial app startup (`pressHome()` + `startActivityAndWait()`); waiting for async content load, scrolling the student list, and navigating to `DetailsScreen` remain unimplemented (`TODO`).
- [settings.gradle.kts](../settings.gradle.kts) includes `:baselineprofile` while the module folder on disk is `baselineProfile/` (case-insensitive on Windows, but case-sensitive filesystems such as Linux/CI would require matching directory casing).
- Profile generation runs manually against a local device/emulator and is not part of GitHub Actions CI (see [CI strategy](ci.md)).
