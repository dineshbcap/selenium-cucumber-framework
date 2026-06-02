package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.TextInputPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class TextInputStepDefs {

    private final TextInputPage page = new TextInputPage();

    @Given("the user is on the inputs page")
    public void navigateToInputsPage() { page.goToInputsPage(); }

    @Given("the user is on the DemoQA text box page")
    public void navigateToTextBoxPage() { page.goToTextBoxPage(); }

    @When("the user enters {string} in the number field")
    public void enterNumber(String number) { page.enterNumber(number); }

    @When("the user clears the number field")
    public void clearNumberField() { page.clearNumberField(); }

    @When("the user increments the number {int} times")
    public void incrementNumber(int times) { page.incrementNumberWithArrow(times); }

    @When("the user decrements the number {int} times")
    public void decrementNumber(int times) { page.decrementNumberWithArrow(times); }

    @When("the user fills the text box with name {string}, email {string}, address {string}, permanent {string}")
    public void fillTextBox(String name, String email, String address, String permanent) {
        page.fillTextBox(name, email, address, permanent);
    }

    @When("the user submits the text box form")
    public void submitTextBox() { page.submitTextBox(); }

    @Then("the number field should contain {string}")
    public void numberFieldShouldContain(String expected) {
        Assertions.assertThat(page.getNumberFieldValue()).isEqualTo(expected);
    }

    @Then("the number field should be empty")
    public void numberFieldShouldBeEmpty() {
        Assertions.assertThat(page.getNumberFieldValue()).isEmpty();
    }

    @Then("the output box should be displayed")
    public void outputBoxShouldBeDisplayed() {
        Assertions.assertThat(page.isOutputBoxDisplayed()).isTrue();
    }

    @Then("the output name should be {string}")
    public void outputNameShouldBe(String expected) {
        Assertions.assertThat(page.getOutputName()).isEqualTo(expected);
    }

    @Then("the output email should be {string}")
    public void outputEmailShouldBe(String expected) {
        Assertions.assertThat(page.getOutputEmail()).isEqualTo(expected);
    }
}
