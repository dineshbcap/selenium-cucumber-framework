package com.selenium.framework.driver;

import com.selenium.framework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.safari.SafariDriver;

/**
 * Thread-safe holder for {@link WebDriver} instances.
 *
 * <p><b>Why thread-local storage?</b><br>
 * When running Cucumber scenarios in parallel each scenario executes on its own
 * JVM thread. If a single static {@code WebDriver} field were shared, threads
 * would overwrite each other's browsers. {@link InheritableThreadLocal} stores a
 * separate value for every thread, so {@link #getDriver()} always returns the
 * browser that belongs to the caller's scenario — with zero synchronisation cost.</p>
 *
 * <p>{@link InheritableThreadLocal} (rather than plain {@link ThreadLocal}) is used
 * so that child threads spawned during a test (e.g. async callbacks) automatically
 * inherit the parent thread's driver reference.</p>
 *
 * <p><b>Lifecycle:</b>
 * <ol>
 *   <li>{@link DriverFactory#createDriver()} calls {@link #setDriver(WebDriver)}
 *       at the start of each scenario.</li>
 *   <li>Page objects call {@link #getDriver()} to obtain the active browser.</li>
 *   <li>The Cucumber {@code @After} hook calls {@link #removeDriver()} to quit
 *       the browser and clean up the thread-local entry.</li>
 * </ol>
 * </p>
 *
 * @see DriverFactory
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    /**
     * One {@link WebDriver} per thread — the core of parallel-safe browser management.
     * {@code InheritableThreadLocal} propagates the value to child threads automatically.
     */
    private static final InheritableThreadLocal<WebDriver> driverThread =
            new InheritableThreadLocal<>();

    /** Utility class — no instantiation. */
    private DriverManager() {}

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Returns the {@link WebDriver} assigned to the current thread.
     *
     * @return the active {@link WebDriver}
     * @throws IllegalStateException if {@link #setDriver(WebDriver)} has not been
     *                               called on this thread (i.e. the browser was not
     *                               started before the page object tried to use it)
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver not initialised on thread: "
                    + Thread.currentThread().getName()
                    + ". Ensure @Before hook calls DriverFactory.createDriver() first.");
        }
        return driver;
    }

    /**
     * Registers a {@link WebDriver} for the current thread.
     *
     * <p>Called exclusively by {@link DriverFactory#createDriver()} immediately
     * after the browser is launched.</p>
     *
     * @param driver the {@link WebDriver} to store (must not be {@code null})
     */
    public static void setDriver(WebDriver driver) {
        log.debug("Registering driver {} on thread: {}",
                driver.getClass().getSimpleName(),
                Thread.currentThread().getName());
        driverThread.set(driver);
    }

    /**
     * Quits the active browser and removes the thread-local entry.
     *
     * <p>Always called from the Cucumber {@code @After} hook — even when a
     * scenario fails — to prevent browser process leaks. The {@code finally}
     * block in {@link com.selenium.tests.hooks.Hooks#tearDown} guarantees
     * this runs regardless of test outcome.</p>
     *
     * <p>If no driver is registered on this thread the method is a no-op.</p>
     */
    public static void removeDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            try {
                // driver.quit() closes ALL open windows/tabs and ends the WebDriver session.
                // driver.close() only closes the focused window — do NOT use it here.
                driver.quit();
                log.debug("Driver quit on thread: {}", Thread.currentThread().getName());

                if (driver instanceof SafariDriver) {
                    forceQuitSafariIfConfigured();
                }
            } catch (Exception e) {
                log.warn("Exception while quitting driver: {}", e.getMessage());
            } finally {
                // Remove the thread-local entry to prevent memory leaks in thread pools
                driverThread.remove();
            }
        }
    }

    /**
     * Terminates the {@code Safari.app} process when {@code safari.force.quit=true}.
     *
     * <p>{@link WebDriver#quit()} ends the automation session and closes its window,
     * but — unlike Chrome/Firefox, which each own a dedicated browser process — it does
     * not terminate {@code Safari.app} itself, since Safari is a single system-wide
     * instance. It stays resident in the background, same as manually closing every
     * window without {@code Cmd+Q}.</p>
     *
     * <p>Off by default: forcing a quit closes any Safari windows open at the time,
     * including ones unrelated to the test run. Only enable on a dedicated CI/test
     * machine via {@code safari.force.quit=true}.</p>
     */
    private static void forceQuitSafariIfConfigured() {
        if (!ConfigReader.getBoolean("safari.force.quit", false)) {
            return;
        }
        try {
            new ProcessBuilder("osascript", "-e", "quit app \"Safari\"")
                    .start()
                    .waitFor();
            log.debug("Force-quit Safari.app (safari.force.quit=true)");
        } catch (Exception e) {
            log.warn("Failed to force-quit Safari.app: {}", e.getMessage());
        }
    }

    /**
     * Returns {@code true} if a {@link WebDriver} has been registered on the
     * current thread and has not yet been removed.
     *
     * <p>Used in {@link com.selenium.tests.hooks.Hooks#afterEachStep} to guard
     * against taking screenshots when no browser is open.</p>
     *
     * @return {@code true} if a driver is active on this thread
     */
    public static boolean isInitialized() {
        return driverThread.get() != null;
    }
}
