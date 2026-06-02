package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.ActionUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating various button click interactions.
 *
 * <p><b>Button click types in Selenium:</b>
 * <ul>
 *   <li><b>Single left-click</b> — {@code element.click()} or
 *       {@code Actions.click(element)} — the standard interaction.</li>
 *   <li><b>Double-click</b> — {@code new Actions(driver).doubleClick(element).perform()}
 *       — fires two click events; used for text selection or entering edit mode.</li>
 *   <li><b>Right-click (context click)</b> — {@code new Actions(driver).contextClick(element).perform()}
 *       — opens the browser context menu or triggers JS {@code contextmenu} event handlers.</li>
 *   <li><b>JavaScript click</b> — {@code ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element)}
 *       — bypasses overlay interception; use when WebDriver raises
 *       {@code ElementClickInterceptedException}.</li>
 * </ul>
 * </p>
 *
 * <p><b>When to use which click method:</b>
 * <ul>
 *   <li>Use {@code element.click()} for all standard interactions.</li>
 *   <li>Use {@code Actions.doubleClick()} when the application requires double-click.</li>
 *   <li>Use {@code Actions.contextClick()} for right-click context menus.</li>
 *   <li>Use JavaScript click only when normal click is blocked by an overlay.</li>
 * </ul>
 * </p>
 *
 * <p><b>Targets:</b>
 * <ul>
 *   <li>https://the-internet.herokuapp.com/add_remove_elements — add/remove</li>
 *   <li>https://demoqa.com/buttons — double-click, right-click, single-click</li>
 *   <li>https://the-internet.herokuapp.com/context_menu — right-click context menu</li>
 * </ul>
 * </p>
 *
 * @see ActionUtils
 */
public class ButtonPage extends BasePage {

    private static final String URL          = ConfigReader.getBaseUrl() + "/add_remove_elements";
    private static final String JSDEMO_URL   = "https://demoqa.com/buttons";
    private static final String CONTEXT_URL  = ConfigReader.getBaseUrl() + "/context_menu";

    @FindBy(xpath = "//button[text()='Add Element']")
    private WebElement addButton;

    @FindBy(className = "added-manually")
    private WebElement deleteButton;

    private static final By ADD_BTN          = By.xpath("//button[text()='Add Element']");
    private static final By DELETE_BTN       = By.className("added-manually");
    private static final By ALL_DELETES      = By.cssSelector("button.added-manually");
    private static final By CONTEXT_BOX      = By.id("hot-spot");
    private static final By DEMOQA_DOUBLE    = By.id("doubleClickBtn");
    private static final By DEMOQA_RIGHT     = By.id("rightClickBtn");
    private static final By DEMOQA_CLICK     = By.xpath("//button[text()='Click Me']");
    private static final By DEMOQA_RESULT    = By.id("doubleClickMessage");
    private static final By DEMOQA_RIGHT_RES = By.id("rightClickMessage");
    private static final By DEMOQA_CLICK_RES = By.id("dynamicClickMessage");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the Add/Remove Elements demo page. */
    public void goToAddRemovePage()   { navigateTo(URL); }

    /** Navigates to the DemoQA Buttons page (double-click, right-click, single-click). */
    public void goToDemoQAButtons()   { navigateTo(JSDEMO_URL); }

    /** Navigates to the context menu demo page. */
    public void goToContextMenuPage() { navigateTo(CONTEXT_URL); }

    // ── Add/Remove Elements actions ───────────────────────────────────────────

    /**
     * Clicks the "Add Element" button once, adding one Delete button to the page.
     *
     * <p>Demonstrates dynamic element creation — the Delete button does not exist
     * in the initial DOM; it is added after the click.</p>
     */
    public void clickAddButton()    { click(ADD_BTN); }

    /**
     * Clicks the first Delete button, removing it from the page.
     *
     * <p>Demonstrates dynamic element removal — the element disappears from
     * the DOM after the click. Any reference to it will become stale.</p>
     */
    public void clickDeleteButton() { click(DELETE_BTN); }

    /**
     * Adds {@code count} elements to the page by clicking "Add Element" repeatedly.
     *
     * @param count the number of elements to add
     */
    public void addElements(int count) {
        for (int i = 0; i < count; i++) click(ADD_BTN);
    }

    // ── DemoQA button interactions ────────────────────────────────────────────

    /**
     * Performs a double-click on the "Double Click Me" button.
     *
     * <p>Uses {@link ActionUtils#doubleClick(WebElement)} which dispatches
     * the W3C double-click action sequence: pointerDown → pointerUp → pointerDown → pointerUp.</p>
     */
    public void doubleClickButton()    { ActionUtils.doubleClick(find(DEMOQA_DOUBLE)); }

    /**
     * Performs a right-click on the "Right Click Me" button.
     *
     * <p>Uses {@link ActionUtils#rightClick(WebElement)} which dispatches
     * the W3C context-click action.</p>
     */
    public void rightClickButton()     { ActionUtils.rightClick(find(DEMOQA_RIGHT)); }

    /**
     * Performs a standard left-click on the "Click Me" button.
     */
    public void singleClickButton()    { click(DEMOQA_CLICK); }

    /**
     * Right-clicks on the hot-spot div on the context-menu demo page.
     * Triggers a browser alert with the message "You selected a context menu".
     */
    public void rightClickContextBox() { ActionUtils.rightClick(find(CONTEXT_BOX)); }

    // ── Assertions ────────────────────────────────────────────────────────────

    /** Returns {@code true} if at least one Delete button is visible on the page. */
    public boolean isDeleteButtonVisible()   { return isDisplayed(DELETE_BTN); }

    /** Returns {@code true} if the Add Element button is enabled. */
    public boolean isAddButtonEnabled()      { return isEnabled(ADD_BTN); }

    /** Returns the count of Delete buttons currently on the page. */
    public int     getDeleteButtonCount()    { return findAll(ALL_DELETES).size(); }

    /** Returns the result text after a double-click action. */
    public String  getDoubleClickResult()    { return getText(DEMOQA_RESULT); }

    /** Returns the result text after a right-click action. */
    public String  getRightClickResult()     { return getText(DEMOQA_RIGHT_RES); }

    /** Returns the result text after a single-click action. */
    public String  getSingleClickResult()    { return getText(DEMOQA_CLICK_RES); }
}
