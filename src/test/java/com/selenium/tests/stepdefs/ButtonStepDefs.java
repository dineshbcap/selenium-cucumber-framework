package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.ButtonPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class ButtonStepDefs {

    private final ButtonPage page = new ButtonPage();

    @Given("the user is on the add remove elements page")
    public void navigateToAddRemovePage() { page.goToAddRemovePage(); }

    @Given("the user is on the DemoQA buttons page")
    public void navigateToDemoQAButtons() { page.goToDemoQAButtons(); }

    @When("the user clicks the Add Element button")
    public void clickAddElement() { page.clickAddButton(); }

    @When("the user clicks the Delete button")
    public void clickDeleteButton() { page.clickDeleteButton(); }

    @When("the user adds {int} elements")
    public void addElements(int count) { page.addElements(count); }

    @When("the user double clicks the button")
    public void doubleClickButton() { page.doubleClickButton(); }

    @When("the user right clicks the button")
    public void rightClickButton() { page.rightClickButton(); }

    @When("the user single clicks the button")
    public void singleClickButton() { page.singleClickButton(); }

    @Then("the Delete button should be visible")
    public void deleteButtonShouldBeVisible() {
        Assertions.assertThat(page.isDeleteButtonVisible()).isTrue();
    }

    @Then("the Add Element button should be enabled")
    public void addButtonShouldBeEnabled() {
        Assertions.assertThat(page.isAddButtonEnabled()).isTrue();
    }

    @Then("there should be {int} delete buttons")
    public void thereShouldBeDeleteButtons(int count) {
        Assertions.assertThat(page.getDeleteButtonCount()).isEqualTo(count);
    }

    @Then("the double click result should say {string}")
    public void doubleClickResultShouldSay(String expected) {
        Assertions.assertThat(page.getDoubleClickResult()).containsIgnoringCase(expected);
    }

    @Then("the right click result should say {string}")
    public void rightClickResultShouldSay(String expected) {
        Assertions.assertThat(page.getRightClickResult()).containsIgnoringCase(expected);
    }

    @Then("the single click result should say {string}")
    public void singleClickResultShouldSay(String expected) {
        Assertions.assertThat(page.getSingleClickResult()).containsIgnoringCase(expected);
    }
}
