import shop.Cart;

/**
 * Standalone, dependency-free sanity check. This is NOT part of the Cucumber
 * suite and is not submitted - it exists only because this build environment
 * could not reach Maven Central to download Cucumber/JUnit, so the real
 * `mvn test` could not be executed here. It re-creates every assertion from
 * cart.feature and cart_advanced.feature directly against Cart.java in plain
 * Java, to confirm the business logic itself is correct before you run the
 * real suite (with real Cucumber) on your own machine.
 *
 * Compile:  javac -d out ../src/main/java/shop/Cart.java VerifyCartLogic.java
 * Run:      java -cp out VerifyCartLogic
 */
public class VerifyCartLogic {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        // ---- cart.feature (Task 1) ----
        test("Add one item to an empty cart", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 1);
            check(cart.contains("Pen"), "contains Pen");
            check(cart.getQuantity("Pen") == 1, "qty 1");
            checkEq(2.00, cart.getSubtotal(), "subtotal $2.00");
        });

        test("Adding the same item twice increases its quantity", () -> {
            Cart cart = new Cart();
            cart.addItem("Notebook", 2);
            cart.addItem("Notebook", 3);
            check(cart.getQuantity("Notebook") == 5, "qty 5");
            checkEq(25.00, cart.getSubtotal(), "subtotal $25.00");
        });

        test("Remove an item from the cart", () -> {
            Cart cart = new Cart();
            cart.addItem("Backpack", 1);
            cart.removeItem("Backpack");
            check(!cart.contains("Backpack"), "Backpack removed");
        });

        test("An empty cart has a total of $0", () -> {
            Cart cart = new Cart();
            checkEq(0.00, cart.getSubtotal(), "subtotal $0");
            checkEq(0.00, cart.getTotal(), "total $0");
        });

        test("Subtotal of a mix of different items", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 2);
            cart.addItem("Notebook", 1);
            cart.addItem("Backpack", 1);
            checkEq(49.00, cart.getSubtotal(), "subtotal $49.00");
        });

        test("Shipping charged below threshold", () -> {
            Cart cart = new Cart();
            cart.addItem("Notebook", 1);
            checkEq(5.00, cart.getSubtotal(), "subtotal $5.00");
            checkEq(5.00, cart.getShippingCost(), "shipping $5.00");
        });

        test("Shipping free at/above threshold", () -> {
            Cart cart = new Cart();
            cart.addItem("Headphones", 1);
            checkEq(60.00, cart.getSubtotal(), "subtotal $60.00");
            checkEq(0.00, cart.getShippingCost(), "shipping $0.00");
        });

        test("Zero quantity is refused", () -> {
            Cart cart = new Cart();
            String msg = expectThrows(() -> cart.addItem("Pen", 0));
            checkEq("Quantity must be at least 1", msg, "error message");
        });

        test("An eleventh unit of the same item is refused", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 10);
            String msg = expectThrows(() -> cart.addItem("Pen", 1));
            checkEq("Cannot have more than 10 of Pen in the cart", msg, "error message");
        });

        test("A removed item is absent afterwards, others remain", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 1);
            cart.addItem("Backpack", 1);
            cart.removeItem("Backpack");
            check(!cart.contains("Backpack"), "Backpack absent");
            check(cart.contains("Pen") && cart.getQuantity("Pen") == 1, "Pen still 1");
        });

        // ---- cart_advanced.feature (Task 2) ----
        test("Data table: multiple items at once", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 3);
            cart.addItem("Notebook", 2);
            check(cart.getQuantity("Pen") == 3, "Pen 3");
            check(cart.getQuantity("Notebook") == 2, "Notebook 2");
            checkEq(21.00, cart.getTotal(), "grand total $21.00");
        });

        test("money type: shipping fee and grand total", () -> {
            Cart cart = new Cart();
            cart.addItem("Backpack", 1);
            checkEq(5.00, cart.getShippingCost(), "shipping $5.00");
            checkEq(45.00, cart.getTotal(), "grand total $45.00");
        });

        test("Outline row 1: SAVE10 on $5", () -> {
            Cart cart = new Cart();
            cart.addItem("Notebook", 1);
            cart.applyDiscountCode("SAVE10");
            checkEq(9.50, cart.getTotal(), "total $9.50");
        });

        test("Outline row 2: SAVE20 below $100 threshold does not apply", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 2);
            cart.addItem("Notebook", 7);
            cart.addItem("Headphones", 1);
            checkEq(99.00, cart.getSubtotal(), "subtotal $99.00");
            cart.applyDiscountCode("SAVE20");
            checkEq(99.00, cart.getTotal(), "total $99.00 (no discount, free shipping)");
        });

        test("Outline row 3: SAVE20 at exactly $100 applies", () -> {
            Cart cart = new Cart();
            cart.addItem("Backpack", 1);
            cart.addItem("Headphones", 1);
            checkEq(100.00, cart.getSubtotal(), "subtotal $100.00");
            cart.applyDiscountCode("SAVE20");
            checkEq(80.00, cart.getTotal(), "total $80.00");
        });

        test("Outline row 4: invalid code", () -> {
            Cart cart = new Cart();
            cart.addItem("Notebook", 1);
            String msg = expectThrows(() -> cart.applyDiscountCode("BOGUS50"));
            checkEq("Invalid code", msg, "error message");
        });

        test("Outline row 5: SAVE10 below shipping threshold", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 2);
            cart.addItem("Backpack", 1);
            cart.applyDiscountCode("SAVE10");
            checkEq(44.60, cart.getTotal(), "total $44.60");
        });

        test("Outline row 6: no code, subtotal exactly $50 -> free shipping", () -> {
            Cart cart = new Cart();
            cart.addItem("Notebook", 2);
            cart.addItem("Backpack", 1);
            checkEq(50.00, cart.getSubtotal(), "subtotal $50.00");
            checkEq(50.00, cart.getTotal(), "total $50.00");
        });

        test("Outline row 7: no code, subtotal $49 -> shipping charged", () -> {
            Cart cart = new Cart();
            cart.addItem("Pen", 2);
            cart.addItem("Notebook", 1);
            cart.addItem("Backpack", 1);
            checkEq(49.00, cart.getSubtotal(), "subtotal $49.00");
            checkEq(54.00, cart.getTotal(), "total $54.00");
        });

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    interface Check {
        void run();
    }

    interface Thrower {
        void run();
    }

    static void test(String name, Check c) {
        try {
            c.run();
            System.out.println("PASS - " + name);
            passed++;
        } catch (AssertionError e) {
            System.out.println("FAIL - " + name + " :: " + e.getMessage());
            failed++;
        }
    }

    static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("expected " + what);
        }
    }

    static void checkEq(Object expected, Object actual, String what) {
        boolean ok;
        if (expected instanceof Double && actual instanceof Double) {
            ok = Math.abs((Double) expected - (Double) actual) < 0.001;
        } else {
            ok = expected.equals(actual);
        }
        if (!ok) {
            throw new AssertionError(what + " - expected <" + expected + "> but was <" + actual + ">");
        }
    }

    static String expectThrows(Thrower t) {
        try {
            t.run();
        } catch (RuntimeException e) {
            return e.getMessage();
        }
        throw new AssertionError("expected an exception but none was thrown");
    }
}
