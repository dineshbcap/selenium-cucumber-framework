package com.selenium.tests.stepdefs;

import com.selenium.framework.pages.controls.LocatorStrategyPage;
import io.cucumber.java.en.*;
import org.assertj.core.api.Assertions;

/**
 * Step definitions for all 8 Selenium locator strategy scenarios.
 *
 * <p>Strategies verified: {@code By.id}, {@code By.name}, {@code By.className},
 * {@code By.tagName}, {@code By.linkText}, {@code By.partialLinkText},
 * {@code By.cssSelector}, {@code By.xpath}</p>
 *
 * @see LocatorStrategyPage
 * @see org.openqa.selenium.By
 */
public class LocatorStrategyStepDefs {

    private final LocatorStrategyPage page = new LocatorStrategyPage();

    // ── Navigation ────────────────────────────────────────────────────────────

    @Given("the user navigates to the DemoQA text box page for locator tests")
    public void navigateToFormForLocators() {
        page.goToFormPage();
    }

    @Given("the user navigates to the The-Internet home page for locator tests")
    public void navigateToHomeForLocators() {
        // Use the page's own driver access via the page abstraction
        page.goToCheckboxesPage(); // Navigate to The-Internet domain first
        // Then navigate to the home page for link-text locator tests
        page.goToFormPage();
        com.selenium.framework.utils.BrowserUtils.navigateTo(
                com.selenium.framework.config.ConfigReader.getBaseUrl());
    }

    @Given("the user navigates to the checkboxes page for locator tests")
    public void navigateToCheckboxesForLocators() {
        page.goToCheckboxesPage();
    }

    // ── Strategy: By.id ──────────────────────────────────────────────────────

    @Then("an element with id {string} should be found")
    public void elementWithIdShouldBeFound(String id) {
        Assertions.assertThat(page.isElementFoundById(id))
                .as("Element with id='%s' found", id)
                .isTrue();
    }

    // ── Strategy: By.name ────────────────────────────────────────────────────

    @Then("an element with name {string} should be found")
    public void elementWithNameShouldBeFound(String name) {
        Assertions.assertThat(page.isElementFoundByName(name))
                .as("Element with name='%s' found", name)
                .isTrue();
    }

    // ── Strategy: By.className ───────────────────────────────────────────────

    @Then("there should be at least {int} element with class {string}")
    public void elementCountByClassShouldBeAtLeast(int min, String className) {
        Assertions.assertThat(page.countElementsByClass(className))
                .as("Elements with class='%s'", className)
                .isGreaterThanOrEqualTo(min);
    }

    // ── Strategy: By.tagName ─────────────────────────────────────────────────

    @Then("there should be at least {int} elements with tag {string}")
    public void elementCountByTagShouldBeAtLeast(int min, String tag) {
        Assertions.assertThat(page.countElementsByTag(tag))
                .as("Elements with tag='%s'", tag)
                .isGreaterThanOrEqualTo(min);
    }

    // ── Strategy: By.linkText ─────────────────────────────────────────────────

    @Then("a link with exact text {string} should be found")
    public void linkWithExactTextShouldBeFound(String text) {
        Assertions.assertThat(page.isLinkFoundByText(text))
                .as("Link with exact text '%s' found", text)
                .isTrue();
    }

    // ── Strategy: By.partialLinkText ─────────────────────────────────────────

    @Then("a link with partial text {string} should be found")
    public void linkWithPartialTextShouldBeFound(String partialText) {
        Assertions.assertThat(page.isLinkFoundByPartialText(partialText))
                .as("Link with partial text '%s' found", partialText)
                .isTrue();
    }

    // ── Strategy: By.cssSelector ─────────────────────────────────────────────

    @Then("there should be {int} checkboxes found by CSS attribute selector")
    public void checkboxCountByCssShouldBe(int expected) {
        Assertions.assertThat(page.countCheckboxesByCssAttribute())
                .as("Checkboxes found by CSS input[type='checkbox']")
                .isEqualTo(expected);
    }

    @Then("there should be at least {int} element matching CSS {string}")
    public void elementsByCssShouldBeAtLeast(int min, String css) {
        Assertions.assertThat(page.countElementsByCss(css))
                .as("Elements matching CSS '%s'", css)
                .isGreaterThanOrEqualTo(min);
    }

    // ── Strategy: By.xpath ───────────────────────────────────────────────────

    @Then("an element with text {string} should be found by XPath")
    public void elementWithTextShouldBeFound(String text) {
        Assertions.assertThat(page.isElementWithTextFound(text))
                .as("Element with text='%s' found by XPath", text)
                .isTrue();
    }

    // ── Composite locator ─────────────────────────────────────────────────────

    @Then("there should be child inputs inside the parent with CSS {string}")
    public void childInputsShouldExistInsideParent(String parentCss) {
        Assertions.assertThat(page.findChildInsideParent(parentCss, "input"))
                .as("Child input inside '%s'", parentCss)
                .isTrue();
    }
}
