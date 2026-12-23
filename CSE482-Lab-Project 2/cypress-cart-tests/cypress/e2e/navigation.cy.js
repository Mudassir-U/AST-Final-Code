describe("Navigation tests", () => {
  beforeEach(() => {
    // Task 1 files are self-contained and do not use the Task 2 custom
    // command, per "keep Task 1 and Task 2 test files separate".
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();
  });

  it("Navigation Test 1: clicking a sidebar menu link opens the products page", () => {
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");

    cy.get("#react-burger-menu-btn").click();
    cy.get("#inventory_sidebar_link").should("be.visible").click();
    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("have.text", "Products");
  });

  it("Navigation Test 2: visiting the cart page then returning to products", () => {
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");
    cy.get(".title").should("have.text", "Your Cart");

    cy.get("#continue-shopping").click();
    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("have.text", "Products");
  });
});
