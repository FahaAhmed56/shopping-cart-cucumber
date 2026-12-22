package shop.steps;

import shop.Cart;

/**
 * Shared state for Task 2 (2D/2G), injected by cucumber-picocontainer into
 * every glue class that asks for it in its constructor. Holding the cart and
 * the last caught exception here, instead of as private fields on one step
 * class, is what lets AdvancedCartSteps and Hooks see the same cart.
 *
 * Cucumber's PicoFactory instantiates this with its default constructor and
 * hands the SAME instance to every glue class for the duration of one
 * scenario, then discards it before the next scenario starts.
 */
public class World {

    private Cart cart = new Cart();
    private RuntimeException lastException;

    public Cart getCart() {
        return cart;
    }

    public void resetCart() {
        this.cart = new Cart();
        this.lastException = null;
    }

    public RuntimeException getLastException() {
        return lastException;
    }

    public void setLastException(RuntimeException lastException) {
        this.lastException = lastException;
    }
}
