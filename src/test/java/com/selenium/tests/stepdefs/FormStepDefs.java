package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.FormPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class FormStepDefs {

    private final FormPage page = new FormPage();

    @Given("the user is on the practice form page")
    public void navigateToPracticeForm() { page.goToPage(); }

    @When("the user fills and submits the form with first {string} last {string} email {string} gender {string} mobile {string}")
    public void fillAndSubmitForm(String first, String last, String email, String gender, String mobile) {
        page.fillAndSubmit(first, last, email, gender, mobile);
    }

    @Then("the form submission modal should be displayed")
    public void modalShouldBeDisplayed() {
        Assertions.assertThat(page.isSuccessModalDisplayed()).isTrue();
    }

    @Then("the modal title should be {string}")
    public void modalTitleShouldBe(String expected) {
        Assertions.assertThat(page.getModalTitle()).isEqualTo(expected);
    }

    @Then("the submitted {string} should be {string}")
    public void submittedValueShouldBe(String field, String expected) {
        Assertions.assertThat(page.getSubmittedValue(field)).containsIgnoringCase(expected);
    }
}
