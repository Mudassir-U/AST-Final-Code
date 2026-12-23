# Shopping Cart - Cucumber BDD Suite (CSE482 Automated Software Testing)

## Requirements
- Java 17+
- Maven 3.6+

## Setup
```
git clone <your-repo-url>
cd cucumber-shopping-cart
mvn test
```
This compiles `shop.Cart`, runs every scenario in
`src/test/resources/features/cart.feature` via the JUnit 5 Platform Suite
runner (`src/test/java/runner/RunCucumberTest.java`), and writes HTML/JSON
reports to `target/cucumber-report.html` / `target/cucumber-report.json`.

## Run commands

Run everything:
```
mvn test
```

Run only the smoke-tagged scenarios:
```
mvn test -Dcucumber.filter.tags="@smoke"
```

Run the regression suite:
```
mvn test -Dcucumber.filter.tags="@regression"
```

Run everything except the negative scenarios:
```
mvn test -Dcucumber.filter.tags="not @negative"
```

Run only the negative scenarios:
```
mvn test -Dcucumber.filter.tags="@negative"
```

## Project layout
```
src/main/java/shop/Cart.java              - cart business logic
src/test/java/runner/RunCucumberTest.java - JUnit 5 Cucumber suite runner
src/test/java/steps/World.java            - shared scenario state (picocontainer)
src/test/java/steps/Hooks.java            - @Before / @After / @AfterStep
src/test/java/steps/CartSteps.java        - step definitions + custom {money} type
src/test/resources/features/cart.feature  - Gherkin specification
src/test/resources/junit-platform.properties
```

## What's covered
- Task 1A: Maven project, runner, confirmed `mvn test` runs
- Task 1B: 6+ scenarios (add item, add twice, remove, empty total, mixed
  subtotal, shipping charged/free)
- Task 1C: step definitions using Cucumber Expressions `{string}`, `{int}`
  and `{double}` (see "the subtotal should be exactly {double} dollars"),
  8+ reused steps
- Task 1D: `Cart.java` business logic, no logic in step classes
- Task 1E: 3 negative scenarios (qty 0, 11th unit, removed item absent),
  each asserting the exact error message
- Task 2A: `Background` + one `Scenario Outline` (7 rows, all inside the
  one outline: the exact $99 and $100 SAVE20 boundary values, the $50
  shipping boundary on both sides, SAVE10, and an invalid discount code -
  matching the assignment's literal wording)
- Task 2B: Data table step (`the customer adds these items:`) using
  `DataTable.asMaps()`
- Task 2C: Custom `@ParameterType` for `{money}` (e.g. `$12.50`), used in two
  `Then` steps
- Task 2D: `@Before`, `@After`, `@AfterStep` hooks in `Hooks.java`, logging via
  the `Scenario` object on failure
- Task 2E: Tags `@smoke`, `@regression`, `@negative` + filter commands above
- Task 2F: HTML + JSON reporting configured via `cucumber.plugin`
- Task 2G: Shared `World` class injected via `cucumber-picocontainer`
  (`pom.xml` dependency), holding the cart + caught exception; all three
  error rules (qty < 1, qty > 10, invalid discount code) are triggered in a
  `When` step and asserted in a `Then` step

## Before submitting: commit the HTML report
`target/` is gitignored, but the assignment requires the HTML report to be
in the repo. After running `mvn test`, copy it into the tracked `reports/`
folder and commit that copy:
```
cp target/cucumber-report.html reports/
git add reports/cucumber-report.html
git commit -m "Add cucumber HTML report"
```

## Screenshots to include when submitting
1. Console output of `mvn test` BEFORE step definitions existed, showing the
   undefined-step snippets Cucumber generates.
2. Console/report output showing all scenarios passing.
3. Console output of one tag-filtered run (e.g. `-Dcucumber.filter.tags="@smoke"`).
