package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.IframePage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class IframeStepDefs {

    private final IframePage page = new IframePage();

    @Given("the user is on the iframe page")
    public void navigateToIframePage() { page.goToPage(); }

    @Given("the user is on the nested frames page")
    public void navigateToNestedFramesPage() { page.goToNestedPage(); }

    @When("the user switches to the iframe")
    public void switchToIframe() { page.switchToIframe(); }

    @When("the user switches back to the main content")
    public void switchToMainContent() { page.switchToDefaultFromIframe(); }

    @When("the user types {string} inside the iframe")
    public void typeInIframe(String text) { page.typeInIframe(text); }

    @Then("the iframe should be present on the page")
    public void iframeShouldBePresent() {
        Assertions.assertThat(page.isIframePresent()).isTrue();
    }

    @Then("the iframe body should contain {string}")
    public void iframeBodyShouldContain(String expected) {
        Assertions.assertThat(page.getIframeBodyText()).containsIgnoringCase(expected);
    }

    @Then("the middle frame should contain {string}")
    public void middleFrameShouldContain(String expected) {
        Assertions.assertThat(page.getMiddleFrameText()).containsIgnoringCase(expected);
    }

    @Then("the bottom frame should contain {string}")
    public void bottomFrameShouldContain(String expected) {
        Assertions.assertThat(page.getBottomFrameText()).containsIgnoringCase(expected);
    }
}
