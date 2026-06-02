package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.RadioButtonPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class RadioButtonStepDefs {

    private final RadioButtonPage page = new RadioButtonPage();

    @Given("the user is on the radio button page")
    public void navigateToRadioButtonPage() { page.goToPage(); }

    @When("the user selects the {string} radio button")
    public void selectRadioButton(String label) { page.selectByLabel(label); }

    @Then("the {string} radio button should be selected")
    public void radioButtonShouldBeSelected(String label) {
        boolean selected = switch (label.toLowerCase()) {
            case "yes"        -> page.isYesSelected();
            case "impressive" -> page.isImpressiveSelected();
            case "no"         -> page.isNoSelected();
            default -> throw new IllegalArgumentException("Unknown: " + label);
        };
        Assertions.assertThat(selected).as(label + " radio selected").isTrue();
    }

    @Then("the No radio button should be disabled")
    public void noRadioShouldBeDisabled() {
        Assertions.assertThat(page.isNoDisabled()).isTrue();
    }

    @Then("the radio success message should contain {string}")
    public void successMessageShouldContain(String text) {
        Assertions.assertThat(page.getSuccessText()).containsIgnoringCase(text);
    }
}
