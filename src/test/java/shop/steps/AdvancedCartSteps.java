package shop.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for Task 2 (cart_advanced.feature).
 *
 * World is constructor-injected by cucumber-picocontainer (2G): the same
 * World instance is shared with Hooks for the whole scenario, which is how
 * @Before gets to set up the cart that these steps then act on.
 *
 * Deliberately worded differently from CartSteps' equivalents ("hold" vs
 * "contain", "attempts to add" vs "tries to add") so Task 1's and Task 2's
 * step definitions never collide as duplicate/ambiguous matches - each task
 * keeps its own cart instance (Task 1's local field vs Task 2's shared World).
 */
public class AdvancedCartSteps {

    private final World world;

    public AdvancedCartSteps(World world) {
        this.world = world;
    }

    private Cart cart() {
        return world.getCart();
    }

    // --- Background: confirms what @Before (Hooks) already set up ----------

    @Given("the shared cart is empty")
    public void theSharedCartIsEmpty() {
        assertTrue(cart().isEmpty(), "Expected the shared World cart to start empty");
    }

    // --- 2B: Data Table ---------------------------------------------------

    @When("the customer adds these items")
    public void theCustomerAddsTheseItems(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int quantity = Integer.parseInt(row.get("quantity").trim());
            // A quantity of 0 in this fixture-style table means "skip this
            // item" rather than an attempt to add zero units - the explicit
            // zero-quantity *rule* is already exercised in cart.feature and
            // again below via "attempts to add".
            if (quantity > 0) {
                cart().addItem(item, quantity);
            }
        }
    }

    // --- 2A/2C: discount codes, with the {money} parameter type downstream ---

    @When("the customer applies discount code {string}")
    public void theCustomerAppliesDiscountCode(String code) {
        if (code == null || code.isEmpty()) {
            return; // Examples row meaning "no code applied"
        }
        try {
            cart().applyDiscountCode(code);
            world.setLastException(null);
        } catch (RuntimeException e) {
            world.setLastException(e);
        }
    }

    @Then("applying the code should result in {string}")
    public void applyingTheCodeShouldResultIn(String expected) {
        if (expected.startsWith("$")) {
            assertNull(world.getLastException(),
                    "Expected no error but got: " + describeException());
            double expectedTotal = Double.parseDouble(expected.substring(1));
            assertEquals(expectedTotal, cart().getTotal(), 0.001);
        } else {
            assertNotNull(world.getLastException(),
                    "Expected an error (\"" + expected + "\") but the code was applied with no error");
            assertEquals(expected, world.getLastException().getMessage());
        }
    }

    private String describeException() {
        return world.getLastException() == null ? "none" : world.getLastException().getMessage();
    }

    // --- 2C: {money} used directly -----------------------------------------

    @Then("the grand total should be {money}")
    public void theGrandTotalShouldBe(Double expected) {
        assertEquals(expected, cart().getTotal(), 0.001);
    }

    @Then("the shipping fee should be {money}")
    public void theShippingFeeShouldBe(Double expected) {
        assertEquals(expected, cart().getShippingCost(), 0.001);
    }

    // --- 2G: shared cart assertions and expected errors ---------------------

    @Then("the cart should hold {int} {string}")
    public void theCartShouldHold(int expectedQuantity, String item) {
        assertTrue(cart().contains(item), "Expected the shared cart to hold " + item + " but it did not");
        assertEquals(expectedQuantity, cart().getQuantity(item));
    }

    @Then("the cart should not hold {string}")
    public void theCartShouldNotHold(String item) {
        assertFalse(cart().contains(item), "Expected the shared cart NOT to hold " + item + " but it did");
    }

    @When("the customer attempts to add {int} {string} to the cart")
    public void theCustomerAttemptsToAddToTheCart(int quantity, String item) {
        try {
            cart().addItem(item, quantity);
            world.setLastException(null);
        } catch (RuntimeException e) {
            world.setLastException(e);
        }
    }

    @Then("the attempt should fail with {string}")
    public void theAttemptShouldFailWith(String expectedMessage) {
        assertNotNull(world.getLastException(), "Expected the previous attempt to fail, but nothing was thrown");
        assertEquals(expectedMessage, world.getLastException().getMessage());
    }
}
