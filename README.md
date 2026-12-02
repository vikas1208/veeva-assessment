# Veeva Technical Assessment - Web Test Automation

This is a multi-module Maven, Java, Selenium, Cucumber, and TestNG framework for the three NBA product websites specified in the assessment.

## Modules

- `automation-framework`: shared WebDriver, configuration, waits, hooks, logging, and report artifacts
- `core-product-tests`: Warriors test cases
- `derived-product1-tests`: Sixers test cases
- `derived-product2-tests`: Bulls test cases

Each product Page Object owns its named Selenium `By` locators and page actions. Cucumber step definitions call page methods and do not contain element selectors. Locator strings remain in the page layer by design; Page Object Model encapsulates them rather than eliminating selector definitions.

DP1 and DP2 execution details are logged to the console and the Extent report, including discovered slide/link data, validations, duplicate footer URLs, and generated artifact paths.

## Architecture

```mermaid
flowchart LR
    XML[TestNG XML] --> R[Cucumber Runner]
    MVN[Maven/CLI] --> R
    R --> F[Feature Files]
    F --> S[Step Definitions]
    S --> B[Page Object Methods]
    B --> D[Shared Driver Factory]
    D --> CH[Chrome/Firefox]
    S --> CFG[Parameter Configuration]
    S --> TD[JSON Test Data]
    S --> AR[Text/CSV Artifacts]
    AR --> RP[Cucumber/Extent Report]
```

## Prerequisites

- JDK 17 or later
- Apache Maven 3.8 or later
- Chrome and/or Firefox
- Internet access

No driver executable needs to be installed; WebDriverManager downloads the matching browser driver.

## Run the project

Build and compile all modules:

```bash
mvn clean test-compile
```

Run all test modules:

```bash
mvn test
```

Run in Chrome with a visible browser:

```bash
mvn test -Dbrowser=chrome -Dheadless=false
```

Run in Chrome headlessly:

```bash
mvn test -Dbrowser=chrome -Dheadless=true
```

Run in Firefox:

```bash
mvn test -Dbrowser=firefox -Dheadless=true
```

Run only one product tag:

```bash
mvn test -Dcucumber.tags="@cp"
mvn test -Dcucumber.tags="@dp1"
mvn test -Dcucumber.tags="@dp2"
```

Run one module:

```bash
mvn -pl core-product-tests -am test
mvn -pl derived-product1-tests -am test
mvn -pl derived-product2-tests -am test
```

## Configuration

URLs and browser settings are stored in `automation-framework/src/main/resources/config.properties` and can be overridden with Maven `-D` properties:

```bash
mvn test -Dbrowser=firefox -Dbase.url.cp=https://www.nba.com/warriors
```

Sixers expected carousel titles and durations can be maintained in:
`derived-product1-tests/src/test/resources/testdata/dp1-tickets.json`.

## Reports and artifacts

Generated output is written below each module's `target` directory:

- Cucumber HTML reports: `target/cucumber-reports`
- Warriors Men's Jackets (title, price, seller message across pages): `target/artifacts/warriors-mens-jackets.txt`
- Warriors video count: `target/artifacts/warriors-video-feed-count.txt`
- Sixers slides: `target/artifacts/dp1-tickets-slides.txt`
- Bulls footer links: `target/artifacts/bulls-footer-links.csv`

Test screenshots are attached for failed scenarios.

The live Warriors shop may require manual CAPTCHA completion in the Selenium browser. The jackets scenario waits for a person to complete the challenge and does not attempt to bypass it.

## Windows and macOS

This project uses Maven and relative paths; no Windows-only commands are used. Browser binary matching is handled dynamically by WebDriverManager.
