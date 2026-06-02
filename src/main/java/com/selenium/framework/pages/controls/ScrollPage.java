package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.ActionUtils;
import com.selenium.framework.utils.JavaScriptUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating page scrolling via JavaScript and the W3C Actions API.
 *
 * <p><b>Two scrolling approaches in Selenium 4:</b></p>
 *
 * <h3>1. JavaScript scrolling (cross-browser, always works)</h3>
 * <pre>{@code
 *   // Scroll to absolute position
 *   ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 500);");
 *
 *   // Scroll by relative amount
 *   ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 300);");
 *
 *   // Scroll element into view
 *   ((JavascriptExecutor) driver).executeScript(
 *       "arguments[0].scrollIntoView({block:'center'});", element);
 *
 *   // Read scroll position
 *   long y = (Long) ((JavascriptExecutor) driver).executeScript("return window.scrollY;");
 * }</pre>
 *
 * <h3>2. W3C Actions wheel (Selenium 4, preferred for natural scroll simulation)</h3>
 * <pre>{@code
 *   // Scroll to a specific element
 *   new Actions(driver).scrollToElement(element).perform();
 *
 *   // Scroll by pixel delta
 *   new Actions(driver).scrollByAmount(0, 500).perform();
 * }</pre>
 *
 * <p><b>When to use which:</b> Use the W3C Actions wheel for scroll-triggered
 * lazy-loading (infinite scroll) because it fires the same events as a real mouse
 * wheel. Use JavaScript for precise positioning or when the element needs to be
 * centred in view for a subsequent click.</p>
 *
 * <p><b>Targets:</b>
 * <ul>
 *   <li>https://the-internet.herokuapp.com/large — very tall page</li>
 *   <li>https://the-internet.herokuapp.com/infinite_scroll — lazy-load on scroll</li>
 * </ul>
 * </p>
 *
 * @see JavaScriptUtils
 * @see ActionUtils
 */
public class ScrollPage extends BasePage {

    private static final String LARGE_URL    = ConfigReader.getBaseUrl() + "/large";
    private static final String INFINITE_URL = ConfigReader.getBaseUrl() + "/infinite_scroll";

    private static final By LARGE_ELEMENTS = By.cssSelector("#large-table td");
    private static final By FOOTER         = By.id("page-footer");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the large page (very tall — good for scroll testing). */
    public void goToLargePage()    { navigateTo(LARGE_URL); }

    /** Navigates to the infinite-scroll page (loads more content as you scroll down). */
    public void goToInfinitePage() { navigateTo(INFINITE_URL); }

    // ── JavaScript-based scrolling ────────────────────────────────────────────

    /**
     * Scrolls to the very bottom of the page using JavaScript.
     *
     * <p>{@code window.scrollTo(0, document.body.scrollHeight)} moves the
     * viewport to the maximum vertical scroll position.</p>
     */
    public void scrollToBottom() {
        log.info("Scrolling to page bottom (JS)");
        JavaScriptUtils.scrollToBottom();
    }

    /**
     * Scrolls back to the top of the page using JavaScript.
     *
     * <p>{@code window.scrollTo(0, 0)} resets the scroll position to the origin.</p>
     */
    public void scrollToTop() {
        log.info("Scrolling to page top (JS)");
        JavaScriptUtils.scrollToTop();
    }

    /**
     * Scrolls a specific element into the centre of the viewport using JavaScript.
     *
     * <p>{@code scrollIntoView({block:'center'})} is more reliable than
     * WebDriver's built-in scrolling because it works regardless of the current
     * scroll position and accounts for sticky headers.</p>
     *
     * @param locator the {@link By} locator for the element to scroll to
     */
    public void scrollToElement(By locator) {
        log.info("Scrolling element into view: {}", locator);
        JavaScriptUtils.scrollIntoView(driver().findElement(locator));
    }

    // ── W3C Actions wheel scrolling ───────────────────────────────────────────

    /**
     * Scrolls the page by the given pixel amounts using the W3C wheel action.
     *
     * <p>Positive {@code y} scrolls down; negative scrolls up.
     * This approach fires real wheel events, which triggers scroll-based
     * lazy-loading and infinite scroll handlers.</p>
     *
     * @param x horizontal pixels (positive = right)
     * @param y vertical pixels (positive = down)
     */
    public void scrollByPixels(int x, int y) {
        log.info("Scrolling by ({}, {}) px (Actions wheel)", x, y);
        ActionUtils.scrollByAmount(x, y);
    }

    /**
     * Scrolls to the page footer, or to the bottom if the footer is not present.
     *
     * <p>Demonstrates conditional scrolling — the page footer may not exist on
     * all pages, so fall back to a general scroll-to-bottom.</p>
     */
    public void scrollToFooter() {
        if (isDisplayed(FOOTER)) {
            JavaScriptUtils.scrollIntoView(find(FOOTER));
        } else {
            scrollToBottom();
        }
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the current vertical scroll position of the window ({@code window.scrollY}).
     *
     * @return scroll position in pixels from the top of the document
     */
    public long getCurrentScrollY()  { return JavaScriptUtils.getPageScrollY(); }

    /**
     * Returns {@code true} if the page has been scrolled down from the top.
     *
     * @return {@code true} if {@code window.scrollY > 0}
     */
    public boolean isAtBottom()      { return getCurrentScrollY() > 0; }

    /** Returns {@code true} if the page footer element is visible. */
    public boolean isFooterVisible() { return isDisplayed(FOOTER); }
}
