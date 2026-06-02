package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.BrowserUtils;
import com.selenium.framework.utils.JavaScriptUtils;
import com.selenium.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;

/**
 * Page object demonstrating browser navigation and window management.
 *
 * <p><b>Navigation concepts covered:</b>
 * <ul>
 *   <li><b>URL navigation</b> – {@code driver.get(url)}, {@code navigate().to(url)}</li>
 *   <li><b>Browser history</b> – {@code navigate().back()}, {@code navigate().forward()}</li>
 *   <li><b>Page reload</b> – {@code navigate().refresh()}</li>
 *   <li><b>Window sizing</b> – maximise, minimise, fullscreen, set explicit dimensions</li>
 *   <li><b>Window positioning</b> – move the browser window on screen</li>
 *   <li><b>Page source &amp; title</b> – reading metadata about the current page</li>
 *   <li><b>Responsive testing</b> – setting viewport to mobile/tablet/desktop sizes</li>
 * </ul>
 * </p>
 *
 * <p><b>Target sites:</b>
 * <ul>
 *   <li>{@code https://the-internet.herokuapp.com} — primary navigation target</li>
 *   <li>{@code https://the-internet.herokuapp.com/redirect} — redirect testing</li>
 * </ul>
 * </p>
 *
 * @see BrowserUtils
 */
public class NavigationPage extends BasePage {

    private static final String BASE_URL      = ConfigReader.getBaseUrl();
    private static final String CHECKBOXES_URL = BASE_URL + "/checkboxes";
    private static final String DROPDOWN_URL   = BASE_URL + "/dropdown";

    // Predefined viewport sizes for responsive layout testing
    /** Standard desktop viewport width. */
    public static final int DESKTOP_WIDTH  = 1920;
    /** Standard desktop viewport height. */
    public static final int DESKTOP_HEIGHT = 1080;
    /** Mobile (iPhone 12 Pro) viewport width. */
    public static final int MOBILE_WIDTH   = 390;
    /** Mobile (iPhone 12 Pro) viewport height. */
    public static final int MOBILE_HEIGHT  = 844;
    /** Tablet (iPad) viewport width. */
    public static final int TABLET_WIDTH   = 768;
    /** Tablet (iPad) viewport height. */
    public static final int TABLET_HEIGHT  = 1024;

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     * Navigates to the home page of the test site.
     *
     * <p>{@code driver.get(url)} is the most direct way to load a URL.
     * It blocks until the page-load timeout or the browser raises the
     * {@code load} event.</p>
     */
    public void goToHomePage() {
        log.info("Navigating to home page: {}", BASE_URL);
        navigateTo(BASE_URL);
    }

    /**
     * Navigates to the checkboxes page to establish a "Page A" for history testing.
     */
    public void goToCheckboxesPage() {
        navigateTo(CHECKBOXES_URL);
    }

    /**
     * Navigates to the dropdown page to establish a "Page B" for history testing.
     */
    public void goToDropdownPage() {
        navigateTo(DROPDOWN_URL);
    }

    /**
     * Navigates back in browser history.
     *
     * <p>Equivalent to clicking the browser's Back button or pressing Alt+Left.
     * Works only if there is a previous page in history.</p>
     */
    public void navigateBack() {
        log.info("Navigating back");
        goBack();
    }

    /**
     * Navigates forward in browser history.
     *
     * <p>Equivalent to clicking the browser's Forward button or pressing Alt+Right.
     * Works only if {@link #navigateBack()} was previously called.</p>
     */
    public void navigateForward() {
        log.info("Navigating forward");
        goForward();
    }

    /**
     * Reloads the current page.
     *
     * <p>Useful for verifying that data is persisted after a reload (e.g. form
     * draft saved in localStorage) or that server-side state updates are reflected.</p>
     */
    public void reloadPage() {
        log.info("Refreshing page");
        refresh();
    }

    // ── Page info ─────────────────────────────────────────────────────────────

    /**
     * Returns the current page title.
     *
     * <p>{@code driver.getTitle()} reads the {@code <title>} tag of the active document.</p>
     *
     * @return the page title string
     */
    public String getPageTitle() {
        String title = getTitle();
        log.info("Page title: {}", title);
        return title;
    }

    /**
     * Returns the current URL.
     *
     * <p>Useful for asserting that a navigation, redirect, or form submission
     * landed on the expected URL.</p>
     *
     * @return the current URL string
     */
    public String getUrl() {
        String url = getCurrentUrl();
        log.info("Current URL: {}", url);
        return url;
    }

    /**
     * Returns {@code true} if the page title contains {@code text}.
     *
     * @param text the substring to look for in the title
     * @return {@code true} if found
     */
    public boolean titleContains(String text) {
        return getPageTitle().toLowerCase().contains(text.toLowerCase());
    }

    /**
     * Returns {@code true} if the current URL contains {@code fragment}.
     *
     * @param fragment the substring to look for in the URL
     * @return {@code true} if found
     */
    public boolean urlContains(String fragment) {
        return getUrl().contains(fragment);
    }

    /**
     * Returns the full HTML source of the current page.
     *
     * <p>{@code driver.getPageSource()} returns the DOM as it was initially delivered
     * by the server — it may not reflect JavaScript-injected content. To get the
     * current rendered DOM, use {@code JavaScriptUtils.getBodyHtml()} instead.</p>
     *
     * @return page source HTML
     */
    public String getPageSource() {
        return driver().getPageSource();
    }

    // ── Window management ─────────────────────────────────────────────────────

    /**
     * Maximises the browser window.
     *
     * <p>After maximising, {@code driver.manage().window().getSize()} returns the
     * full screen dimensions (minus OS taskbar).</p>
     */
    public void maximizeWindow() {
        log.info("Maximising window");
        BrowserUtils.maximize();
    }

    /**
     * Minimises the browser window to the taskbar.
     *
     * <p>Element interactions still work while minimised on most browsers.</p>
     */
    public void minimizeWindow() {
        log.info("Minimising window");
        BrowserUtils.minimize();
    }

    /**
     * Sets the browser to fullscreen mode (hides browser chrome).
     *
     * <p>Fullscreen is different from maximised — the browser toolbar and address
     * bar are hidden. Use for testing full-screen video players or presentation modes.</p>
     */
    public void setFullScreen() {
        log.info("Setting fullscreen");
        BrowserUtils.setFullScreen();
    }

    /**
     * Resizes the browser window to a specific width and height.
     *
     * @param width  window width in pixels
     * @param height window height in pixels
     */
    public void setWindowSize(int width, int height) {
        log.info("Setting window size to {}x{}", width, height);
        BrowserUtils.setWindowSize(width, height);
    }

    /**
     * Switches to a desktop viewport ({@value #DESKTOP_WIDTH}×{@value #DESKTOP_HEIGHT}).
     */
    public void setDesktopViewport() {
        setWindowSize(DESKTOP_WIDTH, DESKTOP_HEIGHT);
    }

    /**
     * Switches to a mobile viewport ({@value #MOBILE_WIDTH}×{@value #MOBILE_HEIGHT}).
     *
     * <p>Used to test responsive breakpoints — verify that the hamburger menu
     * appears, columns stack, etc.</p>
     */
    public void setMobileViewport() {
        setWindowSize(MOBILE_WIDTH, MOBILE_HEIGHT);
    }

    /**
     * Switches to a tablet viewport ({@value #TABLET_WIDTH}×{@value #TABLET_HEIGHT}).
     */
    public void setTabletViewport() {
        setWindowSize(TABLET_WIDTH, TABLET_HEIGHT);
    }

    /**
     * Returns the current browser window dimensions.
     *
     * @return {@link Dimension} with {@code width} and {@code height}
     */
    public Dimension getWindowSize() {
        Dimension d = BrowserUtils.getWindowSize();
        log.info("Window size: {}x{}", d.getWidth(), d.getHeight());
        return d;
    }

    /**
     * Returns the window width in pixels.
     *
     * @return width in pixels
     */
    public int getWindowWidth() {
        return BrowserUtils.getWindowSize().getWidth();
    }

    /**
     * Returns the window height in pixels.
     *
     * @return height in pixels
     */
    public int getWindowHeight() {
        return BrowserUtils.getWindowSize().getHeight();
    }

    /**
     * Waits until the page URL contains the given fragment.
     *
     * <p>Use after clicking a navigation link to ensure the redirect completed
     * before asserting page content.</p>
     *
     * @param urlFragment the expected URL substring
     * @return {@code true} when the URL contains the fragment
     */
    public boolean waitForUrlContains(String urlFragment) {
        return WaitUtils.waitForUrl(urlFragment);
    }

    /**
     * Waits until the page title contains the given fragment.
     *
     * @param titleFragment the expected title substring
     * @return {@code true} when the title contains the fragment
     */
    public boolean waitForTitleContains(String titleFragment) {
        return WaitUtils.waitForTitle(titleFragment);
    }

    /**
     * Returns {@code true} if the page has fully loaded
     * ({@code document.readyState == "complete"}).
     *
     * @return {@code true} if the page is fully loaded
     */
    public boolean isPageLoaded() {
        return "complete".equals(JavaScriptUtils.getReadyState());
    }
}
