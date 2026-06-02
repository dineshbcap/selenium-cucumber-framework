package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.KeyboardPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.Keys;

public class KeyboardStepDefs {

    private final KeyboardPage page = new KeyboardPage();

    @Given("the user is on the key presses page")
    public void navigateToKeyPressesPage() { page.goToPage(); }

    @When("the user presses the Enter key")
    public void pressEnter() { page.pressEnter(); }

    @When("the user presses the Tab key")
    public void pressTab() { page.pressTab(); }

    @When("the user presses the Space key")
    public void pressSpace() { page.pressSpace(); }

    @When("the user presses the Escape key")
    public void pressEscape() { page.pressEscape(); }

    @When("the user presses the Backspace key")
    public void pressBackspace() { page.pressBackspace(); }

    @When("the user presses the Arrow Up key")
    public void pressArrowUp() { page.pressArrowUp(); }

    @When("the user presses the Arrow Down key")
    public void pressArrowDown() { page.pressArrowDown(); }

    @When("the user presses the Arrow Left key")
    public void pressArrowLeft() { page.pressArrowLeft(); }

    @When("the user presses the Arrow Right key")
    public void pressArrowRight() { page.pressArrowRight(); }

    @Then("the key press result should contain {string}")
    public void resultShouldContain(String key) {
        Assertions.assertThat(page.getKeyPressResult()).containsIgnoringCase(key);
    }
}
