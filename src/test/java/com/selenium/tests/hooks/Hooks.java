package com.selenium.tests.hooks;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.driver.DriverFactory;
import com.selenium.framework.driver.DriverManager;
import com.selenium.framework.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Cucumber lifecycle hooks — runs setup and teardown around each scenario.
 *
 * <p><b>Cucumber hook annotations:</b>
 * <ul>
 *   <li>{@link Before} — executes before each scenario's first step.
 *       Used here to launch a fresh browser for every scenario.</li>
 *   <li>{@link After} — executes after a scenario's last step (pass or fail).
 *       Used here to capture a failure screenshot and quit the browser.</li>
 *   <li>{@link AfterStep} — executes after each individual step.
 *       Used here to capture a screenshot on the failing step for debugging.</li>
 * </ul>
 * </p>
 *
 * <p><b>Why one browser per scenario (not per feature)?</b><br>
 * Each scenario is independent — state from one scenario must not leak into
 * another. A fresh browser guarantees a clean session (no cached cookies, no
 * open windows). The trade-off is startup time per scenario, which is acceptable
 * for correctness.</p>
 *
 * <p><b>Parallel execution compatibility:</b><br>
 * Hooks are instantiated per scenario. Combined with {@link DriverManager}'s
 * thread-local storage, each parallel thread has its own browser.</p>
 *
 * <p><b>Hook ordering:</b><br>
 * Multiple {@code @Before} / {@code @After} hooks execute in the order specified
 * by the {@code order} attribute (lower order number runs first for {@code @Before},
 * and last for {@code @After}).</p>
 *
 * <p><b>Scenario object:</b><br>
 * The {@link Scenario} parameter provides metadata about the running scenario:
 * name, tags, status, and methods to attach embedded content (screenshots, text)
 * to the Cucumber report.</p>
 *
 * @see DriverFactory
 * @see DriverManager
 * @see ScreenshotUtils
 */
public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    /**
     * Browser names recognised as tags. A feature or scenario tagged with one of
     * these (e.g. {@code @firefox}) overrides {@code config.properties}/{@code -Dbrowser}
     * for that scenario only — letting different scenarios in the same parallel run
     * launch different browsers.
     */
    private static final Set<String> BROWSER_TAGS =
            Set.of("chrome", "firefox", "edge", "safari", "remote");

    /**
     * Guards Safari against running concurrently with any other browser.
     *
     * <p>safaridriver only reliably intercepts native JS dialogs (alert/confirm/prompt)
     * when Safari is the only active WebDriver session on the machine — with two or
     * more other browsers automating at the same instant, {@code alertIsPresent()}
     * never fires, even with a very long wait. Safari scenarios take the exclusive
     * write lock; every other browser takes the shared read lock, so non-Safari
     * scenarios still run fully in parallel with each other, but never overlap with
     * a Safari scenario.</p>
     */
    private static final ReentrantReadWriteLock SAFARI_EXCLUSIVITY_LOCK =
            new ReentrantReadWriteLock(true);

    /** The lock this scenario's thread acquired in {@link #setUp}; released in {@link #tearDown}. */
    private Lock scenarioLock;

    /**
     * Runs before each Cucumber scenario — launches a fresh browser.
     *
     * <p>{@code order = 0} means this runs first if multiple {@code @Before} hooks
     * are registered in the project. The browser is resolved via {@link #resolveBrowser}
     * and {@link DriverFactory#createDriver(String)} stores the instance in
     * {@link DriverManager} for thread-safe access.</p>
     *
     * @param scenario the current Cucumber {@link Scenario}
     */
    @Before(order = 0)
    public void setUp(Scenario scenario) {
        String browser = resolveBrowser(scenario);

        // Acquired before the driver is created and held until tearDown quits it,
        // so Safari never launches (or runs) alongside another browser.
        scenarioLock = "safari".equals(browser)
                ? SAFARI_EXCLUSIVITY_LOCK.writeLock()
                : SAFARI_EXCLUSIVITY_LOCK.readLock();
        scenarioLock.lock();

        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("START: {} [Thread: {}]", scenario.getName(),
                Thread.currentThread().getName());
        log.info("Tags:  {}", scenario.getSourceTagNames());
        log.info("Browser: {}", browser);
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // Creates and registers the WebDriver for this thread
        DriverFactory.createDriver(browser);
    }

    /**
     * Resolves which browser to launch for {@code scenario}.
     *
     * <p>Scans {@link Scenario#getSourceTagNames()} — which includes both feature-level
     * and scenario-level tags — for a recognised browser name. Feature-level tags apply
     * to every scenario in the file; a scenario-level tag placed directly above the
     * scenario overrides it, since Cucumber lists the scenario's own tags after the
     * feature's tags and the last match wins here.</p>
     *
     * <p>Falls back to {@link ConfigReader#getBrowser()} (i.e. {@code config.properties}
     * or {@code -Dbrowser}) when no browser tag is present.</p>
     *
     * @param scenario the current Cucumber {@link Scenario}
     * @return the resolved browser name (chrome, firefox, edge, safari, remote)
     */
    private String resolveBrowser(Scenario scenario) {
        String resolved = null;
        for (String tag : scenario.getSourceTagNames()) {
            String candidate = tag.startsWith("@") ? tag.substring(1) : tag;
            candidate = candidate.toLowerCase();
            if (BROWSER_TAGS.contains(candidate)) {
                resolved = candidate;
            }
        }
        return resolved != null ? resolved : ConfigReader.getBrowser();
    }

    /**
     * Runs after each Cucumber scenario — captures a failure screenshot and quits
     * the browser.
     *
     * <p>The {@code try-finally} pattern guarantees that {@link DriverManager#removeDriver()}
     * is always called — even if screenshot capture throws an exception — preventing
     * browser process leaks.</p>
     *
     * <p>{@link Scenario#attach(byte[], String, String)} embeds the PNG bytes directly
     * into the Cucumber HTML report, making failures immediately visible without
     * navigating to a separate screenshots folder.</p>
     *
     * @param scenario the current Cucumber {@link Scenario}
     */
    @After(order = 0)
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()
                    && ConfigReader.getBoolean("screenshot.on.failure", true)
                    && DriverManager.isInitialized()) {

                log.warn("Scenario FAILED: {} — attaching screenshot", scenario.getName());

                // Capture screenshot as bytes (suitable for embedding in the report)
                byte[] screenshot = ScreenshotUtils.captureAsBytes();
                if (screenshot != null) {
                    // Attach PNG bytes to the Cucumber report with MIME type + label
                    scenario.attach(screenshot, "image/png", "Failure Screenshot");
                }
            }
        } finally {
            log.info("END: {} — Status: {}", scenario.getName(), scenario.getStatus());
            try {
                // Always quit the browser — even if the screenshot step above failed
                DriverManager.removeDriver();
            } finally {
                // Release only after the browser has fully quit, so the exclusivity
                // window covers Safari's entire lifetime, not just its setup.
                scenarioLock.unlock();
            }
        }
    }

    /**
     * Runs after every individual step — captures a screenshot if the step failed.
     *
     * <p>This provides a screenshot at the exact step that caused the failure,
     * not just the final state of the scenario. Having both step-level and
     * scenario-level screenshots makes root-cause analysis much easier.</p>
     *
     * @param scenario the current Cucumber {@link Scenario}
     */
    @AfterStep
    public void afterEachStep(Scenario scenario) {
        if (scenario.isFailed() && DriverManager.isInitialized()) {
            try {
                byte[] screenshot = ScreenshotUtils.captureAsBytes();
                if (screenshot != null) {
                    scenario.attach(screenshot, "image/png", "Step Failure");
                }
            } catch (Exception ignored) {
                // Swallow — step-level screenshot failure must not mask the real error
            }
        }
    }
}
