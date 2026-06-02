package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.DragAndDropPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class DragAndDropStepDefs {

    private final DragAndDropPage page = new DragAndDropPage();

    @Given("the user is on the drag and drop page")
    public void navigateToDragDropPage() { page.goToPage(); }

    @Given("the user is on the DemoQA droppable page")
    public void navigateToDemoQADroppable() { page.goToDemoQAPage(); }

    @When("the user drags column A to column B")
    public void dragAToB() { page.dragAToB(); }

    @When("the user drags column B to column A")
    public void dragBToA() { page.dragBToA(); }

    @When("the user drags the item to the drop zone")
    public void dragItemToDropZone() { page.dragDemoQAItem(); }

    @Then("column A should be labelled {string}")
    public void columnAShouldBe(String label) {
        Assertions.assertThat(page.getColumnAHeader()).isEqualTo(label);
    }

    @Then("column B should be labelled {string}")
    public void columnBShouldBe(String label) {
        Assertions.assertThat(page.getColumnBHeader()).isEqualTo(label);
    }

    @Then("the drop zone should show {string}")
    public void dropZoneShouldShow(String expected) {
        Assertions.assertThat(page.getDropZoneText()).containsIgnoringCase(expected);
    }

    @Then("the item should be dropped")
    public void itemShouldBeDropped() {
        Assertions.assertThat(page.isDropped()).isTrue();
    }
}
