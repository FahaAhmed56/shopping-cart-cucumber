package shop.runner;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Entry point used by `mvn test`. Cucumber itself needs no JUnit 5 test
 * methods: this class just tells the junit-platform-suite engine where the
 * .feature files are. Everything else (glue package, reporting plugins,
 * default tag filter) is kept in src/test/resources/junit-platform.properties
 * so it can be overridden from the Maven command line without touching this
 * file - see the README for the tag commands (Task 2E).
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
public class RunCucumberTest {
}
