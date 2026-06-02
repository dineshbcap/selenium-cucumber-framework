package com.selenium.framework.pages;

import com.selenium.framework.driver.DriverManager;
import com.selenium.framework.utils.ActionUtils;
import com.selenium.framework.utils.BrowserUtils;
import com.selenium.framework.utils.CookieUtils;
import com.selenium.framework.utils.JavaScriptUtils;
import com.selenium.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.Set;

/**
 * Base class for all Page Object Model (POM) classes in the framework.
 *
 * <p><b>Page Object Model (POM):</b><br>
 * POM is a design pattern that represents each web page (or component) as a
 * Java class. Element locators and page-specific interactions are encapsulated
 * inside the page class, keeping step definition code clean and declarative.
 * When the UI changes, only the page class needs updating — not the test logic.</p>
 *
 * <p><b>PageFactory:</b><br>
 * {@link PageFactory#initElements(WebDriver, Object)} wires up fields annotated
 * with {@code @FindBy}, {@code @FindBys}, and {@code @FindAll} using lazy proxies.
 * The proxy only calls {@code findElement()} the first time the field is accessed —
 * not at construction time. This means stale-element handling is needed for
 * elements that are re-rendered after the proxy is first resolved.</p>
 *
 * <p><b>Locator strategies — all {@code @FindBy} variants:</b>
 * <pre>{@code
 *   @FindBy(id = "submitBtn")                    // id attribute
 *   @FindBy(name = "username")                   // name attribute
 *   @FindBy(className = "error-message")         // single CSS class
 *   @FindBy(tagName = "h1")                      // HTML tag
 *   @FindBy(linkText = "Click Here")             // exact anchor text
 *   @FindBy(partialLinkText = "Click")           // partial anchor text
 *   @FindBy(css = "input[type='email']")         // CSS selector
 *   @FindBy(xpath = "//button[@type='submit']")  // XPath expression
 * }</pre>
 * </p>
 *
 * <p><b>Advanced locator annotations:</b>
 * <pre>{@code
 *   // @FindBys — AND logic: element must match ALL locators in chain
 *   @FindBys({@FindBy(css = ".form"), @FindBy(tagName = "input")})
 *
 *   // @FindAll — OR logic: elements that match ANY of the locators
 *   @FindAll({@FindBy(id = "btn1"), @FindBy(id = "btn2")})
 * }</pre>
 * </p>
 *
 * <p>This class exposes protected convenience methods that subclasses use instead
 * of calling the WebDriver API directly. This removes boilerplate and ensures all
 * interactions go through the wait layer.</p>
 *
 * @see PageFactory
 * @see WaitUtils
 * @see BrowserUtils
 */
public abstract class BasePage {

    /** Logger bound to the concrete subclass name for clear log context. */
    protected final Logger log = LogManager.getLogger(getClass());

    /**
     * Initialises {@code @FindBy} field proxies and any other setup for the
     * concrete page object.
     *
     * <p>Subclasses call {@code super()} implicitly or explicitly. The
     * {@link PageFactory} call wires up all annotated fields on {@code this}.</p>
     */
    protected BasePage() {
        // PageFactory scans this object for @FindBy, @FindBys, @FindAll annotations
        // and injects lazy WebElement proxies for each field.
        PageFactory.initElements(DriverManager.getDriver(), this);
    }

    /**
     * Convenience accessor for the current thread's {@link WebDriver}.
     *
     * @return the active {@link WebDriver}
     */
    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     *
     * Navigates the browser to the given URL and waits for page load.
     *
     * <p>{@code driver.get(url)} blocks until the page-load timeout expires or
     * the browser raises the {@code load} event (depending on the page-load
     * strategy configured in {@link com.selenium.framework.driver.DriverFactory}).</p>
     *
     * @param url the full URL to load
     */
    protected void navigateTo(String url) {
        log.debug("Navigating to: {}", url);
        driver().get(url);
    }

    /** Navigates back to the previous page in browser history. */
    protected void goBack() {
        driver().navigate().back();
    }

    /** Navigates forward to the next page in browser history. */
    protected void goForward() {
        driver().navigate().forward();
    }

    /** Reloads the current page. */
    protected void refresh() {
        driver().navigate().refresh();
    }

    /** Returns the page title of the current document. */
    protected String getTitle() {
        return driver().getTitle();
    }

    /** Returns the current URL in the browser's address bar. */
    protected String getCurrentUrl() {
        return driver().getCurrentUrl();
    }

    // ── Element finding ───────────────────────────────────────────────────────

    /**
     * Finds an element and waits for it to be visible.
     *
     * <p>Visibility means the element is present in the DOM, not hidden, and has
     * non-zero dimensions. Use before reading text or interacting with the element.</p>
     *
     * @param locator the {@link By} locator strategy
     * @return the visible {@link WebElement}
     */
    protected WebElement find(By locator) {
        return WaitUtils.waitForVisible(locator);
    }

    /**
     * Finds all elements matching {@code locator} and waits for them to be visible.
     *
     * @param locator the {@link By} locator strategy
     * @return list of visible {@link WebElement}s
     */
    protected List<WebElement> findAll(By locator) {
        return WaitUtils.waitForAllVisible(locator);
    }

    /**
     * Finds an element and waits for it to be clickable (visible + enabled).
     *
     * <p>Use before click operations to avoid {@code ElementNotInteractableException}
     * on disabled or loading buttons.</p>
     *
     * @param locator the {@link By} locator strategy
     * @return the clickable {@link WebElement}
     */
    protected WebElement findClickable(By locator) {
        return WaitUtils.waitForClickable(locator);
    }

    // ── Click interactions ────────────────────────────────────────────────────

    /**
     * Waits for the element to be clickable, then clicks it.
     *
     * @param locator the {@link By} locator strategy
     */
    protected void click(By locator) {
        findClickable(locator).click();
    }

    /**
     * Waits for an already-found element to be clickable, then clicks it.
     *
     * @param element the element to click
     */
    protected void click(WebElement element) {
        WaitUtils.waitForClickable(element).click();
    }

    /**
     * Clicks the element using JavaScript, bypassing the normal click mechanism.
     *
     * <p>Use when an overlay intercepts the click and WebDriver raises
     * {@code ElementClickInterceptedException}.</p>
     *
     * @param locator the {@link By} locator strategy
     */
    protected void jsClick(By locator) {
        JavaScriptUtils.click(find(locator));
    }

    // ── Text input interactions ───────────────────────────────────────────────

    /**
     * Clears the element's content and types the given text.
     *
     * <p>{@code clear()} + {@code sendKeys()} is the standard way to fill an input
     * field. The {@code @FindBy} field alternative:
     * {@code nameField.clear(); nameField.sendKeys(text);}</p>
     *
     * @param locator the {@link By} locator strategy
     * @param text    the text to type
     */
    protected void type(By locator, String text) {
        WebElement el = find(locator);
        el.clear();
        el.sendKeys(text);
    }

    /**
     * Clears an already-found element and types the given text.
     *
     * @param element the input element
     * @param text    the text to type
     */
    protected void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    // ── Dropdown / Select interactions ────────────────────────────────────────

    /**
     * Selects an option by its visible text from a native HTML {@code <select>} element.
     *
     * <p>The {@link Select} class wraps {@code <select>} elements and supports
     * selection by visible text, value attribute, or zero-based index.</p>
     *
     * @param locator the {@link By} locator for the {@code <select>} element
     * @param text    the visible option text to select
     */
    protected void selectByVisibleText(By locator, String text) {
        new Select(find(locator)).selectByVisibleText(text);
    }

    /**
     * Selects an option by its {@code value} attribute.
     *
     * @param locator the {@link By} locator for the {@code <select>} element
     * @param value   the option's {@code value} attribute
     */
    protected void selectByValue(By locator, String value) {
        new Select(find(locator)).selectByValue(value);
    }

    /**
     * Selects an option by its zero-based position in the list.
     *
     * @param locator the {@link By} locator for the {@code <select>} element
     * @param index   zero-based index of the option
     */
    protected void selectByIndex(By locator, int index) {
        new Select(find(locator)).selectByIndex(index);
    }

    // ── Reading element properties ────────────────────────────────────────────

    /**
     * Returns the visible text content of the element (trimmed).
     *
     * @param locator the {@link By} locator strategy
     * @return trimmed text content
     */
    protected String getText(By locator) {
        return find(locator).getText().trim();
    }

    /**
     * Returns the visible text content of an already-found element (trimmed).
     *
     * @param element the element to read
     * @return trimmed text content
     */
    protected String getText(WebElement element) {
        return element.getText().trim();
    }

    /**
     * Returns the value of the specified HTML attribute of the element.
     *
     * <p>Common attributes: {@code "value"} (input field value), {@code "href"},
     * {@code "class"}, {@code "disabled"}, {@code "data-*"} attributes.</p>
     *
     * @param locator   the {@link By} locator strategy
     * @param attribute the HTML attribute name
     * @return the attribute value, or {@code null} if not present
     */
    protected String getAttribute(By locator, String attribute) {
        return find(locator).getAttribute(attribute);
    }

    /**
     * Returns {@code true} if the element is rendered in the page and visible
     * (non-zero dimensions, not hidden via CSS).
     *
     * <p>Does not wait — returns immediately. Returns {@code false} if the
     * element is not in the DOM or is hidden.</p>
     *
     * @param locator the {@link By} locator strategy
     * @return {@code true} if visible
     */
    protected boolean isDisplayed(By locator) {
        try {
            return driver().findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Returns {@code true} if the element is enabled (not disabled).
     *
     * <p>Disabled elements have the HTML {@code disabled} attribute and cannot
     * receive user interaction.</p>
     *
     * @param locator the {@link By} locator strategy
     * @return {@code true} if enabled
     */
    protected boolean isEnabled(By locator) {
        try { return find(locator).isEnabled(); } catch (Exception e) { return false; }
    }

    /**
     * Returns {@code true} if the element is selected (checkbox / radio button).
     *
     * @param locator the {@link By} locator strategy
     * @return {@code true} if selected
     */
    protected boolean isSelected(By locator) {
        try { return find(locator).isSelected(); } catch (Exception e) { return false; }
    }

    // ── Alert handling ────────────────────────────────────────────────────────

    /**
     * Waits for a JavaScript dialog (alert/confirm/prompt) and returns it.
     *
     * <p>The three types of JavaScript dialogs:
     * <ul>
     *   <li>{@code window.alert("msg")} — simple notification; only OK button.</li>
     *   <li>{@code window.confirm("msg")} — OK / Cancel; {@link Alert#accept()} = OK,
     *       {@link Alert#dismiss()} = Cancel.</li>
     *   <li>{@code window.prompt("msg")} — text input + OK / Cancel;
     *       {@link Alert#sendKeys(String)} types into the prompt field.</li>
     * </ul>
     * </p>
     *
     * @return the active {@link Alert}
     */
    protected Alert getAlert() {
        WaitUtils.waitForAlert();
        return driver().switchTo().alert();
    }

    /**
     * Returns the text shown inside the active JavaScript dialog.
     *
     * @return alert text string
     */
    protected String getAlertText() {
        return getAlert().getText();
    }

    /** Clicks OK on the active JavaScript alert or confirm dialog. */
    protected void acceptAlert() {
        getAlert().accept();
    }

    /** Clicks Cancel on the active JavaScript confirm or prompt dialog. */
    protected void dismissAlert() {
        getAlert().dismiss();
    }

    /**
     * Types text into a JavaScript prompt dialog and accepts it.
     *
     * @param text the text to type into the prompt field
     */
    protected void typeInAlert(String text) {
        Alert a = getAlert();
        a.sendKeys(text);
        a.accept();
    }

    // ── Window / Tab handling ─────────────────────────────────────────────────

    /**
     * Returns the handle of the currently focused window or tab.
     *
     * @return window handle string
     */
    protected String getMainWindowHandle() {
        return driver().getWindowHandle();
    }

    /**
     * Returns handles for all open windows and tabs.
     *
     * @return set of handle strings
     */
    protected Set<String> getAllWindowHandles() {
        return driver().getWindowHandles();
    }

    /**
     * Switches WebDriver focus to the specified window or tab.
     *
     * @param handle the target window handle
     */
    protected void switchToWindow(String handle) {
        driver().switchTo().window(handle);
    }

    /**
     * Switches to the newest window/tab that is not the {@code original} handle.
     *
     * @param original the handle of the original window to exclude
     */
    protected void switchToNewWindow(String original) {
        BrowserUtils.switchToNewWindow(original);
    }

    // ── Frame handling ────────────────────────────────────────────────────────

    /**
     * Switches the WebDriver context into the frame matched by {@code locator}.
     *
     * @param locator {@link By} locator for the {@code <iframe>} element
     */
    protected void switchToFrame(By locator) {
        driver().switchTo().frame(find(locator));
    }

    /**
     * Switches into the frame at the given zero-based index.
     *
     * @param index zero-based frame index
     */
    protected void switchToFrame(int index) {
        driver().switchTo().frame(index);
    }

    /**
     * Switches into the frame identified by its {@code name} or {@code id} attribute.
     *
     * @param nameOrId the {@code name} or {@code id} of the frame
     */
    protected void switchToFrame(String nameOrId) {
        driver().switchTo().frame(nameOrId);
    }

    /** Returns the WebDriver context to the top-level document (exits all frames). */
    protected void switchToDefaultContent() {
        driver().switchTo().defaultContent();
    }

    /** Switches to the parent frame of the currently focused nested frame. */
    protected void switchToParentFrame() {
        driver().switchTo().parentFrame();
    }

    // ── Scroll helpers ────────────────────────────────────────────────────────

    /**
     * Scrolls the element into the centre of the viewport using the W3C Actions API.
     *
     * @param element the element to scroll into view
     */
    protected void scrollTo(WebElement element) {
        ActionUtils.scrollToElement(element);
    }

    /**
     * Scrolls the element into view using JavaScript.
     * Use when the Actions-based scroll is not available (older browsers).
     *
     * @param element the element to scroll into view
     */
    protected void jsScrollTo(WebElement element) {
        JavaScriptUtils.scrollIntoView(element);
    }

    // ── Cookie helpers ────────────────────────────────────────────────────────

    /**
     * Adds a simple name/value cookie for the current domain.
     *
     * @param name  the cookie name
     * @param value the cookie value
     */
    protected void addCookie(String name, String value) {
        CookieUtils.addCookie(name, value);
    }

    /**
     * Returns the value of the named cookie, or {@code null}.
     *
     * @param name the cookie name
     * @return the cookie value, or {@code null}
     */
    protected String getCookieValue(String name) {
        return CookieUtils.getCookieValue(name).orElse(null);
    }

    /** Deletes all cookies for the current domain. */
    protected void deleteAllCookies() {
        CookieUtils.deleteAllCookies();
    }

    /** Returns all cookies for the current domain. */
    protected Set<Cookie> getAllCookies() {
        return CookieUtils.getAllCookies();
    }
}
