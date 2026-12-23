package steps;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.Cart;

public class Hooks {

    private final World world;

    // Constructor injection - picocontainer wires the same World
    // instance into Hooks and into CartSteps for the current scenario.
    public Hooks(World world) {
        this.world = world;
    }

    @Before
    public void setUp() {
        world.setCart(new Cart());
        world.setCaughtException(null);
    }

    @After
    public void tearDown(Scenario scenario) {
        // Nothing external to release (no DB/browser), but this is where
        // teardown would go if the cart used any external resource.
        world.setCart(null);
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("Step failed in scenario: " + scenario.getName());
        }
    }
}
