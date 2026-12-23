// Custom command (Task 2 - Custom Command requirement).
// Logs in with the given credentials instead of repeating the same
// three lines in every spec file.
Cypress.Commands.add("login", (username, password) => {
  cy.visit("/");
  cy.get("#user-name").type(username);
  cy.get("#password").type(password);
  cy.get("#login-button").click();
});
