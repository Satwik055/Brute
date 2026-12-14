# Continuous Deployment (CD) Strategy

## 1. Overview

Brute automatically publishes signed Android APKs to GitHub Releases using [release.yml](../.github/workflows/release.yml). CI and CD are separate workflows. See [CI strategy](ci.md).

## 2. Release lifecycle

1. Open a release PR from dev to master; both test suites run for non-documentation changes.
2. Review and merge the PR manually. Both test suites run again on the resulting master push (subject to documentation filtering).
3. The Github Release workflow starts on completion of Tests on master; its release job requires successful CI triggered by a push to master.
4. Check out the exact CI head SHA and detect documentation-only changes.
5. Generate the next patch version.
6. Configure JDK 17 and Gradle on an Ubuntu runner.
7. Decode the signing keystore and build the release APK.
8. Verify the APK signature and archive the R8 mapping.
9. Rename the APK and publish a GitHub Release with generated release notes and a tag targeting the tested commit.
10. Send a non-blocking Slack notification after successful publication.
11. Remove the temporary keystore even on failure.

There is no manual publication gate in release.yml. PR checks and dev activity do not publish releases. Direct pushes to master, if permitted, can also qualify. Master branch protection requires a PR and both test checks; see [CI strategy](ci.md). The release workflow publishes to GitHub Releases, not Google Play. The workflow_run definition must be present on the default branch (dev).

## 3. Documentation filtering

CD compares HEAD with its first parent. If all changed paths end in .md, deployment steps are skipped. Empty diffs are not treated as documentation-only. Renames are treated as deletions and additions. This assumes squash or merge commits; multi-commit pushes or rebase merges may not be classified correctly.

## 4. Versioning

The workflow finds the highest published stable tag matching v1.0.N, increments N, and exports VERSION_NAME and VERSION_CODE to Gradle. If no matching release exists, N starts at zero.

| Tag | versionName | versionCode |
|---|---|---:|
| v1.0.0 | 1.0.0 | 1 |
| v1.0.1 | 1.0.1 | 2 |
| v1.0.2 | 1.0.2 | 3 |

Major/minor changes require an explicit versioning strategy update. Preserve increasing version codes across all distributed APKs. Local builds default to versionName 1.0.0 and versionCode 1 unless overridden.

## 5. Signing and security

Repository Actions secrets:

| Secret | Purpose |
|---|---|
| KEYSTORE_BASE64 | Entire release keystore encoded as Base64 |
| KEYSTORE_PASSWORD | Keystore password |
| KEY_ALIAS | Signing key alias |
| KEY_PASSWORD | Signing key password |

The workflow decodes the keystore into a restricted temporary file and passes its path as KEYSTORE_PATH. [App Gradle configuration](../app/build.gradle.kts) consumes these environment variables. Base64 is not encryption. Never commit credentials or keystores; retain a secure backup of the original key and passwords. Use the same signing identity for normal APK updates.

Local signed APKs can still be generated through Android Studio's signing wizard. Without signing credentials, assembleRelease normally produces an unsigned APK.

## 6. Build and distribution

The workflow runs `./gradlew :app:assembleRelease`. R8 code optimization and resource shrinking are enabled. The design system is included as a dependency. Android apksigner verifies the resulting signature. The published asset is named Brute-v1.0.N.apk.

- [GitHub Releases](https://github.com/Satwik055/Brute/releases)
- [Workflow runs](https://github.com/Satwik055/Brute/actions)

## 7. Failure handling and limitations

- Failed CI prevents deployment; failed build, signature verification or mapping upload prevents the publication step.
- Inspect Actions logs for failures. Check whether a tag or release already exists before retrying a partially failed publication.
- R8 mapping artifacts are retained for 90 days; maintain a secure permanent backup per published release for crash retracing.
- The concurrency group prevents simultaneous release jobs but may replace pending runs and does not guarantee chronological ordering.
- CI tests debug variants; automated smoke testing of the signed release APK is not currently implemented. Signature verification is not functional testing.
- Slack notification failures do not fail the deployment. A missing webhook skips notification with a warning.

## 8. Slack release notifications

Create an Incoming Webhook for the desired Slack channel at https://api.slack.com/apps. Store its URL as the repository Actions secret `SLACK_WEBHOOK_URL` (Settings → Secrets and variables → Actions). Never commit the URL.

After successful publication, CD sends the version, direct APK download link and release notes link. Documentation-only changes and failed releases do not send notifications. Private repository links require appropriate GitHub access. Notification delivery must be verified on a subsequent successful release.

## 9. Maintenance

Keep this document aligned with the workflow and Gradle configuration. Obtain maintainer approval before modifying protected workflows, as described in [AGENTS.md](../AGENTS.md).
