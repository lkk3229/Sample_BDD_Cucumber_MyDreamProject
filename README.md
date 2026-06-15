# Dream Portal BDD Cucumber Framework (Java + Selenium)

Architected BDD automation framework for the Dream Portal application:
<https://arjitnigam.github.io/myDreams/>

This project is a full conversion of the existing TestNG framework into a Cucumber-first implementation, preserving business coverage while improving readability, traceability, and product-owner collaboration through Gherkin specifications.

## What this framework covers

- Home page loading behavior and CTA visibility.
- Navigation behavior where **My Dreams** opens diary and totals in new tabs.
- Diary table quality rules (row count, valid type values, complete rows).
- Summary totals integrity and recurring-dream consistency.
- AI classification validation (single dream, diary-wide validation, Excel-driven validation).

## Stack

- Java 17
- Selenium WebDriver 4
- Cucumber 7 + TestNG runner
- WebDriverManager
- Apache POI (Excel-driven BDD validation)
- Log4j2
- ExtentReports (Spark HTML) + Cucumber HTML/JSON reports

## Project layout

```text
MyDreams_BDD_Cucumber/
|-- pom.xml
|-- README.md
|-- FRAMEWORK_GUIDE.md
`-- src/test/
    |-- java/com/dreamportal/bdd/
    |   |-- ai/
    |   |-- core/
    |   |-- hooks/
    |   |-- model/
    |   |-- pages/
    |   |-- runner/
    |   |-- steps/
    |   `-- utils/
    `-- resources/
        |-- config.properties
        |-- log4j2.xml
        `-- features/
            |-- home.feature
            |-- diary.feature
            |-- total.feature
            `-- ai.feature
```

## How to run

From `MyDreams_BDD_Cucumber` root:

```bat
mvn clean test
```

> Default execution is **headed** (`headless=false`) so browser activity is visible.

### Useful runs

```bat
mvn clean test -Dheadless=true
mvn clean test -Dbrowser=edge
mvn clean test -Dai.provider=local
mvn clean test -Dcucumber.filter.tags=@smoke
mvn clean test -Dcucumber.filter.tags="@ai and not @ui"
```

## Reporting artifacts

- Extent Spark HTML: `reports/ExtentReport_*.html`
- Cucumber HTML: `target/cucumber-reports/cucumber.html`
- Cucumber JSON: `target/cucumber-reports/cucumber.json`
- Rerun list: `target/rerun.txt`
- Logs: `logs/automation.log`
- Screenshots per UI scenario: `screenshots/`

Extent report is flushed at end of execution via Cucumber `@AfterAll` hook, so the HTML is finalized immediately after the run completes.

## Configuration

Key runtime controls in `src/test/resources/config.properties`:

- `browser=chrome|edge|firefox`
- `headless=false|true` (default is `false`)
- `base.url`, `diary.path`, `total.path`
- `ai.enabled=true|false`
- `ai.provider=auto|openai|local`

OpenAI key is read from environment variable first:

```bat
set OPENAI_API_KEY=sk-your-key
```

## Coverage traceability

Business requirements are mapped 1:1 to Gherkin scenarios in `src/test/resources/features/`.
This keeps acceptance criteria executable, reviewable, and CI-ready.

For framework internals and extension patterns, see `FRAMEWORK_GUIDE.md`.