package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.WindowTabPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

public class WindowTabStepDefs {

    private final WindowTabPage page = new WindowTabPage();

    @Given("the user is on the windows page")
    public void navigateToWindowsPage() { page.goToPage(); }

    @When("the user opens a new window")
    public void openNewWindow() { page.openNewWindow(); }

    @When("the user switches to the new window")
    public void switchToNewWindow() { page.switchToNewWindow(); }

    @When("the user closes the new window and switches back")
    public void closeNewWindowAndSwitchBack() { page.closeCurrentWindowAndSwitch(); }

    @Then("there should be {int} open windows")
    public void thereShouldBeWindows(int count) {
        Assertions.assertThat(page.getWindowCount()).isEqualTo(count);
    }

    @Then("the new window heading should be {string}")
    public void newWindowHeadingShouldBe(String expected) {
        Assertions.assertThat(page.getNewWindowHeading()).isEqualTo(expected);
    }
}
