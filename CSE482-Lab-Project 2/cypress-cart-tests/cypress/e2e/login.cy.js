describe("Login tests", () => {
  it("Login Test 1: valid username and password lands on the inventory page", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();
    cy.url().should("include", "/inventory.html");
    cy.get(".inventory_list").should("be.visible");
  });

  it("Login Test 2: incorrect password shows an error message", () => {
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("wrong_password");
    cy.get("#login-button").click();
    cy.get('[data-test="error"]').should("be.visible");
  });

  it("Login Test 3: empty fields show a validation message", () => {
    cy.visit("/");
    cy.get("#login-button").click();
    cy.get('[data-test="error"]').should("be.visible");
    cy.get('[data-test="error"]').should("contain.text", "Username is required");
  });
});
