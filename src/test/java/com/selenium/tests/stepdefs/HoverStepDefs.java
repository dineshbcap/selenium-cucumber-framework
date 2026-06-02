package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.HoverPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class HoverStepDefs {

    private final HoverPage page = new HoverPage();

    @Given("the user is on the hovers page")
    public void navigateToHoversPage() { page.goToPage(); }

    @When("the user hovers over avatar {int}")
    public void hoverOverAvatar(int index) { page.hoverOverAvatar(index - 1); }

    @When("the user hovers over the first avatar")
    public void hoverOverFirstAvatar() { page.hoverOverFirstAvatar(); }

    @Then("the hover caption for avatar {int} should be visible")
    public void hoverCaptionShouldBeVisible(int index) {
        Assertions.assertThat(page.isHoverInfoVisible(index - 1)).isTrue();
    }

    @Then("the hover caption for avatar {int} should contain {string}")
    public void hoverCaptionShouldContain(int index, String text) {
        Assertions.assertThat(page.getHoverCaptionText(index - 1)).containsIgnoringCase(text);
    }

    @Then("the page should have {int} avatar figures")
    public void pageShouldHaveAvatars(int count) {
        Assertions.assertThat(page.getAvatarCount()).isEqualTo(count);
    }
}
