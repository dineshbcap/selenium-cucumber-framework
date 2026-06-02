package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.ActionUtils;
import com.selenium.framework.utils.JavaScriptUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating drag-and-drop interactions.
 *
 * <p><b>Drag-and-drop approaches in Selenium:</b></p>
 *
 * <h3>1. Actions.dragAndDrop (standard API)</h3>
 * <pre>{@code
 *   new Actions(driver).dragAndDrop(source, target).perform();
 * }</pre>
 * <p>Internally equivalent to:
 * {@code clickAndHold(source) → moveToElement(target) → release()}.
 * Works well when the application uses standard HTML5 drag-and-drop events.</p>
 *
 * <h3>2. Manual click-hold-move-release (for tricky implementations)</h3>
 * <pre>{@code
 *   new Actions(driver)
 *       .clickAndHold(source)
 *       .pause(Duration.ofMillis(500))
 *       .moveToElement(target)
 *       .pause(Duration.ofMillis(500))
 *       .release()
 *       .perform();
 * }</pre>
 * <p>Adding pauses can help with applications that use timed mouse events.</p>
 *
 * <h3>3. dragAndDropBy (pixel offset)</h3>
 * <pre>{@code
 *   new Actions(driver).dragAndDropBy(source, xOffset, yOffset).perform();
 * }</pre>
 * <p>Use when there is no discrete drop target — e.g. resizing a panel.</p>
 *
 * <h3>Known limitation</h3>
 * <p>Some applications using custom JavaScript drag-and-drop libraries (SortableJS,
 * Interact.js) do not respond to WebDriver Actions. In those cases a custom
 * JavaScript helper that fires the drag events manually is required.</p>
 *
 * <p><b>Targets:</b>
 * <ul>
 *   <li>https://the-internet.herokuapp.com/drag_and_drop</li>
 *   <li>https://demoqa.com/droppable</li>
 * </ul>
 * </p>
 *
 * @see ActionUtils
 */
public class DragAndDropPage extends BasePage {

    private static final String URL        = ConfigReader.getBaseUrl() + "/drag_and_drop";
    private static final String DEMOQA_URL = "https://demoqa.com/droppable";

    // The-Internet columns
    @FindBy(id = "column-a") private WebElement columnA;
    @FindBy(id = "column-b") private WebElement columnB;

    private static final By COLUMN_A        = By.id("column-a");
    private static final By COLUMN_B        = By.id("column-b");
    private static final By COLUMN_A_HEADER = By.cssSelector("#column-a header");
    private static final By COLUMN_B_HEADER = By.cssSelector("#column-b header");

    // DemoQA droppable
    private static final By DEMOQA_DRAG   = By.id("draggable");
    private static final By DEMOQA_DROP   = By.id("droppable");
    private static final By DEMOQA_DROP_P = By.cssSelector("#droppable p");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the The-Internet drag-and-drop demo page. */
    public void goToPage()       { navigateTo(URL); }

    /** Navigates to the DemoQA droppable demo page. */
    public void goToDemoQAPage() { navigateTo(DEMOQA_URL); }

    // ── Drag actions ──────────────────────────────────────────────────────────

    /**
     * Drags column A element onto column B.
     *
     * <p>Uses {@link ActionUtils#dragAndDrop(WebElement, WebElement)} which calls
     * the W3C {@code dragAndDrop} action.</p>
     */
    public void dragAToB() {
        log.info("Dragging column A to column B");
        ActionUtils.dragAndDrop(find(COLUMN_A), find(COLUMN_B));
    }

    /**
     * Drags column B element onto column A.
     */
    public void dragBToA() {
        log.info("Dragging column B to column A");
        ActionUtils.dragAndDrop(find(COLUMN_B), find(COLUMN_A));
    }

    /**
     * Drags the DemoQA draggable element onto the drop zone.
     *
     * <p>After a successful drop, the drop zone's text changes to "Dropped!".</p>
     */
    public void dragDemoQAItem() {
        log.info("Dragging DemoQA item to drop zone");
        ActionUtils.dragAndDrop(find(DEMOQA_DRAG), find(DEMOQA_DROP));
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns the header text of column A (changes after drag).
     *
     * @return column A header text
     */
    public String getColumnAHeader() { return getText(COLUMN_A_HEADER); }

    /**
     * Returns the header text of column B (changes after drag).
     *
     * @return column B header text
     */
    public String getColumnBHeader() { return getText(COLUMN_B_HEADER); }

    /**
     * Returns the text of the DemoQA drop zone paragraph.
     *
     * @return drop zone text (e.g. "Dropped!" after a successful drop)
     */
    public String getDropZoneText()  { return getText(DEMOQA_DROP_P); }

    /**
     * Returns {@code true} if the DemoQA drop was successful.
     *
     * @return {@code true} if drop zone shows "Dropped!"
     */
    public boolean isDropped()       { return getDropZoneText().equalsIgnoreCase("Dropped!"); }
}
