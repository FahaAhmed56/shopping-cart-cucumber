package shop.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for Task 1 (cart.feature).
 *
 * Per 1C, state lives in plain fields of this step class rather than in a
 * shared World: a new CartSteps instance is created for every scenario by
 * Cucumber, so "cart" and "lastException" are always fresh. Business logic
 * stays out of here (1D) - every rule lives in shop.Cart.
 */
public class CartSteps {

    private Cart cart;
    private RuntimeException lastException;

    @Given("an empty cart")
    public void anEmptyCart() {
        cart = new Cart();
        lastException = null;
    }

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int quantity, String item) {
        cart.addItem(item, quantity);
    }

    @When("the customer tries to add {int} {string} to the cart")
    public void theCustomerTriesToAddToTheCart(int quantity, String item) {
        try {
            cart.addItem(item, quantity);
            lastException = null;
        } catch (RuntimeException e) {
            lastException = e;
        }
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String item) {
        cart.removeItem(item);
    }

    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int expectedQuantity, String item) {
        assertTrue(cart.contains(item), "Expected the cart to contain " + item + " but it did not");
        assertEquals(expectedQuantity, cart.getQuantity(item));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(cart.contains(item), "Expected the cart NOT to contain " + item + " but it did");
    }

    @Then("the subtotal should be ${double}")
    public void theSubtotalShouldBe(double expected) {
        assertEquals(expected, cart.getSubtotal(), 0.001);
    }

    @Then("the total should be ${double}")
    public void theTotalShouldBe(double expected) {
        assertEquals(expected, cart.getTotal(), 0.001);
    }

    @Then("shipping should cost ${double}")
    public void shippingShouldCost(double expected) {
        assertEquals(expected, cart.getShippingCost(), 0.001);
    }

    @Then("the cart operation should fail with {string}")
    public void theCartOperationShouldFailWith(String expectedMessage) {
        assertNotNull(lastException, "Expected the previous action to fail, but no exception was thrown");
        assertEquals(expectedMessage, lastException.getMessage());
    }
}
