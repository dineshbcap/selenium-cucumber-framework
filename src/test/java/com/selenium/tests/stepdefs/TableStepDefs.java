package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.TablePage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class TableStepDefs {

    private final TablePage page = new TablePage();

    @Given("the user is on the tables page")
    public void navigateToTablesPage() { page.goToPage(); }

    @When("the user sorts the table by last name")
    public void sortByLastName() { page.sortByLastName(); }

    @When("the user sorts the table by first name")
    public void sortByFirstName() { page.sortByFirstName(); }

    @When("the user sorts the table by email")
    public void sortByEmail() { page.sortByEmail(); }

    @Then("the table should be displayed")
    public void tableShouldBeDisplayed() {
        Assertions.assertThat(page.tableIsDisplayed()).isTrue();
    }

    @Then("the table should have at least {int} rows")
    public void tableShouldHaveRows(int minRows) {
        Assertions.assertThat(page.getRowCount()).isGreaterThanOrEqualTo(minRows);
    }

    @Then("the table should have {int} columns")
    public void tableShouldHaveColumns(int count) {
        Assertions.assertThat(page.getColumnCount()).isEqualTo(count);
    }

    @Then("the cell at row {int} and column {int} should contain {string}")
    public void cellShouldContain(int row, int col, String expected) {
        Assertions.assertThat(page.getCellValue(row, col)).containsIgnoringCase(expected);
    }

    @Then("the table should contain a row with {string}")
    public void tableShouldContainRow(String text) {
        Assertions.assertThat(page.isRowPresent(text)).isTrue();
    }

    @Then("the first column values should be sorted alphabetically")
    public void firstColumnShouldBeSorted() {
        var values = page.getColumnValues(0);
        var sorted = values.stream().sorted().toList();
        Assertions.assertThat(values).isEqualTo(sorted);
    }
}
