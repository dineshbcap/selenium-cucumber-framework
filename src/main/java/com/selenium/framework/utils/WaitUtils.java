package com.selenium.framework.utils;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * Centralised wait utility providing Explicit Wait and Fluent Wait helpers.
 *
 * <p><b>Selenium Wait Strategy Overview:</b></p>
 *
 * <h3>1. Implicit Wait</h3>
 * <p>Set once on the {@link WebDriver} instance and applied to every
 * {@code findElement} call globally.
 * <pre>{@code
 *   driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
 * }</pre>
 * <b>Drawback:</b> Cannot be conditionally disabled; mixes badly with explicit waits
 * (they multiply). <b>Recommendation:</b> Keep implicit wait at 0 and use explicit
 * waits everywhere.</p>
 *
 * <h3>2. Explicit Wait (WebDriverWait)</h3>
 * <p>Waits for a specific <em>condition</em> to become true, polling every 500 ms
 * until the condition is met or the timeout expires. Uses
 * {@link ExpectedConditions} for common conditions.
 * <pre>{@code
 *   new WebDriverWait(driver, Duration.ofSeconds(15))
 *       .until(ExpectedConditions.visibilityOfElementLocated(By.id("submit")));
 * }</pre>
 * </p>
 *
 * <h3>3. Fluent Wait</h3>
 * <p>The most configurable wait — supports a custom polling interval, a list of
 * exception types to ignore during polling, and a custom condition lambda.
 * Ideal when the polling rate or ignored-exception list needs to differ from the
 * default explicit wait.
 * <pre>{@code
 *   new FluentWait<>(driver)
 *       .withTimeout(Duration.ofSeconds(20))
 *       .pollingEvery(Duration.ofMillis(500))
 *       .ignoring(NoSuchElementException.class)
 *       .until(d -> d.findElement(By.id("result")).isDisplayed());
 * }</pre>
 * </p>
 *
 * @see WebDriverWait
 * @see FluentWait
 * @see ExpectedConditions
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    /** Default timeout loaded from {@code explicit.wait} config property (seconds). */
    private static final int TIMEOUT =
            ConfigReader.getInt("explicit.wait", 15);

    /** Utility class — no instantiation. */
    private WaitUtils() {}

    // ── WebDriverWait factory ─────────────────────────────────────────────────

    /**
     * Creates a {@link WebDriverWait} with the given timeout and the default
     * 500 ms polling interval.
     *
     * @param seconds maximum time to wait
     * @return configured {@link WebDriverWait}
     */
    private static WebDriverWait wait(int seconds) {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(seconds));
    }

    // ── Visibility conditions ─────────────────────────────────────────────────

    /**
     * Waits for the element matched by {@code locator} to be present in the DOM
     * <em>and</em> visible (non-zero size, not {@code display:none} etc.).
     *
     * <p>Use this before reading text or attributes from an element.</p>
     *
     * @param locator the {@link By} locator strategy
     * @return the visible {@link WebElement}
     */
    public static WebElement waitForVisible(By locator) {
        return wait(TIMEOUT).until(
                ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for an already-found {@link WebElement} to become visible.
     *
     * @param element the element to wait for
     * @return the visible {@link WebElement}
     */
    public static WebElement waitForVisible(WebElement element) {
        return wait(TIMEOUT).until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits for all elements matching {@code locator} to be visible.
     *
     * @param locator the {@link By} locator strategy
     * @return list of visible {@link WebElement}s
     */
    public static List<WebElement> waitForAllVisible(By locator) {
        return wait(TIMEOUT).until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // ── Clickability conditions ───────────────────────────────────────────────

    /**
     * Waits for the element to be visible <em>and</em> enabled so it can receive
     * a click. Use before {@code click()} to avoid {@code ElementNotInteractableException}.
     *
     * @param locator the {@link By} locator strategy
     * @return the clickable {@link WebElement}
     */
    public static WebElement waitForClickable(By locator) {
        return wait(TIMEOUT).until(
                ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for an already-found {@link WebElement} to be clickable.
     *
     * @param element the element to wait for
     * @return the clickable {@link WebElement}
     */
    public static WebElement waitForClickable(WebElement element) {
        return wait(TIMEOUT).until(
                ExpectedConditions.elementToBeClickable(element));
    }

    // ── Presence condition ────────────────────────────────────────────────────

    /**
     * Waits for the element to be present in the DOM — it does <em>not</em> need to
     * be visible. Use for hidden elements or elements you only need to read attributes
     * from.
     *
     * @param locator the {@link By} locator strategy
     * @return the element (may be hidden)
     */
    public static WebElement waitForPresence(By locator) {
        return wait(TIMEOUT).until(
                ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ── Invisibility / staleness conditions ───────────────────────────────────

    /**
     * Waits for the element to become invisible or be removed from the DOM.
     * Useful for waiting for loading spinners / overlays to disappear before
     * interacting with page elements underneath them.
     *
     * @param locator the {@link By} locator strategy
     * @return {@code true} when the element is no longer visible
     */
    public static boolean waitForInvisibility(By locator) {
        return wait(TIMEOUT).until(
                ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits for the element to become stale (detached from the DOM).
     * This is useful after a page reload or dynamic content replacement — the
     * old reference becomes stale and you know it's safe to re-find the element.
     *
     * @param element the element that should become stale
     * @return {@code true} when the element is stale
     */
    public static boolean waitForStaleness(WebElement element) {
        return wait(TIMEOUT).until(ExpectedConditions.stalenessOf(element));
    }

    // ── Text / attribute conditions ───────────────────────────────────────────

    /**
     * Waits until the text content of the element contains {@code text}.
     *
     * @param locator the {@link By} locator strategy
     * @param text    the substring to look for
     * @return {@code true} when the condition is met
     */
    public static boolean waitForText(By locator, String text) {
        return wait(TIMEOUT).until(
                ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /**
     * Waits until the value of the specified attribute of the element contains
     * the given string. Useful for input fields ({@code value} attribute) or
     * class-based state changes.
     *
     * @param locator   the {@link By} locator strategy
     * @param attribute the HTML attribute name (e.g. {@code "value"}, {@code "class"})
     * @param value     the substring expected in the attribute value
     * @return {@code true} when the condition is met
     */
    public static boolean waitForAttributeContains(By locator, String attribute, String value) {
        return wait(TIMEOUT).until(
                ExpectedConditions.attributeContains(locator, attribute, value));
    }

    // ── Page / URL / Title conditions ─────────────────────────────────────────

    /**
     * Waits until the current URL contains {@code urlFragment}.
     * Use after clicking a link to confirm the navigation has completed.
     *
     * @param urlFragment a substring expected in the current URL
     * @return {@code true} when the URL contains the fragment
     */
    public static boolean waitForUrl(String urlFragment) {
        return wait(TIMEOUT).until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits until the page title contains {@code titleFragment}.
     *
     * @param titleFragment a substring expected in the page title
     * @return {@code true} when the title matches
     */
    public static boolean waitForTitle(String titleFragment) {
        return wait(TIMEOUT).until(ExpectedConditions.titleContains(titleFragment));
    }

    /**
     * Waits until the number of open browser windows/tabs equals {@code count}.
     * Used after opening a new window to ensure it has appeared before switching.
     *
     * @param count the expected window count
     * @return {@code true} when the count is reached
     */
    public static boolean waitForNumberOfWindows(int count) {
        return wait(TIMEOUT).until(ExpectedConditions.numberOfWindowsToBe(count));
    }

    // ── Alert condition ───────────────────────────────────────────────────────

    /**
     * Waits until a JavaScript alert / confirm / prompt dialog is present.
     * Call before {@code driver.switchTo().alert()} to avoid
     * {@code NoAlertPresentException}.
     *
     * @return {@code true} when an alert is present
     */
    public static boolean waitForAlert() {
        return wait(TIMEOUT).until(ExpectedConditions.alertIsPresent()) != null;
    }

    // ── JavaScript / Page-state wait conditions ───────────────────────────────

    /**
     * Waits until {@code document.readyState} equals {@code "complete"}.
     *
     * <p>The browser fires three readyState transitions:
     * <ol>
     *   <li>{@code "loading"} — HTML is still being parsed.</li>
     *   <li>{@code "interactive"} — DOM is ready; sub-resources (images, stylesheets,
     *       scripts) may still be loading.</li>
     *   <li>{@code "complete"} — all resources, including deferred scripts, have
     *       finished loading.</li>
     * </ol>
     * WebDriver's built-in page-load strategy already waits for {@code "complete"},
     * but calling this method explicitly is useful after:
     * <ul>
     *   <li>Programmatic navigation via {@code window.location.href = …}.</li>
     *   <li>Form submissions that reload the page.</li>
     *   <li>Server-side redirects where Selenium loses track of the page cycle.</li>
     * </ul>
     * </p>
     *
     * <p><b>Inline example (without this method):</b>
     * <pre>{@code
     *   // Inside a step or page method:
     *   WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
     *   wait.until(driver -> "complete".equals(
     *       ((JavascriptExecutor) driver).executeScript("return document.readyState")));
     * }</pre>
     * </p>
     */
    public static void waitForDocumentReady() {
        log.debug("Waiting for document.readyState == 'complete'");
        wait(TIMEOUT).until(driver ->
                "complete".equals(
                        ((JavascriptExecutor) driver).executeScript("return document.readyState")));
    }

    /**
     * Waits until {@code jQuery.active === 0}, meaning all in-flight jQuery AJAX
     * requests have completed.
     *
     * <p>{@code jQuery.active} is an integer counter incremented on every
     * {@code $.ajax()} call and decremented on completion (success, error, or abort).
     * When it reaches zero no jQuery-managed XHR calls are pending.</p>
     *
     * <p>If jQuery is not present on the page this method returns immediately
     * (no-op) — it will not throw.</p>
     *
     * <p><b>Inline example (without this method):</b>
     * <pre>{@code
     *   WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
     *   wait.until(driver -> {
     *       JavascriptExecutor js = (JavascriptExecutor) driver;
     *       // Guard: return true if jQuery is not loaded on the page
     *       Boolean jqPresent = (Boolean) js.executeScript(
     *               "return typeof jQuery !== 'undefined'");
     *       if (!Boolean.TRUE.equals(jqPresent)) return true;
     *       return (Boolean) js.executeScript("return jQuery.active === 0");
     *   });
     * }</pre>
     * </p>
     */
    public static void waitForJQueryIdle() {
        log.debug("Waiting for jQuery.active === 0");
        wait(TIMEOUT).until(driver -> {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Boolean jqPresent = (Boolean) js.executeScript(
                    "return typeof jQuery !== 'undefined'");
            if (!Boolean.TRUE.equals(jqPresent)) {
                return true;
            }
            return (Boolean) js.executeScript("return jQuery.active === 0");
        });
    }

    /**
     * Waits until the page is fully idle: {@code document.readyState == "complete"}
     * <em>and</em> all jQuery AJAX calls have finished ({@code jQuery.active === 0}).
     *
     * <p>This is the recommended combined gate for pages that use jQuery. Call it
     * after any navigation or action that may trigger asynchronous requests before
     * asserting on page content.
     * <br>If jQuery is absent the condition degrades to a pure readyState check.</p>
     *
     * <p><b>Inline example (without this method):</b>
     * <pre>{@code
     *   WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
     *   wait.until(driver -> {
     *       JavascriptExecutor js = (JavascriptExecutor) driver;
     *       boolean domReady = "complete".equals(
     *               js.executeScript("return document.readyState"));
     *       Boolean jqPresent = (Boolean) js.executeScript(
     *               "return typeof jQuery !== 'undefined'");
     *       boolean jqIdle = !Boolean.TRUE.equals(jqPresent) ||
     *               Boolean.TRUE.equals(js.executeScript("return jQuery.active === 0"));
     *       return domReady && jqIdle;
     *   });
     * }</pre>
     * </p>
     */
    public static void waitForAjaxIdle() {
        log.debug("Waiting for document ready + jQuery AJAX idle");
        wait(TIMEOUT).until(driver -> {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            boolean domReady = "complete".equals(js.executeScript("return document.readyState"));
            Boolean jqPresent = (Boolean) js.executeScript(
                    "return typeof jQuery !== 'undefined'");
            boolean jqIdle = !Boolean.TRUE.equals(jqPresent) ||
                    Boolean.TRUE.equals(js.executeScript("return jQuery.active === 0"));
            return domReady && jqIdle;
        });
    }

    /**
     * Waits until an AngularJS (1.x) application has finished processing all
     * pending {@code $http} requests and digest cycles.
     *
     * <p>AngularJS exposes its injector on the root element. The condition reads
     * {@code $http.pendingRequests.length} and returns {@code true} when it reaches
     * zero, meaning all active {@code $http} calls have resolved.</p>
     *
     * <p>If AngularJS is not detected on the page this method returns immediately.</p>
     *
     * <p><b>Inline example (without this method):</b>
     * <pre>{@code
     *   WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
     *   wait.until(driver -> {
     *       JavascriptExecutor js = (JavascriptExecutor) driver;
     *       // Guard: return true when AngularJS is not loaded
     *       Boolean angularPresent = (Boolean) js.executeScript(
     *               "return typeof angular !== 'undefined'");
     *       if (!Boolean.TRUE.equals(angularPresent)) return true;
     *       return (Boolean) js.executeScript(
     *               "return angular.element(document).injector()"
     *             + "       .get('$http').pendingRequests.length === 0");
     *   });
     * }</pre>
     * </p>
     */
    public static void waitForAngularJsIdle() {
        log.debug("Waiting for AngularJS $http.pendingRequests to clear");
        wait(TIMEOUT).until(driver -> {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Boolean angularPresent = (Boolean) js.executeScript(
                    "return typeof angular !== 'undefined'");
            if (!Boolean.TRUE.equals(angularPresent)) {
                return true;
            }
            return (Boolean) js.executeScript(
                    "return angular.element(document).injector()"
                  + "       .get('$http').pendingRequests.length === 0");
        });
    }

    /**
     * Waits until React has finished all pending rendering work for the root element.
     *
     * <p>React 16–18 stores its fiber root on the DOM node under a key prefixed with
     * {@code __reactFiber} (React 17+) or {@code __reactInternalInstance} (React 16).
     * The fiber's {@code pendingLanes} bitmask is {@code 0} when no work is queued.
     * This is an internal React API — not public — but is stable enough for test use
     * and is used by Cypress and Playwright internally.</p>
     *
     * <p>If React is not detected, or if no root element is found, this method
     * returns immediately without waiting.</p>
     *
     * <p><b>Inline example (without this method):</b>
     * <pre>{@code
     *   WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
     *   wait.until(driver -> (Boolean) ((JavascriptExecutor) driver).executeScript(
     *       "var root = document.getElementById('root') "
     *     + "       || document.querySelector('[data-reactroot]');"
     *     + "if (!root) return true;"
     *     + "var fiberKey = Object.keys(root).find(function(k) {"
     *     + "  return k.startsWith('__reactFiber') "
     *     + "      || k.startsWith('__reactInternalInstance');"
     *     + "});"
     *     + "if (!fiberKey) return true;"
     *     + "var fiber = root[fiberKey];"
     *     + "return !fiber || fiber.pendingLanes === 0;"
     *   ));
     * }</pre>
     * </p>
     *
     * <p><b>Alternative — wait for a loading indicator instead:</b>
     * <pre>{@code
     *   // More stable: wait for the app's own spinner / skeleton to disappear
     *   WaitUtils.waitForInvisibility(By.cssSelector(".loading-spinner"));
     * }</pre>
     * </p>
     */
    public static void waitForReactIdle() {
        log.debug("Waiting for React fiber pendingLanes === 0");
        wait(TIMEOUT).until(driver ->
                (Boolean) ((JavascriptExecutor) driver).executeScript(
                        "var root = document.getElementById('root')"
                      + "       || document.querySelector('[data-reactroot]');"
                      + "if (!root) return true;"
                      + "var fiberKey = Object.keys(root).find(function(k) {"
                      + "  return k.startsWith('__reactFiber')"
                      + "      || k.startsWith('__reactInternalInstance');"
                      + "});"
                      + "if (!fiberKey) return true;"
                      + "var fiber = root[fiberKey];"
                      + "return !fiber || fiber.pendingLanes === 0;"));
    }

    // ── Fluent Wait ───────────────────────────────────────────────────────────

    /**
     * Creates a fully customisable {@link FluentWait} that polls at
     * {@code pollingMs} intervals, ignores {@link NoSuchElementException} and
     * {@link StaleElementReferenceException}, and times out after {@code timeoutSeconds}.
     *
     * <p><b>When to use FluentWait over WebDriverWait:</b>
     * <ul>
     *   <li>You need a polling rate other than 500 ms (e.g. 1 second for
     *       a slow AJAX endpoint).</li>
     *   <li>You need to ignore multiple exception types during polling.</li>
     *   <li>Your condition is a custom lambda that doesn't fit
     *       {@link ExpectedConditions}.</li>
     * </ul>
     * </p>
     *
     * <p><b>Example — wait for an element's text to match a regex:</b></p>
     * <pre>{@code
     *   WebElement el = WaitUtils.fluentWait(20, 1000)
     *       .until(d -> {
     *           WebElement e = d.findElement(By.id("status"));
     *           return e.getText().matches("(?i).*done.*") ? e : null;
     *       });
     * }</pre>
     *
     * @param timeoutSeconds total time to wait before throwing {@code TimeoutException}
     * @param pollingMs      how often to evaluate the condition (milliseconds)
     * @return configured {@link FluentWait}
     */
    public static FluentWait<WebDriver> fluentWait(int timeoutSeconds, long pollingMs) {
        return new FluentWait<>(DriverManager.getDriver())
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMs))
                // Ignore these exceptions during polling — they are expected when
                // the element has not yet appeared or has been re-rendered (stale).
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }

    /**
     * Uses a {@link FluentWait} to locate an element, retrying on
     * {@link NoSuchElementException} and {@link StaleElementReferenceException}.
     *
     * @param locator        the {@link By} locator strategy
     * @param timeoutSeconds total wait time (seconds)
     * @param pollingMs      polling interval (milliseconds)
     * @return the found {@link WebElement}
     */
    public static WebElement fluentFind(By locator, int timeoutSeconds, long pollingMs) {
        log.debug("FluentWait for {} (timeout={}s, poll={}ms)",
                locator, timeoutSeconds, pollingMs);
        return fluentWait(timeoutSeconds, pollingMs)
                .until(driver -> driver.findElement(locator));
    }

    /**
     * Waits using a custom {@link Function} condition via the default timeout.
     *
     * <p>Useful for one-off conditions that don't fit standard
     * {@link ExpectedConditions} methods.</p>
     *
     * @param condition a lambda that returns a non-null/non-false result when met
     * @param <T>       the condition result type
     * @return the result returned by the condition function
     */
    public static <T> T waitUntil(Function<WebDriver, T> condition) {
        return wait(TIMEOUT).until(condition);
    }

    /**
     * Waits using an {@link ExpectedCondition} (the standard Selenium type)
     * with a custom timeout.
     *
     * @param condition      the condition to evaluate
     * @param timeoutSeconds custom timeout (seconds)
     * @param <T>            the condition result type
     * @return the result returned by the condition
     */
    public static <T> T waitUntil(ExpectedCondition<T> condition, int timeoutSeconds) {
        return wait(timeoutSeconds).until(condition);
    }

    // ── Hard / forced wait ────────────────────────────────────────────────────

    /**
     * Forces the current thread to sleep for the specified number of milliseconds.
     *
     * <p><b>WARNING:</b> Hard waits should be used sparingly — they make tests slow
     * and fragile. Prefer explicit or fluent waits. Only acceptable for scenarios
     * where no DOM change or URL change signals completion (e.g. waiting for a
     * background animation to finish).</p>
     *
     * @param ms sleep duration in milliseconds
     */
    public static void hardWait(long ms) {
        try {
            log.warn("Hard wait {} ms — consider using an explicit wait instead.", ms);
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
