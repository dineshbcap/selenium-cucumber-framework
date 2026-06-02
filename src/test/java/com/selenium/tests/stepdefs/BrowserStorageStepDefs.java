package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.BrowserStoragePage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * Step definitions for browser Web Storage (localStorage and sessionStorage) scenarios.
 *
 * <p>All storage operations are performed via JavaScript execution since Selenium
 * has no native Web Storage API:
 * {@code localStorage.setItem('k','v')}, {@code localStorage.getItem('k')}, etc.</p>
 *
 * @see BrowserStoragePage
 * @see com.selenium.framework.utils.JavaScriptUtils
 */
public class BrowserStorageStepDefs {

    private final BrowserStoragePage page = new BrowserStoragePage();

    @Given("the user navigates to the base URL for storage operations")
    public void navigateForStorage() {
        page.goToPage();
    }

    // ── localStorage ─────────────────────────────────────────────────────────

    @When("the user sets localStorage key {string} to value {string}")
    public void setLocalStorage(String key, String value) {
        page.setLocalStorageItem(key, value);
    }

    @When("the user removes localStorage key {string}")
    public void removeLocalStorage(String key) {
        page.removeLocalStorageItem(key);
    }

    @When("the user clears all localStorage entries")
    public void clearLocalStorage() {
        page.clearLocalStorage();
    }

    @Then("the localStorage key {string} should have value {string}")
    public void localStorageKeyShouldHaveValue(String key, String expectedValue) {
        Assertions.assertThat(page.getLocalStorageItem(key))
                .as("localStorage['%s']", key)
                .isEqualTo(expectedValue);
    }

    @Then("the localStorage key {string} should exist")
    public void localStorageKeyShouldExist(String key) {
        Assertions.assertThat(page.localStorageKeyExists(key))
                .as("localStorage key '%s' should exist", key)
                .isTrue();
    }

    @Then("the localStorage key {string} should not exist")
    public void localStorageKeyShouldNotExist(String key) {
        Assertions.assertThat(page.localStorageKeyExists(key))
                .as("localStorage key '%s' should NOT exist", key)
                .isFalse();
    }

    // ── sessionStorage ────────────────────────────────────────────────────────

    @When("the user sets sessionStorage key {string} to value {string}")
    public void setSessionStorage(String key, String value) {
        page.setSessionStorageItem(key, value);
    }

    @When("the user removes sessionStorage key {string}")
    public void removeSessionStorage(String key) {
        page.removeSessionStorageItem(key);
    }

    @Then("the sessionStorage key {string} should have value {string}")
    public void sessionStorageKeyShouldHaveValue(String key, String expectedValue) {
        Assertions.assertThat(page.getSessionStorageItem(key))
                .as("sessionStorage['%s']", key)
                .isEqualTo(expectedValue);
    }

    @Then("the sessionStorage key {string} should exist")
    public void sessionStorageKeyShouldExist(String key) {
        Assertions.assertThat(page.sessionStorageKeyExists(key))
                .as("sessionStorage key '%s' should exist", key)
                .isTrue();
    }

    @Then("the sessionStorage key {string} should not exist")
    public void sessionStorageKeyShouldNotExist(String key) {
        Assertions.assertThat(page.sessionStorageKeyExists(key))
                .as("sessionStorage key '%s' should NOT exist", key)
                .isFalse();
    }
}
