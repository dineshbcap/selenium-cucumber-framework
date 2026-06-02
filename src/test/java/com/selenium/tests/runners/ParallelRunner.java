package com.selenium.tests.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Parallel Cucumber runner — each scenario executes on its own browser thread.
 *
 * <p><b>How parallel execution works:</b>
 * <ol>
 *   <li>{@link AbstractTestNGCucumberTests#scenarios()} returns all matched scenarios
 *       as a {@code Object[][]} data provider.</li>
 *   <li>Overriding it with {@code @DataProvider(parallel = true)} tells TestNG to
 *       feed rows to the test method concurrently using the thread pool.</li>
 *   <li>The thread count is controlled by {@code data-provider-thread-count} in
 *       {@code testng-parallel.xml} (default: 4).</li>
 *   <li>Each thread gets its own {@link org.openqa.selenium.WebDriver} instance
 *       via {@link com.selenium.framework.driver.DriverManager}'s thread-local
 *       storage — no sharing, no race conditions.</li>
 * </ol>
 * </p>
 *
 * <p><b>How to run:</b>
 * <pre>{@code
 *   mvn test                                    # parallel (default)
 *   mvn test -Dbrowser=chrome -Dbrowser.headless=true
 *   mvn test -Dcucumber.filter.tags="@smoke"
 * }</pre>
 * </p>
 *
 * <p><b>ExtentReports adapter:</b> The
 * {@code "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"}
 * plugin generates a rich HTML report in {@code target/extent-reports}.
 * The trailing colon is required by the adapter's classpath resolution.</p>
 *
 * @see SingleRunner
 * @see com.selenium.framework.driver.DriverManager
 */
@CucumberOptions(
        features  = "src/test/resources/features",
        glue      = {"com.selenium.tests.stepdefs", "com.selenium.tests.hooks"},
        plugin    = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "junit:target/cucumber-reports/cucumber.xml",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true,
        dryRun    = false
)
public class ParallelRunner extends AbstractTestNGCucumberTests {

    /**
     * Overrides the default data provider to enable parallel scenario execution.
     *
     * <p>{@code parallel = true} instructs TestNG to execute each scenario returned
     * by this provider in a separate thread. The thread count is set in
     * {@code testng-parallel.xml} via the {@code data-provider-thread-count} attribute.</p>
     *
     * @return all Cucumber scenarios as a 2D array (TestNG data provider format)
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
