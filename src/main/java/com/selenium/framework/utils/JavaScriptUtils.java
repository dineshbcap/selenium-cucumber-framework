package com.selenium.framework.utils;

import com.selenium.framework.driver.DriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/**
 * Utility class for executing JavaScript within the browser context.
 *
 * <p><b>When to use JavaScript execution vs. native Selenium calls:</b>
 * <ul>
 *   <li>Use native Selenium calls ({@code click()}, {@code sendKeys()}) first —
 *       they behave exactly as a real user would.</li>
 *   <li>Use JavaScript execution when:
 *     <ol>
 *       <li>An element is covered by an overlay that prevents native clicks.</li>
 *       <li>You need to read or write browser-only properties
 *           ({@code localStorage}, {@code sessionStorage}, {@code scrollY}).</li>
 *       <li>You need to highlight elements during debugging.</li>
 *       <li>You need to manipulate the DOM in ways Selenium doesn't expose
 *           (remove attributes, fire custom events).</li>
 *     </ol>
 *   </li>
 * </ul>
 * </p>
 *
 * <p><b>Script argument passing:</b> Selenium passes Java objects as JavaScript
 * arguments via the {@code arguments[n]} array. {@link WebElement} references are
 * automatically converted to their JavaScript DOM node counterparts.</p>
 *
 * <p><b>Two execution modes:</b>
 * <ul>
 *   <li>{@code executeScript(script, args)} — synchronous; the return value of the
 *       {@code return} statement is mapped back to a Java type.</li>
 *   <li>{@code executeAsyncScript(script, args)} — asynchronous; the script must
 *       call {@code arguments[arguments.length-1](result)} to signal completion.</li>
 * </ul>
 * </p>
 *
 * @see JavascriptExecutor
 */
public class JavaScriptUtils {

    /** Utility class — no instantiation. */
    private JavaScriptUtils() {}

    /**
     * Returns the {@link JavascriptExecutor} for the current thread's driver.
     *
     * @return the JavaScript executor
     */
    private static JavascriptExecutor js() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }

    // ── Generic execution ─────────────────────────────────────────────────────

    /**
     * Executes a synchronous JavaScript script and returns the result.
     *
     * <p>Return type mapping:
     * <ul>
     *   <li>JS {@code Number} → Java {@code Long} or {@code Double}</li>
     *   <li>JS {@code String} → Java {@code String}</li>
     *   <li>JS {@code Boolean} → Java {@code Boolean}</li>
     *   <li>JS {@code Array} → Java {@code List<Object>}</li>
     *   <li>JS {@code Object} → Java {@code Map<String, Object>}</li>
     *   <li>JS {@code null} → Java {@code null}</li>
     * </ul>
     * </p>
     *
     * @param script the JavaScript to execute (may use {@code arguments[n]} for params)
     * @param args   arguments passed as {@code arguments[0]}, {@code arguments[1]}, …
     * @return the value returned by the JavaScript, or {@code null}
     */
    public static Object execute(String script, Object... args) {
        return js().executeScript(script, args);
    }

    // ── Click / interaction helpers ───────────────────────────────────────────

    /**
     * Clicks {@code element} via JavaScript, bypassing the normal WebDriver
     * click mechanism.
     *
     * <p>Useful when an overlay or animation temporarily covers the element and
     * WebDriver raises {@code ElementClickInterceptedException}.</p>
     *
     * @param element the element to click
     */
    public static void click(WebElement element) {
        execute("arguments[0].click();", element);
    }

    /**
     * Sets the {@code value} attribute of {@code element} via JavaScript.
     *
     * <p>Bypasses the normal clear + sendKeys flow — useful for date/time inputs
     * or custom widgets that block keyboard input but still read the {@code value}
     * attribute.</p>
     *
     * @param element the input element
     * @param value   the value to set
     */
    public static void setValue(WebElement element, String value) {
        execute("arguments[0].value = arguments[1];", element, value);
    }

    /**
     * Fires a native DOM event on {@code element}.
     *
     * <p>Some AJAX-driven frameworks only update their state when they detect
     * specific DOM events (e.g. {@code "change"}, {@code "input"}). Use after
     * {@link #setValue} to notify the framework that the value changed.</p>
     *
     * @param element   the target element
     * @param eventName the DOM event name (e.g. {@code "change"}, {@code "input"})
     */
    public static void triggerEvent(WebElement element, String eventName) {
        execute(
            "var evt = new Event(arguments[1], {bubbles: true, cancelable: true});"
            + "arguments[0].dispatchEvent(evt);",
            element, eventName);
    }

    /**
     * Removes an HTML attribute from {@code element}.
     *
     * <p>Common use case: remove {@code disabled} or {@code readonly} from an
     * element before interacting with it in tests. Use sparingly — this bypasses
     * intended application constraints.</p>
     *
     * @param element   the target element
     * @param attribute the attribute to remove (e.g. {@code "disabled"})
     */
    public static void removeAttribute(WebElement element, String attribute) {
        execute("arguments[0].removeAttribute(arguments[1]);", element, attribute);
    }

    // ── Scroll helpers ────────────────────────────────────────────────────────

    /**
     * Scrolls {@code element} into the centre of the viewport.
     *
     * <p>{@code block:'center'} ensures the element is fully visible and not
     * obscured by sticky headers or footers.</p>
     *
     * @param element the element to bring into view
     */
    public static void scrollIntoView(WebElement element) {
        execute("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
    }

    /** Scrolls the window to the very top of the page. */
    public static void scrollToTop() {
        execute("window.scrollTo(0, 0);");
    }

    /** Scrolls the window to the very bottom of the page. */
    public static void scrollToBottom() {
        execute("window.scrollTo(0, document.body.scrollHeight);");
    }

    /**
     * Scrolls the window by the given pixel amounts (relative to current position).
     *
     * @param x horizontal pixels (positive = right)
     * @param y vertical pixels (positive = down)
     */
    public static void scrollBy(int x, int y) {
        execute("window.scrollBy(arguments[0], arguments[1]);", x, y);
    }

    /**
     * Returns the current vertical scroll position of the window (pixels from top).
     *
     * @return {@code window.scrollY} value
     */
    public static long getPageScrollY() {
        return (Long) execute("return window.scrollY;");
    }

    /**
     * Returns the current horizontal scroll position of the window (pixels from left).
     *
     * @return {@code window.scrollX} value
     */
    public static long getPageScrollX() {
        return (Long) execute("return window.scrollX;");
    }

    // ── Debugging helpers ─────────────────────────────────────────────────────

    /**
     * Highlights {@code element} with a red border — useful during debugging to
     * visually confirm which element is being interacted with.
     *
     * @param element the element to highlight
     */
    public static void highlight(WebElement element) {
        execute("arguments[0].style.border = '3px solid red'; "
              + "arguments[0].style.backgroundColor = '#ffe0e0';", element);
    }

    /**
     * Removes the debug highlight from {@code element}.
     *
     * @param element the element to unhighlight
     */
    public static void unhighlight(WebElement element) {
        execute("arguments[0].style.border = ''; "
              + "arguments[0].style.backgroundColor = '';", element);
    }

    // ── Text / property readers ───────────────────────────────────────────────

    /**
     * Returns the {@code innerText} of {@code element} via JavaScript.
     *
     * <p>Use when {@code element.getText()} returns empty for an element that is
     * technically visible but whose text is rendered via CSS {@code ::before} /
     * {@code ::after} pseudo-elements or is collapsed in the DOM.</p>
     *
     * @param element the element to read
     * @return the element's inner text content
     */
    public static String getInnerText(WebElement element) {
        return (String) execute("return arguments[0].innerText;", element);
    }

    /**
     * Returns the full HTML of the page body as a string.
     *
     * @return outer HTML of {@code document.body}
     */
    public static String getBodyHtml() {
        return (String) execute("return document.body.outerHTML;");
    }

    // ── Browser storage (localStorage / sessionStorage) ────────────────────────

    /**
     * Stores a key-value pair in the browser's {@code localStorage}.
     *
     * <p>{@code localStorage} persists across page reloads and browser sessions
     * (until explicitly cleared). Scoped to the origin (protocol + domain + port).</p>
     *
     * @param key   the storage key
     * @param value the value to store (must be a string or serialisable)
     */
    public static void setLocalStorage(String key, String value) {
        execute("localStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    /**
     * Retrieves a value from the browser's {@code localStorage}.
     *
     * @param key the storage key
     * @return the stored value, or {@code null} if the key doesn't exist
     */
    public static String getLocalStorage(String key) {
        return (String) execute("return localStorage.getItem(arguments[0]);", key);
    }

    /**
     * Removes a specific key from {@code localStorage}.
     *
     * @param key the key to remove
     */
    public static void removeLocalStorage(String key) {
        execute("localStorage.removeItem(arguments[0]);", key);
    }

    /** Clears <em>all</em> entries from {@code localStorage} for the current origin. */
    public static void clearLocalStorage() {
        execute("localStorage.clear();");
    }

    /**
     * Stores a key-value pair in the browser's {@code sessionStorage}.
     *
     * <p>{@code sessionStorage} is cleared when the browser tab is closed.
     * Scoped to the tab session and origin.</p>
     *
     * @param key   the storage key
     * @param value the value to store
     */
    public static void setSessionStorage(String key, String value) {
        execute("sessionStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    /**
     * Retrieves a value from the browser's {@code sessionStorage}.
     *
     * @param key the storage key
     * @return the stored value, or {@code null} if the key doesn't exist
     */
    public static String getSessionStorage(String key) {
        return (String) execute("return sessionStorage.getItem(arguments[0]);", key);
    }

    /**
     * Removes a specific key from {@code sessionStorage}.
     *
     * @param key the key to remove
     */
    public static void removeSessionStorage(String key) {
        execute("sessionStorage.removeItem(arguments[0]);", key);
    }

    /** Clears <em>all</em> entries from {@code sessionStorage} for the current tab. */
    public static void clearSessionStorage() {
        execute("sessionStorage.clear();");
    }

    /**
     * Returns the number of items stored in {@code localStorage}.
     *
     * @return the item count
     */
    public static long getLocalStorageLength() {
        return (Long) execute("return localStorage.length;");
    }

    // ── Page / document helpers ───────────────────────────────────────────────

    /**
     * Returns the current {@code document.readyState}.
     *
     * <p>Possible values:
     * <ul>
     *   <li>{@code "loading"} – the document is still loading</li>
     *   <li>{@code "interactive"} – DOM is ready; sub-resources may still be loading</li>
     *   <li>{@code "complete"} – everything (images, scripts) has loaded</li>
     * </ul>
     * </p>
     *
     * @return the document ready state string
     */
    public static String getReadyState() {
        return (String) execute("return document.readyState;");
    }

    /**
     * Waits synchronously (via polling) until {@code document.readyState == "complete"}.
     *
     * <p>Use after navigating to a page when the normal page-load timeout is not
     * sufficient (e.g. very slow AJAX-heavy pages).</p>
     */
    public static void waitForPageReady() {
        long start = System.currentTimeMillis();
        long timeout = 30_000;
        while (!"complete".equals(getReadyState())) {
            if (System.currentTimeMillis() - start > timeout) {
                throw new RuntimeException(
                        "Page did not reach readyState=complete within 30 seconds");
            }
            try { Thread.sleep(200); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Opens a new browser tab via JavaScript.
     *
     * <p>The new tab becomes the last window handle in
     * {@code driver.getWindowHandles()}. Switch to it using
     * {@code driver.switchTo().window(handle)}.</p>
     */
    public static void openNewTab() {
        execute("window.open('about:blank', '_blank');");
    }

    /**
     * Zooms the browser page to the given percentage.
     *
     * <p>This changes the CSS {@code zoom} property of {@code document.body} — it is
     * a visual effect only and does not affect WebDriver coordinate calculations.</p>
     *
     * @param percent the zoom level (e.g. 100 for normal, 75 for 75%)
     */
    public static void setZoom(int percent) {
        execute("document.body.style.zoom = arguments[0] + '%';", percent);
    }
}
