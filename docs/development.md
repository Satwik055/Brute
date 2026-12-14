# Local Development

## 1. Setup

- Install Android Studio with Android SDK 34 and platform tools.
- Use a Gradle-compatible JDK (CI currently uses JDK 17) and the checked-in Gradle wrapper.
- Clone Brute, open the repository root in Android Studio, and sync Gradle.
- Use an emulator or USB-debugging-enabled Android device (API 24 or later).

## 2. Build variants

The app module defines the release application ID `com.ironclad.brute`. The maintainer's local debug configuration adds `applicationIdSuffix = ".debug"` and `versionNameSuffix = "-debug"` in `app/build.gradle.kts`. Once committed, this allows debug (`com.ironclad.brute.debug`) and release (`com.ironclad.brute`) to coexist with separate app data. These local changes are not yet present on master at the time of writing.

Keep shared and release launcher resources in `app/src/main/res` and debug overrides in `app/src/debug/res`. Match the resource names referenced by the manifest, including adaptive and round icons where applicable. Do not overwrite main resources when customizing debug icons.

## 3. Build and run

Select the debug variant in Android Studio and run the app. Alternatively, from the repository root:

```sh
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

On Windows, replace `./gradlew` with `gradlew.bat` (or `.\gradlew.bat` in PowerShell). Debug APKs are normally under `app/build/outputs/apk/debug/`.

For release builds use `./gradlew :app:assembleRelease`. Release builds enable minification and resource shrinking; signing requires the credentials described in [CD strategy](cd.md).

## 4. Local testing

Run only the relevant suite, with maintainer approval when using an AI agent (see [AGENTS.md](../AGENTS.md)).

| Suite | Gradle command |
|---|---|
| App unit and screenshot verification | `./gradlew :app:verifyRoborazziDebug` |
| Design system unit and screenshot verification | `./gradlew :designsystem:verifyRoborazziDebug` |
| App instrumented tests (connected device) | `./gradlew :app:connectedDebugAndroidTest` |

Inspect module `build/reports/` and `build/test-results/` for failures. Review screenshot differences before intentionally updating golden images; do not regenerate baselines simply to hide failures. See [CI strategy](ci.md) for automated checks.

## 5. Configuration and secrets

Master still applies the Google Services plugin and includes Firestore at the time of writing. The maintainer has removed these locally; once that removal is committed, `google-services.json` is no longer required by the Google Services plugin. Until then, builds using that plugin require a matching Firebase client configuration for the application ID. Do not manually edit package names in Firebase configuration files.

Release version overrides (`VERSION_NAME`, `VERSION_CODE`) and signing variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) are described in [CD strategy](cd.md). Never commit signing credentials or webhook URLs. Slack release notifications are configured in GitHub Actions, not required for local debug builds.

## 6. Maintenance

Keep this guide synchronized with committed build configuration. Create temporary feature and fix branches from dev and open PRs targeting dev. Promote dev to master through a release PR; successful post-merge CI on master can publish a signed APK automatically. Preserve protected CI/CD and design system configurations. See [CI strategy](ci.md), [CD strategy](cd.md), and [AGENTS.md](../AGENTS.md).
