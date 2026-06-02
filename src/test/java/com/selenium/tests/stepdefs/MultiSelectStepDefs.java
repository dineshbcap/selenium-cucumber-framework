package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.MultiSelectPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

import java.util.List;

public class MultiSelectStepDefs {

    private final MultiSelectPage page = new MultiSelectPage();

    @Given("the user is on the multi-select page")
    public void navigateToMultiSelectPage() { page.goToPage(); }

    @When("the user selects {string} from the multi-select")
    public void selectFromMultiSelect(String option) { page.selectByText(option); }

    @When("the user selects multiple options {string} and {string}")
    public void selectMultipleOptions(String opt1, String opt2) {
        page.selectMultipleByText(List.of(opt1, opt2));
    }

    @When("the user deselects all options")
    public void deselectAll() { page.deselectAll(); }

    @When("the user deselects {string}")
    public void deselectOption(String option) { page.deselectByText(option); }

    @Then("the multi-select should have {int} selected options")
    public void multiSelectShouldHaveSelected(int count) {
        Assertions.assertThat(page.getSelectedCount()).isEqualTo(count);
    }

    @Then("the multi-select should support multiple selection")
    public void multiSelectShouldSupportMultiple() {
        Assertions.assertThat(page.isMultipleSelectionEnabled()).isTrue();
    }

    @Then("the selected options should include {string}")
    public void selectedOptionsShouldInclude(String option) {
        Assertions.assertThat(page.getAllSelectedOptions()).contains(option);
    }
}
