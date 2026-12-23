# SauceDemo QA Assessment

Java 17+, Selenium WebDriver and TestNG tests for https://www.saucedemo.com/.

## Task coverage

- Task 1: Manual login STD with 25 scenarios in `docs/SauceDemo_Login_STD.xlsx`.
- Task 2: Login automation for a valid user, incorrect password and locked-out user.
- Task 3: Price sorting (low to high and high to low) and unit tests for price order.
- Task 4: End-to-end purchase of the cheapest product, determined dynamically, with cart, checkout and total verification.
- Task 5: Review and correction of the supplied sorting test (ReviewedTest.java); findings and AI usage documented in AI_REPORT.md.

## Prerequisites

- JDK 17 or newer
- Maven 3.9+
- Google Chrome and internet access (Selenium Manager resolves the matching driver by default)

## Run the tests

```sh
mvn test
mvn test -Dheadless=true
```

Run only the price-order unit tests (no browser required):

```sh
mvn test -Dtest=PriceOrderTest
```

Run the corrected test from Task 5:

```sh
mvn test -Dtest=ReviewedTest -Dheadless=true
```

To use a particular Chrome binary and driver, supply
`-Dchrome.binary=/path/to/chrome -Dwebdriver.chrome.driver=/path/to/chromedriver`.

Each browser test opens a new browser in `@BeforeMethod` and closes it in
`@AfterMethod(alwaysRun = true)`. Explicit waits replace fixed sleeps.
The tests assert both authentication outcome and page state.

TestNG results are written to `target/surefire-reports/`.

## Verification status

All tests were successfully executed using GitHub Actions
with Java 17, Maven and Chrome in headless mode.

- Total tests: 19
- Passed: 19
- Failures: 0
- Errors: 0
- Skipped: 0

Build status: SUCCESS
Test execution date: December 23, 2026.
