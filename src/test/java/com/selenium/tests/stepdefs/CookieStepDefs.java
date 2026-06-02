package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.CookiePage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * Step definitions for cookie management scenarios.
 *
 * <p>Exercises the Selenium {@link org.openqa.selenium.WebDriver.Options} cookie API:
 * {@code addCookie}, {@code getCookieNamed}, {@code deleteCookieNamed},
 * {@code deleteAllCookies}, {@code getCookies}.</p>
 *
 * @see CookiePage
 * @see com.selenium.framework.utils.CookieUtils
 */
public class CookieStepDefs {

    private final CookiePage page = new CookiePage();

    @Given("the user navigates to the base URL for cookie operations")
    public void navigateForCookies() {
        page.goToPage();
    }

    @When("the user adds a cookie with name {string} and value {string}")
    public void addCookie(String name, String value) {
        page.addSimpleCookie(name, value);
    }

    @When("the user deletes the cookie named {string}")
    public void deleteCookie(String name) {
        page.deleteCookie(name);
    }

    @When("the user deletes all cookies")
    public void deleteAllCookies() {
        page.deleteAllCookies();
    }

    @When("the user updates cookie {string} to value {string}")
    public void updateCookie(String name, String newValue) {
        page.updateCookie(name, newValue);
    }

    @Then("the cookie named {string} should exist")
    public void cookieShouldExist(String name) {
        Assertions.assertThat(page.cookieExists(name))
                .as("Cookie '%s' should exist", name)
                .isTrue();
    }

    @Then("the cookie named {string} should not exist")
    public void cookieShouldNotExist(String name) {
        Assertions.assertThat(page.cookieExists(name))
                .as("Cookie '%s' should NOT exist", name)
                .isFalse();
    }

    @Then("the cookie named {string} should have value {string}")
    public void cookieShouldHaveValue(String name, String expectedValue) {
        Assertions.assertThat(page.getCookieValue(name))
                .as("Cookie '%s' value", name)
                .isEqualTo(expectedValue);
    }

    @Then("the page should have at least {int} cookies")
    public void pageShouldHaveCookies(int min) {
        Assertions.assertThat(page.getCookieCount())
                .as("Cookie count")
                .isGreaterThanOrEqualTo(min);
    }

    @Then("the cookie count should be {int}")
    public void cookieCountShouldBe(int expected) {
        Assertions.assertThat(page.getCookieCount())
                .as("Cookie count")
                .isEqualTo(expected);
    }
}
