# BDD Framework Guide - Dream Portal

## 1) Architecture principles

This framework is designed with enterprise-grade automation patterns:

- **Behavior-first design**: Gherkin features are the primary test contract.
- **Layered implementation**: Feature -> Step Definitions -> Page Objects -> Selenium.
- **Runtime isolation**: ThreadLocal driver and per-scenario context support parallel execution.
- **Deterministic automation**: Config-driven runs, stable waits, and offline AI fallback.
- **Auditability**: Extent Spark report + Cucumber HTML/JSON evidence, logs, and screenshot trail.

## 2) Layers and responsibilities

- `features/*.feature`
  - Human-readable acceptance criteria.
  - Tagged for targeted execution (`@smoke`, `@regression`, `@ai`, `@ui`).

- `steps/DreamPortalSteps.java`
  - BDD orchestration logic.
  - Assertions at business-rule level.
  - Scenario context handoffs between steps.

- `pages/*Page.java`
  - UI interaction contracts.
  - Locator encapsulation and synchronization behavior.

- `hooks/CucumberHooks.java`
  - Scenario lifecycle: browser bootstrap/teardown for UI-tagged scenarios.
  - Automatic screenshot capture and Cucumber attachment.
  - Extent scenario lifecycle management and suite-end flush.

- `reports/ExtentManager.java`
  - Singleton ExtentReports manager with ThreadLocal scenario node support.
  - Controlled `flush()` in Cucumber `@AfterAll` to guarantee finalized report output.

- `core/*`
  - `ConfigManager`: property and system override resolution.
  - `DriverManager`: browser lifecycle, browser strategy, ThreadLocal storage.
  - `ContextStore` + `ScenarioContext`: scenario-scoped data exchange.

- `ai/*`
  - Classifier abstraction with provider strategy (`auto`, `openai`, `local`).
  - Deterministic local model for reproducible CI execution.

- `utils/*`
  - Screenshot persistence and Excel utility services.
  - Data seeding for repeatable AI data-driven validation.

## 3) Execution model

- Cucumber is executed through TestNG in `runner/BddTestRunner.java`.
- Parallel scenario execution is enabled in the runner data provider.
- Surefire picks runner classes (`**/*Runner.java`).
- Default execution mode is **headed** (`headless=false`) for visible browser execution.
- Artifacts are generated under `target/cucumber-reports` and `reports/`.

## 4) Feature and tag strategy

Recommended tag usage:

- `@smoke`: short release gates.
- `@regression`: full functional confidence pass.
- `@ui`: browser-dependent scenarios only.
- `@ai`: classifier scenarios.

Execution examples:

```bat
mvn clean test -Dcucumber.filter.tags=@smoke
mvn clean test -Dcucumber.filter.tags="@regression and not @ai"
mvn clean test -Dcucumber.filter.tags="@ai and not @ui"
```

## 5) Design decisions from TestNG -> BDD conversion

- Existing POM and data rules were preserved and expressed as Gherkin.
- Assertions were moved from method-level tests into behavior statements.
- Shared logic (driver, waits, config, AI model, Excel seed data) was retained and refactored for Cucumber flow.
- UI and non-UI AI scenarios were separated via tagging to reduce unnecessary browser startup.

## 6) How to add a new business flow

1. Add a scenario to a feature file under `src/test/resources/features/`.
2. Implement new step methods in `steps/DreamPortalSteps.java` (or a new step class if domain grows).
3. If UI interaction is needed, add/extend methods in relevant page object class.
4. Keep assertions business-facing and readable.
5. Execute targeted tags and verify report output.

## 7) CI/CD integration notes

- Local default is headed for observability; set `-Dheadless=true` in CI agents.
- Use tag-gated stages (`@smoke` pre-merge, `@regression` nightly).
- Archive these artifacts:
  - `reports/ExtentReport_*.html`
  - `target/cucumber-reports/cucumber.html`
  - `target/cucumber-reports/cucumber.json`
  - `logs/automation.log`
  - `screenshots/`
- Extent is flushed after suite completion via `@AfterAll`, so archived HTML is always finalized.
- Inject secrets via environment variables (`OPENAI_API_KEY`), never commit keys.

## 8) Maintainability standards

- Keep page objects free from assertions.
- Keep selectors page-local and stable.
- Use scenario context only for cross-step state, not business logic.
- Fail with explicit assertion messages tied to requirement intent.
- Enforce small, independent scenarios over long chained workflows.