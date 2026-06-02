package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.ActionUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating keyboard interactions.
 *
 * <p><b>Two ways to send keyboard input in Selenium:</b></p>
 *
 * <h3>1. element.sendKeys() — direct element key events</h3>
 * <pre>{@code
 *   element.sendKeys("text to type");
 *   element.sendKeys(Keys.ENTER);
 *   element.sendKeys(Keys.chord(Keys.CONTROL, "a"));  // Ctrl+A
 * }</pre>
 * <p>This is the standard approach. The key events go directly to the element,
 * including synthetic DOM events ({@code keydown}, {@code keypress}, {@code keyup}).</p>
 *
 * <h3>2. Actions.sendKeys() — global key events via Actions API</h3>
 * <pre>{@code
 *   new Actions(driver).sendKeys(Keys.TAB).perform();
 *   new Actions(driver).sendKeys(element, "text").perform();
 * }</pre>
 * <p>Dispatches via the W3C Actions protocol. Preferred for global keys (like TAB
 * to move focus) or when the element needs to remain focused during the sequence.</p>
 *
 * <h3>Special keys ({@link Keys} constants)</h3>
 * <ul>
 *   <li>Navigation: {@code ENTER, TAB, ESCAPE, SPACE, BACK_SPACE, DELETE}</li>
 *   <li>Arrows: {@code ARROW_UP, ARROW_DOWN, ARROW_LEFT, ARROW_RIGHT}</li>
 *   <li>Modifiers: {@code SHIFT, CONTROL, ALT, META, COMMAND}</li>
 *   <li>Function keys: {@code F1}–{@code F12}</li>
 *   <li>Editing: {@code HOME, END, PAGE_UP, PAGE_DOWN}</li>
 * </ul>
 *
 * <h3>Key chords ({@link Keys#chord})</h3>
 * <pre>{@code
 *   Keys.chord(Keys.CONTROL, "a")  // Ctrl+A — select all
 *   Keys.chord(Keys.CONTROL, "c")  // Ctrl+C — copy
 *   Keys.chord(Keys.SHIFT, Keys.END)  // Shift+End — select to line end
 * }</pre>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/key_presses</p>
 *
 * @see Keys
 * @see ActionUtils
 */
public class KeyboardPage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/key_presses";

    @FindBy(id = "target") private WebElement keyInput;
    @FindBy(id = "result") private WebElement result;

    private static final By KEY_INPUT = By.id("target");
    private static final By RESULT    = By.id("result");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the Key Presses demo page. */
    public void goToPage() { navigateTo(URL); }

    // ── Key press actions ─────────────────────────────────────────────────────

    /**
     * Sends a special key press to the input field.
     *
     * <p>Uses {@link WebElement#sendKeys(CharSequence...)} with a {@link Keys}
     * constant. The result element updates to show which key was pressed.</p>
     *
     * @param key the {@link Keys} constant representing the key to press
     */
    public void pressKey(Keys key) {
        log.info("Pressing key: {}", key.name());
        find(KEY_INPUT).sendKeys(key);
    }

    // ── Individual key shortcuts ──────────────────────────────────────────────

    /** Presses ENTER — triggers form submission and confirms dialogs. */
    public void pressEnter()     { pressKey(Keys.ENTER); }

    /** Presses TAB — moves focus to the next focusable element. */
    public void pressTab()       { pressKey(Keys.TAB); }

    /** Presses SPACE — toggles checkboxes, scrolls pages. */
    public void pressSpace()     { pressKey(Keys.SPACE); }

    /** Presses ESCAPE — closes dialogs, dropdowns, overlays. */
    public void pressEscape()    { pressKey(Keys.ESCAPE); }

    /** Presses BACKSPACE — deletes the character before the cursor. */
    public void pressBackspace() { pressKey(Keys.BACK_SPACE); }

    /** Presses ARROW_UP — moves cursor up or increments number fields. */
    public void pressArrowUp()   { pressKey(Keys.ARROW_UP); }

    /** Presses ARROW_DOWN — moves cursor down or decrements number fields. */
    public void pressArrowDown() { pressKey(Keys.ARROW_DOWN); }

    /** Presses ARROW_LEFT — moves cursor one character to the left. */
    public void pressArrowLeft() { pressKey(Keys.ARROW_LEFT); }

    /** Presses ARROW_RIGHT — moves cursor one character to the right. */
    public void pressArrowRight(){ pressKey(Keys.ARROW_RIGHT); }

    // ── Key chord examples ────────────────────────────────────────────────────

    /**
     * Sends a SHIFT + key chord to the input field.
     *
     * <p>{@link Keys#chord} builds the sequence string that WebDriver
     * interprets as: hold SHIFT, press the key, release SHIFT.</p>
     *
     * @param key the key to press while SHIFT is held
     */
    public void pressShiftAndKey(Keys key) {
        find(KEY_INPUT).sendKeys(Keys.chord(Keys.SHIFT, key));
    }

    /**
     * Sends Ctrl+A to the input field (Select All shortcut).
     *
     * <p>Demonstrates how {@link Keys#chord} combines a modifier with a character.</p>
     */
    public void pressCtrlA() {
        find(KEY_INPUT).sendKeys(Keys.chord(Keys.CONTROL, "a"));
    }

    /**
     * Types text into the input field and presses TAB to move focus away.
     *
     * <p>TAB-out commonly triggers {@code blur} event handlers (e.g. form validation).</p>
     *
     * @param text the text to type before tabbing
     */
    public void typeTextAndTabOut(String text) {
        WebElement el = find(KEY_INPUT);
        el.clear();
        el.sendKeys(text);
        el.sendKeys(Keys.TAB);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the result text displayed after a key press.
     *
     * @return result element text (e.g. "You entered: ENTER")
     */
    public String getKeyPressResult() { return getText(RESULT); }

    /**
     * Returns {@code true} if the result text contains the given key name.
     *
     * @param key the key name to look for (case-insensitive)
     * @return {@code true} if found in result
     */
    public boolean isResultContaining(String key) {
        return getText(RESULT).contains(key.toUpperCase());
    }
}
