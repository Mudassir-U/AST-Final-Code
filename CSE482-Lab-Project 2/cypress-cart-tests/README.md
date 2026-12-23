# Cypress E2E Test Suite - saucedemo.com (CSE482 Automated Software Testing)

## Setup
```
npm install
```

## Running the tests

Open the interactive Cypress runner (good for watching tests run in a real
browser):
```
npx cypress open
```
Then choose "E2E Testing", pick a browser, and click any spec file under
`cypress/e2e`.

Run everything headlessly from the terminal (used for the required
passing-terminal screenshot):
```
npx cypress run
```

Run a single spec file:
```
npx cypress run --spec "cypress/e2e/login.cy.js"
```

## Site under test
https://www.saucedemo.com (configured as `baseUrl` in `cypress.config.js`)

Login credentials used throughout: `standard_user` / `secret_sauce`.

## File layout
```
cypress/e2e/login.cy.js        - Task 1: Login Test 1, 2, 3
cypress/e2e/navigation.cy.js   - Task 1: Navigation Test 1, 2
cypress/e2e/form.cy.js         - Task 1: Form Test 1 (full checkout flow)
cypress/e2e/assertions.cy.js   - Task 2: assertion types, negative assertion,
                                  alias practice, beforeEach hook, and use of
                                  the custom cy.login() command
cypress/support/commands.js    - Task 2: custom cy.login() command
cypress/support/e2e.js         - loads the custom commands before every spec
```

## Task 2 notes

### Assertion types used
- `should('be.visible')` - app logo
- `should('have.text', ...)` - first product name
- `should('have.attr', ...)` - first product image's `alt` attribute
- `should('not.exist')` - negative assertion, no error banner after login

### Alias
`assertions.cy.js` saves the first product name element with
`.as('firstItem')`, does an unrelated assertion in between, then reuses it
with `cy.get('@firstItem')` later in the same test.

### Custom command
`cy.login(username, password)` in `cypress/support/commands.js` replaces the
repeated visit/type/type/click login steps and is used in
`assertions.cy.js`. Task 1's spec files (`login.cy.js`, `navigation.cy.js`,
`form.cy.js`) log in manually instead, so each of the 6 required Task 1
tests independently satisfies "must use `cy.visit()`, `cy.get()`, and
`cy.should()`" and Task 1/Task 2 stay fully separate, as the assignment
asks.

### What I found difficult
The trickiest part was picking reliable selectors instead of guessing at CSS
classes that could change between site updates. Saucedemo exposes
`data-test` attributes on most interactive elements (e.g. the login error
banner), and once I started inspecting the DOM in the browser dev tools
instead of assuming class names, the tests became far more stable. The
other challenge was sequencing the checkout flow correctly (cart -> checkout
step one -> checkout step two -> finish), since skipping a required field
silently keeps you on the same page instead of throwing a visible error. I
solved both by running `cypress open` first to watch each step interactively
before switching to headless `cypress run` for the final check.

## Screenshot to include when submitting
A terminal or browser screenshot of `npx cypress run` showing all specs
passing.
