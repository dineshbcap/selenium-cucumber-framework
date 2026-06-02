package com.selenium.framework.pages.controls;

import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * Page object demonstrating multi-select ({@code <select multiple>}) interactions.
 *
 * <p><b>Multi-select with the Selenium {@link Select} class:</b></p>
 *
 * <h3>Selecting multiple options</h3>
 * <pre>{@code
 *   Select multiSelect = new Select(driver.findElement(By.id("cars")));
 *
 *   // Check it supports multiple selection
 *   boolean isMultiple = multiSelect.isMultiple();
 *
 *   // Select multiple options (each call adds to selection)
 *   multiSelect.selectByVisibleText("Volvo");
 *   multiSelect.selectByVisibleText("Saab");
 *
 *   // Get all selected options
 *   List<WebElement> selected = multiSelect.getAllSelectedOptions();
 * }</pre>
 *
 * <h3>Deselecting options</h3>
 * <pre>{@code
 *   multiSelect.deselectAll();                    // clear all selections
 *   multiSelect.deselectByVisibleText("Volvo");   // deselect one by text
 *   multiSelect.deselectByIndex(0);               // deselect by position
 *   multiSelect.deselectByValue("volvo");         // deselect by value attr
 * }</pre>
 *
 * <p><b>Note:</b> Deselect methods only work on {@code <select multiple>} elements.
 * Calling them on a single-select raises {@code UnsupportedOperationException}.</p>
 *
 * <p><b>Target:</b> https://demoqa.com/select-menu (native multi-select)</p>
 *
 * @see Select
 */
public class MultiSelectPage extends BasePage {

    private static final String URL = "https://demoqa.com/select-menu";

    @FindBy(id = "cars")
    private WebElement carsMultiSelect;

    // Native <select multiple> element
    private static final By MULTI_SELECT = By.id("cars");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the DemoQA Select Menu page. */
    public void goToPage() { navigateTo(URL); }

    // ── Multi-selection actions ───────────────────────────────────────────────

    /**
     * Selects multiple options by their visible text.
     *
     * <p>Clears all previous selections first, then selects each option in the list.
     * The {@link Select} class accumulates selections on each call to
     * {@code selectByVisibleText}.</p>
     *
     * @param options list of option texts to select
     */
    public void selectMultipleByText(List<String> options) {
        Select sel = new Select(find(MULTI_SELECT));
        sel.deselectAll();
        options.forEach(sel::selectByVisibleText);
    }

    /**
     * Selects a single option by visible text.
     *
     * <p>For multi-select, this adds to the existing selection rather than
     * replacing it.</p>
     *
     * @param text the option's visible text
     */
    public void selectByText(String text) {
        new Select(find(MULTI_SELECT)).selectByVisibleText(text);
    }

    /**
     * Selects multiple options by their visible text (varargs convenience).
     *
     * @param options the option texts to select
     */
    public void holdCtrlAndSelect(String... options) {
        Select sel = new Select(find(MULTI_SELECT));
        for (String opt : options) sel.selectByVisibleText(opt);
    }

    /**
     * Deselects all currently selected options.
     *
     * <p>Only valid for {@code <select multiple>} elements.
     * Throws {@link UnsupportedOperationException} on single-select.</p>
     */
    public void deselectAll() {
        new Select(find(MULTI_SELECT)).deselectAll();
    }

    /**
     * Deselects the option with the given visible text.
     *
     * @param text the option text to deselect
     */
    public void deselectByText(String text) {
        new Select(find(MULTI_SELECT)).deselectByVisibleText(text);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the visible text of all currently selected options.
     *
     * @return list of selected option texts
     */
    public List<String> getAllSelectedOptions() {
        return new Select(find(MULTI_SELECT)).getAllSelectedOptions()
                .stream().map(WebElement::getText).toList();
    }

    /**
     * Returns the visible text of all options in the multi-select list.
     *
     * @return list of all option texts
     */
    public List<String> getAllOptions() {
        return new Select(find(MULTI_SELECT)).getOptions()
                .stream().map(WebElement::getText).toList();
    }

    /**
     * Returns the count of currently selected options.
     *
     * @return selected option count
     */
    public int getSelectedCount() {
        return new Select(find(MULTI_SELECT)).getAllSelectedOptions().size();
    }

    /**
     * Returns {@code true} if this select element supports multiple selection.
     *
     * <p>{@code isMultiple()} checks the {@code multiple} attribute on the
     * {@code <select>} element.</p>
     *
     * @return {@code true} if {@code <select multiple>}
     */
    public boolean isMultipleSelectionEnabled() {
        return Boolean.parseBoolean(getAttribute(MULTI_SELECT, "multiple"));
    }
}
