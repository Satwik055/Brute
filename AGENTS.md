## Test Documentation Guidelines

Whenever creating or modifying tests for a component or screen, create or update its corresponding `docs/README.md`.

Use the existing BruteButton test documentation as the reference for structure, formatting, terminology and level of detail.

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