package shop.steps;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.nio.charset.StandardCharsets;

/**
 * Task 2D: lifecycle hooks for the shared-World scenarios in
 * cart_advanced.feature. Picocontainer gives this the same World instance
 * that AdvancedCartSteps receives for the same scenario.
 */
public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    @Before
    public void createFreshCart() {
        world.resetCart();
    }

    @After
    public void cleanUp(Scenario scenario) {
        // Nothing external to release here (no DB/browser), but this is
        // where that teardown would go; clearing state makes the intent
        // explicit and keeps nothing leaking into the next scenario.
        world.resetCart();
    }

    @AfterStep
    public void attachFailureNote(Scenario scenario) {
        if (scenario.isFailed()) {
            String message = "Step failed in scenario \"" + scenario.getName() + "\". "
                    + "Cart state at failure: " + world.getCart();
            scenario.attach(message.getBytes(StandardCharsets.UTF_8), "text/plain", "failure-note");
        }
    }
}
