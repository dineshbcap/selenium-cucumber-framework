@dropdown @smoke
Feature: Dropdown Controls
  As a web user I want to interact with dropdowns

  @selectByText
  Scenario: Select an option by visible text
    Given the user is on the dropdown page
    When  the user selects "Option 1" from the dropdown
    Then  the selected dropdown option should be "Option 1"

  @selectByValue
  Scenario: Select an option by value
    Given the user is on the dropdown page
    When  the user selects dropdown option by value "2"
    Then  the selected dropdown option should be "Option 2"

  @optionCount
  Scenario: Verify the number of options
    Given the user is on the dropdown page
    Then  the dropdown should have 3 options

  @containsOption
  Scenario: Verify dropdown contains expected options
    Given the user is on the dropdown page
    Then  the dropdown should contain option "Option 1"
    And   the dropdown should contain option "Option 2"

  @parameterized
  Scenario Outline: Select various dropdown options
    Given the user is on the dropdown page
    When  the user selects "<option>" from the dropdown
    Then  the selected dropdown option should be "<option>"
    Examples:
      | option   |
      | Option 1 |
      | Option 2 |
