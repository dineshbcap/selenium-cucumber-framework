package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindAll;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.FindBys;

import java.util.List;

/**
 * Page object demonstrating all eight Selenium locator strategies.
 *
 * <p>Selenium provides 8 built-in strategies to locate elements in the DOM.
 * Choosing the right strategy affects test stability, readability, and speed.</p>
 *
 * <h2>The 8 Locator Strategies</h2>
 *
 * <h3>1. By.id("elementId")</h3>
 * <p>Matches the element whose {@code id} attribute equals the value.
 * <b>Fastest and most reliable</b> — IDs are supposed to be unique per page.
 * <pre>{@code By.id("submitBtn") }</pre></p>
 *
 * <h3>2. By.name("elementName")</h3>
 * <p>Matches elements whose {@code name} attribute equals the value.
 * Common for form inputs ({@code <input name="username">}).
 * <pre>{@code By.name("username") }</pre></p>
 *
 * <h3>3. By.className("cssClass")</h3>
 * <p>Matches elements that have the CSS class in their {@code class} attribute.
 * Use only one class (no spaces). For multiple classes, use CSS selector.
 * <pre>{@code By.className("btn-primary") }</pre></p>
 *
 * <h3>4. By.tagName("htmlTag")</h3>
 * <p>Matches all elements of the given HTML tag. Rarely used alone — usually
 * combined with context ({@code parent.findElements(By.tagName("td"))}).
 * <pre>{@code By.tagName("button") }</pre></p>
 *
 * <h3>5. By.linkText("exact text")</h3>
 * <p>Matches {@code <a>} elements whose visible text matches exactly.
 * <pre>{@code By.linkText("Click Here") }</pre></p>
 *
 * <h3>6. By.partialLinkText("partial text")</h3>
 * <p>Matches {@code <a>} elements whose visible text contains the substring.
 * <pre>{@code By.partialLinkText("Click") }</pre></p>
 *
 * <h3>7. By.cssSelector("selector")</h3>
 * <p>Uses a CSS selector — the most versatile strategy after XPath.
 * Supports attribute matching, combinators, pseudo-classes, and more.
 * Faster than XPath in most browsers.
 * <pre>{@code
 *   By.cssSelector("input[type='checkbox']")   // attribute equals
 *   By.cssSelector(".form input")              // descendant
 *   By.cssSelector("div > button")             // direct child
 *   By.cssSelector("#menu li:nth-child(2)")    // nth child
 *   By.cssSelector("[data-testid='submit']")   // data attribute
 * }</pre></p>
 *
 * <h3>8. By.xpath("//expression")</h3>
 * <p>The most powerful strategy — can navigate up the DOM (ancestors) and use
 * complex conditions. Use sparingly because: XPath expressions are brittle when
 * the DOM structure changes, and execution is slower than CSS selectors.
 * <pre>{@code
 *   By.xpath("//button[text()='Submit']")             // by text content
 *   By.xpath("//input[@id='search']")                 // attribute equals
 *   By.xpath("//label[contains(text(),'Name')]/input") // contains
 *   By.xpath("(//tr)[2]/td[3]")                       // positional
 *   By.xpath("//td[.//span[@class='icon']]/a")        // ancestor + descendant
 * }</pre></p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com</p>
 *
 * @see By
 * @see FindBy
 * @see FindBys
 * @see FindAll
 */
public class LocatorStrategyPage extends BasePage {

    private static final String BASE_URL      = ConfigReader.getBaseUrl();
    private static final String FORM_URL      = "https://demoqa.com/text-box";
    private static final String CHECKBOXES_URL = BASE_URL + "/checkboxes";

    // ── @FindBy — PageFactory annotation equivalents ──────────────────────────

    // @FindBy(id = ...) — fastest, preferred when id is stable
    @FindBy(id = "userName")
    private WebElement userNameById;

    // @FindBy(name = ...) — for form inputs with name attributes
    @FindBy(name = "userName")
    private WebElement userNameByName;

    // @FindBy(css = ...) — versatile CSS selector
    @FindBy(css = "input[id='userName']")
    private WebElement userNameByCss;

    // @FindBy(xpath = ...) — powerful, use when simpler strategies don't fit
    @FindBy(xpath = "//input[@id='userName']")
    private WebElement userNameByXpath;

    // @FindBy(tagName = ...) — useful for generic element collections
    @FindBy(tagName = "input")
    private WebElement firstInput;

    // ── @FindBys — AND logic (all conditions must match, chained) ─────────────
    // Finds an element that is INSIDE .form-group AND has the id 'userName'
    @FindBys({
        @FindBy(className = "col-md-9"),
        @FindBy(tagName = "input")
    })
    private WebElement inputInsideCol;

    // ── @FindAll — OR logic (matches any condition) ───────────────────────────
    // Finds elements that match ANY of the given locators
    @FindAll({
        @FindBy(id = "userName"),
        @FindBy(id = "userEmail")
    })
    private List<WebElement> userFields;

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the DemoQA text-box page (has many locatable elements). */
    public void goToFormPage() {
        navigateTo(FORM_URL);
    }

    /** Navigates to the checkboxes page for locator demonstrations. */
    public void goToCheckboxesPage() {
        navigateTo(CHECKBOXES_URL);
    }

    // ── Strategy 1: By.id ─────────────────────────────────────────────────────

    /**
     * Demonstrates {@code By.id} — the fastest and most reliable locator.
     *
     * <p>IDs are supposed to be unique per page (HTML spec). Always prefer
     * {@code By.id} over other strategies when a stable {@code id} is available.</p>
     *
     * @param id the element's id attribute value
     * @return {@code true} if the element is present
     */
    public boolean isElementFoundById(String id) {
        log.info("Finding element by ID: {}", id);
        return isDisplayed(By.id(id));
    }

    // ── Strategy 2: By.name ───────────────────────────────────────────────────

    /**
     * Demonstrates {@code By.name} — finds form input elements by their {@code name} attribute.
     *
     * @param name the element's name attribute value
     * @return {@code true} if the element is present
     */
    public boolean isElementFoundByName(String name) {
        log.info("Finding element by name: {}", name);
        return isDisplayed(By.name(name));
    }

    // ── Strategy 3: By.className ──────────────────────────────────────────────

    /**
     * Demonstrates {@code By.className} — matches one CSS class (no spaces allowed).
     *
     * <p>For multiple classes use CSS: {@code By.cssSelector(".class1.class2")}</p>
     *
     * @param className a single CSS class name
     * @return count of matching elements
     */
    public int countElementsByClass(String className) {
        log.info("Finding elements by class: {}", className);
        return driver().findElements(By.className(className)).size();
    }

    // ── Strategy 4: By.tagName ────────────────────────────────────────────────

    /**
     * Demonstrates {@code By.tagName} — matches all elements with the given HTML tag.
     *
     * <p>Most useful when called on a specific parent element to get its children,
     * rather than on the whole page.</p>
     *
     * @param tagName the HTML tag (e.g. {@code "input"}, {@code "button"}, {@code "td"})
     * @return count of matching elements on the page
     */
    public int countElementsByTag(String tagName) {
        log.info("Finding elements by tag: {}", tagName);
        return driver().findElements(By.tagName(tagName)).size();
    }

    // ── Strategy 5: By.linkText ───────────────────────────────────────────────

    /**
     * Demonstrates {@code By.linkText} — finds anchor elements by their exact text.
     *
     * <p>Only works for {@code <a>} tags. The entire visible text must match exactly
     * (case-sensitive).</p>
     *
     * @param text the exact link text
     * @return {@code true} if a matching link is found
     */
    public boolean isLinkFoundByText(String text) {
        log.info("Finding link by exact text: '{}'", text);
        return isDisplayed(By.linkText(text));
    }

    // ── Strategy 6: By.partialLinkText ───────────────────────────────────────

    /**
     * Demonstrates {@code By.partialLinkText} — finds anchors containing a substring.
     *
     * <p>More flexible than exact link text — useful when the full link text
     * includes dynamic content (e.g. "Download Report (42 MB)").</p>
     *
     * @param partialText a substring of the link text
     * @return {@code true} if a matching link is found
     */
    public boolean isLinkFoundByPartialText(String partialText) {
        log.info("Finding link by partial text: '{}'", partialText);
        return isDisplayed(By.partialLinkText(partialText));
    }

    // ── Strategy 7: By.cssSelector ───────────────────────────────────────────

    /**
     * Demonstrates {@code By.cssSelector} — the recommended versatile strategy.
     *
     * <p>Faster than XPath in Chromium browsers; supports most CSS3 selectors.
     * Preferred over XPath for everything except upward traversal.</p>
     *
     * @param css the CSS selector expression
     * @return count of matching elements
     */
    public int countElementsByCss(String css) {
        log.info("Finding elements by CSS: {}", css);
        return driver().findElements(By.cssSelector(css)).size();
    }

    /**
     * Finds a single element using a CSS selector.
     *
     * @param css the CSS selector
     * @return the matched {@link WebElement}
     */
    public WebElement findByCss(String css) {
        log.info("Finding element by CSS: {}", css);
        return find(By.cssSelector(css));
    }

    // ── Strategy 8: By.xpath ──────────────────────────────────────────────────

    /**
     * Demonstrates {@code By.xpath} — the most powerful but least efficient strategy.
     *
     * <p>Use XPath when you need:
     * <ul>
     *   <li>Upward traversal (find a parent or ancestor element)</li>
     *   <li>Text-based matching ({@code text()}, {@code contains()})</li>
     *   <li>Sibling navigation ({@code preceding-sibling::}, {@code following-sibling::})</li>
     *   <li>Complex conditions that CSS cannot express</li>
     * </ul>
     * Avoid XPath for simple attribute/class matching — CSS selectors are cleaner there.
     * </p>
     *
     * @param xpath the XPath expression
     * @return count of matching elements
     */
    public int countElementsByXpath(String xpath) {
        log.info("Finding elements by XPath: {}", xpath);
        return driver().findElements(By.xpath(xpath)).size();
    }

    /**
     * Finds a single element using XPath.
     *
     * @param xpath the XPath expression
     * @return the matched {@link WebElement}
     */
    public WebElement findByXpath(String xpath) {
        log.info("Finding element by XPath: {}", xpath);
        return find(By.xpath(xpath));
    }

    // ── Composite strategies ──────────────────────────────────────────────────

    /**
     * Demonstrates chained element finding — finding a parent first, then a
     * child within it. This scopes the search and is faster than a full-page search.
     *
     * <p>{@code parent.findElement(By.tagName("input"))} searches only within
     * {@code parent}'s subtree.</p>
     *
     * @param parentCss the CSS selector for the parent container
     * @param childTag  the HTML tag of the child to find within the parent
     * @return {@code true} if the child element exists inside the parent
     */
    public boolean findChildInsideParent(String parentCss, String childTag) {
        log.info("Finding {} inside {}", childTag, parentCss);
        try {
            WebElement parent = find(By.cssSelector(parentCss));
            return !parent.findElements(By.tagName(childTag)).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the number of checkboxes found via a CSS attribute selector.
     *
     * <p>Demonstrates CSS attribute selectors:
     * {@code input[type='checkbox']} — matches {@code <input>} elements with
     * {@code type} equal to {@code "checkbox"}.</p>
     *
     * @return count of checkboxes on the page
     */
    public int countCheckboxesByCssAttribute() {
        return driver().findElements(By.cssSelector("input[type='checkbox']")).size();
    }

    /**
     * Finds an element using XPath text matching.
     *
     * <p>XPath {@code text()} function matches the visible text of an element.
     * {@code contains(text(), 'x')} is a substring match.</p>
     *
     * @param text the exact text to match
     * @return {@code true} if an element with that text is found
     */
    public boolean isElementWithTextFound(String text) {
        log.info("Finding element by XPath text: '{}'", text);
        return isDisplayed(By.xpath("//*[text()='" + text + "']"));
    }
}
