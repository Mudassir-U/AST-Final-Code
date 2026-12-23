package steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CartSteps {

    private final World world;

    // Constructor injection via cucumber-picocontainer: the same World
    // instance used by Hooks is shared here for the duration of a scenario.
    public CartSteps(World world) {
        this.world = world;
    }

    // ---- Custom Parameter Type (Task 2C) ----
    // Matches amounts like $12.50 and converts them straight to a double,
    // used below in at least two Then steps.
    @ParameterType("\\$\\d+\\.\\d{2}")
    public Double money(String moneyText) {
        return Double.parseDouble(moneyText.substring(1));
    }

    // ---- Given ----

    @Given("an empty cart")
    public void an_empty_cart() {
        world.getCart(); // Cart already fresh via @Before hook / World default
    }

    // ---- When: adding / removing / discounts ----

    @When("the customer adds {int} {string} to the cart")
    public void the_customer_adds_to_the_cart(int quantity, String item) {
        world.getCart().addItem(item, quantity);
    }

    @When("the customer tries to add {int} {string} to the cart")
    public void the_customer_tries_to_add_to_the_cart(int quantity, String item) {
        try {
            world.getCart().addItem(item, quantity);
        } catch (Exception e) {
            world.setCaughtException(e);
        }
    }

    @When("the customer removes {string} from the cart")
    public void the_customer_removes_from_the_cart(String item) {
        world.getCart().removeItem(item);
    }

    @When("the customer applies discount code {string}")
    public void the_customer_applies_discount_code(String code) {
        world.getCart().applyDiscount(code);
    }

    @When("the customer tries to apply discount code {string}")
    public void the_customer_tries_to_apply_discount_code(String code) {
        if ("NONE".equals(code)) {
            return; // represents "no discount code used" in the outline
        }
        try {
            world.getCart().applyDiscount(code);
        } catch (Exception e) {
            world.setCaughtException(e);
        }
    }

    // Task 2B - Data Table step using asMaps().
    // A row with quantity 0 is treated as an unused slot (used by the
    // Scenario Outline below, which needs up to 3 item/quantity pairs per
    // row but not every row needs all 3) and is skipped rather than passed
    // to Cart.addItem, which would otherwise reject a quantity below 1.
    @When("the customer adds these items:")
    public void the_customer_adds_these_items(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int quantity = Integer.parseInt(row.get("quantity"));
            if (quantity == 0) {
                continue; // unused slot for this Examples row
            }
            world.getCart().addItem(item, quantity);
        }
    }

    // ---- Then: cart contents ----

    @Then("the cart should contain {int} {string}")
    public void the_cart_should_contain(int quantity, String item) {
        assertTrue(world.getCart().contains(item));
        assertEquals(quantity, world.getCart().getQuantity(item));
    }

    @Then("the cart should not contain {string}")
    public void the_cart_should_not_contain(String item) {
        assertFalse(world.getCart().contains(item));
    }

    // ---- Then: money assertions (quoted-string style, used by most scenarios) ----

    @Then("the cart total should be {string}")
    public void the_cart_total_should_be(String expected) {
        assertEquals(expected, formatMoney(world.getCart().getTotal()));
    }

    @Then("the subtotal should be {string}")
    public void the_subtotal_should_be(String expected) {
        assertEquals(expected, formatMoney(world.getCart().getSubtotal()));
    }

    // Used by the Scenario Outline: most rows pass a dollar amount here,
    // but the invalid-code row passes "ERROR:Invalid code" instead, which
    // asserts the caught exception's message rather than a cart value.
    @Then("the discounted subtotal should be {string}")
    public void the_discounted_subtotal_should_be(String expected) {
        if (expected.startsWith("ERROR:")) {
            String expectedMessage = expected.substring("ERROR:".length());
            assertNotNull(world.getCaughtException(), "Expected an exception to have been thrown");
            assertEquals(expectedMessage, world.getCaughtException().getMessage());
            return;
        }
        assertEquals(expected, formatMoney(world.getCart().getDiscountedSubtotal()));
    }

    // "N/A" means shipping is not meaningful for this row (e.g. the
    // discount code itself was rejected, so no shipping figure applies).
    @Then("the shipping cost should be {string}")
    public void the_shipping_cost_should_be(String expected) {
        if ("N/A".equals(expected)) {
            return;
        }
        assertEquals(expected, formatMoney(world.getCart().getShipping()));
    }

    // ---- Then: money assertions using the custom {money} parameter type (Task 2C) ----

    @Then("the subtotal should equal {money}")
    public void the_subtotal_should_equal(Double expected) {
        assertEquals(expected, world.getCart().getSubtotal(), 0.001);
    }

    @Then("the total should equal {money}")
    public void the_total_should_equal(Double expected) {
        assertEquals(expected, world.getCart().getTotal(), 0.001);
    }

    // Explicit use of the built-in {double} Cucumber Expression (Task 1C
    // asks for {string}, {int} and {double} to all be demonstrated).
    @Then("the subtotal should be exactly {double} dollars")
    public void the_subtotal_should_be_exactly_dollars(double expected) {
        assertEquals(expected, world.getCart().getSubtotal(), 0.001);
    }

    // ---- Then: error assertions ----

    @Then("an error {string} should be shown")
    public void an_error_should_be_shown(String expectedMessage) {
        assertNotNull(world.getCaughtException(), "Expected an exception to have been thrown");
        assertEquals(expectedMessage, world.getCaughtException().getMessage());
    }

    @Then("an error should be shown")
    public void an_error_should_be_shown() {
        assertNotNull(world.getCaughtException(), "Expected an exception to have been thrown");
    }

    private String formatMoney(double amount) {
        return String.format("$%.2f", amount);
    }
}
