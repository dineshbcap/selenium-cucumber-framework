package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.BrowserUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;

/**
 * Page object demonstrating multi-window and multi-tab interactions.
 *
 * <p><b>Window &amp; Tab management in Selenium:</b></p>
 *
 * <h3>Handles</h3>
 * <p>Every browser window and tab has a unique opaque string identifier called
 * a <em>handle</em>. Key methods:
 * <ul>
 *   <li>{@code driver.getWindowHandle()} — handle of the currently focused window/tab.</li>
 *   <li>{@code driver.getWindowHandles()} — set of handles for all open windows/tabs.</li>
 *   <li>{@code driver.switchTo().window(handle)} — moves WebDriver focus to that window.</li>
 * </ul>
 * </p>
 *
 * <h3>Opening new windows/tabs</h3>
 * <p>Three ways to open a new window/tab:
 * <ol>
 *   <li>Click a link with {@code target="_blank"} — the browser opens automatically.</li>
 *   <li>JavaScript: {@code window.open('url', '_blank')} — explicit JS-triggered open.</li>
 *   <li><b>Selenium 4 W3C API (preferred):</b>
 *       {@code driver.switchTo().newWindow(WindowType.TAB)} or
 *       {@code WindowType.WINDOW} — lets the Grid/browser control the behaviour;
 *       no JavaScript execution required.</li>
 * </ol>
 * </p>
 *
 * <h3>Closing windows/tabs</h3>
 * <p>{@code driver.close()} closes only the <em>currently focused</em> window/tab.
 * Always switch to another handle immediately afterwards — the driver has no focused
 * window after {@code close()} and subsequent commands will fail.</p>
 *
 * <p>{@code driver.quit()} closes <em>all</em> windows and ends the WebDriver session.
 * Only call from the {@code @After} hook.</p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/windows</p>
 *
 * @see BrowserUtils
 * @see WindowType
 */
public class WindowTabPage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/windows";

    private static final By CLICK_HERE   = By.linkText("Click Here");
    private static final By NEW_WIN_HEAD = By.tagName("h3");

    /**
     * Stores the handle of the original window so we can switch back later.
     * Instance variable — persists across method calls within the same scenario.
     */
    private String originalHandle;

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the windows demo page. */
    public void goToPage() {
        navigateTo(URL);
    }

    // ── Window operations ─────────────────────────────────────────────────────

    /**
     * Saves the current window handle and clicks the link that opens a new window.
     *
     * <p>The "Click Here" link has {@code target="_blank"}, causing the browser to
     * open a new window or tab. The handle is saved so we can return to the original.</p>
     */
    public void openNewWindow() {
        // Save the handle BEFORE clicking — after the new window opens we may no
        // longer be on the original handle depending on browser focus behaviour.
        originalHandle = getMainWindowHandle();
        log.info("Original window handle: {}", originalHandle);
        click(CLICK_HERE);
    }

    /**
     * Switches WebDriver focus to the newly opened window/tab.
     *
     * <p>Waits for 2 windows to be present before switching (explicit wait prevents
     * a race condition where the new window hasn't appeared yet).</p>
     */
    public void switchToNewWindow() {
        switchToNewWindow(originalHandle);
        log.info("Switched to new window: {}", getMainWindowHandle());
    }

    /**
     * Closes the currently focused (new) window and switches back to the original.
     *
     * <p>{@code driver.close()} closes only the active window/tab.
     * Immediately switch to a valid handle — the driver is unfocused after close().</p>
     */
    public void closeCurrentWindowAndSwitch() {
        driver().close();               // close the currently focused window
        switchToWindow(originalHandle); // re-focus the original window immediately
        log.info("Closed window, back to original: {}", originalHandle);
    }

    /**
     * Opens a new browser tab using the Selenium 4 W3C API.
     *
     * <p>{@code driver.switchTo().newWindow(WindowType.TAB)} opens a new tab
     * and immediately switches driver focus to it. The tab starts at {@code about:blank}.</p>
     *
     * @return the handle of the new tab
     */
    public String openNewTab() {
        // Selenium 4: no JavaScript needed — the WebDriver protocol opens the tab natively
        String newHandle = BrowserUtils.openNewTab();
        log.info("Opened new tab: {}", newHandle);
        return newHandle;
    }

    /**
     * Opens a new browser window using the Selenium 4 W3C API.
     *
     * <p>{@code WindowType.WINDOW} opens a separate window (not a tab).
     * The driver immediately focuses the new window.</p>
     *
     * @return the handle of the new window
     */
    public String openNewWindowViaApi() {
        String newHandle = BrowserUtils.openNewWindow();
        log.info("Opened new window via API: {}", newHandle);
        return newHandle;
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the number of currently open browser windows and tabs.
     *
     * @return window/tab count
     */
    public int getWindowCount() {
        return getAllWindowHandles().size();
    }

    /**
     * Returns the heading text shown on the newly opened window.
     *
     * @return heading text
     */
    public String getNewWindowHeading() {
        return getText(NEW_WIN_HEAD);
    }

    /** Returns the title of the currently focused page. */
    public String getMainWindowTitle() {
        return getTitle();
    }

    /**
     * Returns {@code true} if the driver's current handle differs from the original.
     *
     * @return {@code true} if on a different window/tab
     */
    public boolean isOnNewWindow() {
        return !getMainWindowHandle().equals(originalHandle);
    }

    /**
     * Returns the stored original window handle.
     *
     * @return the original window handle
     */
    public String getOriginalHandle() {
        return originalHandle;
    }
}
