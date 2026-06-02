@button @smoke
Feature: Button Controls
  As a web user I want to interact with various button types

  @addRemove
  Scenario: Add and remove elements with buttons
    Given the user is on the add remove elements page
    Then  the Add Element button should be enabled
    When  the user clicks the Add Element button
    Then  the Delete button should be visible
    And   there should be 1 delete buttons
    When  the user adds 2 elements
    Then  there should be 3 delete buttons
    When  the user clicks the Delete button
    Then  there should be 2 delete buttons

  @doubleClick
  Scenario: Double-click a button
    Given the user is on the DemoQA buttons page
    When  the user double clicks the button
    Then  the double click result should say "double click"

  @rightClick
  Scenario: Right-click a button
    Given the user is on the DemoQA buttons page
    When  the user right clicks the button
    Then  the right click result should say "right click"

  @singleClick
  Scenario: Single-click a button
    Given the user is on the DemoQA buttons page
    When  the user single clicks the button
    Then  the single click result should say "dynamic click"

  @bulkAdd
  Scenario Outline: Add <count> elements
    Given the user is on the add remove elements page
    When  the user adds <count> elements
    Then  there should be <count> delete buttons
    Examples:
      | count |
      | 1     |
      | 3     |
      | 5     |
