describe("Assertion, alias and custom command practice", () => {
  // beforeEach hook requirement: visits/logs in before every test in this file
  beforeEach(() => {
    cy.login("standard_user", "secret_sauce"); // uses the custom command
  });

  it("Assertion 1: the app logo is visible", () => {
    cy.get(".app_logo").should("be.visible");
  });

  it("Assertion 2: the first product's name has the expected text", () => {
    cy.get(".inventory_item_name")
      .first()
      .should("have.text", "Sauce Labs Backpack");
  });

  it("Assertion 3: the first product image has the expected alt attribute", () => {
    cy.get("img.inventory_item_img")
      .first()
      .should("have.attr", "alt", "Sauce Labs Backpack");
  });

  it("Negative assertion: no error message exists after a successful login", () => {
    cy.get('[data-test="error"]').should("not.exist");
  });

  it("Alias practice: save an element as an alias and reuse it later", () => {
    cy.get(".inventory_item_name").first().as("firstItem");

    // some other interaction in between
    cy.get(".product_sort_container").should("be.visible");

    // reuse the alias later in the same test
    cy.get("@firstItem").click();
    cy.get(".inventory_details_name").should("be.visible");
  });
});
