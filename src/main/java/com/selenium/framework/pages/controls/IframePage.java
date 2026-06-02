package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page object demonstrating iframe and nested frame interactions.
 *
 * <p><b>What are iframes?</b><br>
 * An {@code <iframe>} (inline frame) embeds another HTML document inside the current page.
 * The embedded document has its own DOM — WebDriver cannot locate elements inside the
 * iframe without first switching into it.</p>
 *
 * <p><b>Switching into a frame:</b>
 * <pre>{@code
 *   // By WebElement reference
 *   driver.switchTo().frame(driver.findElement(By.id("frameId")));
 *
 *   // By name/id attribute
 *   driver.switchTo().frame("frameName");
 *
 *   // By zero-based index (less stable — avoid)
 *   driver.switchTo().frame(0);
 * }</pre>
 * </p>
 *
 * <p><b>Returning to the parent document:</b>
 * <pre>{@code
 *   driver.switchTo().defaultContent();  // jump to top-level document
 *   driver.switchTo().parentFrame();     // move one level up (for nested frames)
 * }</pre>
 * </p>
 *
 * <p><b>Common pitfall:</b> Forgetting to call {@code defaultContent()} after
 * working in a frame. Subsequent locators will fail because they search within the
 * frame's document instead of the main page.</p>
 *
 * <p><b>Targets:</b>
 * <ul>
 *   <li>https://the-internet.herokuapp.com/iframe — single iframe (TinyMCE editor)</li>
 *   <li>https://the-internet.herokuapp.com/nested_frames — nested frame structure</li>
 * </ul>
 * </p>
 */
public class IframePage extends BasePage {

    private static final String URL        = ConfigReader.getBaseUrl() + "/iframe";
    private static final String NESTED_URL = ConfigReader.getBaseUrl() + "/nested_frames";

    // Locators for the single-iframe page
    private static final By IFRAME       = By.id("mce_0_ifr");
    private static final By IFRAME_BODY  = By.id("tinymce");

    // Locators for the nested frames page (identified by name attribute)
    private static final By TOP_FRAME    = By.name("frame-top");
    private static final By BOTTOM_FRAME = By.name("frame-bottom");
    private static final By MIDDLE_FRAME = By.name("frame-middle");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the single-iframe demo page. */
    public void goToPage()       { navigateTo(URL); }

    /** Navigates to the nested frames demo page. */
    public void goToNestedPage() { navigateTo(NESTED_URL); }

    // ── Single iframe interactions ────────────────────────────────────────────

    /**
     * Switches the WebDriver context into the TinyMCE editor iframe.
     *
     * <p>After this call, all {@code findElement} calls resolve inside the iframe's
     * document. Remember to call {@link #switchToDefaultFromIframe()} when done.</p>
     */
    public void switchToIframe() {
        log.info("Switching into iframe");
        switchToFrame(IFRAME); // BasePage.switchToFrame(By) → driver.switchTo().frame(element)
    }

    /**
     * Returns the WebDriver context to the main document (exits the iframe).
     *
     * <p>{@code driver.switchTo().defaultContent()} always jumps to the outermost
     * document — use {@code parentFrame()} when inside nested frames and you want
     * to move just one level up.</p>
     */
    public void switchToDefaultFromIframe() {
        log.info("Switching back to default content");
        switchToDefaultContent();
    }

    /**
     * Reads the text content of the TinyMCE editor body inside the iframe.
     *
     * <p>Pattern: switch in → interact → switch out. The finally-style guarantee
     * via manual {@code switchToDefaultContent()} ensures we always exit the frame.</p>
     *
     * @return the editor body text
     */
    public String getIframeBodyText() {
        switchToIframe();
        String text = find(IFRAME_BODY).getText();
        switchToDefaultContent();
        return text;
    }

    /**
     * Clears the TinyMCE editor content and types the given text.
     *
     * @param text the text to type into the editor
     */
    public void typeInIframe(String text) {
        switchToIframe();
        WebElement body = find(IFRAME_BODY);
        body.clear();
        body.sendKeys(text);
        switchToDefaultContent();
    }

    // ── Nested frames interactions ────────────────────────────────────────────

    /**
     * Reads the text content of the middle nested frame.
     *
     * <p><b>Nested frame navigation:</b> To reach the middle frame you must first
     * switch to the top frame (parent), then switch into the middle frame (child).
     * Using {@code defaultContent()} skips back to the outermost document directly.</p>
     *
     * @return the middle frame body text
     */
    public String getMiddleFrameText() {
        // Step 1: switch into the top-level frame first
        switchToFrame(TOP_FRAME);
        // Step 2: from within the top frame, switch into its child (middle frame)
        switchToFrame(MIDDLE_FRAME);
        String text = driver().findElement(By.tagName("body")).getText();
        // Step 3: jump directly back to the outermost document
        switchToDefaultContent();
        return text;
    }

    /**
     * Reads the text content of the bottom frame (sibling of the top frame).
     *
     * @return the bottom frame body text
     */
    public String getBottomFrameText() {
        switchToFrame(BOTTOM_FRAME);
        String text = driver().findElement(By.tagName("body")).getText();
        switchToDefaultContent();
        return text;
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the iframe element is present on the page.
     *
     * @return {@code true} if the iframe is displayed
     */
    public boolean isIframePresent() { return isDisplayed(IFRAME); }
}
