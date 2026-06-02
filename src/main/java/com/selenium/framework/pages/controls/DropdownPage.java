package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * Page object for native HTML {@code <select>} dropdown interactions.
 *
 * <p><b>The Selenium {@link Select} class:</b>
 * <pre>{@code
 *   Select dd = new Select(driver.findElement(By.id("dropdown")));
 *
 *   // Three selection approaches:
 *   dd.selectByVisibleText("Option 1");  // exact visible text match
 *   dd.selectByValue("1");               // option's value="" attribute
 *   dd.selectByIndex(1);                 // zero-based position index
 *
 *   // Reading state:
 *   dd.getFirstSelectedOption().getText(); // text of selected option
 *   dd.getOptions();                       // all <option> WebElements
 *   dd.getAllSelectedOptions();            // all selected (for multiple)
 *   dd.isMultiple();                       // true if <select multiple>
 * }</pre>
 * </p>
 *
 * <p><b>Important:</b> {@link Select} only works with native {@code <select>} elements.
 * For React/Vue/Angular custom dropdowns, use {@code click()} + option selection.</p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/dropdown</p>
 *
 * @see Select
 */
public class DropdownPage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/dropdown";

    @FindBy(id = "dropdown")
    private WebElement dropdownElement;

    private static final By DROPDOWN = By.id("dropdown");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the Dropdown demo page. */
    public void goToPage() { navigateTo(URL); }

    // ── Actions ───────────────────────────────────────────────────────────────

    /**
     * Selects the option whose visible text equals {@code text} exactly.
     *
     * @param text the exact visible option text
     */
    public void selectByText(String text)   { selectByVisibleText(DROPDOWN, text); }

    /**
     * Selects the option whose {@code value} attribute equals {@code value}.
     *
     * @param value the option's value attribute string
     */
    public void selectByValue(String value) { selectByValue(DROPDOWN, value); }

    /**
     * Selects the option at the given zero-based index.
     *
     * @param index zero-based option position
     */
    public void selectByIndex(int index)    { selectByIndex(DROPDOWN, index); }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the visible text of the currently selected option.
     *
     * @return selected option text
     */
    public String getSelectedOption() {
        return new Select(dropdownElement).getFirstSelectedOption().getText();
    }

    /**
     * Returns all option texts in the dropdown list.
     *
     * @return ordered list of option texts
     */
    public List<String> getAllOptions() {
        return new Select(dropdownElement).getOptions()
                .stream().map(WebElement::getText).toList();
    }

    /**
     * Returns the total number of options (including placeholder options).
     *
     * @return option count
     */
    public int getOptionCount() {
        return new Select(dropdownElement).getOptions().size();
    }

    /**
     * Returns {@code true} if {@code text} is the currently selected option.
     *
     * @param text the expected selected text
     * @return {@code true} if selected
     */
    public boolean isOptionSelected(String text) {
        return getSelectedOption().equals(text);
    }
}
