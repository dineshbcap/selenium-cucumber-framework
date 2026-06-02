@textInput @smoke
Feature: Text Input Controls
  As a web user I want to interact with text input fields

  @numberInput
  Scenario: Enter a number in an input field
    Given the user is on the inputs page
    When  the user enters "42" in the number field
    Then  the number field should contain "42"

  @clearInput
  Scenario: Clear a text input field
    Given the user is on the inputs page
    When  the user enters "12345" in the number field
    And   the user clears the number field
    Then  the number field should be empty

  @arrowKeys
  Scenario: Increment value with arrow keys
    Given the user is on the inputs page
    When  the user enters "10" in the number field
    And   the user increments the number 3 times
    Then  the number field should contain "13"

  @textBox
  Scenario: Fill and submit a multi-field text box form
    Given the user is on the DemoQA text box page
    When  the user fills the text box with name "John Doe", email "john@example.com", address "123 Main St", permanent "456 Side Ave"
    And   the user submits the text box form
    Then  the output box should be displayed
    And   the output name should be "John Doe"
    And   the output email should be "john@example.com"

  @parameterized
  Scenario Outline: Enter various numbers
    Given the user is on the inputs page
    When  the user enters "<value>" in the number field
    Then  the number field should contain "<value>"
    Examples:
      | value |
      | 0     |
      | 100   |
      | 999   |
