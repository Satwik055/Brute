# Continuous Integration (CI) Strategy

## 1. Overview

Brute uses GitHub Actions for continuous integration to ensure code quality, functional correctness, and visual consistency across its Android modules.

The CI pipeline follows a module-oriented architecture, prioritising simplicity, scalability, maintainability, and clear reporting.

## 2. CI Architecture

The project maintains a single CI workflow defined in `.github/workflows/ci.yml`.

Each module has dedicated CI jobs.

| Module | CI Job | Runner | Execution Order |
|---|---|---|---|
| `:app` | Lint Checks | Ubuntu | First |
| `:app` | Application Tests | Ubuntu | After Lint Checks |
| `:core:network` | Core Network Tests | Ubuntu | After Lint Checks |
| `:core:data` | Core Data Tests | Ubuntu | After Lint Checks |
| `:feature:home` | Feature Home Tests | Ubuntu | After Lint Checks |
| `:feature:detail` | Feature Detail Tests | Ubuntu | After Lint Checks |
| `:feature:search` | Feature Search Tests | Ubuntu | After Lint Checks |
| `:designsystem` | Design System Tests | Ubuntu | After Lint Checks |

**Lint Checks** runs first. Once `Lint Checks` succeeds, all 7 test jobs (`Application Tests`, `Core Network Tests`, `Core Data Tests`, `Feature Home Tests`, `Feature Detail Tests`, `Feature Search Tests`, and `Design System Tests`) run in parallel on independent runners via a single `module-tests` GitHub Actions `strategy.matrix` (`fail-fast: false`), preserving independent check names, runners, and artifacts. If `Lint Checks` fails, downstream test jobs are skipped.

### Design rationale

- Fail-fast linting prevents running unit, integration, and screenshot test suites on unformatted or broken code.
- Independent module-level and check-level pass/fail statuses.
- Clear visibility in GitHub Actions.
- Parallel test execution after linting to reduce overall feedback time.
- Easy extension as new modules or checks are introduced.

## 3. Workflow Triggers

| Event | Lint Checks | Application Tests | Core & Feature Tests | Design System Tests |
|---|---|---|---|---|
| PR targeting `dev` | Run | Run (after Lint Checks) | Run (after Lint Checks) | Run (after Lint Checks) |
| PR targeting `master` | Run | Run (after Lint Checks) | Run (after Lint Checks) | Run (after Lint Checks) |
| PR merge to `master` (`push` event) | Run | Run (after Lint Checks) | Run (after Lint Checks) | Run (after Lint Checks) |
| Direct push to `dev` or `master` | Not allowed (PRs only) | Not allowed (PRs only) | Not allowed (PRs only) | Not allowed (PRs only) |

Direct pushes to `dev` and `master` are not allowed; only pull requests are permitted. The `push` trigger on `master` in `.github/workflows/ci.yml` executes on PR merges into `master`. All jobs run unconditionally on every eligible event (no documentation-only filtering). Automated weekly Dependabot Gradle PRs configured in [.github/dependabot.yml](../.github/dependabot.yml) follow the same PR trigger rules.

## 4. Test Execution Strategy

Gradle is responsible for test discovery and execution. GitHub Actions is responsible for orchestration and reporting.

### Application Tests

Command:

`./gradlew :app:testDebugUnitTest`

Executes the application's navigation tests in `:app` (`com.ironclad.brute.navigation.*`). See [Application testing](../app/TESTING.md) for local execution.

### Core Module Tests

- **Core Network Tests:** `./gradlew :core:network:jvmTest`
- **Core Data Tests:** `./gradlew :core:data:jvmTest`

### Feature Module Tests

Each feature module runs its unit, integration, scrolling, and Roborazzi screenshot tests in an independent CI job:

- **Feature Home Tests:** `./gradlew :feature:home:testDebugUnitTest --tests "com.ironclad.brute.feature.home.suite.HomeTestSuite" -Proborazzi.test.verify=true`
- **Feature Detail Tests:** `./gradlew :feature:detail:testDebugUnitTest --tests "com.ironclad.brute.feature.detail.suite.DetailTestSuite" -Proborazzi.test.verify=true`
- **Feature Search Tests:** `./gradlew :feature:search:testDebugUnitTest --tests "com.ironclad.brute.feature.search.suite.SearchTestSuite" -Proborazzi.test.verify=true`

### Application Lint Checks

Command:

`./gradlew :app:ktlintCheck :app:detekt :app:lintDebug --continue`

Runs three lint checks for `:app` in a dedicated CI step (`--continue` ensures all three tools run and generate reports even if an earlier check fails):

| Tool | Gradle Task | Configuration | Purpose |
|---|---|---|---|
| ktlint | `:app:ktlintCheck` | [.editorconfig](../.editorconfig) | Enforces Kotlin formatting rules across `:app` (`kotlinScript`, `main`, `test`, and `androidTest`). |
| Detekt | `:app:detekt` | [config/detekt/detekt.yml](../config/detekt/detekt.yml) | Performs Kotlin code smell, complexity, and style linting across `:app`. |
| Android Lint | `:app:lintDebug` | Default AGP Lint rules | Checks Android API usage, unused resources, version/SDK issues, and correctness in `:app`. |

### Design System Tests

Command:

`./gradlew :designsystem:testAndroidHostTest --tests "com.satwik.suites.AndroidFunctionalTestSuite" --tests "com.satwik.suites.AndroidScreenshotTestSuite" -Proborazzi.test.verify=true`

Executes `AndroidFunctionalTestSuite` (15 tests) and `AndroidScreenshotTestSuite` (30 tests), both inheriting shared scenarios from `commonTest`, in one CI step with Roborazzi verification enabled. See [Design system testing](../designsystem/TESTING.md) for suite membership and local execution.

### iOS Verification (Manual)

Defined in `.github/workflows/ios-build.yml` and triggered manually via `workflow_dispatch` on `macos-latest`:

- Compiles all 6 KMP modules (`:core:model`, `:core:network`, `:core:data`, `:core:logging`, `:core:analytics`, `:designsystem`) for both `iosArm64` and `iosSimulatorArm64`.
- Accepts an optional `screenshot_mode` input:
  - `none` (default): compile-only verification.
  - `record`: runs `./gradlew :designsystem:recordRoborazziIosSimulatorArm64` and uploads `designsystem/src/iosTest/kotlin/com/satwik/designsystem/screenshotTests/golden/` as `designsystem-ios-baselines` for manual review and commit.
  - `verify`: runs `./gradlew :designsystem:verifyRoborazziIosSimulatorArm64` and uploads any `*_actual.png` / `*_compare.png` diffs under `designsystem/src/iosTest/` as `designsystem-ios-screenshot-differences`.

### Automatic Test Discovery

Individual test classes, components, and test cases must not be hardcoded into the CI workflow.

Adding, removing, or renaming tests should not require changes to the CI configuration.

Gradle executes the selected suites; their JUnit suite classes maintain explicit test-class membership. CI references suite names rather than individual component tests.

## 5. Failure Handling

- `Lint Checks` runs before `Application Tests` and `Design System Tests`. If `Lint Checks` fails, eligible downstream test jobs fail immediately before checking out code or invoking Gradle.
- Each module reports its test status independently.
- Once `Lint Checks` passes, failure in one eligible test module does not prevent the other eligible test module from executing.
- A failed test or lint check causes its corresponding CI job to fail.
- Test and lint failures must not be silently ignored.
- Available reports and screenshot differences are uploaded even when checks fail.

## 6. Reports and Artifacts

Each module and job maintains independent CI artifacts containing:

- Gradle HTML test reports (`app-test-reports`, `core-network-test-reports`, `core-data-test-reports`, `feature-home-test-reports`, `feature-detail-test-reports`, `feature-search-test-reports`, `designsystem-test-reports`).
- JUnit XML test results.
- Available screenshot comparison images (`app-screenshot-differences`, `feature-home-screenshot-differences`, `feature-detail-screenshot-differences`, `feature-search-screenshot-differences`, `designsystem-screenshot-differences` from `src/test/` and `src/androidHostTest/`).
- Lint reports (`app-lint-reports`: `app/build/reports/ktlint/`, `app/build/reports/detekt/`, and `app/build/reports/lint-results-debug.*`).
- Test or check failure information.

Artifacts are retained for 14 days.

Screenshot baselines are not automatically committed or regenerated by PR CI; manual `ios-build.yml` `record` runs upload candidate baselines as an artifact for review and commit.

## 7. Scalability Guidelines

As the project grows:

- Organise CI around modules rather than individual test classes.
- Avoid unnecessary runners for individual components or test categories.
- Reuse common workflow configurations when duplication becomes significant.
- Introduce dependency-aware execution only when CI execution time or resource consumption justifies it.
- Preserve clear module-level reporting.

Avoid introducing unnecessary CI complexity without a demonstrated requirement.

## 8. CI Governance

Any changes to the CI architecture, workflow triggers, test execution strategy, failure handling, or reporting must receive explicit approval from the project maintainer.

This document must be updated whenever an approved change alters the CI strategy.

## 9. Branch Management and Merge Policy

### Development and release flow

Direct pushes to `dev` and `master` are not allowed; only pull requests are allowed.

1. Create temporary feature or fix branches from `dev`.
2. Open PRs targeting `dev`; Application Tests are the required test check.
3. Review and merge manually after required checks pass.
4. Open a release PR from `dev` to `master`; both test suites are required checks.
5. Merge manually after successful CI. Both suites and Lint Checks run again on the resulting `master` merge push, and successful eligible CI leads to automatic release publication (see [CD strategy](cd.md)).

### Repository settings verified on 2026-12-14

- `dev` is the default branch.
- Direct pushes to `dev` and `master` are blocked; only pull requests are allowed.
- Development Branch Protection is active and explicitly targets `refs/heads/dev`. It requires PRs and Application Tests, blocks direct pushes, deletion, and force pushes, and requires zero approving reviews.
- Master Branch Protection is active and explicitly targets `refs/heads/master`. It requires PRs and both Application Tests and Design System Tests, blocks direct pushes, deletion, and force pushes, and requires zero approving reviews.
- Note: `Lint Checks` runs on PRs to both `dev` and `master` as an independent status check; add it to branch protection required checks on GitHub if you want failed lint checks to hard-block merges.
- Auto-merge is disabled and automatic head-branch deletion is enabled. Temporary branches are cleaned up where GitHub permits.
- Retain both long-lived branches; both are protected against deletion.

## 10. Automated Dependency Updates (Dependabot)

Dependabot is configured in [.github/dependabot.yml](../.github/dependabot.yml) to propose automated Gradle dependency update pull requests.

| Setting | Value |
|---|---|
| Package ecosystem | `gradle` |
| Directory | `/` (checks version catalog and Gradle build files across modules) |
| Schedule | `weekly` |
| Target branch | `dev` (repository default branch) |

### CI and review behavior

- Dependabot PRs target `dev`, triggering **Lint Checks** followed by all 7 test jobs (including **Design System Tests**).
- Auto-merge is disabled; every Dependabot PR requires manual review and merge after required checks pass.

## 11. Source of Truth

- `.github/workflows/ci.yml` — PR and `master` CI implementation.
- `.github/workflows/ios-build.yml` — Manual macOS iOS compilation and screenshot verification workflow.
- `.github/dependabot.yml` — Automated weekly Gradle dependency update PRs.
- `docs/ci.md` — CI architecture, strategy, and design decisions.
- `AGENTS.md` — Agent-specific rules and restrictions.

The workflow implementation and its documentation must remain consistent.