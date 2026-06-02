package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.DropdownPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class DropdownStepDefs {

    private final DropdownPage page = new DropdownPage();

    @Given("the user is on the dropdown page")
    public void navigateToDropdownPage() { page.goToPage(); }

    @When("the user selects {string} from the dropdown")
    public void selectFromDropdown(String option) { page.selectByText(option); }

    @When("the user selects dropdown option by value {string}")
    public void selectByValue(String value) { page.selectByValue(value); }

    @When("the user selects dropdown option at index {int}")
    public void selectByIndex(int index) { page.selectByIndex(index); }

    @Then("the selected dropdown option should be {string}")
    public void selectedOptionShouldBe(String expected) {
        Assertions.assertThat(page.getSelectedOption()).isEqualTo(expected);
    }

    @Then("the dropdown should have {int} options")
    public void dropdownShouldHaveOptions(int count) {
        Assertions.assertThat(page.getOptionCount()).isEqualTo(count);
    }

    @Then("the dropdown should contain option {string}")
    public void dropdownShouldContainOption(String option) {
        Assertions.assertThat(page.getAllOptions()).contains(option);
    }
}
