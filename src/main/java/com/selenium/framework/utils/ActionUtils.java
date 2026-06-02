package com.selenium.framework.utils;

import com.selenium.framework.driver.DriverManager;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Wrapper around Selenium's {@link Actions} class for advanced browser interactions.
 *
 * <p><b>What is the Actions class?</b><br>
 * {@link Actions} provides a fluent API for composing complex user gestures that
 * go beyond simple {@code element.click()} / {@code element.sendKeys()} calls.
 * It builds an action chain and sends it to the browser in a single command via
 * the W3C Actions API.</p>
 *
 * <p><b>Interaction types covered:</b>
 * <ul>
 *   <li><b>Mouse</b> – hover (moveToElement), left-click, double-click,
 *       right-click (contextClick), click-and-hold, drag-and-drop,
 *       scroll-to-element, scroll-by-amount.</li>
 *   <li><b>Keyboard</b> – sendKeys to element/page, key chords (modifier + key),
 *       individual key presses (TAB, ENTER, ESCAPE, arrow keys).</li>
 * </ul>
 * </p>
 *
 * <p><b>Key pattern:</b> Every method creates a new {@link Actions} instance,
 * chains the desired actions, and calls {@code perform()} to dispatch.</p>
 *
 * @see Actions
 * @see Keys
 */
public class ActionUtils {

    /** Utility class — no instantiation. */
    private ActionUtils() {}

    /**
     * Creates a new {@link Actions} instance bound to the current thread's driver.
     *
     * @return fresh {@link Actions} instance
     */
    private static Actions actions() {
        return new Actions(DriverManager.getDriver());
    }

    // ── Mouse interactions ────────────────────────────────────────────────────

    /**
     * Moves the mouse pointer to the centre of {@code element} without clicking.
     *
     * <p>Triggers CSS {@code :hover} pseudo-class and any JavaScript
     * {@code mouseover} / {@code mouseenter} event handlers — used for
     * tooltip and dropdown-menu testing.</p>
     *
     * @param element the element to hover over
     */
    public static void hover(WebElement element) {
        actions().moveToElement(element).perform();
    }

    /**
     * Moves the mouse pointer to a specific offset within {@code element}.
     *
     * <p>Use when the click target is at a specific coordinate inside a large
     * element (e.g., a canvas or image map).</p>
     *
     * @param element the reference element
     * @param xOffset horizontal pixel offset from the element's top-left corner
     * @param yOffset vertical pixel offset from the element's top-left corner
     */
    public static void moveToOffset(WebElement element, int xOffset, int yOffset) {
        actions().moveToElement(element, xOffset, yOffset).perform();
    }

    /**
     * Double-clicks {@code element}.
     *
     * <p>Fires two consecutive click events; many rich editors and spreadsheet
     * cells enter edit mode on double-click.</p>
     *
     * @param element the element to double-click
     */
    public static void doubleClick(WebElement element) {
        actions().doubleClick(element).perform();
    }

    /**
     * Right-clicks (context-clicks) {@code element}.
     *
     * <p>Opens the browser's native context menu, or triggers JavaScript
     * {@code contextmenu} event handlers on the element.</p>
     *
     * @param element the element to right-click
     */
    public static void rightClick(WebElement element) {
        actions().contextClick(element).perform();
    }

    /**
     * Clicks and holds the left mouse button on {@code element} without releasing.
     *
     * <p>Use in combination with {@link #release()} to simulate a drag manually
     * when the target position is not a known {@link WebElement}.</p>
     *
     * @param element the element to click and hold
     */
    public static void clickAndHold(WebElement element) {
        actions().clickAndHold(element).perform();
    }

    /**
     * Releases the held mouse button at the current cursor position.
     *
     * @see #clickAndHold(WebElement)
     */
    public static void release() {
        actions().release().perform();
    }

    // ── Drag and drop ─────────────────────────────────────────────────────────

    /**
     * Drags {@code source} and drops it on {@code target} in a single action.
     *
     * <p>{@link Actions#dragAndDrop} is equivalent to:
     * {@code clickAndHold(source) → moveToElement(target) → release()}.
     * Some applications require the slower "manual" approach if this single call
     * is not recognised by the JavaScript drag listener.</p>
     *
     * @param source the element to drag
     * @param target the element to drop onto
     */
    public static void dragAndDrop(WebElement source, WebElement target) {
        actions().dragAndDrop(source, target).perform();
    }

    /**
     * Drags {@code source} by a relative pixel offset.
     *
     * <p>Use when there is no distinct drop-target element — for example, a
     * resizable panel or a pixel-precision canvas operation.</p>
     *
     * @param source  the element to drag
     * @param xOffset horizontal pixels to move (positive = right)
     * @param yOffset vertical pixels to move (positive = down)
     */
    public static void dragAndDropByOffset(WebElement source, int xOffset, int yOffset) {
        actions().dragAndDropBy(source, xOffset, yOffset).perform();
    }

    // ── Keyboard interactions ─────────────────────────────────────────────────

    /**
     * Sends one or more key sequences to {@code element} using the Actions API.
     *
     * <p>Unlike {@code element.sendKeys()}, this dispatches key events via the
     * low-level W3C Actions API, which is more reliable for elements that respond
     * to keyboard events (e.g. rich-text editors).</p>
     *
     * @param element the element that receives key events
     * @param keys    one or more key sequences
     */
    public static void sendKeys(WebElement element, CharSequence... keys) {
        actions().sendKeys(element, keys).perform();
    }

    /**
     * Sends a single key press to the currently focused element.
     *
     * <p>The {@link Actions} version fires {@code keydown} + {@code keyup} events,
     * which is required by some AJAX-driven search bars and auto-complete controls.</p>
     *
     * @param key the {@link Keys} constant to press
     */
    public static void pressKey(Keys key) {
        actions().sendKeys(key).perform();
    }

    /**
     * Sends a key chord — holds one or more modifier keys while pressing a character.
     *
     * <p>{@link Keys#chord} builds a string like {@code "a"} (Ctrl+A) that
     * triggers the modifier logic inside the WebDriver Actions API.</p>
     *
     * <p><b>Example — Select All:</b>
     * <pre>{@code ActionUtils.chord(Keys.CONTROL, "a"); }</pre>
     * </p>
     *
     * @param modifier the modifier key (e.g. {@link Keys#CONTROL}, {@link Keys#SHIFT})
     * @param key      the regular key to press while the modifier is held
     */
    public static void chord(Keys modifier, CharSequence key) {
        actions().sendKeys(Keys.chord(modifier, key)).perform();
    }

    // ── Common key shortcuts ──────────────────────────────────────────────────

    /** Presses the TAB key — moves focus to the next focusable element. */
    public static void pressTabKey() {
        actions().sendKeys(Keys.TAB).perform();
    }

    /** Presses the ENTER / RETURN key — submits forms or confirms dialogs. */
    public static void pressEnterKey() {
        actions().sendKeys(Keys.ENTER).perform();
    }

    /** Presses the ESCAPE key — closes dialogs, autocomplete dropdowns, etc. */
    public static void pressEscapeKey() {
        actions().sendKeys(Keys.ESCAPE).perform();
    }

    /** Presses the SPACE bar. */
    public static void pressSpaceKey() {
        actions().sendKeys(Keys.SPACE).perform();
    }

    /** Presses the BACKSPACE key — deletes the character before the cursor. */
    public static void pressBackspace() {
        actions().sendKeys(Keys.BACK_SPACE).perform();
    }

    /** Presses the DELETE key — deletes the character after the cursor. */
    public static void pressDelete() {
        actions().sendKeys(Keys.DELETE).perform();
    }

    /** Presses the HOME key — moves the cursor to the beginning of a line. */
    public static void pressHome() {
        actions().sendKeys(Keys.HOME).perform();
    }

    /** Presses the END key — moves the cursor to the end of a line. */
    public static void pressEnd() {
        actions().sendKeys(Keys.END).perform();
    }

    // ── Scroll interactions (Selenium 4 W3C Wheel API) ────────────────────────

    /**
     * Scrolls the page until {@code element} is centred in the viewport.
     *
     * <p>Uses the W3C Actions "wheel" source introduced in Selenium 4.
     * Prefer this over {@code JavascriptExecutor.scrollIntoView()} when you
     * need browser-level scroll events to fire.</p>
     *
     * @param element the element to scroll into view
     */
    public static void scrollToElement(WebElement element) {
        actions().scrollToElement(element).perform();
    }

    /**
     * Scrolls the viewport by the given pixel offsets.
     *
     * <p>Positive {@code deltaY} scrolls down; negative scrolls up.
     * Positive {@code deltaX} scrolls right; negative scrolls left.</p>
     *
     * @param deltaX horizontal scroll amount in pixels
     * @param deltaY vertical scroll amount in pixels
     */
    public static void scrollByAmount(int deltaX, int deltaY) {
        actions().scrollByAmount(deltaX, deltaY).perform();
    }
}
