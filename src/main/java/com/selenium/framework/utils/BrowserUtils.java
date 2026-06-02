package com.selenium.framework.utils;

import com.selenium.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Utility class for browser-level operations that are not specific to any
 * single page — window management, navigation, tab management, and page info.
 *
 * <p><b>Browser-level Selenium concepts covered:</b>
 * <ul>
 *   <li><b>Window Management</b> – {@code driver.manage().window()} exposes
 *       maximise, minimise, fullscreen, set/get size, and set/get position.</li>
 *   <li><b>Navigation API</b> – {@code driver.navigate()} provides
 *       {@code to(url)}, {@code back()}, {@code forward()}, and {@code refresh()}.</li>
 *   <li><b>Window / Tab Handles</b> – Each browser window or tab has a unique
 *       string handle. {@code driver.getWindowHandle()} returns the current one;
 *       {@code driver.getWindowHandles()} returns all open ones.</li>
 *   <li><b>New Window / Tab (Selenium 4)</b> – {@code driver.switchTo().newWindow()}
 *       opens a new window or tab without JavaScript.</li>
 *   <li><b>Page Source</b> – {@code driver.getPageSource()} returns the raw HTML
 *       of the current page.</li>
 * </ul>
 * </p>
 *
 * @see WebDriver.Navigation
 * @see WebDriver.Window
 * @see WindowType
 */
public class BrowserUtils {

    private static final Logger log = LogManager.getLogger(BrowserUtils.class);

    /** Utility class — no instantiation. */
    private BrowserUtils() {}

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     * Navigates the browser to the given URL.
     *
     * <p>{@code driver.get(url)} and {@code driver.navigate().to(url)} are
     * functionally equivalent for standard page loads. {@code navigate().to()}
     * additionally pushes the URL onto the browser history stack, enabling
     * {@code back()} / {@code forward()} traversal.</p>
     *
     * @param url the full URL to navigate to
     */
    public static void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        DriverManager.getDriver().navigate().to(url);
    }

    /**
     * Clicks the browser's Back button, loading the previous page from history.
     *
     * <p>Equivalent to pressing Alt+Left Arrow in most browsers.</p>
     */
    public static void goBack() {
        log.debug("Browser Back");
        DriverManager.getDriver().navigate().back();
    }

    /**
     * Clicks the browser's Forward button, moving one step forward in history.
     *
     * <p>Only has an effect if {@link #goBack()} was previously called.</p>
     */
    public static void goForward() {
        log.debug("Browser Forward");
        DriverManager.getDriver().navigate().forward();
    }

    /**
     * Reloads the current page.
     *
     * <p>Equivalent to pressing F5 or Ctrl+R. Useful for testing page state
     * after actions that modify server-side data.</p>
     */
    public static void refresh() {
        log.debug("Browser Refresh");
        DriverManager.getDriver().navigate().refresh();
    }

    /**
     * Returns the current URL of the active window/tab.
     *
     * @return the current URL string
     */
    public static String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    /**
     * Returns the page title of the active document.
     *
     * @return the document title string
     */
    public static String getTitle() {
        return DriverManager.getDriver().getTitle();
    }

    /**
     * Returns the complete HTML source of the current page.
     *
     * <p>Useful for asserting the presence of specific HTML content that may not
     * be visible in the rendered DOM (e.g. {@code <meta>} tags, inline data).</p>
     *
     * @return the raw HTML page source
     */
    public static String getPageSource() {
        return DriverManager.getDriver().getPageSource();
    }

    // ── Window management ─────────────────────────────────────────────────────

    /**
     * Maximises the browser window to fill the available screen area.
     *
     * <p>In maximised state the window occupies the full desktop screen
     * (minus taskbar/dock). Not the same as fullscreen ({@link #setFullScreen()}).</p>
     */
    public static void maximize() {
        log.debug("Maximising window");
        DriverManager.getDriver().manage().window().maximize();
    }

    /**
     * Minimises the browser window to the taskbar.
     *
     * <p>The window is still open but hidden. Element interactions continue
     * to work on most browsers even when minimised.</p>
     */
    public static void minimize() {
        log.debug("Minimising window");
        DriverManager.getDriver().manage().window().minimize();
    }

    /**
     * Switches the browser to fullscreen mode (F11 equivalent).
     *
     * <p>Unlike maximise, fullscreen hides the browser chrome (address bar,
     * toolbar). Not supported on all platforms (e.g. Safari on macOS requires
     * explicit system permission).</p>
     */
    public static void setFullScreen() {
        log.debug("Setting fullscreen");
        DriverManager.getDriver().manage().window().fullscreen();
    }

    /**
     * Sets the browser window to a specific pixel size.
     *
     * <p>Use in tests that verify responsive layout breakpoints:
     * <pre>{@code
     *   BrowserUtils.setWindowSize(375, 812);  // iPhone X viewport
     *   BrowserUtils.setWindowSize(1440, 900); // Desktop viewport
     * }</pre>
     * </p>
     *
     * @param width  window width in pixels
     * @param height window height in pixels
     */
    public static void setWindowSize(int width, int height) {
        log.debug("Setting window size to {}x{}", width, height);
        DriverManager.getDriver().manage().window()
                .setSize(new Dimension(width, height));
    }

    /**
     * Returns the current browser window size.
     *
     * @return {@link Dimension} with {@code width} and {@code height}
     */
    public static Dimension getWindowSize() {
        return DriverManager.getDriver().manage().window().getSize();
    }

    /**
     * Moves the browser window to a specific screen position.
     *
     * <p>Coordinates are in screen pixels from the top-left corner of
     * the primary monitor.</p>
     *
     * @param x horizontal position (pixels from left edge of screen)
     * @param y vertical position (pixels from top edge of screen)
     */
    public static void setWindowPosition(int x, int y) {
        log.debug("Moving window to ({}, {})", x, y);
        DriverManager.getDriver().manage().window()
                .setPosition(new Point(x, y));
    }

    /**
     * Returns the current browser window position.
     *
     * @return {@link Point} with the window's screen coordinates
     */
    public static Point getWindowPosition() {
        return DriverManager.getDriver().manage().window().getPosition();
    }

    // ── Window / Tab handle management ───────────────────────────────────────

    /**
     * Returns the handle of the currently focused browser window or tab.
     *
     * <p>Store this handle before opening a new window so you can switch back
     * to the original window later.</p>
     *
     * @return the window handle string
     */
    public static String getCurrentHandle() {
        return DriverManager.getDriver().getWindowHandle();
    }

    /**
     * Returns handles for all currently open browser windows and tabs.
     *
     * <p>The set is not ordered — new windows/tabs are added to the set but
     * their position relative to existing handles is not guaranteed.</p>
     *
     * @return set of all window handle strings
     */
    public static Set<String> getAllHandles() {
        return DriverManager.getDriver().getWindowHandles();
    }

    /**
     * Switches the WebDriver's focus to the specified window or tab.
     *
     * @param handle the window handle to switch to
     */
    public static void switchToWindow(String handle) {
        log.debug("Switching to window: {}", handle);
        DriverManager.getDriver().switchTo().window(handle);
    }

    /**
     * Switches to the most recently opened window/tab that is not the
     * {@code originalHandle}.
     *
     * <p>Pattern used when a click opens a new window and you need to switch to it:
     * <pre>{@code
     *   String original = BrowserUtils.getCurrentHandle();
     *   element.click(); // opens new window
     *   BrowserUtils.switchToNewWindow(original);
     * }</pre>
     * </p>
     *
     * @param originalHandle the handle of the window to stay <em>away</em> from
     * @throws RuntimeException if no other window is found
     */
    public static void switchToNewWindow(String originalHandle) {
        WaitUtils.waitForNumberOfWindows(2);
        Set<String> all = getAllHandles();
        String newHandle = all.stream()
                .filter(h -> !h.equals(originalHandle))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "No new window found — only one window handle present"));
        switchToWindow(newHandle);
        log.info("Switched to new window: {}", newHandle);
    }

    /**
     * Opens a brand-new browser tab (Selenium 4 API) and switches to it.
     *
     * <p>{@link WindowType#TAB} instructs the Grid/browser to open a new tab
     * rather than a new window. The new tab starts on {@code about:blank}.</p>
     *
     * @return the handle of the newly opened tab
     */
    public static String openNewTab() {
        // Selenium 4: driver.switchTo().newWindow(WindowType.TAB) opens a new tab
        // and immediately switches the driver focus to it.
        WebDriver driver = DriverManager.getDriver();
        driver.switchTo().newWindow(WindowType.TAB);
        String handle = driver.getWindowHandle();
        log.info("Opened new tab: {}", handle);
        return handle;
    }

    /**
     * Opens a brand-new browser window (Selenium 4 API) and switches to it.
     *
     * <p>{@link WindowType#WINDOW} opens a separate browser window.
     * Equivalent to Ctrl+N in most browsers.</p>
     *
     * @return the handle of the newly opened window
     */
    public static String openNewWindow() {
        WebDriver driver = DriverManager.getDriver();
        driver.switchTo().newWindow(WindowType.WINDOW);
        String handle = driver.getWindowHandle();
        log.info("Opened new window: {}", handle);
        return handle;
    }

    /**
     * Closes the currently focused window or tab and switches back to the
     * {@code targetHandle}.
     *
     * <p>Always provide the target handle because after {@code close()} the
     * driver has no focused window and subsequent calls will fail.</p>
     *
     * @param targetHandle the handle to switch to after closing
     */
    public static void closeCurrentAndSwitch(String targetHandle) {
        log.debug("Closing current window and switching to: {}", targetHandle);
        DriverManager.getDriver().close();
        switchToWindow(targetHandle);
    }

    /**
     * Returns the number of currently open browser windows/tabs.
     *
     * @return window count
     */
    public static int getWindowCount() {
        return getAllHandles().size();
    }

    /**
     * Returns an ordered list of all window handles as a {@link List}.
     *
     * <p>Ordering is not guaranteed by the WebDriver spec, but in practice most
     * drivers return handles in the order the windows were opened.</p>
     *
     * @return ordered list of handle strings
     */
    public static List<String> getAllHandlesOrdered() {
        return new ArrayList<>(getAllHandles());
    }

    // ── Frame / IFrame management ─────────────────────────────────────────────

    /**
     * Switches the WebDriver context into the named {@code <iframe>} or {@code <frame>}.
     *
     * <p>After switching, all {@code findElement} calls resolve within the frame's
     * document. Call {@link #switchToDefaultContent()} to return to the top-level.</p>
     *
     * @param nameOrId the {@code name} or {@code id} attribute of the frame element
     */
    public static void switchToFrame(String nameOrId) {
        log.debug("Switching to frame: {}", nameOrId);
        DriverManager.getDriver().switchTo().frame(nameOrId);
    }

    /**
     * Switches the WebDriver context into the frame at the given zero-based index.
     *
     * <p>Frames are indexed in document order. Prefer name/id over index for
     * readability and robustness.</p>
     *
     * @param index zero-based frame index on the page
     */
    public static void switchToFrame(int index) {
        log.debug("Switching to frame at index: {}", index);
        DriverManager.getDriver().switchTo().frame(index);
    }

    /**
     * Switches the WebDriver context to the immediate parent frame of the current frame.
     *
     * <p>Use when navigating nested frames — {@code parentFrame()} moves one level up,
     * while {@link #switchToDefaultContent()} jumps directly to the top-level document.</p>
     */
    public static void switchToParentFrame() {
        log.debug("Switching to parent frame");
        DriverManager.getDriver().switchTo().parentFrame();
    }

    /**
     * Returns the WebDriver context to the top-level document, exiting any frames.
     *
     * <p>Always call this after finishing work inside a frame — failure to do so
     * means subsequent locators will fail because they search inside the frame.</p>
     */
    public static void switchToDefaultContent() {
        log.debug("Switching to default content");
        DriverManager.getDriver().switchTo().defaultContent();
    }
}
