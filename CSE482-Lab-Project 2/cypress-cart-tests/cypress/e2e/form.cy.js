describe("Form test", () => {
  it("Form Test 1: completes the checkout form and sees a confirmation", () => {
    // Task 1 is self-contained and does not use the Task 2 custom command.
    cy.visit("/");
    cy.get("#user-name").type("standard_user");
    cy.get("#password").type("secret_sauce");
    cy.get("#login-button").click();

    // Add the first product to the cart
    cy.get(".inventory_item .btn_inventory").first().click();
    cy.get(".shopping_cart_link").click();
    cy.get("#checkout").click();

    // Fill out the checkout information form
    cy.get("#first-name").type("Ali");
    cy.get("#last-name").type("Khan");
    cy.get("#postal-code").type("54000");
    cy.get("#continue").click();

    // Finish the order
    cy.get("#finish").click();

    // Assert the confirmation message
    cy.get(".complete-header").should("have.text", "Thank you for your order!");
  });
});
