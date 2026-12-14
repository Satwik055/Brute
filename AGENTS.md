## Test Documentation Guidelines

Whenever creating or modifying tests for a component or screen, create or update its corresponding `docs/README.md`.

Use the existing BruteButton test documentation as the reference for structure, formatting, terminology and level of detail.


## CI/CD Pipeline Protection

- NEVER modify, create, delete, rename, or move CI/CD workflows or pipeline configurations without explicit prior approval from the project maintainer.
- This applies to all files under `.github/workflows/` and related scripts, triggers, jobs, runners, permissions, caching, reporting, release versioning, signing, secrets configuration, artifact retention, deployment, and notifications.
- Do not indirectly alter CI/CD behaviour through refactoring, dependency updates, Gradle changes, or other configuration changes without approval.
- Read `docs/ci.md` and, for deployment-related work, `docs/cd.md` before proposing changes.
- Reading, inspecting, and analysing CI/CD configurations is permitted.
- Explain the exact proposed changes, purpose, and potential impact, then wait for explicit approval before implementing them.
- Approval is limited to the specific proposed change; it does not authorise subsequent modifications.
- Update the relevant CI/CD documentation whenever an approved change affects the documented strategy.
- This policy takes precedence over general implementation and refactoring instructions.

## Test Execution Policy

- NEVER execute tests without explicit user approval.
- Do not automatically run tests after implementing a feature,
  fixing a bug, refactoring, or making any code changes.
- This restriction applies to unit tests, functional tests,
  screenshot tests, instrumentation tests, and integration tests.
- Do not execute Gradle tasks that indirectly trigger tests.
- After completing changes, recommend the relevant tests and
  wait for user approval before executing them.
- Prefer running only tests relevant to the modified code.
- Never execute the entire test suite unless explicitly approved.
- Approval to run tests applies only to the current execution,
  not subsequent changes.
- Reading, analysing, and writing tests is permitted.
- Never claim that tests have passed without executing them.
- This policy overrides any other instruction requiring
  automatic test execution.

## Design System Protection

The `:designsystem` module is a protected module.

- NEVER modify, create, delete, rename, or move any files
  within the `designsystem/` directory without explicit
  user approval.
- This restriction applies to source code, resources,
  tests, screenshot baselines, documentation, and
  Gradle configuration.
- Do not indirectly modify the module through automated
  refactoring, formatting, or dependency updates.
- Reading and inspecting the module is permitted.
- If a task requires changes to the design system,
  explain the proposed changes and their necessity,
  then wait for explicit user approval before proceeding.
- Approval for one change does not authorize subsequent
  changes.
- This rule takes precedence over general implementation
  and refactoring instructions.
### Required document structure

1. **Test overview** — Total number of tests, broken down by testing category.
2. **Functional tests** — A table describing each test scenario and its expected behaviour.
3. **Screenshot tests** — A single table describing each visual scenario with `360 dp` and `200 dp` baseline links and expected visual behaviour (do not add a separate sample-values table).
4. **Common visual expectations** — Visual requirements applicable across screenshot test cases.
5. **Test environment** — Frameworks, Android API level, screen dimensions, density, orientation, theme, graphics mode and comparison threshold, wherever applicable.
6. **Running tests** — Exact Gradle commands for executing each test suite.
7. **Baseline update policy** — Instructions for regenerating, reviewing and verifying screenshot baselines.
8. **Coverage limitations** — Relevant scenarios that are not currently tested.

### Documentation rules

- Maintain one combined test document per component or screen.
- Store documentation in the `docs/README.md` directory structure alongside the corresponding test implementations.
- Inspect the actual test implementations before generating documentation.
- Describe what each test verifies, rather than merely listing its input parameters.
- Include relative links to test implementations and screenshot baselines.
- Use concise Markdown tables wherever appropriate.
- Do not invent test cases, assertions, configurations or coverage.
- Distinguish intended visual behaviour from explicitly enforced assertions.
- Do not introduce separate test IDs.
- Keep test counts and documented scenarios synchronized with the actual implementation.
- Omit testing categories that are not applicable.
- Keep documentation concise, consistent and understandable to both human developers and AI agents.

Documentation must be updated in the same change whenever test coverage, configuration or expected behaviour changes.