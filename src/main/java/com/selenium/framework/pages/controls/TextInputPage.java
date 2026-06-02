package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating text input field interactions.
 *
 * <p><b>Text input basics:</b>
 * <pre>{@code
 *   WebElement input = driver.findElement(By.id("field"));
 *   input.clear();          // clear existing content
 *   input.sendKeys("text"); // type new text
 *   input.getAttribute("value"); // read current value
 * }</pre>
 * </p>
 *
 * <p><b>Keyboard shortcuts via {@link Keys}:</b>
 * <pre>{@code
 *   // Select all and delete
 *   input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
 *
 *   // Arrow keys (for number spinners)
 *   input.sendKeys(Keys.ARROW_UP);    // increment number field
 *   input.sendKeys(Keys.ARROW_DOWN);  // decrement number field
 *
 *   // Tab to next field
 *   input.sendKeys(Keys.TAB);
 * }</pre>
 * </p>
 *
 * <p><b>Reading field value:</b>
 * {@code element.getText()} returns empty for input elements — use
 * {@code element.getAttribute("value")} instead to read what was typed.</p>
 *
 * <p><b>Targets:</b>
 * <ul>
 *   <li>https://the-internet.herokuapp.com/inputs — number input with arrow keys</li>
 *   <li>https://demoqa.com/text-box — multi-field text form</li>
 * </ul>
 * </p>
 *
 * @see Keys
 */
public class TextInputPage extends BasePage {

    private static final String INPUTS_URL  = ConfigReader.getBaseUrl() + "/inputs";
    private static final String TEXTBOX_URL = "https://demoqa.com/text-box";

    // The-Internet number input page
    private static final By NUMBER_INPUT = By.cssSelector("input[type='number']");

    // DemoQA text box fields (PageFactory @FindBy)
    @FindBy(id = "userName")          private WebElement nameField;
    @FindBy(id = "userEmail")         private WebElement emailField;
    @FindBy(id = "currentAddress")    private WebElement currentAddressField;
    @FindBy(id = "permanentAddress")  private WebElement permanentAddressField;
    @FindBy(id = "submit")            private WebElement submitBtn;

    private static final By NAME_OUT   = By.id("name");
    private static final By EMAIL_OUT  = By.id("email");
    private static final By OUTPUT_BOX = By.id("output");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the number input demo page. */
    public void goToInputsPage()  { navigateTo(INPUTS_URL); }

    /** Navigates to the DemoQA multi-field text box page. */
    public void goToTextBoxPage() { navigateTo(TEXTBOX_URL); }

    // ── Number input interactions ─────────────────────────────────────────────

    /**
     * Types a number into the number spinner field.
     *
     * <p>Uses {@link #type(By, String)} from {@link com.selenium.framework.pages.BasePage}
     * which calls {@code clear()} then {@code sendKeys(text)}.</p>
     *
     * @param number the number to enter as a string
     */
    public void enterNumber(String number) {
        type(NUMBER_INPUT, number);
    }

    /**
     * Clears the number field using a keyboard shortcut.
     *
     * <p>{@link Keys#chord} builds a string that the WebDriver interprets as
     * holding Ctrl while pressing 'a' (Select All), then pressing Delete.</p>
     */
    public void clearNumberField() {
        find(NUMBER_INPUT).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
    }

    /**
     * Increments the number field value by pressing ARROW_UP {@code times} times.
     *
     * <p>Number inputs ({@code <input type="number">}) respond to arrow keys —
     * ARROW_UP increments, ARROW_DOWN decrements by the field's {@code step} value
     * (default: 1).</p>
     *
     * @param times how many times to press ARROW_UP
     */
    public void incrementNumberWithArrow(int times) {
        WebElement el = find(NUMBER_INPUT);
        for (int i = 0; i < times; i++) el.sendKeys(Keys.ARROW_UP);
    }

    /**
     * Decrements the number field value by pressing ARROW_DOWN {@code times} times.
     *
     * @param times how many times to press ARROW_DOWN
     */
    public void decrementNumberWithArrow(int times) {
        WebElement el = find(NUMBER_INPUT);
        for (int i = 0; i < times; i++) el.sendKeys(Keys.ARROW_DOWN);
    }

    // ── DemoQA text box interactions ──────────────────────────────────────────

    /**
     * Fills all four fields of the DemoQA text box form.
     *
     * <p>Uses the {@code @FindBy}-injected WebElement fields, which are lazily
     * resolved by PageFactory on first access.</p>
     *
     * @param name      full name
     * @param email     email address
     * @param address   current address
     * @param permanent permanent address
     */
    public void fillTextBox(String name, String email, String address, String permanent) {
        type(nameField, name);
        type(emailField, email);
        type(currentAddressField, address);
        type(permanentAddressField, permanent);
    }

    /** Clicks the Submit button on the DemoQA text box form. */
    public void submitTextBox() {
        click(submitBtn);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the current value of the number input field.
     *
     * <p>Input elements do not expose their content via {@code getText()}.
     * Use {@code getAttribute("value")} to read what was typed.</p>
     *
     * @return the input field's {@code value} attribute
     */
    public String getNumberFieldValue() {
        return getAttribute(NUMBER_INPUT, "value");
    }

    /** Returns {@code true} if the output box is visible after form submission. */
    public boolean isOutputBoxDisplayed()  { return isDisplayed(OUTPUT_BOX); }

    /**
     * Returns the name displayed in the submission output area.
     *
     * @return the name portion (after stripping the "Name:" label)
     */
    public String getOutputName()  { return getText(NAME_OUT).replace("Name:", "").trim(); }

    /**
     * Returns the email displayed in the submission output area.
     *
     * @return the email portion (after stripping the "Email:" label)
     */
    public String getOutputEmail() { return getText(EMAIL_OUT).replace("Email:", "").trim(); }
}
