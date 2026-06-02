package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object for JavaScript alert/confirm/prompt dialog interactions.
 *
 * <p><b>JavaScript dialogs — three types:</b>
 * <ol>
 *   <li><b>Alert</b> — {@code window.alert("msg")} — simple notification, single OK button.
 *       Page is blocked until dismissed. Selenium: {@code driver.switchTo().alert().accept()}</li>
 *   <li><b>Confirm</b> — {@code window.confirm("msg")} — OK / Cancel buttons.
 *       {@link Alert#accept()} = OK; {@link Alert#dismiss()} = Cancel.</li>
 *   <li><b>Prompt</b> — {@code window.prompt("msg")} — text input + OK/Cancel.
 *       {@link Alert#sendKeys(String)} types text; {@link Alert#accept()} confirms.</li>
 * </ol>
 * </p>
 *
 * <p><b>Standard alert pattern:</b>
 * <pre>{@code
 *   new WebDriverWait(driver, Duration.ofSeconds(10))
 *       .until(ExpectedConditions.alertIsPresent());
 *   Alert a = driver.switchTo().alert();
 *   String text = a.getText();
 *   a.accept();  // or dismiss() / sendKeys("x") + accept()
 * }</pre>
 * </p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/javascript_alerts</p>
 *
 * @see Alert
 * @see com.selenium.framework.utils.WaitUtils#waitForAlert()
 */
public class AlertPage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/javascript_alerts";

    // @FindBy — PageFactory lazy proxies; element located only when first accessed
    @FindBy(xpath = "//button[@onclick='jsAlert()']")   private WebElement jsAlertBtn;
    @FindBy(xpath = "//button[@onclick='jsConfirm()']") private WebElement jsConfirmBtn;
    @FindBy(xpath = "//button[@onclick='jsPrompt()']")  private WebElement jsPromptBtn;
    @FindBy(id = "result")                              private WebElement resultText;

    private static final By RESULT = By.id("result");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the JavaScript Alerts demo page. */
    public void goToPage() { navigateTo(URL); }

    // ── Trigger methods ───────────────────────────────────────────────────────

    /** Clicks the button that fires {@code window.alert()}. */
    public void triggerJsAlert()   { click(jsAlertBtn); }

    /** Clicks the button that fires {@code window.confirm()}. */
    public void triggerJsConfirm() { click(jsConfirmBtn); }

    /** Clicks the button that fires {@code window.prompt()}. */
    public void triggerJsPrompt()  { click(jsPromptBtn); }

    // ── Combined trigger + handle ─────────────────────────────────────────────

    /** Triggers JS alert and accepts it. Result: "You successfully clicked an alert". */
    public void acceptJsAlert() {
        triggerJsAlert();
        acceptAlert();
    }

    /** Triggers JS confirm and accepts (OK). Result: "You clicked: Ok". */
    public void acceptJsConfirm() {
        triggerJsConfirm();
        acceptAlert();
    }

    /** Triggers JS confirm and dismisses (Cancel). Result: "You clicked: Cancel". */
    public void dismissJsConfirm() {
        triggerJsConfirm();
        dismissAlert();
    }

    /**
     * Triggers JS prompt, types {@code text}, then accepts. Result: "You entered: {text}".
     *
     * @param text the text to type into the prompt input field
     */
    public void answerJsPrompt(String text) {
        triggerJsPrompt();
        typeInAlert(text);
    }

    /**
     * Triggers an alert, reads its text, then accepts it.
     *
     * @return the alert message text
     */
    public String getAlertTextBeforeAccept() {
        triggerJsAlert();
        String text = getAlertText();
        acceptAlert();
        return text;
    }

    /**
     * Triggers a confirm dialog, reads its text, then accepts it.
     *
     * @return the confirm message text
     */
    public String getConfirmTextBeforeAccept() {
        triggerJsConfirm();
        String text = getAlertText();
        acceptAlert();
        return text;
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the result text shown after the dialog is handled.
     *
     * @return result element text
     */
    public String getResultText() { return getText(RESULT); }
}
