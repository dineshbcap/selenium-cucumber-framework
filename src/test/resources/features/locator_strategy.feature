@locatorStrategy @smoke
Feature: Selenium Locator Strategies
  As a QA engineer I want to verify all 8 Selenium locator strategies work
  correctly so I understand how to choose the right approach for each element.

  # ─── Locator strategy guide ──────────────────────────────────────────────────
  # 1. By.id          — fastest; matches id="" attribute; should be unique
  # 2. By.name        — for form inputs with name="" attribute
  # 3. By.className   — single CSS class; fastest CSS lookup
  # 4. By.tagName     — matches HTML tag; useful scoped to parent elements
  # 5. By.linkText    — exact anchor text match
  # 6. By.partialLinkText — substring anchor text match
  # 7. By.cssSelector — versatile; preferred over XPath for attributes/classes
  # 8. By.xpath       — most powerful; supports upward traversal & text matching

  @byId
  Scenario: Find element by ID attribute (fastest locator)
    Given the user navigates to the DemoQA text box page for locator tests
    Then  an element with id "userName" should be found

  @byName
  Scenario: Find element by name attribute
    Given the user navigates to the DemoQA text box page for locator tests
    Then  an element with name "userName" should be found

  @byClassName
  Scenario: Count elements by CSS class name
    Given the user navigates to the DemoQA text box page for locator tests
    Then  there should be at least 1 element with class "form-group"

  @byTagName
  Scenario: Count elements by HTML tag name
    Given the user navigates to the DemoQA text box page for locator tests
    Then  there should be at least 2 elements with tag "input"

  @byLinkText
  Scenario: Find a link by its exact anchor text
    Given the user navigates to the The-Internet home page for locator tests
    Then  a link with exact text "Form Authentication" should be found

  @byPartialLinkText
  Scenario: Find a link by partial anchor text
    Given the user navigates to the The-Internet home page for locator tests
    Then  a link with partial text "Authentication" should be found

  @byCssAttribute
  Scenario: Find checkboxes using a CSS attribute selector
    Given the user navigates to the checkboxes page for locator tests
    Then  there should be 2 checkboxes found by CSS attribute selector

  @byXpathText
  Scenario: Find elements using XPath text matching
    Given the user navigates to the The-Internet home page for locator tests
    Then  an element with text "Available Examples" should be found by XPath

  @childInsideParent
  Scenario: Scope element search to a parent container
    Given the user navigates to the DemoQA text box page for locator tests
    Then  there should be child inputs inside the parent with CSS ".col-md-9"

  @allStrategies
  Scenario Outline: Verify CSS selectors for common patterns
    Given the user navigates to the DemoQA text box page for locator tests
    Then  there should be at least 1 element matching CSS "<css>"
    Examples:
      | css                           |
      | input[type='text']            |
      | #userName                     |
      | .form-group                   |
      | form input                    |
