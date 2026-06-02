@checkbox @smoke
Feature: Checkbox Controls
  As a web user I want to interact with checkboxes

  @count
  Scenario: Verify number of checkboxes
    Given the user is on the checkboxes page
    Then  the page should have 2 checkboxes

  @check
  Scenario: Check a checkbox
    Given the user is on the checkboxes page
    When  the user checks checkbox 1
    Then  checkbox 1 should be checked

  @uncheck
  Scenario: Uncheck a checkbox
    Given the user is on the checkboxes page
    When  the user checks checkbox 2
    And   the user unchecks checkbox 2
    Then  checkbox 2 should be unchecked

  @toggle
  Scenario: Toggle checkboxes
    Given the user is on the checkboxes page
    When  the user toggles checkbox at index 0
    Then  checkbox 1 should be checked

  @demoqa
  Scenario: Select hierarchical checkbox on DemoQA
    Given the user is on the DemoQA checkbox page
    When  the user expands the home node
    And   the user checks the home checkbox
    Then  the checkbox result should be displayed
