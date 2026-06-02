package com.selenium.framework.pages.controls;

import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object for the DemoQA Practice Form — demonstrating a full HTML form workflow.
 *
 * <p><b>Form interaction concepts covered:</b>
 * <ul>
 *   <li><b>Text inputs</b> — {@code clear()} + {@code sendKeys(text)}</li>
 *   <li><b>Radio buttons</b> — click the {@code <label>} (not the hidden input)
 *       because the input is styled as hidden and the label is the clickable area.</li>
 *   <li><b>Scroll before interaction</b> — use
 *       {@code Actions.scrollToElement()} to bring the form submit button
 *       into view before clicking it (prevents click-interception).</li>
 *   <li><b>Modal assertion</b> — after submit, a modal dialog appears; wait
 *       for it to become visible before asserting its content.</li>
 * </ul>
 * </p>
 *
 * <p><b>Radio button best practice:</b>
 * Many modern styling frameworks hide the actual {@code <input type="radio">}
 * element and make only the {@code <label>} visible. Click the label, not the
 * input — the click on the label propagates to the input correctly.</p>
 *
 * <p><b>Target:</b> https://demoqa.com/automation-practice-form</p>
 */
public class FormPage extends BasePage {

    private static final String URL = "https://demoqa.com/automation-practice-form";

    // Text input fields (PageFactory @FindBy — lazy proxies)
    @FindBy(id = "firstName")  private WebElement firstNameField;
    @FindBy(id = "lastName")   private WebElement lastNameField;
    @FindBy(id = "userEmail")  private WebElement emailField;
    @FindBy(id = "userNumber") private WebElement mobileField;
    @FindBy(id = "submit")     private WebElement submitBtn;

    private static final By FIRST_NAME     = By.id("firstName");
    private static final By LAST_NAME      = By.id("lastName");
    private static final By EMAIL          = By.id("userEmail");
    private static final By MOBILE         = By.id("userNumber");

    // Click the <label> for radio buttons — the actual input is hidden via CSS
    private static final By GENDER_MALE    = By.xpath("//label[@for='gender-radio-1']");
    private static final By GENDER_FEM     = By.xpath("//label[@for='gender-radio-2']");
    private static final By GENDER_OTHER   = By.xpath("//label[@for='gender-radio-3']");
    private static final By SUBMIT_BTN     = By.id("submit");

    // Result modal
    private static final By SUCCESS_MODAL  = By.id("example-modal-sizes-title-lg");
    private static final By TABLE_ROWS     = By.cssSelector(".table-responsive tbody tr");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the DemoQA Practice Form page. */
    public void goToPage() { navigateTo(URL); }

    // ── Actions ───────────────────────────────────────────────────────────────

    /** Types the first name into the First Name field. */
    public void enterFirstName(String name)  { type(FIRST_NAME, name); }

    /** Types the last name into the Last Name field. */
    public void enterLastName(String name)   { type(LAST_NAME, name); }

    /** Types the email into the Email field. */
    public void enterEmail(String email)     { type(EMAIL, email); }

    /** Types the mobile number into the Mobile Number field. */
    public void enterMobile(String mobile)   { type(MOBILE, mobile); }

    /**
     * Selects the Male radio button by clicking its label.
     *
     * <p>The actual {@code <input type="radio">} is hidden — clicking its
     * {@code <label>} propagates the selection correctly.</p>
     */
    public void selectMale()                 { click(GENDER_MALE); }

    /** Selects the Female radio button by clicking its label. */
    public void selectFemale()               { click(GENDER_FEM); }

    /** Selects the "Other" gender radio button by clicking its label. */
    public void selectOtherGender()          { click(GENDER_OTHER); }

    /**
     * Scrolls to the Submit button and clicks it.
     *
     * <p>Scroll before clicking — the button may be off-screen and clicking
     * an off-screen element raises {@code MoveTargetOutOfBoundsException} or
     * {@code ElementClickInterceptedException} in some browsers.</p>
     */
    public void submitForm() {
        scrollTo(find(SUBMIT_BTN));
        click(SUBMIT_BTN);
    }

    /**
     * Fills the form and submits it in one step.
     *
     * <p>Scrolls to the first field before filling to ensure the form is visible,
     * then scrolls to the submit button before clicking.</p>
     *
     * @param first   first name
     * @param last    last name
     * @param email   email address
     * @param gender  "male", "female", or "other" (case-insensitive)
     * @param mobile  10-digit mobile number
     */
    public void fillAndSubmit(String first, String last, String email,
                               String gender, String mobile) {
        scrollTo(find(FIRST_NAME));
        enterFirstName(first);
        enterLastName(last);
        enterEmail(email);
        switch (gender.toLowerCase()) {
            case "male"   -> selectMale();
            case "female" -> selectFemale();
            default       -> selectOtherGender();
        }
        enterMobile(mobile);
        submitForm();
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the success modal is displayed after form submission.
     *
     * @return {@code true} if the modal is visible
     */
    public boolean isSuccessModalDisplayed() { return isDisplayed(SUCCESS_MODAL); }

    /**
     * Returns the title text of the success modal.
     *
     * @return modal title text
     */
    public String getModalTitle()            { return getText(SUCCESS_MODAL); }

    /**
     * Returns the value submitted for a specific form field label.
     *
     * <p>After submission, a table in the modal lists label/value pairs.
     * This method finds the row where the first cell matches {@code label}
     * and returns the second cell's text.</p>
     *
     * @param label the form field label (e.g. "Student Name", "Email")
     * @return the submitted value for that label, or empty string if not found
     */
    public String getSubmittedValue(String label) {
        return findAll(TABLE_ROWS).stream()
                .filter(row -> row.findElements(By.tagName("td")).get(0)
                        .getText().equalsIgnoreCase(label))
                .findFirst()
                .map(row -> row.findElements(By.tagName("td")).get(1).getText())
                .orElse("");
    }
}
