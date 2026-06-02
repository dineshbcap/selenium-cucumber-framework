package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.ScrollPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class ScrollStepDefs {

    private final ScrollPage page = new ScrollPage();

    @Given("the user is on the large page")
    public void navigateToLargePage() { page.goToLargePage(); }

    @When("the user scrolls to the bottom of the page")
    public void scrollToBottom() { page.scrollToBottom(); }

    @When("the user scrolls to the top of the page")
    public void scrollToTop() { page.scrollToTop(); }

    @When("the user scrolls down by {int} pixels")
    public void scrollDownByPixels(int pixels) { page.scrollByPixels(0, pixels); }

    @When("the user scrolls to the footer")
    public void scrollToFooter() { page.scrollToFooter(); }

    @Then("the page scroll position should be greater than {int}")
    public void scrollPositionShouldBeGreaterThan(int min) {
        Assertions.assertThat(page.getCurrentScrollY()).isGreaterThan(min);
    }

    @Then("the page should have scrolled")
    public void pageShouldHaveScrolled() {
        Assertions.assertThat(page.isAtBottom()).isTrue();
    }
}
