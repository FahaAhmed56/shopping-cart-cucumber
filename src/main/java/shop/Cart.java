package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A small, framework-free shopping cart used as the System Under Test
 * for the Cucumber BDD exercises (Part A).
 *
 * Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60.
 * Rules:
 *  - Max 10 units of any single item in the cart.
 *  - Quantity added must be at least 1.
 *  - Adding an item already present increases its quantity.
 *  - SAVE10 => 10% off any subtotal.
 *  - SAVE20 => 20% off, but only when the subtotal is $100 or more.
 *  - Any other code => "Invalid code".
 *  - Shipping is $5, free when the discounted subtotal is $50 or more.
 */
public class Cart {

    public static final int MAX_QUANTITY_PER_ITEM = 10;
    public static final double SHIPPING_COST = 5.00;
    public static final double FREE_SHIPPING_THRESHOLD = 50.00;
    public static final double SAVE20_MIN_SUBTOTAL = 100.00;

    private static final Map<String, Double> CATALOGUE = new LinkedHashMap<>();
    static {
        CATALOGUE.put("Pen", 2.00);
        CATALOGUE.put("Notebook", 5.00);
        CATALOGUE.put("Backpack", 40.00);
        CATALOGUE.put("Headphones", 60.00);
    }

    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String discountCode;

    /** Adds {@code quantity} units of {@code itemName} to the cart. */
    public void addItem(String itemName, int quantity) {
        if (!CATALOGUE.containsKey(itemName)) {
            throw new IllegalArgumentException("Unknown item: " + itemName);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int newQuantity = items.getOrDefault(itemName, 0) + quantity;
        if (newQuantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException(
                    "Cannot have more than " + MAX_QUANTITY_PER_ITEM + " of " + itemName + " in the cart");
        }
        items.put(itemName, newQuantity);
    }

    /** Removes an item entirely from the cart (no-op if it was not present). */
    public void removeItem(String itemName) {
        items.remove(itemName);
    }

    public boolean contains(String itemName) {
        return items.containsKey(itemName) && items.get(itemName) > 0;
    }

    public int getQuantity(String itemName) {
        return items.getOrDefault(itemName, 0);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Sum of catalogue price * quantity for every item, before any discount. */
    public double getSubtotal() {
        double subtotal = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            subtotal += CATALOGUE.get(entry.getKey()) * entry.getValue();
        }
        return round2(subtotal);
    }

    /**
     * Applies a discount code. Throws for anything other than SAVE10/SAVE20.
     * SAVE20 is accepted even below the $100 threshold, but only takes effect
     * (see {@link #getDiscountedSubtotal()}) once the subtotal qualifies.
     */
    public void applyDiscountCode(String code) {
        if (!"SAVE10".equals(code) && !"SAVE20".equals(code)) {
            throw new IllegalArgumentException("Invalid code");
        }
        this.discountCode = code;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    /** Subtotal after whatever discount currently applies. */
    public double getDiscountedSubtotal() {
        double subtotal = getSubtotal();
        if ("SAVE10".equals(discountCode)) {
            return round2(subtotal * 0.90);
        }
        if ("SAVE20".equals(discountCode) && subtotal >= SAVE20_MIN_SUBTOTAL) {
            return round2(subtotal * 0.80);
        }
        return subtotal;
    }

    /**
     * $5, free once the discounted subtotal reaches the free-shipping
     * threshold, and also free (there is nothing to ship) when the cart is
     * empty - otherwise an empty cart's total would be $5, not $0.
     */
    public double getShippingCost() {
        if (isEmpty()) {
            return 0.00;
        }
        return getDiscountedSubtotal() >= FREE_SHIPPING_THRESHOLD ? 0.00 : SHIPPING_COST;
    }

    public double getTotal() {
        return round2(getDiscountedSubtotal() + getShippingCost());
    }

    public void clear() {
        items.clear();
        discountCode = null;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return "Cart{items=" + items + ", discountCode=" + discountCode
                + ", subtotal=" + getSubtotal() + "}";
    }
}
