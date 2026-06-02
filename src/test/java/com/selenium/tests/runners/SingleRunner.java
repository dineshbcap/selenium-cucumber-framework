package com.selenium.tests.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Sequential single-browser Cucumber runner.
 *
 * <p><b>How to run:</b>
 * <pre>{@code
 *   mvn test -Psingle                          # all @smoke scenarios
 *   mvn test -Psingle -Dbrowser=firefox        # with Firefox
 *   mvn test -Psingle -Dcucumber.filter.tags="@alert or @cookie"
 * }</pre>
 * </p>
 *
 * <p><b>{@link CucumberOptions} settings explained:</b>
 * <ul>
 *   <li>{@code features} — classpath root for {@code .feature} files.</li>
 *   <li>{@code glue} — packages where Cucumber scans for step definitions and hooks.</li>
 *   <li>{@code plugin} — reporting plugins:
 *       {@code pretty} = coloured console output;
 *       {@code html} = standalone HTML report;
 *       {@code json} = machine-readable JSON for CI integration.</li>
 *   <li>{@code tags} — filter which scenarios run. Overridable via
 *       {@code -Dcucumber.filter.tags="@tag"} system property.</li>
 *   <li>{@code monochrome = true} — removes ANSI colour codes from console output
 *       (useful when the terminal doesn't support them).</li>
 * </ul>
 * </p>
 *
 * <p>Extends {@link AbstractTestNGCucumberTests} which bridges Cucumber
 * with TestNG's test lifecycle management.</p>
 *
 * @see ParallelRunner
 */
@CucumberOptions(
        features  = "src/test/resources/features",
        glue      = {"com.selenium.tests.stepdefs", "com.selenium.tests.hooks"},
        plugin    = {
                "pretty",
                "html:target/cucumber-reports/single-run.html",
                "json:target/cucumber-reports/single-run.json"
        },
        tags      = "@smoke",
        monochrome = true
)
public class SingleRunner extends AbstractTestNGCucumberTests {
}
