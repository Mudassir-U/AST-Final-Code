package steps;

import shop.Cart;

/**
 * Shared state for a single scenario, injected into every step class
 * via cucumber-picocontainer (see pom.xml). Holds the cart under test
 * and any exception thrown so that a When step can catch it and a
 * later Then step can assert on its message.
 */
public class World {

    private Cart cart = new Cart();
    private Exception caughtException;

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Exception getCaughtException() {
        return caughtException;
    }

    public void setCaughtException(Exception caughtException) {
        this.caughtException = caughtException;
    }
}
