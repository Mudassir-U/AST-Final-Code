package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shopping cart business logic for CSE482 BDD assignment.
 * Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60.
 * Max 10 of any one item. Discount codes SAVE10 / SAVE20. Shipping $5,
 * free when discounted subtotal >= $50.
 */
public class Cart {

    private static final Map<String, Double> CATALOGUE = Map.of(
            "Pen", 2.0,
            "Notebook", 5.0,
            "Backpack", 40.0,
            "Headphones", 60.0
    );

    private static final int MAX_QUANTITY_PER_ITEM = 10;
    private static final double SHIPPING_FEE = 5.0;
    private static final double FREE_SHIPPING_THRESHOLD = 50.0;
    private static final double SAVE20_MIN_SUBTOTAL = 100.0;

    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String appliedDiscountCode;

    public void addItem(String name, int quantity) {
        if (!CATALOGUE.containsKey(name)) {
            throw new IllegalArgumentException("Unknown item: " + name);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int newQuantity = items.getOrDefault(name, 0) + quantity;
        if (newQuantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException(
                    "Cannot have more than " + MAX_QUANTITY_PER_ITEM + " of " + name + " in the cart");
        }
        items.put(name, newQuantity);
    }

    public void removeItem(String name) {
        items.remove(name);
    }

    public boolean contains(String name) {
        return items.containsKey(name);
    }

    public int getQuantity(String name) {
        return items.getOrDefault(name, 0);
    }

    public double getSubtotal() {
        double subtotal = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            subtotal += CATALOGUE.get(entry.getKey()) * entry.getValue();
        }
        return round(subtotal);
    }

    public void applyDiscount(String code) {
        if (code == null || !(code.equals("SAVE10") || code.equals("SAVE20"))) {
            throw new IllegalArgumentException("Invalid code");
        }
        // Valid code recognised; whether SAVE20 actually reduces the price
        // depends on the subtotal at calculation time (see getDiscountedSubtotal).
        this.appliedDiscountCode = code;
    }

    public double getDiscountedSubtotal() {
        double subtotal = getSubtotal();
        if ("SAVE10".equals(appliedDiscountCode)) {
            return round(subtotal * 0.90);
        }
        if ("SAVE20".equals(appliedDiscountCode)) {
            // SAVE20 only takes effect once subtotal has reached the minimum.
            if (subtotal >= SAVE20_MIN_SUBTOTAL) {
                return round(subtotal * 0.80);
            }
            return subtotal; // code recognised but discount not yet unlocked
        }
        return subtotal;
    }

    public double getShipping() {
        if (items.isEmpty()) {
            return 0.0; // nothing to ship, nothing to charge
        }
        return getDiscountedSubtotal() >= FREE_SHIPPING_THRESHOLD ? 0.0 : SHIPPING_FEE;
    }

    public double getTotal() {
        return round(getDiscountedSubtotal() + getShipping());
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
