@multiSelect @smoke
Feature: Multi-Select Controls
  As a web user I want to select multiple options from a list

  @supportsMultiple
  Scenario: Verify multi-select supports multiple selection
    Given the user is on the multi-select page
    Then  the multi-select should support multiple selection

  @selectSingle
  Scenario: Select a single option
    Given the user is on the multi-select page
    When  the user selects "Volvo" from the multi-select
    Then  the multi-select should have 1 selected options
    And   the selected options should include "Volvo"

  @selectMultiple
  Scenario: Select multiple options
    Given the user is on the multi-select page
    When  the user selects multiple options "Volvo" and "Saab"
    Then  the multi-select should have 2 selected options

  @deselectAll
  Scenario: Deselect all options
    Given the user is on the multi-select page
    When  the user selects "Volvo" from the multi-select
    And   the user deselects all options
    Then  the multi-select should have 0 selected options
