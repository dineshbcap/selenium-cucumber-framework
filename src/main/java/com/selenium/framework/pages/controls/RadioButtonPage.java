package com.selenium.framework.pages.controls;

import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating radio button interactions.
 *
 * <p><b>Radio button interaction in Selenium:</b>
 * <ul>
 *   <li><b>Click to select:</b> {@code element.click()} — clicking a radio button
 *       in the same group deselects all others automatically (browser behaviour).</li>
 *   <li><b>Check state:</b> {@code element.isSelected()} returns {@code true}
 *       if the radio is selected.</li>
 *   <li><b>Check disabled:</b> {@code element.isEnabled()} returns {@code false}
 *       if the radio has the {@code disabled} attribute.</li>
 * </ul>
 * </p>
 *
 * <p><b>Important — click the label, not the hidden input:</b><br>
 * On DemoQA, radio buttons are styled via CSS and the actual {@code <input type="radio">}
 * is visually hidden. Clicking it directly raises {@code ElementNotInteractableException}.
 * Click the {@code <label>} instead — browser propagates the click to its associated input.</p>
 *
 * <p><b>Locating by association:</b>
 * <pre>{@code
 *   // Label with for="yesRadio" is associated with <input id="yesRadio">
 *   By.xpath("//label[@for='yesRadio']")  — click this label to select Yes
 *   By.id("yesRadio")                     — use this id to check isSelected()
 * }</pre>
 * </p>
 *
 * <p><b>Target:</b> https://demoqa.com/radio-button</p>
 */
public class RadioButtonPage extends BasePage {

    private static final String URL = "https://demoqa.com/radio-button";

    // Click these labels (the inputs are CSS-hidden)
    @FindBy(xpath = "//label[@for='yesRadio']")        private WebElement yesLabel;
    @FindBy(xpath = "//label[@for='impressiveRadio']") private WebElement impressiveLabel;
    @FindBy(xpath = "//label[@for='noRadio']")         private WebElement noLabel;

    // Use these By locators for isSelected() / isEnabled() checks
    private static final By YES_RADIO        = By.id("yesRadio");
    private static final By IMPRESSIVE_RADIO = By.id("impressiveRadio");
    private static final By NO_RADIO         = By.id("noRadio");

    // Confirmation text shown after selection
    private static final By SUCCESS_TEXT     = By.className("mt-3");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the DemoQA Radio Button page. */
    public void goToPage() { navigateTo(URL); }

    // ── Actions ───────────────────────────────────────────────────────────────

    /**
     * Selects the "Yes" radio button by clicking its label.
     *
     * <p>The label's {@code for} attribute links it to the input — clicking the
     * label has the same effect as clicking the input.</p>
     */
    public void selectYes()        { click(yesLabel); }

    /** Selects the "Impressive" radio button by clicking its label. */
    public void selectImpressive() { click(impressiveLabel); }

    /**
     * Attempts to click the "No" radio button (which is disabled on this page).
     *
     * <p>On DemoQA, "No" is permanently disabled. Clicking it should have no effect.
     * This method is provided to demonstrate the disabled-state check pattern.</p>
     */
    public void selectNo()         { click(noLabel); }

    /**
     * Selects a radio button by its label text.
     *
     * @param label the radio button name: "yes", "impressive", or "no"
     * @throws IllegalArgumentException if the label is not recognised
     */
    public void selectByLabel(String label) {
        switch (label.toLowerCase()) {
            case "yes"        -> selectYes();
            case "impressive" -> selectImpressive();
            case "no"         -> selectNo();
            default -> throw new IllegalArgumentException(
                    "Unknown radio button label: " + label
                    + ". Expected: yes, impressive, or no");
        }
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the "Yes" radio button is selected.
     *
     * <p>Uses {@code isSelected()} on the actual hidden input (not the label)
     * because the input holds the selection state.</p>
     *
     * @return {@code true} if Yes is selected
     */
    public boolean isYesSelected()        { return isSelected(YES_RADIO); }

    /** Returns {@code true} if the "Impressive" radio is selected. */
    public boolean isImpressiveSelected() { return isSelected(IMPRESSIVE_RADIO); }

    /** Returns {@code true} if the "No" radio is selected. */
    public boolean isNoSelected()         { return isSelected(NO_RADIO); }

    /**
     * Returns {@code true} if the "No" radio button is disabled.
     *
     * <p>{@code isEnabled()} returns {@code false} for elements with the
     * {@code disabled} attribute.</p>
     *
     * @return {@code true} if No is disabled
     */
    public boolean isNoDisabled()         { return !isEnabled(NO_RADIO); }

    /**
     * Returns the success message shown after a radio button is selected.
     *
     * @return success text (e.g. "You have selected Yes")
     */
    public String getSuccessText()        { return getText(SUCCESS_TEXT); }
}
