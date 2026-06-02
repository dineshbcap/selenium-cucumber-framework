package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.CheckboxPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class CheckboxStepDefs {

    private final CheckboxPage page = new CheckboxPage();

    @Given("the user is on the checkboxes page")
    public void navigateToCheckboxesPage() { page.goToCheckboxesPage(); }

    @Given("the user is on the DemoQA checkbox page")
    public void navigateToDemoQACheckbox() { page.goToDemoQACheckbox(); }

    @When("the user checks checkbox {int}")
    public void checkCheckbox(int num) {
        if (num == 1) page.checkCheckbox1(); else page.checkCheckbox2();
    }

    @When("the user unchecks checkbox {int}")
    public void uncheckCheckbox(int num) {
        if (num == 1) page.uncheckCheckbox1(); else page.uncheckCheckbox2();
    }

    @When("the user toggles checkbox at index {int}")
    public void toggleCheckboxByIndex(int index) { page.toggleCheckboxByIndex(index); }

    @When("the user expands the home node")
    public void expandHomeNode() { page.expandHomeNode(); }

    @When("the user checks the home checkbox")
    public void checkHomeCheckbox() { page.checkHomeCheckbox(); }

    @Then("checkbox {int} should be checked")
    public void checkboxShouldBeChecked(int num) {
        boolean checked = num == 1 ? page.isCheckbox1Checked() : page.isCheckbox2Checked();
        Assertions.assertThat(checked).as("Checkbox " + num).isTrue();
    }

    @Then("checkbox {int} should be unchecked")
    public void checkboxShouldBeUnchecked(int num) {
        boolean checked = num == 1 ? page.isCheckbox1Checked() : page.isCheckbox2Checked();
        Assertions.assertThat(checked).as("Checkbox " + num + " unchecked").isFalse();
    }

    @Then("the page should have {int} checkboxes")
    public void thereShouldBeCheckboxes(int count) {
        Assertions.assertThat(page.getCheckboxCount()).isEqualTo(count);
    }

    @Then("the checkbox result should be displayed")
    public void checkboxResultShouldBeDisplayed() {
        Assertions.assertThat(page.isResultDisplayed()).isTrue();
    }
}
