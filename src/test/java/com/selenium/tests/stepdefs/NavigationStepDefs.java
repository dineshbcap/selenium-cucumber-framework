package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.NavigationPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * Step definitions for browser navigation and window management scenarios.
 *
 * <p>Exercises:
 * <ul>
 *   <li>URL navigation — {@code driver.navigate().to()}, {@code back()},
 *       {@code forward()}, {@code refresh()}</li>
 *   <li>Window management — maximise, minimise, fullscreen, resize, position</li>
 *   <li>Page metadata — title, URL, readyState</li>
 * </ul>
 * </p>
 *
 * @see NavigationPage
 * @see com.selenium.framework.utils.BrowserUtils
 */
public class NavigationStepDefs {

    private final NavigationPage page = new NavigationPage();

    // ── Navigation step defs ──────────────────────────────────────────────────

    @When("the user navigates to the home page")
    public void navigateToHomePage() {
        page.goToHomePage();
    }

    @When("the user navigates to the checkboxes page")
    public void navigateToCheckboxes() {
        page.goToCheckboxesPage();
    }

    @When("the user navigates back")
    public void navigateBack() {
        page.navigateBack();
    }

    @When("the user navigates forward")
    public void navigateForward() {
        page.navigateForward();
    }

    @When("the user refreshes the page")
    public void refreshPage() {
        page.reloadPage();
    }

    // ── Window management step defs ───────────────────────────────────────────

    @When("the user maximizes the browser window")
    public void maximizeWindow() {
        page.maximizeWindow();
    }

    @When("the user minimizes the browser window")
    public void minimizeWindow() {
        page.minimizeWindow();
    }

    @When("the user sets the window size to {int} by {int}")
    public void setWindowSize(int width, int height) {
        page.setWindowSize(width, height);
    }

    @When("the user sets the window to mobile viewport")
    public void setMobileViewport() {
        page.setMobileViewport();
    }

    @When("the user sets the window to tablet viewport")
    public void setTabletViewport() {
        page.setTabletViewport();
    }

    @When("the user sets the window to desktop viewport")
    public void setDesktopViewport() {
        page.setDesktopViewport();
    }

    // ── Assertion step defs ───────────────────────────────────────────────────

    @Then("the page title should contain {string}")
    public void pageTitleShouldContain(String expected) {
        Assertions.assertThat(page.getPageTitle())
                .as("Page title")
                .containsIgnoringCase(expected);
    }

    @Then("the current URL should contain {string}")
    public void urlShouldContain(String fragment) {
        Assertions.assertThat(page.getUrl())
                .as("Current URL")
                .contains(fragment);
    }

    @Then("the window width should be greater than {int}")
    public void windowWidthShouldBeGreaterThan(int minWidth) {
        Assertions.assertThat(page.getWindowWidth())
                .as("Window width")
                .isGreaterThan(minWidth);
    }

    @Then("the window width should be {int}")
    public void windowWidthShouldBe(int expected) {
        Assertions.assertThat(page.getWindowWidth())
                .as("Window width")
                .isEqualTo(expected);
    }

    @Then("the window height should be {int}")
    public void windowHeightShouldBe(int expected) {
        Assertions.assertThat(page.getWindowHeight())
                .as("Window height")
                .isEqualTo(expected);
    }

    @Then("the window width should be less than {int}")
    public void windowWidthShouldBeLessThan(int maxWidth) {
        Assertions.assertThat(page.getWindowWidth())
                .as("Window width")
                .isLessThan(maxWidth);
    }

    @Then("the page should be fully loaded")
    public void pageShouldBeFullyLoaded() {
        Assertions.assertThat(page.isPageLoaded())
                .as("Page fully loaded (readyState = complete)")
                .isTrue();
    }
}
