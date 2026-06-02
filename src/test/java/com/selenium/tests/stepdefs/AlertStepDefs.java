package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.AlertPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class AlertStepDefs {

    private final AlertPage page = new AlertPage();

    @Given("the user is on the JavaScript alerts page")
    public void navigateToAlertsPage() { page.goToPage(); }

    @When("the user triggers a JS alert and accepts it")
    public void triggerAndAcceptAlert() { page.acceptJsAlert(); }

    @When("the user triggers a JS confirm and accepts it")
    public void triggerAndAcceptConfirm() { page.acceptJsConfirm(); }

    @When("the user triggers a JS confirm and dismisses it")
    public void triggerAndDismissConfirm() { page.dismissJsConfirm(); }

    @When("the user answers the JS prompt with {string}")
    public void answerPrompt(String text) { page.answerJsPrompt(text); }

    @Then("the alert result should show {string}")
    public void resultShouldShow(String expected) {
        Assertions.assertThat(page.getResultText()).containsIgnoringCase(expected);
    }
}
