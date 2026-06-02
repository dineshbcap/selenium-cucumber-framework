package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.ActionUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page object demonstrating mouse hover (mouseover) interactions.
 *
 * <p><b>Why hover needs the Actions class:</b><br>
 * A simple {@code element.click()} does not trigger CSS {@code :hover} states or
 * JavaScript {@code mouseover} / {@code mouseenter} events. Only moving the actual
 * mouse pointer to the element (via the Actions API) fires those events.</p>
 *
 * <p><b>Hover pattern:</b>
 * <pre>{@code
 *   new Actions(driver).moveToElement(targetElement).perform();
 *   // Now the element is hovered — interact with revealed tooltip/menu
 *   driver.findElement(By.cssSelector(".tooltip")).getText();
 * }</pre>
 * </p>
 *
 * <p><b>Common hover use cases:</b>
 * <ul>
 *   <li>Revealing tooltip text</li>
 *   <li>Showing hidden navigation sub-menus</li>
 *   <li>Triggering CSS animations or state changes</li>
 *   <li>Verifying hover-based UI feedback (colour change, underline, etc.)</li>
 * </ul>
 * </p>
 *
 * <p><b>Target:</b> https://the-internet.herokuapp.com/hovers</p>
 *
 * @see ActionUtils#hover(WebElement)
 */
public class HoverPage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl() + "/hovers";

    private static final By AVATARS    = By.className("figure");
    private static final By HOVER_INFO = By.cssSelector(".figcaption");
    private static final By HOVER_LINK = By.cssSelector(".figcaption a");

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigates to the Hovers demo page. */
    public void goToPage() { navigateTo(URL); }

    // ── Actions ───────────────────────────────────────────────────────────────

    /**
     * Moves the mouse to the avatar at the given zero-based index.
     *
     * <p>{@link ActionUtils#hover(WebElement)} dispatches the W3C pointer-move
     * action, which fires {@code mouseover} and {@code mouseenter} DOM events on
     * the target element — the same as a real user mouse-over.</p>
     *
     * @param index zero-based avatar index (0 = first, 1 = second, 2 = third)
     */
    public void hoverOverAvatar(int index) {
        log.info("Hovering over avatar index: {}", index);
        List<WebElement> avatars = findAll(AVATARS);
        ActionUtils.hover(avatars.get(index));
    }

    /** Hovers over the first avatar (index 0). */
    public void hoverOverFirstAvatar()  { hoverOverAvatar(0); }

    /** Hovers over the second avatar (index 1). */
    public void hoverOverSecondAvatar() { hoverOverAvatar(1); }

    /** Hovers over the third avatar (index 2). */
    public void hoverOverThirdAvatar()  { hoverOverAvatar(2); }

    /**
     * Hovers over an avatar then clicks the "View profile" link that appears.
     *
     * @param index zero-based avatar index
     */
    public void clickProfileLinkOnHover(int index) {
        hoverOverAvatar(index);
        // The link is only present after hovering — find it after the hover
        findAll(HOVER_LINK).get(0).click();
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Hovers over the avatar at {@code index} and returns whether the caption is visible.
     *
     * @param index zero-based avatar index
     * @return {@code true} if the hover caption is displayed
     */
    public boolean isHoverInfoVisible(int index) {
        hoverOverAvatar(index);
        List<WebElement> captions = findAll(HOVER_INFO);
        return captions.get(index).isDisplayed();
    }

    /**
     * Hovers over the avatar at {@code index} and returns the caption text.
     *
     * @param index zero-based avatar index
     * @return the caption text revealed by the hover
     */
    public String getHoverCaptionText(int index) {
        hoverOverAvatar(index);
        return findAll(HOVER_INFO).get(index).getText();
    }

    /**
     * Returns the total number of avatar figures on the page.
     *
     * @return avatar count
     */
    public int getAvatarCount() { return findAll(AVATARS).size(); }
}
