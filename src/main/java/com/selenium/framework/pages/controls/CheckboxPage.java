package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.FindBys;

import java.util.List;

/**
 * Page object for checkbox interactions.
 *
 * <p><b>Checkbox interactions in Selenium:</b>
 * <ul>
 *   <li><b>Check a checkbox:</b> {@code element.click()} toggles state.
 *       Check first with {@code element.isSelected()} to avoid double-toggling.</li>
 *   <li><b>Verify state:</b> {@code element.isSelected()} returns {@code true}
 *       if the checkbox is checked.</li>
 *   <li><b>CSS selector for checkboxes:</b> {@code input[type='checkbox']}</li>
 * </ul>
 * </p>
 *
 * <p><b>Best practice for conditional check/uncheck:</b>
 * <pre>{@code
 *   WebElement cb = driver.findElement(By.cssSelector("input[type='checkbox']"));
 *   if (!cb.isSelected()) cb.click();  // only click if not already checked
 * }</pre>
 * </p>
 *
 * <p><b>Targets:</b>
 * <ul>
 *   <li>https://the-internet.herokuapp.com/checkboxes — basic checkboxes</li>
 *   <li>https://demoqa.com/checkbox — hierarchical checkbox tree</li>
 * </ul>
 * </p>
 */
public class CheckboxPage extends BasePage {

    private static final String URL        = ConfigReader.getBaseUrl() + "/checkboxes";
    private static final String DEMOQA_URL = "https://demoqa.com/checkbox";

    // The-Internet — 2 bare checkboxes
    private static final By CHECKBOXES       = By.cssSelector("input[type='checkbox']");

    // DemoQA checkbox tree (hierarchical expand/select)
    private static final By HOME_TOGGLE      = By.xpath("//label[@for='tree-node-home']/preceding-sibling::button");
    private static final By HOME_CHECKBOX    = By.xpath("//label[@for='tree-node-home']//span[@class='rct-checkbox']");
    private static final By RESULT_CONTAINER = By.id("result");
    private static final By RESULT_ITEMS     = By.cssSelector("#result .text-success");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the basic checkboxes demo page. */
    public void goToCheckboxesPage() { navigateTo(URL); }

    /** Navigates to the DemoQA hierarchical checkbox tree page. */
    public void goToDemoQACheckbox() { navigateTo(DEMOQA_URL); }

    // ── The-Internet checkbox actions ─────────────────────────────────────────

    /**
     * Checks checkbox 1 (first on the page). No-op if already checked.
     *
     * <p>Uses {@code isSelected()} to guard against double-toggling — a checked
     * checkbox clicked again would become unchecked.</p>
     */
    public void checkCheckbox1() {
        WebElement cb = findAll(CHECKBOXES).get(0);
        if (!cb.isSelected()) cb.click();
    }

    /**
     * Checks checkbox 2 (second on the page). No-op if already checked.
     */
    public void checkCheckbox2() {
        WebElement cb = findAll(CHECKBOXES).get(1);
        if (!cb.isSelected()) cb.click();
    }

    /**
     * Unchecks checkbox 1. No-op if already unchecked.
     */
    public void uncheckCheckbox1() {
        WebElement cb = findAll(CHECKBOXES).get(0);
        if (cb.isSelected()) cb.click();
    }

    /**
     * Unchecks checkbox 2. No-op if already unchecked.
     */
    public void uncheckCheckbox2() {
        WebElement cb = findAll(CHECKBOXES).get(1);
        if (cb.isSelected()) cb.click();
    }

    /**
     * Toggles the checkbox at the given zero-based index (click regardless of state).
     *
     * @param index zero-based checkbox index on the page
     */
    public void toggleCheckboxByIndex(int index) {
        findAll(CHECKBOXES).get(index).click();
    }

    // ── DemoQA hierarchical checkbox actions ──────────────────────────────────

    /**
     * Expands the "Home" node in the hierarchical checkbox tree.
     *
     * <p>The DemoQA tree uses a toggle button ({@code <button>}) adjacent to
     * each label. Clicking it expands/collapses the node's children.</p>
     */
    public void expandHomeNode()      { click(HOME_TOGGLE); }

    /**
     * Clicks the "Home" checkbox in the DemoQA tree.
     *
     * <p>Checking a parent node in this tree automatically checks all child nodes.</p>
     */
    public void checkHomeCheckbox()   { click(HOME_CHECKBOX); }

    // ── Assertions ────────────────────────────────────────────────────────────

    /** Returns {@code true} if checkbox 1 is checked. */
    public boolean isCheckbox1Checked()   { return findAll(CHECKBOXES).get(0).isSelected(); }

    /** Returns {@code true} if checkbox 2 is checked. */
    public boolean isCheckbox2Checked()   { return findAll(CHECKBOXES).get(1).isSelected(); }

    /** Returns the total number of checkboxes on the page. */
    public int     getCheckboxCount()     { return findAll(CHECKBOXES).size(); }

    /** Returns {@code true} if the DemoQA result container is visible. */
    public boolean isResultDisplayed()    { return isDisplayed(RESULT_CONTAINER); }

    /**
     * Returns the names of all items marked as checked in the DemoQA result section.
     *
     * @return list of checked item names
     */
    public List<String> getCheckedItemNames() {
        return findAll(RESULT_ITEMS).stream().map(WebElement::getText).toList();
    }
}
