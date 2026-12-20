# Continuous Integration (CI) Strategy

## 1. Overview

Brute uses GitHub Actions for continuous integration to ensure code quality, functional correctness, and visual consistency across its Android modules.

The CI pipeline follows a module-oriented architecture, prioritising simplicity, scalability, maintainability, and clear reporting.

## 2. CI Architecture

The project maintains a single CI workflow defined in `.github/workflows/ci.yml`.

Each module has dedicated CI jobs.

| Module | CI Job | Runner | Execution Order |
|---|---|---|---|
| `:app` | Lint Checks | Ubuntu | After Detect Changes |
| `:app` | Application Tests | Ubuntu | After Lint Checks |
| `:core:network` | Core Network Tests | Ubuntu | After Lint Checks |
| `:core:data` | Core Data Tests | Ubuntu | After Lint Checks |
| `:feature:home` | Feature Home Tests | Ubuntu | After Lint Checks |
| `:feature:detail` | Feature Detail Tests | Ubuntu | After Lint Checks |
| `:feature:search` | Feature Search Tests | Ubuntu | After Lint Checks |
| `:designsystem` | Design System Tests | Ubuntu | After Lint Checks |

After `Detect Changes`, **Lint Checks** runs first. Once `Lint Checks` succeeds, eligible test jobs (`Application Tests`, `Core Network Tests`, `Core Data Tests`, `Feature Home Tests`, `Feature Detail Tests`, `Feature Search Tests`, and `Design System Tests`) run in parallel on independent runners. The six non-design-system test jobs are defined via a single `module-tests` GitHub Actions `strategy.matrix` (`fail-fast: false`) to avoid workflow duplication while preserving independent check names, runners, and artifacts; `Design System Tests` remains a separate job because it is skipped on `dev` PRs. If `Lint Checks` fails, downstream test jobs fail immediately before executing Gradle tests.

### Design rationale

- Fail-fast linting prevents running unit, integration, and screenshot test suites on unformatted or broken code.
- Independent module-level and check-level pass/fail statuses.
- Clear visibility in GitHub Actions.
- Parallel test execution after linting to reduce overall feedback time.
- Easy extension as new modules or checks are introduced.

## 3. Workflow Triggers

| Event | Detect Changes | Lint Checks | Application Tests | Feature Tests (`home`, `detail`, `search`) | Design System Tests |
|---|---|---|---|---|---|
| PR targeting `dev` | Run | Run | Run (after Lint Checks) | Run (after Lint Checks) | Skip |
| PR targeting `master` | Run | Run | Run (after Lint Checks) | Run (after Lint Checks) | Run (after Lint Checks) |
| PR merge to `master` (`push` event) | Run | Run | Run (after Lint Checks) | Run (after Lint Checks) | Run (after Lint Checks) |
| Direct push to `dev` or `master` | Not allowed (PRs only) | Not allowed (PRs only) | Not allowed (PRs only) | Not allowed (PRs only) | Not allowed (PRs only) |

Direct pushes to `dev` and `master` are not allowed; only pull requests are permitted. The `push` trigger on `master` in `.github/workflows/ci.yml` executes on PR merges into `master`. The table assumes non-documentation changes. Design System Tests are intentionally skipped on PRs targeting `dev` regardless of changed files. Production PRs, `dev` PRs, and post-merge `master` CI run Lint Checks first, followed by eligible test jobs. Automated weekly Dependabot Gradle PRs configured in [.github/dependabot.yml](../.github/dependabot.yml) follow the same PR trigger rules.

### Documentation-only filtering

- Detect Changes compares the PR head against its merge base, or the before and after commits for a push.
- If every changed path ends in `.md`, all test and linting jobs are skipped. GitHub treats skipped jobs as successful for required status checks.
- Non-Markdown changes, mixed changes and empty diffs run the eligible jobs shown above.
- Renames are evaluated as deletions and additions.
- If change detection fails, eligible downstream jobs fail rather than silently skipping; Design System Tests remain skipped on `dev` PRs.
- Workflow-level path exclusions are not used.

Changed-module filtering is not implemented; design system execution is filtered by suite.

## 4. Test Execution Strategy

Gradle is responsible for test discovery and execution. GitHub Actions is responsible for orchestration and reporting.

### Application Tests

Command:

`./gradlew :app:testDebugUnitTest`

Executes the application's navigation tests in `:app` (`com.ironclad.brute.navigation.*`). See [Application testing](../app/TESTING.md) for local execution.

### Core Module Tests

- **Core Network Tests:** `./gradlew :core:network:test`
- **Core Data Tests:** `./gradlew :core:data:test`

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

`./gradlew :designsystem:testDebugUnitTest --tests "com.satwik.suites.UnitTestSuite" --tests "com.satwik.suites.ScreenshotTestSuite" -Proborazzi.test.verify=true`

Executes the registered unit and screenshot suites in one CI step, with Roborazzi verification enabled. See [Design system testing](../designsystem/TESTING.md) for suite membership and local execution.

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
- Available screenshot comparison images (`app-screenshot-differences`, `feature-home-screenshot-differences`, `feature-detail-screenshot-differences`, `feature-search-screenshot-differences`, `designsystem-screenshot-differences`).
- Lint reports (`app-lint-reports`: `app/build/reports/ktlint/`, `app/build/reports/detekt/`, and `app/build/reports/lint-results-debug.*`).
- Test or check failure information.

Artifacts are retained for 14 days.

Screenshot baselines must not be automatically regenerated by CI.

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

- Dependabot PRs target `dev`, triggering **Application Tests** and **Lint Checks** (non-documentation changes).
- **Design System Tests** remain skipped on PRs targeting `dev` and run when changes are promoted from `dev` to `master`. If a Dependabot PR modifies `:designsystem` dependencies (such as Compose, Robolectric, AGP, or Kotlin), run `:designsystem` tests locally or verify carefully before merging to `dev`.
- Auto-merge is disabled; every Dependabot PR requires manual review and merge after required checks pass.

## 11. Source of Truth

- `.github/workflows/ci.yml` — CI implementation.
- `.github/dependabot.yml` — Automated weekly Gradle dependency update PRs.
- `docs/ci.md` — CI architecture, strategy, and design decisions.
- `AGENTS.md` — Agent-specific rules and restrictions.

The workflow implementation and its documentation must remain consistent.