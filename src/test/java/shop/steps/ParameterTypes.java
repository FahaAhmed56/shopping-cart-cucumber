package shop.steps;

import io.cucumber.java.ParameterType;

/**
 * Task 2C: a custom Cucumber Expression parameter type.
 *
 * {money} matches a dollar amount written exactly like "$45.00" (including
 * the sign) and converts it straight to a Double, so steps that use it never
 * have to split the "$" out of the step text themselves. Used in at least
 * two Then steps in AdvancedCartSteps (grand total, shipping fee).
 *
 * This class needs no constructor parameters, so picocontainer instantiates
 * it the same simple way it would without any ObjectFactory on the classpath.
 */
public class ParameterTypes {

    @ParameterType("\\$\\d+\\.\\d{2}")
    public Double money(String value) {
        return Double.parseDouble(value.substring(1));
    }
}
